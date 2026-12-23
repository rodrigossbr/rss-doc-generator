package br.com.rss.docgenerator.adapters.out.engine;

import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import org.apache.poi.ss.usermodel.Workbook;

/**
 * Decodifica e valida imagens recebidas em Base64 (Data URI, Base64 puro ou objeto
 * {@code {base64, width, height, widthCm, heightCm}}) para bytes binários nativos compatíveis
 * com planilhas/documentos OOXML (.xlsx) e OpenDocument (.odt / .ods).
 */
final class Base64ImageCodec {

    private static final int MAX_IMAGE_BYTES = 10 * 1024 * 1024;
    private static final int DEFAULT_DIMENSION_PX = 64;
    private static final double PX_PER_CM = 96.0 / 2.54;
    private static final Pattern DATA_URI_IMAGE_PATTERN =
            Pattern.compile("^data:image/([a-zA-Z0-9.+-]+);base64,(.+)$", Pattern.DOTALL);

    private Base64ImageCodec() {
    }

    static Optional<DecodedImage> decode(Object value) {
        if (value == null) {
            return Optional.empty();
        }
        if (value instanceof String rawString) {
            return decodeBase64(rawString, null, null, null, null);
        }
        if (value instanceof Map<?, ?> map) {
            Object rawBase64 = map.get("base64");
            if (!(rawBase64 instanceof String base64Str)) {
                return Optional.empty();
            }
            return decodeBase64(
                    base64Str,
                    toInteger(map.get("width")),
                    toInteger(map.get("height")),
                    toDouble(map.get("widthCm")),
                    toDouble(map.get("heightCm"))
            );
        }
        throw new DocumentGenerationException(
                "Valor inválido para imagem Base64: informe uma string Base64/Data URI ou um objeto {base64}.");
    }

    static Optional<DecodedImage> decodeBase64(
            String rawBase64,
            Integer width,
            Integer height,
            Double widthCm,
            Double heightCm) {

        if (rawBase64 == null || rawBase64.isBlank()) {
            return Optional.empty();
        }

        String trimmed = rawBase64.trim();
        String declaredMime = null;
        String base64Payload = trimmed;

        Matcher dataUriMatcher = DATA_URI_IMAGE_PATTERN.matcher(trimmed);
        if (dataUriMatcher.matches()) {
            declaredMime = dataUriMatcher.group(1).toLowerCase(Locale.ROOT);
            base64Payload = dataUriMatcher.group(2);
        }

        byte[] decodedBytes;
        try {
            decodedBytes = Base64.getMimeDecoder().decode(base64Payload);
        } catch (IllegalArgumentException ex) {
            throw new DocumentGenerationException("Conteúdo Base64 inválido para a imagem do template.", ex);
        }

        if (decodedBytes.length == 0 || decodedBytes.length > MAX_IMAGE_BYTES) {
            throw new DocumentGenerationException(
                    "Imagem em Base64 excede o tamanho máximo permitido de 10 MB ou está vazia.");
        }

        validatePositiveDimension("width", width);
        validatePositiveDimension("height", height);
        validatePositiveDimension("widthCm", widthCm);
        validatePositiveDimension("heightCm", heightCm);

        ImageFormat format = detectImageFormat(declaredMime, decodedBytes);
        byte[] finalBytes = decodedBytes;
        int naturalWidth = DEFAULT_DIMENSION_PX;
        int naturalHeight = DEFAULT_DIMENSION_PX;

        BufferedImage buffered = tryReadImage(decodedBytes);
        if (buffered != null) {
            naturalWidth = Math.max(1, buffered.getWidth());
            naturalHeight = Math.max(1, buffered.getHeight());
            if (!format.nativeOfficeSupported()) {
                finalBytes = convertToPng(buffered);
                format = ImageFormat.PNG;
            }
        } else if (!format.nativeOfficeSupported()) {
            throw new DocumentGenerationException(
                    "Formato de imagem não suportado para conversão binária em planilhas/documentos.");
        }

        int[] targetPx = resolveTargetPixels(naturalWidth, naturalHeight, width, height, widthCm, heightCm);
        double resolvedWidthCm = widthCm != null ? widthCm : targetPx[0] / PX_PER_CM;
        double resolvedHeightCm = heightCm != null ? heightCm : targetPx[1] / PX_PER_CM;

        return Optional.of(new DecodedImage(
                finalBytes,
                format.extension(),
                format.mediaType(),
                format.poiPictureType(),
                naturalWidth,
                naturalHeight,
                targetPx[0],
                targetPx[1],
                resolvedWidthCm,
                resolvedHeightCm
        ));
    }

    private static int[] resolveTargetPixels(
            int naturalWidth,
            int naturalHeight,
            Integer width,
            Integer height,
            Double widthCm,
            Double heightCm) {

        if (width != null && height != null) {
            return new int[]{width, height};
        }
        if (width != null) {
            int proportionalHeight = Math.max(1, (int) Math.round(naturalHeight * ((double) width / naturalWidth)));
            return new int[]{width, proportionalHeight};
        }
        if (height != null) {
            int proportionalWidth = Math.max(1, (int) Math.round(naturalWidth * ((double) height / naturalHeight)));
            return new int[]{proportionalWidth, height};
        }
        if (widthCm != null && heightCm != null) {
            return new int[]{
                    Math.max(1, (int) Math.round(widthCm * PX_PER_CM)),
                    Math.max(1, (int) Math.round(heightCm * PX_PER_CM))
            };
        }
        if (widthCm != null) {
            int pxW = Math.max(1, (int) Math.round(widthCm * PX_PER_CM));
            int pxH = Math.max(1, (int) Math.round(naturalHeight * ((double) pxW / naturalWidth)));
            return new int[]{pxW, pxH};
        }
        if (heightCm != null) {
            int pxH = Math.max(1, (int) Math.round(heightCm * PX_PER_CM));
            int pxW = Math.max(1, (int) Math.round(naturalWidth * ((double) pxH / naturalHeight)));
            return new int[]{pxW, pxH};
        }
        return new int[]{naturalWidth, naturalHeight};
    }

    private static ImageFormat detectImageFormat(String declaredMime, byte[] bytes) {
        if (isPng(bytes)) {
            return ImageFormat.PNG;
        }
        if (isJpeg(bytes)) {
            return ImageFormat.JPEG;
        }
        if (declaredMime != null) {
            return switch (declaredMime) {
                case "png" -> ImageFormat.PNG;
                case "jpeg", "jpg" -> ImageFormat.JPEG;
                default -> ImageFormat.OTHER;
            };
        }
        return ImageFormat.OTHER;
    }

    private static boolean isPng(byte[] bytes) {
        return bytes.length >= 8
                && (bytes[0] & 0xFF) == 0x89
                && bytes[1] == 0x50
                && bytes[2] == 0x4E
                && bytes[3] == 0x47;
    }

    private static boolean isJpeg(byte[] bytes) {
        return bytes.length >= 3
                && (bytes[0] & 0xFF) == 0xFF
                && (bytes[1] & 0xFF) == 0xD8
                && (bytes[2] & 0xFF) == 0xFF;
    }

    private static BufferedImage tryReadImage(byte[] bytes) {
        try {
            return ImageIO.read(new ByteArrayInputStream(bytes));
        } catch (IOException | RuntimeException ex) {
            return null;
        }
    }

    private static byte[] convertToPng(BufferedImage image) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            if (!ImageIO.write(image, "png", out)) {
                throw new DocumentGenerationException("Não foi possível converter a imagem para PNG.");
            }
            return out.toByteArray();
        } catch (IOException ex) {
            throw new DocumentGenerationException("Falha ao converter imagem Base64 para PNG.", ex);
        }
    }

    private static void validatePositiveDimension(String fieldName, Number value) {
        if (value != null && value.doubleValue() <= 0) {
            throw new DocumentGenerationException(
                    "A dimensão '" + fieldName + "' da imagem deve ser um número positivo.");
        }
    }

    static Integer toInteger(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String str && !str.isBlank()) {
            try {
                return Integer.parseInt(str.trim());
            } catch (NumberFormatException ex) {
                throw new DocumentGenerationException(
                        "Dimensão inteira inválida para imagem: '" + str + "'.", ex);
            }
        }
        return null;
    }

    static Double toDouble(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        if (value instanceof String str && !str.isBlank()) {
            try {
                return Double.parseDouble(str.trim());
            } catch (NumberFormatException ex) {
                throw new DocumentGenerationException(
                        "Dimensão decimal inválida para imagem: '" + str + "'.", ex);
            }
        }
        return null;
    }

    private enum ImageFormat {
        PNG("png", "image/png", Workbook.PICTURE_TYPE_PNG, true),
        JPEG("jpg", "image/jpeg", Workbook.PICTURE_TYPE_JPEG, true),
        OTHER("png", "image/png", Workbook.PICTURE_TYPE_PNG, false);

        private final String extension;
        private final String mediaType;
        private final int poiPictureType;
        private final boolean nativeOfficeSupported;

        ImageFormat(String extension, String mediaType, int poiPictureType, boolean nativeOfficeSupported) {
            this.extension = extension;
            this.mediaType = mediaType;
            this.poiPictureType = poiPictureType;
            this.nativeOfficeSupported = nativeOfficeSupported;
        }

        String extension() {
            return extension;
        }

        String mediaType() {
            return mediaType;
        }

        int poiPictureType() {
            return poiPictureType;
        }

        boolean nativeOfficeSupported() {
            return nativeOfficeSupported;
        }
    }

    record DecodedImage(
            byte[] bytes,
            String extension,
            String mediaType,
            int poiPictureType,
            int naturalWidth,
            int naturalHeight,
            int targetWidthPx,
            int targetHeightPx,
            double widthCm,
            double heightCm
    ) {
    }
}

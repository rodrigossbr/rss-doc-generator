package br.com.rss.docgenerator.core.domain.enums;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import lombok.Getter;

@Getter
public enum TextEncoding {

    UTF_8(StandardCharsets.UTF_8, "UTF-8", false),
    UTF_8_BOM(StandardCharsets.UTF_8, "UTF-8", true),
    ISO_8859_1(StandardCharsets.ISO_8859_1, "ISO-8859-1", false),
    WINDOWS_1252(Charset.forName("windows-1252"), "windows-1252", false);

    private static final byte[] UTF8_BOM_BYTES = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    private final Charset charset;
    private final String charsetName;
    private final boolean includeBom;

    TextEncoding(Charset charset, String charsetName, boolean includeBom) {
        this.charset = charset;
        this.charsetName = charsetName;
        this.includeBom = includeBom;
    }

    public byte[] encode(String text) {
        byte[] encoded = text.getBytes(charset);
        if (!includeBom) {
            return encoded;
        }
        byte[] withBom = new byte[UTF8_BOM_BYTES.length + encoded.length];
        System.arraycopy(UTF8_BOM_BYTES, 0, withBom, 0, UTF8_BOM_BYTES.length);
        System.arraycopy(encoded, 0, withBom, UTF8_BOM_BYTES.length, encoded.length);
        return withBom;
    }
}

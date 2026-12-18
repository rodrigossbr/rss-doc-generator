package br.com.rss.docgenerator.adapters.out.engine;

import br.com.rss.docgenerator.core.domain.SampleLogoAsset;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import br.com.rss.docgenerator.core.ports.out.TemplateSampleGeneratorOutputPort;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.Comment;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.BreakType;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.TableWidthType;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.springframework.stereotype.Component;

@Component
public class TemplateSampleGeneratorAdapter implements TemplateSampleGeneratorOutputPort {

    private static final String HINT_HEX_COLOR = "555555";

    @Override
    public byte[] generateSampleFile(TemplateType type) {
        return switch (type) {
            case DOCX -> generateSampleDocx();
            case ODT -> generateSampleOdt();
            case XLSX -> generateSampleXlsx();
            case ODS -> generateSampleOds();
            default -> throw new DocumentGenerationException(
                    "Geração de arquivo binário não aplicável ao tipo: " + type);
        };
    }

    private byte[] generateSampleDocx() {
        try (XWPFDocument document = new XWPFDocument();
                ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            addDocxHint(document,
                    "GUIA RÁPIDO: use chaves duplas para texto simples, prefixo @ para imagem Base64, "
                            + "colchetes na linha da tabela para repetir registros e blocos com ? para listas.");

            addDocxHint(document,
                    "1. Cabeçalho — imagem em Base64 (prefixo @), título e texto centralizados:");

            XWPFParagraph logoParagraph = document.createParagraph();
            logoParagraph.setAlignment(ParagraphAlignment.CENTER);
            logoParagraph.createRun().setText("{{@logo}}");

            XWPFParagraph title = document.createParagraph();
            title.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = title.createRun();
            titleRun.setBold(true);
            titleRun.setFontSize(18);
            titleRun.setText("{{titulo}}");

            XWPFParagraph centerText = document.createParagraph();
            centerText.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun centerTextRun = centerText.createRun();
            centerTextRun.setFontSize(12);
            centerTextRun.setText("{{textoCentral}}");

            document.createParagraph().createRun().setText("Cliente: {{cliente}} — Documento nº {{numero}}");

            addDocxHint(document,
                    "2. Tabela dinâmica ('itens') — coloque a tag da lista junto ao cabeçalho "
                            + "(sem criar linha vazia) e use colchetes na linha abaixo para repetir os dados:");

            XWPFTable table = document.createTable(2, 2);
            table.setWidth("100%");
            table.setWidthType(TableWidthType.PCT);
            table.setCellMargins(100, 140, 100, 140);

            XWPFTableCell headerProdCell = table.getRow(0).getCell(0);
            configureTableCell(headerProdCell, "70%", "F2F4F8", ParagraphAlignment.LEFT);
            XWPFParagraph headerCellParagraph = headerProdCell.getParagraphArray(0);
            XWPFRun headerProdRun = headerCellParagraph.createRun();
            headerProdRun.setBold(true);
            headerProdRun.setText("Produto");
            headerCellParagraph.createRun().setText("{{itens}}");

            XWPFTableCell headerValCell = table.getRow(0).getCell(1);
            configureTableCell(headerValCell, "30%", "F2F4F8", ParagraphAlignment.RIGHT);
            XWPFParagraph headerValParagraph = headerValCell.getParagraphArray(0);
            XWPFRun headerValRun = headerValParagraph.createRun();
            headerValRun.setBold(true);
            headerValRun.setText("Valor");

            XWPFTableCell bodyProdCell = table.getRow(1).getCell(0);
            configureTableCell(bodyProdCell, "70%", null, ParagraphAlignment.LEFT);
            bodyProdCell.getParagraphArray(0).createRun().setText("[produto]");

            XWPFTableCell bodyValCell = table.getRow(1).getCell(1);
            configureTableCell(bodyValCell, "30%", null, ParagraphAlignment.RIGHT);
            bodyValCell.getParagraphArray(0).createRun().setText("[valor]");

            addDocxHint(document,
                    "3. Lista simples ('lista') — COMO USAR: abra e feche o bloco repetível sem quebra de página. "
                            + "Os itens (logo, título e texto) serão exibidos um abaixo do outro na mesma página:");

            document.createParagraph().createRun().setText("{{?lista}}");
            addCenteredBlock(document, false);
            document.createParagraph().createRun().setText("{{/lista}}");

            addDocxHint(document,
                    "4. Lista por páginas ('listaPaginas') — COMO USAR: insira uma Quebra de Página (Ctrl+Enter no "
                            + "Word) no início do bloco repetível. Cada item do JSON gerará uma página nova:");

            document.createParagraph().createRun().setText("{{?listaPaginas}}");
            addCenteredBlock(document, true);
            document.createParagraph().createRun().setText("{{/listaPaginas}}");

            document.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new DocumentGenerationException("Erro ao gerar arquivo de exemplo .docx.", ex);
        }
    }

    private void configureTableCell(
            XWPFTableCell cell,
            String widthPct,
            String backgroundHex,
            ParagraphAlignment alignment) {
        cell.setWidth(widthPct);
        cell.setWidthType(TableWidthType.PCT);
        if (backgroundHex != null) {
            cell.setColor(backgroundHex);
        }
        XWPFParagraph paragraph = cell.getParagraphArray(0);
        paragraph.setAlignment(alignment);
        paragraph.setSpacingBefore(0);
        paragraph.setSpacingAfter(0);
    }

    private void addDocxHint(XWPFDocument document, String text) {
        XWPFParagraph hint = document.createParagraph();
        hint.setSpacingBefore(140);
        hint.setSpacingAfter(60);
        XWPFRun run = hint.createRun();
        run.setItalic(true);
        run.setFontSize(9);
        run.setColor(HINT_HEX_COLOR);
        run.setText(text);
    }

    private void addCenteredBlock(XWPFDocument document, boolean pageBreakBefore) {
        if (pageBreakBefore) {
            XWPFParagraph pageBreak = document.createParagraph();
            pageBreak.createRun().addBreak(BreakType.PAGE);
        }

        XWPFParagraph blockLogo = document.createParagraph();
        blockLogo.setAlignment(ParagraphAlignment.CENTER);
        blockLogo.setSpacingBefore(220);
        blockLogo.createRun().setText("{{@logo}}");

        XWPFParagraph blockTitle = document.createParagraph();
        blockTitle.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun blockTitleRun = blockTitle.createRun();
        blockTitleRun.setBold(true);
        blockTitleRun.setFontSize(14);
        blockTitleRun.setText("{{titulo}}");

        XWPFParagraph blockText = document.createParagraph();
        blockText.setAlignment(ParagraphAlignment.CENTER);
        blockText.setSpacingAfter(200);
        blockText.createRun().setText("{{texto}}");
    }

    private byte[] generateSampleOdt() {
        String contentXml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <office:document-content
                    xmlns:office="urn:oasis:names:tc:opendocument:xmlns:office:1.0"
                    xmlns:style="urn:oasis:names:tc:opendocument:xmlns:style:1.0"
                    xmlns:fo="urn:oasis:names:tc:opendocument:xmlns:xsl-fo-compatible:1.0"
                    xmlns:draw="urn:oasis:names:tc:opendocument:xmlns:drawing:1.0"
                    xmlns:svg="urn:oasis:names:tc:opendocument:xmlns:svg-compatible:1.0"
                    xmlns:text="urn:oasis:names:tc:opendocument:xmlns:text:1.0"
                    office:version="1.3">
                  <office:automatic-styles>
                    <style:style style:name="HintText" style:family="paragraph">
                      <style:paragraph-properties fo:margin-top="0.3cm" fo:margin-bottom="0.15cm"/>
                      <style:text-properties fo:font-style="italic" fo:font-size="9pt" fo:color="#555555"/>
                    </style:style>
                    <style:style style:name="CenterParagraph" style:family="paragraph">
                      <style:paragraph-properties fo:text-align="center" fo:margin-bottom="0.3cm"/>
                    </style:style>
                    <style:style style:name="CenterPageBreak" style:family="paragraph">
                      <style:paragraph-properties fo:text-align="center" fo:break-before="page" fo:margin-bottom="0.3cm"/>
                    </style:style>
                    <style:style style:name="CenterTitle" style:family="paragraph">
                      <style:paragraph-properties fo:text-align="center" fo:margin-top="0.3cm" fo:margin-bottom="0.2cm"/>
                      <style:text-properties fo:font-weight="bold" fo:font-size="16pt"/>
                    </style:style>
                    <style:style style:name="CenterSubtitle" style:family="paragraph">
                      <style:paragraph-properties fo:text-align="center" fo:margin-top="0.2cm" fo:margin-bottom="0.15cm"/>
                      <style:text-properties fo:font-weight="bold" fo:font-size="13pt"/>
                    </style:style>
                  </office:automatic-styles>
                  <office:body>
                    <office:text>
                      <text:p text:style-name="HintText">GUIA (ODT): use colchetes para listas (compatível com
                        LibreOffice Writer) e prefixo @ para imagens Base64.</text:p>
                      <text:p text:style-name="HintText">1. Cabeçalho — logo Base64, título e texto:</text:p>
                      <text:p text:style-name="CenterParagraph">${@logo}</text:p>
                      <text:h text:outline-level="1" text:style-name="CenterTitle">${titulo}</text:h>
                      <text:p text:style-name="CenterParagraph">${textoCentral}</text:p>
                      <text:p>Ofício nº ${numero} — ${orgao}</text:p>
                      <text:p>Interessado: ${interessado}</text:p>
                      <text:p text:style-name="HintText">2. Itens — repete um parágrafo por item de 'itens':</text:p>
                      <text:p>[#list itens as item]</text:p>
                      <text:p>- ${item.descricao}: ${item.valor}</text:p>
                      <text:p>[/#list]</text:p>
                      <text:p text:style-name="HintText">3. Lista simples ('lista') — COMO USAR: repita blocos sem
                        quebra de página para exibir um item abaixo do outro:</text:p>
                      <text:p>[#list lista as trecho]</text:p>
                      <text:p text:style-name="CenterParagraph">${@trecho.logo}</text:p>
                      <text:h text:outline-level="2" text:style-name="CenterSubtitle">${trecho.titulo}</text:h>
                      <text:p text:style-name="CenterParagraph">${trecho.texto}</text:p>
                      <text:p>[/#list]</text:p>
                      <text:p text:style-name="HintText">4. Lista por páginas ('listaPaginas') — COMO USAR: aplique
                        Quebra de Página (Ctrl+Enter no LibreOffice) no início do bloco:</text:p>
                      <text:p>[#list listaPaginas as pagina]</text:p>
                      <text:p text:style-name="CenterPageBreak">${@pagina.logo}</text:p>
                      <text:h text:outline-level="2" text:style-name="CenterSubtitle">${pagina.titulo}</text:h>
                      <text:p text:style-name="CenterParagraph">${pagina.texto}</text:p>
                      <text:p>[/#list]</text:p>
                    </office:text>
                  </office:body>
                </office:document-content>
                """;
        return buildOpenDocumentZip(TemplateType.ODT.getMediaType(), contentXml);
    }

    private byte[] generateSampleXlsx() {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Relatorio");

            XSSFCellStyle boldStyle = workbook.createCellStyle();
            Font boldFont = workbook.createFont();
            boldFont.setBold(true);
            boldStyle.setFont(boldFont);

            XSSFCellStyle hintStyle = workbook.createCellStyle();
            Font hintFont = workbook.createFont();
            hintFont.setItalic(true);
            hintFont.setFontHeightInPoints((short) 9);
            hintFont.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
            hintStyle.setFont(hintFont);

            XSSFCellStyle centerTitleStyle = workbook.createCellStyle();
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            centerTitleStyle.setFont(titleFont);
            centerTitleStyle.setAlignment(HorizontalAlignment.CENTER);

            XSSFCellStyle centerBoldStyle = workbook.createCellStyle();
            centerBoldStyle.setFont(boldFont);
            centerBoldStyle.setAlignment(HorizontalAlignment.CENTER);

            XSSFCellStyle centerTextStyle = workbook.createCellStyle();
            centerTextStyle.setAlignment(HorizontalAlignment.CENTER);

            // Row 0: Logo + comentário jx:area delimitando todo o template (A1:C13)
            Row logoRow = sheet.createRow(0);
            logoRow.setHeightInPoints(36f);
            Cell anchorCell = logoRow.createCell(0);
            anchorCell.setCellValue("");
            addComment(workbook, sheet, anchorCell, "jx:area(lastCell=\"C13\")");
            addEmbeddedLogo(workbook, sheet);

            // Row 1: Dica objetiva sobre JXLS
            Row hintRow = sheet.createRow(1);
            Cell hintCell = hintRow.createCell(0);
            hintCell.setCellValue(
                    "GUIA RÁPIDO (JXLS): o comentário em A1 delimita a área (jx:area) e "
                            + "os comentários na 1ª coluna de cada lista repetem as linhas (jx:each).");
            hintCell.setCellStyle(hintStyle);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 2));

            // Row 2-4: Cabeçalho principal
            Row titleRow = sheet.createRow(2);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("${titulo}");
            titleCell.setCellStyle(centerTitleStyle);
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 2));

            Row centerTextRow = sheet.createRow(3);
            Cell centerTextCell = centerTextRow.createCell(0);
            centerTextCell.setCellValue("${textoCentral}");
            centerTextCell.setCellStyle(centerTextStyle);
            sheet.addMergedRegion(new CellRangeAddress(3, 3, 0, 2));

            Row companyRow = sheet.createRow(4);
            Cell empresaCell = companyRow.createCell(0);
            empresaCell.setCellValue("${empresa}");
            empresaCell.setCellStyle(boldStyle);

            // Row 5-7: Tabela de itens
            Row itemsHintRow = sheet.createRow(5);
            Cell itemsHintCell = itemsHintRow.createCell(0);
            itemsHintCell.setCellValue("1. Tabela de itens ('itens') — repete 1 linha por item:");
            itemsHintCell.setCellStyle(hintStyle);
            sheet.addMergedRegion(new CellRangeAddress(5, 5, 0, 2));

            Row headerRow = sheet.createRow(6);
            Cell h1 = headerRow.createCell(0);
            h1.setCellValue("Produto");
            h1.setCellStyle(boldStyle);
            Cell h2 = headerRow.createCell(1);
            h2.setCellValue("Valor");
            h2.setCellStyle(boldStyle);

            Row itemRow = sheet.createRow(7);
            Cell prodCell = itemRow.createCell(0);
            prodCell.setCellValue("${item.produto}");
            Cell valorCell = itemRow.createCell(1);
            valorCell.setCellValue("${item.valor}");
            addComment(workbook, sheet, prodCell, "jx:each(items=\"itens\" var=\"item\" lastCell=\"C8\")");

            // Row 8-10: Lista sequencial ('lista')
            Row listaHintRow = sheet.createRow(8);
            Cell listaHintCell = listaHintRow.createCell(0);
            listaHintCell.setCellValue("2. Lista sequencial ('lista') — repete cada trecho um abaixo do outro:");
            listaHintCell.setCellStyle(hintStyle);
            sheet.addMergedRegion(new CellRangeAddress(8, 8, 0, 2));

            Row listaHeaderRow = sheet.createRow(9);
            createCenteredCells(listaHeaderRow, centerBoldStyle, "Logo (Lista)", "Título (Lista)", "Texto (Lista)");

            Row listaRow = sheet.createRow(10);
            Cell listaLogo = listaRow.createCell(0);
            listaLogo.setCellValue("${trecho.logo}");
            listaLogo.setCellStyle(centerTextStyle);
            Cell listaTitulo = listaRow.createCell(1);
            listaTitulo.setCellValue("${trecho.titulo}");
            listaTitulo.setCellStyle(centerBoldStyle);
            Cell listaTexto = listaRow.createCell(2);
            listaTexto.setCellValue("${trecho.texto}");
            listaTexto.setCellStyle(centerTextStyle);
            addComment(workbook, sheet, listaLogo, "jx:each(items=\"lista\" var=\"trecho\" lastCell=\"C11\")");

            // Row 11-12: Lista paginada ('listaPaginas')
            Row pagHintRow = sheet.createRow(11);
            Cell pagHintCell = pagHintRow.createCell(0);
            pagHintCell.setCellValue(
                    "3. Lista paginada ('listaPaginas') — adicione multisheet no jx:each para gerar 1 aba por item:");
            pagHintCell.setCellStyle(hintStyle);
            sheet.addMergedRegion(new CellRangeAddress(11, 11, 0, 2));

            Row pagRow = sheet.createRow(12);
            Cell pagLogo = pagRow.createCell(0);
            pagLogo.setCellValue("${pagina.logo}");
            pagLogo.setCellStyle(centerTextStyle);
            Cell pagTitulo = pagRow.createCell(1);
            pagTitulo.setCellValue("${pagina.titulo}");
            pagTitulo.setCellStyle(centerBoldStyle);
            Cell pagTexto = pagRow.createCell(2);
            pagTexto.setCellValue("${pagina.texto}");
            pagTexto.setCellStyle(centerTextStyle);
            addComment(workbook, sheet, pagLogo, "jx:each(items=\"listaPaginas\" var=\"pagina\" lastCell=\"C13\")");

            sheet.setColumnWidth(0, 7500);
            sheet.setColumnWidth(1, 7500);
            sheet.setColumnWidth(2, 11500);

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new DocumentGenerationException("Erro ao gerar arquivo de exemplo .xlsx.", ex);
        }
    }

    private void createCenteredCells(Row row, XSSFCellStyle style, String col0, String col1, String col2) {
        Cell c0 = row.createCell(0);
        c0.setCellValue(col0);
        c0.setCellStyle(style);
        Cell c1 = row.createCell(1);
        c1.setCellValue(col1);
        c1.setCellStyle(style);
        Cell c2 = row.createCell(2);
        c2.setCellValue(col2);
        c2.setCellStyle(style);
    }

    private byte[] generateSampleOds() {
        String contentXml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <office:document-content
                    xmlns:office="urn:oasis:names:tc:opendocument:xmlns:office:1.0"
                    xmlns:style="urn:oasis:names:tc:opendocument:xmlns:style:1.0"
                    xmlns:fo="urn:oasis:names:tc:opendocument:xmlns:xsl-fo-compatible:1.0"
                    xmlns:draw="urn:oasis:names:tc:opendocument:xmlns:drawing:1.0"
                    xmlns:svg="urn:oasis:names:tc:opendocument:xmlns:svg-compatible:1.0"
                    xmlns:table="urn:oasis:names:tc:opendocument:xmlns:table:1.0"
                    xmlns:text="urn:oasis:names:tc:opendocument:xmlns:text:1.0"
                    office:version="1.3">
                  <office:automatic-styles>
                    <style:style style:name="HintCell" style:family="table-cell">
                      <style:text-properties fo:font-style="italic" fo:font-size="9pt" fo:color="#555555"/>
                    </style:style>
                    <style:style style:name="CenterCell" style:family="table-cell">
                      <style:paragraph-properties fo:text-align="center"/>
                    </style:style>
                    <style:style style:name="CenterTitleCell" style:family="table-cell">
                      <style:paragraph-properties fo:text-align="center"/>
                      <style:text-properties fo:font-weight="bold" fo:font-size="13pt"/>
                    </style:style>
                  </office:automatic-styles>
                  <office:body>
                    <office:spreadsheet>
                      <table:table table:name="Balancete">
                        <table:table-row>
                          <table:table-cell table:style-name="HintCell" office:value-type="string">
                            <text:p>GUIA (ODS): use colchetes para listas (compatível com Calc).</text:p>
                          </table:table-cell>
                          <table:table-cell office:value-type="string"><text:p/></table:table-cell>
                          <table:table-cell office:value-type="string"><text:p/></table:table-cell>
                        </table:table-row>
                        <table:table-row>
                          <table:table-cell table:style-name="CenterCell" office:value-type="string">
                            <text:p>${@logo}</text:p>
                          </table:table-cell>
                          <table:table-cell table:style-name="CenterTitleCell" office:value-type="string">
                            <text:p>${titulo}</text:p>
                          </table:table-cell>
                          <table:table-cell table:style-name="CenterCell" office:value-type="string">
                            <text:p>${textoCentral}</text:p>
                          </table:table-cell>
                        </table:table-row>
                        <table:table-row>
                          <table:table-cell office:value-type="string"><text:p>${orgao}</text:p></table:table-cell>
                          <table:table-cell office:value-type="string"><text:p>${exercicio}</text:p></table:table-cell>
                          <table:table-cell office:value-type="string"><text:p/></table:table-cell>
                        </table:table-row>
                        <table:table-row>
                          <table:table-cell table:style-name="HintCell" office:value-type="string">
                            <text:p>1. Itens principais ('itens') — repete 1 linha por rubrica:</text:p>
                          </table:table-cell>
                          <table:table-cell office:value-type="string"><text:p/></table:table-cell>
                          <table:table-cell office:value-type="string"><text:p/></table:table-cell>
                        </table:table-row>
                        <table:table-row>
                          <table:table-cell office:value-type="string"><text:p>Rubrica</text:p></table:table-cell>
                          <table:table-cell office:value-type="string"><text:p>Valor</text:p></table:table-cell>
                          <table:table-cell office:value-type="string"><text:p/></table:table-cell>
                        </table:table-row>
                        <table:table-row>
                          <table:table-cell office:value-type="string">
                            <text:p>[#list itens as item]</text:p>
                          </table:table-cell>
                        </table:table-row>
                        <table:table-row>
                          <table:table-cell office:value-type="string"><text:p>${item.rubrica}</text:p></table:table-cell>
                          <table:table-cell office:value-type="string"><text:p>${item.valor}</text:p></table:table-cell>
                          <table:table-cell office:value-type="string"><text:p/></table:table-cell>
                        </table:table-row>
                        <table:table-row>
                          <table:table-cell office:value-type="string"><text:p>[/#list]</text:p></table:table-cell>
                        </table:table-row>
                        <table:table-row>
                          <table:table-cell table:style-name="HintCell" office:value-type="string">
                            <text:p>2. Lista simples ('lista') — repete trechos um abaixo do outro:</text:p>
                          </table:table-cell>
                          <table:table-cell office:value-type="string"><text:p/></table:table-cell>
                          <table:table-cell office:value-type="string"><text:p/></table:table-cell>
                        </table:table-row>
                        <table:table-row>
                          <table:table-cell table:style-name="CenterTitleCell" office:value-type="string">
                            <text:p>Logo</text:p>
                          </table:table-cell>
                          <table:table-cell table:style-name="CenterTitleCell" office:value-type="string">
                            <text:p>Título</text:p>
                          </table:table-cell>
                          <table:table-cell table:style-name="CenterTitleCell" office:value-type="string">
                            <text:p>Texto Central</text:p>
                          </table:table-cell>
                        </table:table-row>
                        <table:table-row>
                          <table:table-cell office:value-type="string">
                            <text:p>[#list lista as trecho]</text:p>
                          </table:table-cell>
                        </table:table-row>
                        <table:table-row>
                          <table:table-cell table:style-name="CenterCell" office:value-type="string">
                            <text:p>${@trecho.logo}</text:p>
                          </table:table-cell>
                          <table:table-cell table:style-name="CenterTitleCell" office:value-type="string">
                            <text:p>${trecho.titulo}</text:p>
                          </table:table-cell>
                          <table:table-cell table:style-name="CenterCell" office:value-type="string">
                            <text:p>${trecho.texto}</text:p>
                          </table:table-cell>
                        </table:table-row>
                        <table:table-row>
                          <table:table-cell office:value-type="string"><text:p>[/#list]</text:p></table:table-cell>
                        </table:table-row>
                        <table:table-row>
                          <table:table-cell table:style-name="HintCell" office:value-type="string">
                            <text:p>3. Lista paginada ('listaPaginas') — seção dedicada:</text:p>
                          </table:table-cell>
                          <table:table-cell office:value-type="string"><text:p/></table:table-cell>
                          <table:table-cell office:value-type="string"><text:p/></table:table-cell>
                        </table:table-row>
                        <table:table-row>
                          <table:table-cell office:value-type="string">
                            <text:p>[#list listaPaginas as pagina]</text:p>
                          </table:table-cell>
                        </table:table-row>
                        <table:table-row>
                          <table:table-cell table:style-name="CenterCell" office:value-type="string">
                            <text:p>${@pagina.logo}</text:p>
                          </table:table-cell>
                          <table:table-cell table:style-name="CenterTitleCell" office:value-type="string">
                            <text:p>${pagina.titulo}</text:p>
                          </table:table-cell>
                          <table:table-cell table:style-name="CenterCell" office:value-type="string">
                            <text:p>${pagina.texto}</text:p>
                          </table:table-cell>
                        </table:table-row>
                        <table:table-row>
                          <table:table-cell office:value-type="string"><text:p>[/#list]</text:p></table:table-cell>
                        </table:table-row>
                      </table:table>
                    </office:spreadsheet>
                  </office:body>
                </office:document-content>
                """;
        return buildOpenDocumentZip(TemplateType.ODS.getMediaType(), contentXml);
    }

    private byte[] buildOpenDocumentZip(String mimeType, String contentXml) {
        String manifestXml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <manifest:manifest
                    xmlns:manifest="urn:oasis:names:tc:opendocument:xmlns:manifest:1.0"
                    manifest:version="1.3">
                  <manifest:file-entry manifest:full-path="/" manifest:version="1.3" manifest:media-type="%s"/>
                  <manifest:file-entry manifest:full-path="content.xml" manifest:media-type="text/xml"/>
                  <manifest:file-entry manifest:full-path="styles.xml" manifest:media-type="text/xml"/>
                  <manifest:file-entry manifest:full-path="meta.xml" manifest:media-type="text/xml"/>
                </manifest:manifest>
                """.formatted(mimeType);

        String stylesXml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <office:document-styles
                    xmlns:office="urn:oasis:names:tc:opendocument:xmlns:office:1.0"
                    xmlns:style="urn:oasis:names:tc:opendocument:xmlns:style:1.0"
                    xmlns:fo="urn:oasis:names:tc:opendocument:xmlns:xsl-fo-compatible:1.0"
                    office:version="1.3">
                  <office:styles/>
                  <office:automatic-styles>
                    <style:page-layout style:name="pm1">
                      <style:page-layout-properties fo:page-width="21cm" fo:page-height="29.7cm"
                          fo:margin-top="2cm" fo:margin-bottom="2cm" fo:margin-left="2cm" fo:margin-right="2cm"/>
                    </style:page-layout>
                  </office:automatic-styles>
                  <office:master-styles>
                    <style:master-page style:name="Standard" style:page-layout-name="pm1"/>
                  </office:master-styles>
                </office:document-styles>
                """;

        String metaXml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <office:document-meta
                    xmlns:office="urn:oasis:names:tc:opendocument:xmlns:office:1.0"
                    xmlns:meta="urn:oasis:names:tc:opendocument:xmlns:meta:1.0"
                    office:version="1.3">
                  <office:meta>
                    <meta:generator>RSS Document Generator</meta:generator>
                  </office:meta>
                </office:document-meta>
                """;

        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
                ZipOutputStream zos = new ZipOutputStream(out, StandardCharsets.UTF_8)) {

            byte[] mimeBytes = mimeType.getBytes(StandardCharsets.US_ASCII);
            CRC32 crc = new CRC32();
            crc.update(mimeBytes);
            ZipEntry mimeEntry = new ZipEntry("mimetype");
            mimeEntry.setMethod(ZipEntry.STORED);
            mimeEntry.setSize(mimeBytes.length);
            mimeEntry.setCompressedSize(mimeBytes.length);
            mimeEntry.setCrc(crc.getValue());
            zos.putNextEntry(mimeEntry);
            zos.write(mimeBytes);
            zos.closeEntry();

            writeZipEntry(zos, "META-INF/manifest.xml", manifestXml);
            writeZipEntry(zos, "meta.xml", metaXml);
            writeZipEntry(zos, "styles.xml", stylesXml);
            writeZipEntry(zos, "content.xml", contentXml);

            zos.finish();
            return out.toByteArray();
        } catch (IOException ex) {
            throw new DocumentGenerationException("Erro ao gerar arquivo de exemplo OpenDocument.", ex);
        }
    }

    private void writeZipEntry(ZipOutputStream zos, String name, String xml) throws IOException {
        zos.putNextEntry(new ZipEntry(name));
        zos.write(xml.getBytes(StandardCharsets.UTF_8));
        zos.closeEntry();
    }

    private void addEmbeddedLogo(XSSFWorkbook workbook, Sheet sheet) {
        byte[] logoBytes = SampleLogoAsset.pngBytes();
        int pictureIdx = workbook.addPicture(logoBytes, Workbook.PICTURE_TYPE_PNG);
        CreationHelper helper = workbook.getCreationHelper();
        Drawing<?> drawing = sheet.createDrawingPatriarch();
        ClientAnchor anchor = helper.createClientAnchor();
        anchor.setCol1(0);
        anchor.setRow1(0);
        anchor.setCol2(1);
        anchor.setRow2(1);
        drawing.createPicture(anchor, pictureIdx);
    }

    private void addComment(XSSFWorkbook workbook, Sheet sheet, Cell cell, String text) {
        CreationHelper factory = workbook.getCreationHelper();
        Drawing<?> drawing = sheet.createDrawingPatriarch();
        ClientAnchor anchor = factory.createClientAnchor();
        anchor.setCol1(cell.getColumnIndex());
        anchor.setRow1(cell.getRowIndex());
        anchor.setCol2(cell.getColumnIndex() + 3);
        anchor.setRow2(cell.getRowIndex() + 2);
        Comment comment = drawing.createCellComment(anchor);
        comment.setString(factory.createRichTextString(text));
        cell.setCellComment(comment);
    }
}

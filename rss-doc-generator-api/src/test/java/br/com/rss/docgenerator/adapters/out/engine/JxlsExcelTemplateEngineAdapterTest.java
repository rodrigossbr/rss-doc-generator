package br.com.rss.docgenerator.adapters.out.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.rss.docgenerator.core.domain.SampleLogoAsset;
import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.domain.enums.VariableKind;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.Comment;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.util.Units;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFPicture;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

class JxlsExcelTemplateEngineAdapterTest {

    private final JxlsExcelTemplateEngineAdapter adapter = new JxlsExcelTemplateEngineAdapter();

    @Test
    void shouldRenderExcelTemplatePlaceholders() throws Exception {
        byte[] templateBytes;
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Relatorio");
            Row row = sheet.createRow(0);
            Cell cellA1 = row.createCell(0);
            cellA1.setCellValue("${cliente}");
            Cell cellB1 = row.createCell(1);
            cellB1.setCellValue("${valor}");

            addComment(workbook, sheet, cellA1, "jx:area(lastCell=\"B1\")");

            workbook.write(out);
            templateBytes = out.toByteArray();
        }

        byte[] renderedBytes = adapter.render(
                templateBytes,
                Map.of("cliente", "Rodrigo", "valor", 1500));

        try (XSSFWorkbook result = new XSSFWorkbook(new ByteArrayInputStream(renderedBytes))) {
            Sheet sheet = result.getSheetAt(0);
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).isEqualTo("Rodrigo");
            assertThat(sheet.getRow(0).getCell(1).getNumericCellValue()).isEqualTo(1500.0);
        }
    }

    @Test
    void shouldExtractAndRenderDynamicListInExcel() throws Exception {
        byte[] templateBytes;
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Vendas");

            Row headerRow = sheet.createRow(0);
            Cell empresaCell = headerRow.createCell(0);
            empresaCell.setCellValue("${empresa}");
            addComment(workbook, sheet, empresaCell, "jx:area(lastCell=\"B2\")");

            Row itemRow = sheet.createRow(1);
            Cell prodCell = itemRow.createCell(0);
            prodCell.setCellValue("${item.produto}");
            Cell valorCell = itemRow.createCell(1);
            valorCell.setCellValue("${item.valor}");
            addComment(workbook, sheet, prodCell, "jx:each(items=\"itens\" var=\"item\" lastCell=\"B2\")");

            workbook.write(out);
            templateBytes = out.toByteArray();
        }

        List<TemplateVariable> variables = adapter.extractVariables(templateBytes);
        assertThat(variables).extracting(TemplateVariable::name, TemplateVariable::kind, TemplateVariable::repeatable)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("empresa", VariableKind.TEXT, false),
                        org.assertj.core.groups.Tuple.tuple("itens", VariableKind.LIST, true)
                );
        assertThat(variables.get(1).fields()).extracting(TemplateVariable::name)
                .containsExactly("produto", "valor");

        byte[] renderedBytes = adapter.render(
                templateBytes,
                Map.of(
                        "empresa", "RSS Tech",
                        "itens", List.of(
                                Map.of("produto", "Item A", "valor", 100),
                                Map.of("produto", "Item B", "valor", 250)
                        )
                ));

        try (XSSFWorkbook result = new XSSFWorkbook(new ByteArrayInputStream(renderedBytes))) {
            Sheet sheet = result.getSheetAt(0);
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).isEqualTo("RSS Tech");
            assertThat(sheet.getRow(1).getCell(0).getStringCellValue()).isEqualTo("Item A");
            assertThat(sheet.getRow(1).getCell(1).getNumericCellValue()).isEqualTo(100.0);
            assertThat(sheet.getRow(2).getCell(0).getStringCellValue()).isEqualTo("Item B");
            assertThat(sheet.getRow(2).getCell(1).getNumericCellValue()).isEqualTo(250.0);
        }
    }

    @Test
    void shouldExtractMultisheetNestedPathFormulaAndRejectCorruptedXlsx() throws Exception {
        byte[] templateBytes;
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Multi");
            Row r0 = sheet.createRow(0);
            Cell c0 = r0.createCell(0);
            c0.setCellValue("${empresa.nome} ${empty flag}");
            addComment(workbook, sheet, c0,
                    "jx:area(lastCell=\"B2\") jx:each(items=\"grupos\" var=\"g\" multisheet=\"abas\" lastCell=\"B2\")");
            Cell c1 = r0.createCell(1);
            c1.setCellValue(123);

            Row r1 = sheet.createRow(1);
            Cell fCell = r1.createCell(0);
            fCell.setCellFormula("SUM(B1:B1)");
            Cell gCell = r1.createCell(1);
            gCell.setCellValue("${g} ${g.titulo}");

            workbook.write(out);
            templateBytes = out.toByteArray();
        }

        List<TemplateVariable> vars = adapter.extractVariables(templateBytes);
        assertThat(vars).extracting(TemplateVariable::name)
                .contains("empresa.nome", "flag", "grupos", "abas");

        assertThatThrownBy(() -> adapter.extractVariables("not-xlsx".getBytes()))
                .isInstanceOf(InvalidTemplateFileException.class);
        assertThatThrownBy(() -> adapter.render("not-xlsx".getBytes(), null))
                .isInstanceOf(DocumentGenerationException.class);
    }

    @Test
    void shouldExtractAndEmbedBase64ImagesAsNativePicturesInXlsx() throws Exception {
        TemplateSampleGeneratorAdapter sampleGenerator = new TemplateSampleGeneratorAdapter();
        byte[] sampleXlsx = sampleGenerator.generateSampleFile(TemplateType.XLSX);

        List<TemplateVariable> variables = adapter.extractVariables(sampleXlsx);
        assertThat(variables).filteredOn(v -> "logo".equals(v.name()))
                .extracting(TemplateVariable::kind)
                .containsExactly(VariableKind.IMAGE);
        TemplateVariable listaVar = variables.stream()
                .filter(v -> "lista".equals(v.name()))
                .findFirst()
                .orElseThrow();
        assertThat(listaVar.fields()).filteredOn(f -> "logo".equals(f.name()))
                .extracting(TemplateVariable::kind)
                .containsExactly(VariableKind.IMAGE);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("logo", Map.of("base64", SampleLogoAsset.PNG_DATA_URI, "width", 64, "height", 64));
        data.put("titulo", "Relatório com Imagens");
        data.put("textoCentral", "Resumo");
        data.put("empresa", "RSS Tech");
        data.put("itens", List.of(
                Map.of("produto", "Item 1", "valor", 100),
                Map.of("produto", "Item 2", "valor", 200)
        ));
        data.put("lista", List.of(
                Map.of("logo", SampleLogoAsset.PNG_DATA_URI, "titulo", "Anexo 1", "texto", "Desc 1"),
                Map.of("logo", SampleLogoAsset.PNG_DATA_URI, "titulo", "Anexo 2", "texto", "Desc 2")
        ));

        byte[] renderedBytes = adapter.render(sampleXlsx, data);

        try (XSSFWorkbook result = new XSSFWorkbook(new ByteArrayInputStream(renderedBytes))) {
            assertThat(result.getAllPictures()).isNotEmpty();
            XSSFSheet sheet = result.getSheetAt(0);
            XSSFDrawing drawing = sheet.getDrawingPatriarch();
            assertThat(drawing).isNotNull();
            List<XSSFPicture> pictures = drawing.getShapes().stream()
                    .filter(XSSFPicture.class::isInstance)
                    .map(XSSFPicture.class::cast)
                    .toList();
            assertThat(pictures).hasSize(3);

            // Garante que cada imagem fica contida na própria célula com dimensões exatas (sem invadir vizinhos)
            for (int i = 0; i < pictures.size(); i++) {
                XSSFClientAnchor anchor = pictures.get(i).getClientAnchor();
                int expectedPx = i == 0 ? 64 : 32;
                assertThat(anchor.getCol1()).isEqualTo(anchor.getCol2());
                assertThat(anchor.getRow1()).isEqualTo(anchor.getRow2());
                assertThat(anchor.getDx2() - anchor.getDx1()).isEqualTo(Units.pixelToEMU(expectedPx));
                assertThat(anchor.getDy2() - anchor.getDy1()).isEqualTo(Units.pixelToEMU(expectedPx));
            }

            // Com 2 itens em 'itens', a seção 'lista' desloca +1 linha preservando as 3 colunas alinhadas
            assertThat(sheet.getRow(10).getCell(0).getStringCellValue()).isEqualTo("Logo");
            assertThat(sheet.getRow(10).getCell(1).getStringCellValue()).isEqualTo("Título");
            assertThat(sheet.getRow(10).getCell(2).getStringCellValue()).isEqualTo("Descrição");
            assertThat(sheet.getRow(11).getCell(1).getStringCellValue()).isEqualTo("Anexo 1");
            assertThat(sheet.getRow(12).getCell(1).getStringCellValue()).isEqualTo("Anexo 2");

            for (Row row : sheet) {
                for (Cell cell : row) {
                    if (cell.getCellType() == CellType.STRING) {
                        assertThat(cell.getStringCellValue())
                                .doesNotContain("__RSS_XLSX_IMG_")
                                .doesNotContain("${@");
                    }
                }
            }
        }

        Map<String, Object> invalidImageData = new LinkedHashMap<>(data);
        invalidImageData.put("logo", "%%%base64-invalido%%%");
        assertThatThrownBy(() -> adapter.render(sampleXlsx, invalidImageData))
                .isInstanceOf(DocumentGenerationException.class);
    }

    private void addComment(XSSFWorkbook workbook, Sheet sheet, Cell cell, String text) {
        CreationHelper factory = workbook.getCreationHelper();
        Drawing<?> drawing = sheet.createDrawingPatriarch();
        ClientAnchor anchor = factory.createClientAnchor();
        anchor.setCol1(cell.getColumnIndex());
        anchor.setRow1(cell.getRowIndex());
        anchor.setCol2(cell.getColumnIndex() + 2);
        anchor.setRow2(cell.getRowIndex() + 2);
        Comment comment = drawing.createCellComment(anchor);
        comment.setString(factory.createRichTextString(text));
        cell.setCellComment(comment);
    }
}

package br.com.rss.docgenerator.adapters.out.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.rss.docgenerator.core.domain.TemplateVariable;
import br.com.rss.docgenerator.core.domain.enums.VariableKind;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import br.com.rss.docgenerator.core.exception.InvalidTemplateFileException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.Comment;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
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

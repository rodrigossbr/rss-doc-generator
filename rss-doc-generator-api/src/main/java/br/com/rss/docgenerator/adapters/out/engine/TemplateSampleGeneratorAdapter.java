package br.com.rss.docgenerator.adapters.out.engine;

import br.com.rss.docgenerator.core.domain.enums.TemplateType;
import br.com.rss.docgenerator.core.exception.DocumentGenerationException;
import br.com.rss.docgenerator.core.ports.out.TemplateSampleGeneratorOutputPort;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.Comment;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.BreakType;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.springframework.stereotype.Component;

@Component
public class TemplateSampleGeneratorAdapter implements TemplateSampleGeneratorOutputPort {

    @Override
    public byte[] generateSampleFile(TemplateType type) {
        return switch (type) {
            case DOCX -> generateSampleDocx();
            case XLSX -> generateSampleXlsx();
            default -> throw new DocumentGenerationException(
                    "Geração de arquivo binário não aplicável ao tipo: " + type);
        };
    }

    private byte[] generateSampleDocx() {
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            XWPFParagraph title = document.createParagraph();
            XWPFRun titleRun = title.createRun();
            titleRun.setBold(true);
            titleRun.setFontSize(16);
            titleRun.setText("Documento de Exemplo - Contrato {{numero}}");

            document.createParagraph().createRun().setText("Logo: {{@logo}}");
            document.createParagraph().createRun().setText("Cliente: {{cliente}}");

            XWPFParagraph tableTitle = document.createParagraph();
            XWPFRun tableTitleRun = tableTitle.createRun();
            tableTitleRun.setBold(true);
            tableTitleRun.setText("Itens:");

            XWPFTable table = document.createTable(3, 2);
            table.getRow(0).getCell(0).setText("Produto");
            table.getRow(0).getCell(1).setText("Valor");
            table.getRow(1).getCell(0).setText("{{itens}}");
            table.getRow(2).getCell(0).setText("[produto]");
            table.getRow(2).getCell(1).setText("[valor]");

            document.createParagraph().createRun().setText("{{?paginas}}");
            XWPFParagraph pageBreak = document.createParagraph();
            pageBreak.createRun().addBreak(BreakType.PAGE);
            XWPFParagraph pageTitle = document.createParagraph();
            XWPFRun pageTitleRun = pageTitle.createRun();
            pageTitleRun.setBold(true);
            pageTitleRun.setFontSize(14);
            pageTitleRun.setText("{{titulo}}");
            document.createParagraph().createRun().setText("{{@foto}}");
            document.createParagraph().createRun().setText("{{/paginas}}");

            document.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new DocumentGenerationException("Erro ao gerar arquivo de exemplo .docx.", ex);
        }
    }

    private byte[] generateSampleXlsx() {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Relatorio");

            XSSFCellStyle boldStyle = workbook.createCellStyle();
            Font boldFont = workbook.createFont();
            boldFont.setBold(true);
            boldStyle.setFont(boldFont);

            Row titleRow = sheet.createRow(0);
            Cell empresaCell = titleRow.createCell(0);
            empresaCell.setCellValue("${empresa}");
            empresaCell.setCellStyle(boldStyle);
            addComment(workbook, sheet, empresaCell, "jx:area(lastCell=\"B3\")");

            Row headerRow = sheet.createRow(1);
            Cell h1 = headerRow.createCell(0);
            h1.setCellValue("Produto");
            h1.setCellStyle(boldStyle);
            Cell h2 = headerRow.createCell(1);
            h2.setCellValue("Valor");
            h2.setCellStyle(boldStyle);

            Row dataRow = sheet.createRow(2);
            Cell prodCell = dataRow.createCell(0);
            prodCell.setCellValue("${item.produto}");
            Cell valorCell = dataRow.createCell(1);
            valorCell.setCellValue("${item.valor}");
            addComment(workbook, sheet, prodCell, "jx:each(items=\"itens\" var=\"item\" lastCell=\"B3\")");

            sheet.setColumnWidth(0, 8000);
            sheet.setColumnWidth(1, 5000);

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new DocumentGenerationException("Erro ao gerar arquivo de exemplo .xlsx.", ex);
        }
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

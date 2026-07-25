package com.bank.bms.service.impl;

import com.bank.bms.entity.Transaction;
import com.bank.bms.repository.TransactionRepository;
import com.bank.bms.service.ReportService;
import com.bank.bms.util.AppConstants;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final TransactionRepository transactionRepository;

    public ReportServiceImpl(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    public List<Transaction> dailyReport(LocalDate date) {
        return transactionRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(
                date.atStartOfDay(), date.atTime(23, 59, 59));
    }

    @Override
    public List<Transaction> monthlyReport(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDateTime start = ym.atDay(1).atStartOfDay();
        LocalDateTime end = ym.atEndOfMonth().atTime(23, 59, 59);
        return transactionRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(start, end);
    }

    @Override
    public byte[] exportTransactionsPdf(List<Transaction> transactions, String title) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4.rotate(), 36, 36, 54, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            Font bankFont = new Font(Font.HELVETICA, 18, Font.BOLD, new Color(13, 71, 161));
            Paragraph bank = new Paragraph(AppConstants.BANK_NAME, bankFont);
            bank.setAlignment(Element.ALIGN_CENTER);
            document.add(bank);

            Font titleFont = new Font(Font.HELVETICA, 12, Font.BOLD);
            Paragraph t = new Paragraph(title, titleFont);
            t.setAlignment(Element.ALIGN_CENTER);
            t.setSpacingAfter(12);
            document.add(t);

            PdfPTable table = new PdfPTable(new float[]{2.2f, 1.6f, 1.3f, 1.3f, 1.6f, 2.4f});
            table.setWidthPercentage(100);
            String[] headers = {"Reference", "Account", "Type", "Amount", "Performed By", "Date/Time"};
            Font headFont = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headFont));
                cell.setBackgroundColor(new Color(13, 71, 161));
                cell.setPadding(5);
                table.addCell(cell);
            }
            Font cellFont = new Font(Font.HELVETICA, 8);
            for (Transaction tx : transactions) {
                table.addCell(new Phrase(tx.getReferenceNumber(), cellFont));
                table.addCell(new Phrase(tx.getAccountNumber(), cellFont));
                table.addCell(new Phrase(tx.getType().name(), cellFont));
                table.addCell(new Phrase(String.valueOf(tx.getAmount()), cellFont));
                table.addCell(new Phrase(tx.getPerformedBy() == null ? "-" : tx.getPerformedBy(), cellFont));
                table.addCell(new Phrase(tx.getCreatedAt().format(DT), cellFont));
            }
            document.add(table);
            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF report", e);
        }
    }

    @Override
    public byte[] exportTransactionsExcel(List<Transaction> transactions, String title) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Transactions");

            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font font = workbook.createFont();
            font.setBold(true);
            font.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(font);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue(AppConstants.BANK_NAME + " - " + title);

            Row header = sheet.createRow(2);
            String[] columns = {"Reference", "Account", "Counterparty", "Type", "Amount", "Balance After", "Performed By", "Date/Time", "Description"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 3;
            for (Transaction tx : transactions) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(tx.getReferenceNumber());
                row.createCell(1).setCellValue(tx.getAccountNumber());
                row.createCell(2).setCellValue(tx.getCounterpartyAccount() == null ? "" : tx.getCounterpartyAccount());
                row.createCell(3).setCellValue(tx.getType().name());
                row.createCell(4).setCellValue(tx.getAmount().doubleValue());
                row.createCell(5).setCellValue(tx.getBalanceAfter() == null ? 0 : tx.getBalanceAfter().doubleValue());
                row.createCell(6).setCellValue(tx.getPerformedBy() == null ? "" : tx.getPerformedBy());
                row.createCell(7).setCellValue(tx.getCreatedAt().format(DT));
                row.createCell(8).setCellValue(tx.getDescription() == null ? "" : tx.getDescription());
            }
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate Excel report", e);
        }
    }
}

package com.bank.bms.controller;

import com.bank.bms.entity.Transaction;
import com.bank.bms.service.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

/** Controller for report viewing and PDF/Excel export (Admin only). */
@Controller
@RequestMapping("/admin/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public String reports(@RequestParam(required = false) String type,
                          @RequestParam(required = false) String date,
                          @RequestParam(required = false) Integer year,
                          @RequestParam(required = false) Integer month,
                          Model model) {
        String reportType = type == null ? "daily" : type;
        List<Transaction> data;
        String title;
        if ("monthly".equals(reportType)) {
            int y = year != null ? year : LocalDate.now().getYear();
            int m = month != null ? month : LocalDate.now().getMonthValue();
            data = reportService.monthlyReport(y, m);
            title = "Monthly Report - " + y + "/" + String.format("%02d", m);
            model.addAttribute("year", y);
            model.addAttribute("month", m);
        } else {
            LocalDate d = date != null ? LocalDate.parse(date) : LocalDate.now();
            data = reportService.dailyReport(d);
            title = "Daily Report - " + d;
            model.addAttribute("date", d);
        }
        model.addAttribute("transactions", data);
        model.addAttribute("reportTitle", title);
        model.addAttribute("reportType", reportType);
        model.addAttribute("active", "reports");
        return "admin/reports";
    }

    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportPdf(@RequestParam String type,
                                            @RequestParam(required = false) String date,
                                            @RequestParam(required = false) Integer year,
                                            @RequestParam(required = false) Integer month) {
        List<Transaction> data;
        String title;
        if ("monthly".equals(type)) {
            int y = year != null ? year : LocalDate.now().getYear();
            int m = month != null ? month : LocalDate.now().getMonthValue();
            data = reportService.monthlyReport(y, m);
            title = "Monthly Report - " + y + "/" + String.format("%02d", m);
        } else {
            LocalDate d = date != null ? LocalDate.parse(date) : LocalDate.now();
            data = reportService.dailyReport(d);
            title = "Daily Report - " + d;
        }
        byte[] pdf = reportService.exportTransactionsPdf(data, title);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "report.pdf");
        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportExcel(@RequestParam String type,
                                              @RequestParam(required = false) String date,
                                              @RequestParam(required = false) Integer year,
                                              @RequestParam(required = false) Integer month) {
        List<Transaction> data;
        String title;
        if ("monthly".equals(type)) {
            int y = year != null ? year : LocalDate.now().getYear();
            int m = month != null ? month : LocalDate.now().getMonthValue();
            data = reportService.monthlyReport(y, m);
            title = "Monthly Report - " + y + "/" + String.format("%02d", m);
        } else {
            LocalDate d = date != null ? LocalDate.parse(date) : LocalDate.now();
            data = reportService.dailyReport(d);
            title = "Daily Report - " + d;
        }
        byte[] excel = reportService.exportTransactionsExcel(data, title);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "report.xlsx");
        return ResponseEntity.ok().headers(headers).body(excel);
    }
}

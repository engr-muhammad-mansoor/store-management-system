package com.example.ams.data.transaction_data;

import net.sf.jasperreports.engine.JRException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/employee/final-report")
    public ResponseEntity<?> generatePDFForAllPurchase(@RequestParam List<Long> invoiceIds) throws JRException, SQLException, IOException {
        ByteArrayInputStream pdfContent = null;
        try {
            pdfContent = reportService.buildFinalReciept(invoiceIds);
//            return ResponseEntity.ok().header("Content-Disposition", "attachment; filename=all_purchases_receipt_" + System.currentTimeMillis() + ".pdf").body(pdfContent);

        } catch (Exception e) {
            System.out.println(e);
        }
        return buildReportResponseObject(new InputStreamResource(pdfContent));
        }
    public static ResponseEntity<?> buildReportResponseObject(InputStreamResource isr) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/pdf");

        return new ResponseEntity<>(isr, headers, HttpStatus.OK);
    }
    }
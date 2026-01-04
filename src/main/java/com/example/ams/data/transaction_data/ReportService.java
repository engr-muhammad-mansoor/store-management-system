package com.example.ams.data.transaction_data;

import jakarta.transaction.Transactional;
import net.sf.jasperreports.engine.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLDecoder;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReportService {

    @Autowired
    private DataSource dataSource;
    private String tmpFilePath;

    private static final String Time_FORMAT = "hh:mm a";

    public ByteArrayInputStream buildFinalReciept(List<Long> invoiceIds)
            throws IOException, JRException, SQLException {

        String invoiceId;
        invoiceId = invoiceIds.stream().map(obj -> String.valueOf(obj)).collect(Collectors.joining(","));
        Map<String, Object> map = new HashMap<>();
        map.put("invoiceId", invoiceId);
        map.put("reportName", "final-reciept");
        map.put("generatedOn", formatDataAndTime(ZonedDateTime.now()));

        return this.generateGenericReport("final-reciept", map,  dataSource.getConnection());
    }


    private ByteArrayInputStream generateGenericReport(String reportName, Map<String, Object> parameters, Connection connection)
            throws JRException, IOException, SQLException {
        String reportPath = getClass().getClassLoader().getResource("Reports/" + reportName + ".jrxml").getPath();
        reportPath = URLDecoder.decode(reportPath, "UTF-8");

        String reportId = UUID.randomUUID().toString();
        String pdfPath = tmpFilePath + reportName + "_" + reportId + ".pdf";
        JasperReport jasperReport = JasperCompileManager.compileReport(reportPath);

        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters,
                connection);

        JasperExportManager.exportReportToPdfFile(jasperPrint, pdfPath);
        connection.close();
        return new ByteArrayInputStream(JasperExportManager.exportReportToPdf(jasperPrint));
    }

    public static String formatDataAndTime(ZonedDateTime zonedDateTime) {
        return zonedDateTime.format(DateTimeFormatter.ofPattern(Time_FORMAT)) + " " + zonedDateTime.getDayOfMonth() + "-" + zonedDateTime.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + "-" + zonedDateTime.getYear();
    }
}

package com.example.IDCard.jasper.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.IDCard.jasper.Model.ReportRequest;
import com.example.IDCard.jasper.Model.ResolvedReportRequest;
import com.example.IDCard.jasper.util.ReportDataUtil;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

@Service
public class ReportService {

    private static final Logger logger = LoggerFactory.getLogger(ReportService.class);
    private static final Pattern SAFE_NAME = Pattern.compile("[^A-Za-z0-9_-]");

    private final DefaultConfigService defaultConfigService;
    private final ValidationService validationService;
    private final JrxmlBuilderService jrxmlBuilderService;
    private final String reportsBaseDir;

    @Autowired
    public ReportService(
            DefaultConfigService defaultConfigService,
            ValidationService validationService,
            JrxmlBuilderService jrxmlBuilderService,
            @Value("${app.reports.base-dir:./runtime-reports}") String reportsBaseDir) {
        this.defaultConfigService = defaultConfigService;
        this.validationService = validationService;
        this.jrxmlBuilderService = jrxmlBuilderService;
        this.reportsBaseDir = reportsBaseDir;
    }

    public byte[] generateReport(ReportRequest request) throws Exception {
        String requestId = UUID.randomUUID().toString();
        ResolvedReportRequest resolved = defaultConfigService.resolve(request);
        validationService.validate(resolved);

        String jrxml = jrxmlBuilderService.buildJrxml(resolved);
        persistJrxmlIfRequired(resolved, jrxml);

        JasperReport jasperReport = compileJrxml(jrxml);
        Map<String, Object> params = buildReportParams(resolved);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, new JREmptyDataSource());
        logger.info("Report generated for requestId={}", requestId);
        return JasperExportManager.exportReportToPdf(jasperPrint);
    }

    private JasperReport compileJrxml(String jrxml) throws Exception {
        try (InputStream jrxmlStream = new ByteArrayInputStream(jrxml.getBytes(StandardCharsets.UTF_8))) {
            return JasperCompileManager.compileReport(jrxmlStream);
        }
    }

    private Map<String, Object> buildReportParams(ResolvedReportRequest resolved) throws Exception {
        Map<String, Object> params = new HashMap<>();
        Map<String, Object> data = resolved.data();
        params.put("STUDENT_NAME", ReportDataUtil.readString(data, "STUDENT_NAME",
                ReportDataUtil.readString(data, "studentName", "Student Name")));
        params.put("STUDENT_ID", ReportDataUtil.readString(data, "STUDENT_ID",
                ReportDataUtil.readString(data, "studentId", "STU000")));
        params.put("CLASS", ReportDataUtil.readString(data, "CLASS",
                ReportDataUtil.readString(data, "studentClass", "Class")));
        params.put("DOB", ReportDataUtil.readDate(data, "DOB",
                ReportDataUtil.readDate(data, "dob", new Date())));
        params.put("CONTACT", ReportDataUtil.readString(data, "CONTACT",
                ReportDataUtil.readString(data, "contact", "-")));
        params.put("ADDRESS", ReportDataUtil.readString(data, "ADDRESS",
                ReportDataUtil.readString(data, "address", "-")));
        params.put("ISSUE_DATE", ReportDataUtil.readDate(data, "ISSUE_DATE",
                ReportDataUtil.readDate(data, "issueDate", new Date())));
        params.put("EXPIRY_DATE", ReportDataUtil.readDate(data, "EXPIRY_DATE",
                ReportDataUtil.readDate(data, "expiryDate", new Date())));
        params.put("PHOTO", ReportDataUtil.readImage(getClass(), data, "PHOTO",
                ReportDataUtil.readString(data, "photoUrl",
                        ReportDataUtil.readString(data, "photo", resolved.assetConfig().getPhotoPath()))));
        params.put("BACKGROUND_IMAGE", ReportDataUtil.readImage(getClass(), data, "BACKGROUND_IMAGE",
                ReportDataUtil.readString(data, "backgroundUrl",
                        ReportDataUtil.readString(data, "backgroundImagePath",
                                resolved.assetConfig().getBackgroundPath()))));
        return params;
    }

    private void persistJrxmlIfRequired(ResolvedReportRequest resolved, String jrxml) throws Exception {
        if (!resolved.persistJrxml()) {
            return;
        }
        String safeSchool = sanitizeName(resolved.schoolName());
        Path schoolDir = Path.of(reportsBaseDir, safeSchool);
        Files.createDirectories(schoolDir);
        Path jrxmlPath = schoolDir.resolve(safeSchool + "_IDcard.jrxml");
        Files.writeString(jrxmlPath, jrxml, StandardCharsets.UTF_8);
        logger.info("Persisted runtime JRXML to {}", jrxmlPath.toAbsolutePath());
    }

    private String sanitizeName(String raw) {
        String value = raw == null ? "DEFAULT_SCHOOL" : raw.trim().replace(' ', '_');
        value = SAFE_NAME.matcher(value).replaceAll("");
        if (value.isBlank()) {
            return "DEFAULT_SCHOOL";
        }
        return value;
    }
}

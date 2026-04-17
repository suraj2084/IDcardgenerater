package com.example.IDCard.jasper.Service;

import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.IDCard.jasper.Mapperr.IdCardRequestMapper;
import com.example.IDCard.jasper.Model.IdCardRequest;
import com.example.IDCard.jasper.util.ReportDataUtil;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.engine.export.JRPdfExporter;

@Service
public class JasperService {

    public byte[] generateIdCard(IdCardRequest request) throws Exception {
        // Single-card flow: compile template once, then fill with one student's params.
        try (InputStream templateInput = ReportDataUtil.openClasspathResource(getClass(),
                        "/reports/Template1/student_id_card.jrxml");
                InputStream background = ReportDataUtil.openImageStream(getClass(), request.backgroundImagePath(),
                        IdCardRequest.defaultRequest().backgroundImagePath());
                InputStream photo = ReportDataUtil.openImageStream(getClass(), request.photoImagePath(),
                        IdCardRequest.defaultRequest().photoImagePath())) {

            JasperReport jr = JasperCompileManager.compileReport(templateInput);

            Map<String, Object> params = new HashMap<>();
            params.put("STUDENT_NAME", request.studentName());
            params.put("STUDENT_ID", request.studentId());
            params.put("CLASS", request.studentClass());
            params.put("DOB", request.dob());
            params.put("CONTACT", request.contact());
            params.put("ADDRESS", request.address());
            params.put("BACKGROUND_IMAGE", background);
            params.put("PHOTO", photo);
            params.put("ISSUE_DATE", request.issueDate());
            params.put("EXPIRY_DATE", request.expiryDate());

            JasperPrint jp = JasperFillManager.fillReport(jr, params, new JREmptyDataSource());

            return JasperExportManager.exportReportToPdf(jp);
        }
    }

    public byte[] generateIdCardsFromJson(String jsonPath) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        IdCardRequest defaults = IdCardRequest.defaultRequest();

        try (InputStream jsonInput = ReportDataUtil.openJsonStream(getClass(), jsonPath);
                InputStream templateInput = ReportDataUtil.openClasspathResource(getClass(),
                        "/reports/Template1/student_id_card.jrxml")) {

            JsonNode root = mapper.readTree(jsonInput);
            JsonNode studentList = root.path("data").path("studentList");
            if (!studentList.isArray() || studentList.isEmpty()) {
                throw new IllegalArgumentException("No students found in data.studentList");
            }

            JasperReport jr = JasperCompileManager.compileReport(templateInput);
            List<JasperPrint> prints = new ArrayList<>();

            // Each student becomes one JasperPrint page.
            for (JsonNode studentNode : studentList) {
                IdCardRequest request = IdCardRequestMapper.fromJsonNode(studentNode, defaults);
                try (InputStream background = ReportDataUtil.openImageStream(getClass(), request.backgroundImagePath(),
                        defaults.backgroundImagePath());
                        InputStream photo = ReportDataUtil.openImageStream(getClass(), request.photoImagePath(),
                                defaults.photoImagePath())) {
                    Map<String, Object> params = buildReportParams(request, background, photo);
                    prints.add(JasperFillManager.fillReport(jr, params, new JREmptyDataSource()));
                }
            }

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            JRPdfExporter exporter = new JRPdfExporter();
            // Merge all generated pages into one PDF response.
            exporter.setExporterInput(SimpleExporterInput.getInstance(prints));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(output));
            exporter.exportReport();
            return output.toByteArray();
        }
    }

    private Map<String, Object> buildReportParams(IdCardRequest request, InputStream background, InputStream photo) {
        Map<String, Object> params = new HashMap<>();
        params.put("STUDENT_NAME", request.studentName());
        params.put("STUDENT_ID", request.studentId());
        params.put("CLASS", request.studentClass());
        params.put("DOB", request.dob());
        params.put("CONTACT", request.contact());
        params.put("ADDRESS", request.address());
        params.put("BACKGROUND_IMAGE", background);
        params.put("PHOTO", photo);
        params.put("ISSUE_DATE", request.issueDate());
        params.put("EXPIRY_DATE", request.expiryDate());
        return params;
    }

}
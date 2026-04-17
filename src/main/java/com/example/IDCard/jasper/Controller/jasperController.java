package com.example.IDCard.jasper.Controller;

import java.util.Date;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.IDCard.jasper.Model.IdCardRequest;
import com.example.IDCard.jasper.Model.ReportRequest;
import com.example.IDCard.jasper.Service.JasperService;
import com.example.IDCard.jasper.Service.ReportService;

@RestController
@RequestMapping("/api/idcard")
public class jasperController {

    @Autowired
    private JasperService jasperService;
    @Autowired
    private ReportService reportService;

    @GetMapping("/generate")
    public ResponseEntity<byte[]> generateIdCard(
            @RequestParam(required = false) String studentName,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String studentId,
            @RequestParam(required = false) String studentClass,
            @RequestParam(required = false) String photoPath,
            @RequestParam(required = false) String photo,
            @RequestParam(required = false) String backgroundPath) {
        try {
            IdCardRequest defaults = IdCardRequest.defaultRequest();
            String resolvedName = (studentName != null && !studentName.isBlank()) ? studentName : name;
            String resolvedPhotoPath = (photoPath != null && !photoPath.isBlank()) ? photoPath : photo;
            IdCardRequest request = new IdCardRequest(
                    resolvedName == null || resolvedName.isBlank() ? defaults.studentName() : resolvedName,
                    studentId == null || studentId.isBlank() ? defaults.studentId() : studentId,
                    studentClass == null || studentClass.isBlank() ? defaults.studentClass() : studentClass,
                    defaults.dob(),
                    defaults.contact(),
                    defaults.address(),
                    new Date(),
                    new Date(),
                    resolvedPhotoPath == null || resolvedPhotoPath.isBlank() ? defaults.photoImagePath() : resolvedPhotoPath,
                    backgroundPath == null || backgroundPath.isBlank() ? defaults.backgroundImagePath() : backgroundPath);

            byte[] pdfBytes = jasperService.generateIdCard(request);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=idcard.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/generate-bulk")
    public ResponseEntity<byte[]> generateBulkIdCards(
            @RequestParam(required = false, defaultValue = "data.json") String jsonPath) {
        try {
            byte[] pdfBytes = jasperService.generateIdCardsFromJson(jsonPath);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=idcards.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping(value = "/generate/dynamic")
    public ResponseEntity<?> generateReport(@RequestBody ReportRequest request) {
        try {
            byte[] pdfBytes = reportService.generateReport(request);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=report.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

}


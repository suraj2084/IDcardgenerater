package com.example.IDCard.jasper.Mapperr;

import com.fasterxml.jackson.databind.JsonNode;
import com.example.IDCard.jasper.Model.IdCardRequest;
import com.example.IDCard.jasper.util.ReportDataUtil;

public final class IdCardRequestMapper {

    private IdCardRequestMapper() {
    }

    public static IdCardRequest fromJsonNode(JsonNode node, IdCardRequest defaults) {
        // Missing/invalid values gracefully fall back to defaults.
        return new IdCardRequest(
                ReportDataUtil.readText(node, "studentName", defaults.studentName()),
                ReportDataUtil.readText(node, "studentId", defaults.studentId()),
                ReportDataUtil.readText(node, "studentClass", defaults.studentClass()),
                ReportDataUtil.parseDate(ReportDataUtil.readText(node, "dob", null), defaults.dob()),
                ReportDataUtil.readText(node, "contact", defaults.contact()),
                ReportDataUtil.readText(node, "address", defaults.address()),
                ReportDataUtil.parseDate(ReportDataUtil.readText(node, "issueDate", null), defaults.issueDate()),
                ReportDataUtil.parseDate(ReportDataUtil.readText(node, "expiryDate", null), defaults.expiryDate()),
                ReportDataUtil.readText(node, "photoImagePath", defaults.photoImagePath()),
                ReportDataUtil.readText(node, "backgroundImagePath", defaults.backgroundImagePath()));
    }
}

package com.example.IDCard.jasper.Model;

import java.util.Map;

public record ResolvedReportRequest(
        String templateType,
        String design,
        String schoolName,
        boolean persistJrxml,
        PageConfig pageConfig,
        CardConfig cardConfig,
        StyleConfig styleConfig,
        AssetConfig assetConfig,
        Map<String, Object> data) {
}

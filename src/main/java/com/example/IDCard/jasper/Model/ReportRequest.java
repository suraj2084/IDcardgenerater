package com.example.IDCard.jasper.Model;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ReportRequest {
    private String templateType;
    private String design;
    private String schoolName;
    private Boolean persistJrxml;
    private PageConfig pageConfig;
    private CardConfig cardConfig;
    private StyleConfig styleConfig;
    private AssetConfig assetConfig;
    private Map<String, Object> data;
}

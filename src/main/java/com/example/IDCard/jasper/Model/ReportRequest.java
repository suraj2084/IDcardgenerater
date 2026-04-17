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
    private Map<String, Object> data;
}

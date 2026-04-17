package com.example.IDCard.jasper.Model;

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
public class TextStyleConfig {
    private String fontName;
    private Integer fontSize;
    private String color;
    private Boolean bold;
    private Boolean italic;
}

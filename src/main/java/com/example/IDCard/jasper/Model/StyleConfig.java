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
public class StyleConfig {
    private TextStyleConfig defaultStyle;
    private TextStyleConfig labelStyle;
    private TextStyleConfig valueStyle;
    private TextStyleConfig nameStyle;
}

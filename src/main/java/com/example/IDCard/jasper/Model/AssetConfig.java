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
public class AssetConfig {
    private String photoPath;
    private String backgroundPath;
    private String photoFitMode;
    private String backgroundFitMode;
}

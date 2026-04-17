package com.example.IDCard.jasper.Service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.IDCard.jasper.Model.AssetConfig;
import com.example.IDCard.jasper.Model.CardConfig;
import com.example.IDCard.jasper.Model.PageConfig;
import com.example.IDCard.jasper.Model.ReportRequest;
import com.example.IDCard.jasper.Model.ResolvedReportRequest;
import com.example.IDCard.jasper.Model.StyleConfig;
import com.example.IDCard.jasper.Model.TextStyleConfig;

@Service
public class DefaultConfigService {

    public ResolvedReportRequest resolve(ReportRequest request) {
        ReportRequest safeRequest = request == null ? new ReportRequest() : request;

        PageConfig pageConfig = mergePageConfig(safeRequest.getPageConfig());
        CardConfig cardConfig = mergeCardConfig(safeRequest.getCardConfig());
        StyleConfig styleConfig = mergeStyleConfig(safeRequest.getStyleConfig());
        AssetConfig assetConfig = mergeAssetConfig(safeRequest.getAssetConfig());
        Map<String, Object> safeData = safeRequest.getData() == null
                ? new HashMap<>()
                : new HashMap<>(safeRequest.getData());

        return new ResolvedReportRequest(
                resolveTemplateType(safeRequest.getTemplateType()),
                emptyToNull(safeRequest.getDesign()),
                defaultString(safeRequest.getSchoolName(), "DEFAULT_SCHOOL"),
                Boolean.TRUE.equals(safeRequest.getPersistJrxml()),
                pageConfig,
                cardConfig,
                styleConfig,
                assetConfig,
                safeData);
    }

    private String resolveTemplateType(String templateType) {
        if (templateType == null || templateType.isBlank()) {
            return null;
        }
        String normalized = templateType.trim();
        if (normalized.endsWith(".jrxml")) {
            return normalized.startsWith("/") ? normalized : "/" + normalized;
        }
        return null;
    }

    private PageConfig mergePageConfig(PageConfig input) {
        PageConfig page = input == null ? new PageConfig() : input;
        return new PageConfig(
                defaultString(page.getSize(), "A4"),
                defaultString(page.getOrientation(), "portrait"),
                page.getCustomWidth(),
                page.getCustomHeight(),
                defaultInt(page.getLeftMargin(), 0),
                defaultInt(page.getRightMargin(), 0),
                defaultInt(page.getTopMargin(), 0),
                defaultInt(page.getBottomMargin(), 0));
    }

    private CardConfig mergeCardConfig(CardConfig input) {
        CardConfig card = input == null ? new CardConfig() : input;
        return new CardConfig(
                defaultInt(card.getWidth(), 300),
                defaultInt(card.getHeight(), 500),
                defaultInt(card.getX(), 0),
                defaultInt(card.getY(), 0));
    }

    private StyleConfig mergeStyleConfig(StyleConfig input) {
        StyleConfig style = input == null ? new StyleConfig() : input;
        TextStyleConfig base = mergeTextStyle(
                new TextStyleConfig("Arial", 12, "#232323", false, false),
                style.getDefaultStyle());
        TextStyleConfig label = mergeTextStyle(
                new TextStyleConfig(base.getFontName(), base.getFontSize(), "#365065", true, false),
                style.getLabelStyle());
        TextStyleConfig value = mergeTextStyle(
                new TextStyleConfig(base.getFontName(), base.getFontSize(), base.getColor(), false, false),
                style.getValueStyle());
        TextStyleConfig name = mergeTextStyle(
                new TextStyleConfig(base.getFontName(), 16, "#10223e", true, false),
                style.getNameStyle());
        return new StyleConfig(base, label, value, name);
    }

    private TextStyleConfig mergeTextStyle(TextStyleConfig defaults, TextStyleConfig override) {
        if (override == null) {
            return defaults;
        }
        return new TextStyleConfig(
                defaultString(override.getFontName(), defaults.getFontName()),
                defaultInt(override.getFontSize(), defaults.getFontSize()),
                defaultString(override.getColor(), defaults.getColor()),
                defaultBoolean(override.getBold(), defaults.getBold()),
                defaultBoolean(override.getItalic(), defaults.getItalic()));
    }

    private AssetConfig mergeAssetConfig(AssetConfig input) {
        AssetConfig asset = input == null ? new AssetConfig() : input;
        return new AssetConfig(
                defaultString(asset.getPhotoPath(), "images/photo.png"),
                defaultString(asset.getBackgroundPath(), "images/background.png"),
                defaultString(asset.getPhotoFitMode(), "retainshape"),
                defaultString(asset.getBackgroundFitMode(), "fillframe"));
    }

    private String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String defaultString(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private Integer defaultInt(Integer value, Integer fallback) {
        return value == null ? fallback : value;
    }

    private Boolean defaultBoolean(Boolean value, Boolean fallback) {
        return value == null ? fallback : value;
    }
}

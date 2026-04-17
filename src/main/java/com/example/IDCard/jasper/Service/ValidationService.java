package com.example.IDCard.jasper.Service;

import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.example.IDCard.jasper.Model.ResolvedReportRequest;
import com.example.IDCard.jasper.Model.TextStyleConfig;

@Service
public class ValidationService {

    private static final Set<String> ALLOWED_PAGE_SIZES = Set.of("A3", "A4", "A5");
    private static final Set<String> ALLOWED_ORIENTATIONS = Set.of("portrait", "landscape");
    private static final Set<String> ALLOWED_FIT_MODES = Set.of("fillframe", "retainshape", "clip", "contain",
            "cover");
    private static final Pattern HEX_COLOR = Pattern.compile("^#[0-9a-fA-F]{6}$");
    private static final Pattern SAFE_NAME = Pattern.compile("^[A-Za-z0-9_-]+$");

    public void validate(ResolvedReportRequest request) {
        if (!ALLOWED_PAGE_SIZES.contains(request.pageConfig().getSize().toUpperCase())) {
            throw new IllegalArgumentException("pageConfig.size must be one of A3, A4, A5");
        }
        if (!ALLOWED_ORIENTATIONS.contains(request.pageConfig().getOrientation().toLowerCase())) {
            throw new IllegalArgumentException("pageConfig.orientation must be portrait or landscape");
        }

        if ("CUSTOM".equalsIgnoreCase(request.pageConfig().getSize())) {
            requirePositive("pageConfig.customWidth", request.pageConfig().getCustomWidth());
            requirePositive("pageConfig.customHeight", request.pageConfig().getCustomHeight());
        }

        requirePositive("cardConfig.width", request.cardConfig().getWidth());
        requirePositive("cardConfig.height", request.cardConfig().getHeight());
        requireNonNegative("pageConfig.leftMargin", request.pageConfig().getLeftMargin());
        requireNonNegative("pageConfig.rightMargin", request.pageConfig().getRightMargin());
        requireNonNegative("pageConfig.topMargin", request.pageConfig().getTopMargin());
        requireNonNegative("pageConfig.bottomMargin", request.pageConfig().getBottomMargin());

        validateTextStyle("styleConfig.defaultStyle", request.styleConfig().getDefaultStyle());
        validateTextStyle("styleConfig.labelStyle", request.styleConfig().getLabelStyle());
        validateTextStyle("styleConfig.valueStyle", request.styleConfig().getValueStyle());
        validateTextStyle("styleConfig.nameStyle", request.styleConfig().getNameStyle());

        validateFitMode("assetConfig.photoFitMode", request.assetConfig().getPhotoFitMode());
        validateFitMode("assetConfig.backgroundFitMode", request.assetConfig().getBackgroundFitMode());

        if (request.persistJrxml()) {
            validateSchoolName(request.schoolName());
        }
    }

    private void validateTextStyle(String fieldName, TextStyleConfig style) {
        if (style == null) {
            throw new IllegalArgumentException(fieldName + " cannot be null");
        }
        if (style.getFontName() == null || style.getFontName().isBlank()) {
            throw new IllegalArgumentException(fieldName + ".fontName is required");
        }
        if (style.getFontSize() == null || style.getFontSize() < 6 || style.getFontSize() > 72) {
            throw new IllegalArgumentException(fieldName + ".fontSize must be between 6 and 72");
        }
        if (style.getColor() == null || !HEX_COLOR.matcher(style.getColor()).matches()) {
            throw new IllegalArgumentException(fieldName + ".color must match #RRGGBB");
        }
    }

    private void validateFitMode(String fieldName, String fitMode) {
        if (fitMode == null || fitMode.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        if (!ALLOWED_FIT_MODES.contains(fitMode.toLowerCase())) {
            throw new IllegalArgumentException(fieldName
                    + " must be one of fillframe, retainshape, clip, contain, cover");
        }
    }

    private void requirePositive(String fieldName, Integer value) {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be > 0");
        }
    }

    private void requireNonNegative(String fieldName, Integer value) {
        if (value == null || value < 0) {
            throw new IllegalArgumentException(fieldName + " must be >= 0");
        }
    }

    private void validateSchoolName(String schoolName) {
        if (schoolName == null || schoolName.isBlank()) {
            throw new IllegalArgumentException("schoolName is required when persistJrxml is true");
        }
        String normalized = schoolName.trim().replace(' ', '_');
        if (!SAFE_NAME.matcher(normalized).matches()) {
            throw new IllegalArgumentException("schoolName can only contain letters, digits, underscore, hyphen");
        }
    }
}

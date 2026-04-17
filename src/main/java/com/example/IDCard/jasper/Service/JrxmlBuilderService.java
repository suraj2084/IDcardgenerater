package com.example.IDCard.jasper.Service;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.StringWriter;
import java.util.Map;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.example.IDCard.jasper.Model.ResolvedReportRequest;
import com.example.IDCard.jasper.Model.TextStyleConfig;
import com.example.IDCard.jasper.util.ReportDataUtil;

@Service
public class JrxmlBuilderService {

    private static final Map<String, int[]> PAGE_SIZE_POINTS = Map.of(
            "A3_PORTRAIT", new int[] { 842, 1191 },
            "A3_LANDSCAPE", new int[] { 1191, 842 },
            "A4_PORTRAIT", new int[] { 595, 842 },
            "A4_LANDSCAPE", new int[] { 842, 595 },
            "A5_PORTRAIT", new int[] { 420, 595 },
            "A5_LANDSCAPE", new int[] { 595, 420 });

    public String buildJrxml(ResolvedReportRequest request) throws Exception {
        if (request.templateType() != null) {
            try (InputStream templateInput = ReportDataUtil.openClasspathResource(getClass(), request.templateType())) {
                Document document = parse(templateInput);
                Element root = document.getDocumentElement();

                int baseWidth = parseInt(root.getAttribute("pageWidth"), 300);
                int baseHeight = parseInt(root.getAttribute("pageHeight"), 500);
                int[] targetSize = resolveTargetSize(request);
                int targetWidth = targetSize[0];
                int targetHeight = targetSize[1];
                float scaleX = (float) targetWidth / baseWidth;
                float scaleY = (float) targetHeight / baseHeight;

                applyRootLayout(root, request, targetWidth, targetHeight);
                scaleLayout(document, scaleX, scaleY);
                applyStyles(document, request);
                applyImageFitModes(document, request);

                return toXml(document);
            } catch (FileNotFoundException ex) {
                // Fall back to deterministic runtime JRXML generation.
            }
        }
        return buildRuntimeJrxml(request);
    }

    private Document parse(InputStream input) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setExpandEntityReferences(false);
        factory.setNamespaceAware(false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(input);
    }

    private int[] resolveTargetSize(ResolvedReportRequest request) {
        Integer cardWidth = request.cardConfig().getWidth();
        Integer cardHeight = request.cardConfig().getHeight();
        if (cardWidth != null && cardHeight != null) {
            return new int[] { cardWidth, cardHeight };
        }

        String pageSize = request.pageConfig().getSize().toUpperCase();
        String orientation = request.pageConfig().getOrientation().toLowerCase();
        if ("CUSTOM".equals(pageSize)) {
            return new int[] { request.pageConfig().getCustomWidth(), request.pageConfig().getCustomHeight() };
        }
        return PAGE_SIZE_POINTS.getOrDefault(pageSize + "_" + orientation.toUpperCase(), new int[] { 595, 842 });
    }

    private String buildRuntimeJrxml(ResolvedReportRequest request) {
        int width = request.cardConfig().getWidth();
        int height = request.cardConfig().getHeight();
        String photoScale = toJasperScaleMode(request.assetConfig().getPhotoFitMode());
        String backgroundScale = toJasperScaleMode(request.assetConfig().getBackgroundFitMode());

        int photoX = Math.round(width * 0.35f);
        int photoY = Math.round(height * 0.20f);
        int photoW = Math.round(width * 0.30f);
        int photoH = Math.round(height * 0.23f);

        int labelX = Math.round(width * 0.10f);
        int valueX = Math.round(width * 0.41f);
        int startY = Math.round(height * 0.47f);
        int lineH = Math.max(18, Math.round(height * 0.045f));
        int labelW = Math.round(width * 0.28f);
        int valueW = Math.round(width * 0.50f);

        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<jasperReport xmlns=\"http://jasperreports.sourceforge.net/jasperreports\"\n"
                + "    xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"\n"
                + "    xsi:schemaLocation=\"http://jasperreports.sourceforge.net/jasperreports http://jasperreports.sourceforge.net/xsd/jasperreport.xsd\"\n"
                + "    name=\"runtime_id_card\" language=\"java\" pageWidth=\"" + width + "\" pageHeight=\"" + height
                + "\" columnWidth=\"" + Math.max(1, width) + "\"\n"
                + "    leftMargin=\"0\" rightMargin=\"0\" topMargin=\"0\" bottomMargin=\"0\">\n"
                + "    <style name=\"boldLabel\" fontName=\"" + xml(request.styleConfig().getLabelStyle().getFontName())
                + "\" fontSize=\"" + request.styleConfig().getLabelStyle().getFontSize() + "\" isBold=\""
                + request.styleConfig().getLabelStyle().getBold() + "\" isItalic=\""
                + request.styleConfig().getLabelStyle().getItalic() + "\" forecolor=\""
                + request.styleConfig().getLabelStyle().getColor() + "\"/>\n"
                + "    <style name=\"value\" fontName=\"" + xml(request.styleConfig().getValueStyle().getFontName())
                + "\" fontSize=\"" + request.styleConfig().getValueStyle().getFontSize() + "\" isBold=\""
                + request.styleConfig().getValueStyle().getBold() + "\" isItalic=\""
                + request.styleConfig().getValueStyle().getItalic() + "\" forecolor=\""
                + request.styleConfig().getValueStyle().getColor() + "\"/>\n"
                + "    <style name=\"studentName\" fontName=\"" + xml(request.styleConfig().getNameStyle().getFontName())
                + "\" fontSize=\"" + request.styleConfig().getNameStyle().getFontSize() + "\" isBold=\""
                + request.styleConfig().getNameStyle().getBold() + "\" isItalic=\""
                + request.styleConfig().getNameStyle().getItalic() + "\" forecolor=\""
                + request.styleConfig().getNameStyle().getColor() + "\"/>\n"
                + "    <parameter name=\"STUDENT_NAME\" class=\"java.lang.String\"/>\n"
                + "    <parameter name=\"STUDENT_ID\" class=\"java.lang.String\"/>\n"
                + "    <parameter name=\"CLASS\" class=\"java.lang.String\"/>\n"
                + "    <parameter name=\"DOB\" class=\"java.util.Date\"/>\n"
                + "    <parameter name=\"CONTACT\" class=\"java.lang.String\"/>\n"
                + "    <parameter name=\"ADDRESS\" class=\"java.lang.String\"/>\n"
                + "    <parameter name=\"ISSUE_DATE\" class=\"java.util.Date\"/>\n"
                + "    <parameter name=\"EXPIRY_DATE\" class=\"java.util.Date\"/>\n"
                + "    <parameter name=\"PHOTO\" class=\"java.io.InputStream\"/>\n"
                + "    <parameter name=\"BACKGROUND_IMAGE\" class=\"java.io.InputStream\"/>\n"
                + "    <background>\n"
                + "        <band height=\"" + height + "\">\n"
                + "            <image onErrorType=\"Blank\" scaleImage=\"" + backgroundScale + "\">\n"
                + "                <reportElement x=\"0\" y=\"0\" width=\"" + width + "\" height=\"" + height + "\"/>\n"
                + "                <imageExpression><![CDATA[$P{BACKGROUND_IMAGE}]]></imageExpression>\n"
                + "            </image>\n"
                + "        </band>\n"
                + "    </background>\n"
                + "    <detail>\n"
                + "        <band height=\"" + height + "\">\n"
                + "            <image onErrorType=\"Blank\" scaleImage=\"" + photoScale + "\">\n"
                + "                <reportElement x=\"" + photoX + "\" y=\"" + photoY + "\" width=\"" + photoW
                + "\" height=\"" + photoH + "\"/>\n"
                + "                <imageExpression><![CDATA[$P{PHOTO}]]></imageExpression>\n"
                + "            </image>\n"
                + field("Student Name:", "$P{STUDENT_NAME}", labelX, valueX, startY, labelW, valueW, lineH, true)
                + field("Student ID:", "$P{STUDENT_ID}", labelX, valueX, startY + lineH, labelW, valueW, lineH, false)
                + field("Class:", "$P{CLASS}", labelX, valueX, startY + (lineH * 2), labelW, valueW, lineH, false)
                + dateField("DOB:", "$P{DOB}", labelX, valueX, startY + (lineH * 3), labelW, valueW, lineH)
                + field("Contact:", "$P{CONTACT}", labelX, valueX, startY + (lineH * 4), labelW, valueW, lineH, false)
                + field("Address:", "$P{ADDRESS}", labelX, valueX, startY + (lineH * 5), labelW, valueW, lineH, false)
                + dateField("Issued:", "$P{ISSUE_DATE}", labelX, valueX, startY + (lineH * 6), labelW, valueW, lineH)
                + dateField("Valid Till:", "$P{EXPIRY_DATE}", labelX, valueX, startY + (lineH * 7), labelW, valueW,
                        lineH)
                + "        </band>\n"
                + "    </detail>\n"
                + "</jasperReport>\n";
    }

    private String field(String label, String expression, int labelX, int valueX, int y, int labelW, int valueW, int h,
            boolean nameStyle) {
        String style = nameStyle ? "studentName" : "value";
        return "            <staticText>\n"
                + "                <reportElement x=\"" + labelX + "\" y=\"" + y + "\" width=\"" + labelW
                + "\" height=\"" + h + "\" style=\"boldLabel\"/>\n"
                + "                <text><![CDATA[" + label + "]]></text>\n"
                + "            </staticText>\n"
                + "            <textField isBlankWhenNull=\"true\">\n"
                + "                <reportElement x=\"" + valueX + "\" y=\"" + y + "\" width=\"" + valueW
                + "\" height=\"" + h + "\" style=\"" + style + "\"/>\n"
                + "                <textFieldExpression><![CDATA[" + expression + "]]></textFieldExpression>\n"
                + "            </textField>\n";
    }

    private String dateField(String label, String expression, int labelX, int valueX, int y, int labelW, int valueW,
            int h) {
        return "            <staticText>\n"
                + "                <reportElement x=\"" + labelX + "\" y=\"" + y + "\" width=\"" + labelW
                + "\" height=\"" + h + "\" style=\"boldLabel\"/>\n"
                + "                <text><![CDATA[" + label + "]]></text>\n"
                + "            </staticText>\n"
                + "            <textField pattern=\"yyyy-MM-dd\" isBlankWhenNull=\"true\">\n"
                + "                <reportElement x=\"" + valueX + "\" y=\"" + y + "\" width=\"" + valueW
                + "\" height=\"" + h + "\" style=\"value\"/>\n"
                + "                <textFieldExpression><![CDATA[" + expression + "]]></textFieldExpression>\n"
                + "            </textField>\n";
    }

    private String xml(String text) {
        if (text == null) {
            return "";
        }
        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private void applyRootLayout(Element root, ResolvedReportRequest request, int targetWidth, int targetHeight) {
        int left = request.pageConfig().getLeftMargin();
        int right = request.pageConfig().getRightMargin();
        int top = request.pageConfig().getTopMargin();
        int bottom = request.pageConfig().getBottomMargin();

        root.setAttribute("pageWidth", String.valueOf(targetWidth));
        root.setAttribute("pageHeight", String.valueOf(targetHeight));
        root.setAttribute("leftMargin", String.valueOf(left));
        root.setAttribute("rightMargin", String.valueOf(right));
        root.setAttribute("topMargin", String.valueOf(top));
        root.setAttribute("bottomMargin", String.valueOf(bottom));
        root.setAttribute("columnWidth", String.valueOf(Math.max(1, targetWidth - left - right)));
    }

    private void scaleLayout(Document document, float scaleX, float scaleY) {
        NodeList reportElements = document.getElementsByTagName("reportElement");
        for (int i = 0; i < reportElements.getLength(); i++) {
            Element element = (Element) reportElements.item(i);
            scaleAttr(element, "x", scaleX);
            scaleAttr(element, "y", scaleY);
            scaleAttr(element, "width", scaleX);
            scaleAttr(element, "height", scaleY);
        }

        NodeList bands = document.getElementsByTagName("band");
        for (int i = 0; i < bands.getLength(); i++) {
            Element band = (Element) bands.item(i);
            scaleAttr(band, "height", scaleY);
        }
    }

    private void applyStyles(Document document, ResolvedReportRequest request) {
        NodeList styles = document.getElementsByTagName("style");
        for (int i = 0; i < styles.getLength(); i++) {
            Element style = (Element) styles.item(i);
            String name = style.getAttribute("name");
            if ("boldLabel".equals(name)) {
                applyTextStyle(style, request.styleConfig().getLabelStyle());
            } else if ("value".equals(name)) {
                applyTextStyle(style, request.styleConfig().getValueStyle());
            } else if ("studentName".equals(name)) {
                applyTextStyle(style, request.styleConfig().getNameStyle());
            }
        }
    }

    private void applyTextStyle(Element styleElement, TextStyleConfig textStyle) {
        styleElement.setAttribute("fontName", textStyle.getFontName());
        styleElement.setAttribute("fontSize", String.valueOf(textStyle.getFontSize()));
        styleElement.setAttribute("forecolor", textStyle.getColor());
        styleElement.setAttribute("isBold", String.valueOf(textStyle.getBold()));
        styleElement.setAttribute("isItalic", String.valueOf(textStyle.getItalic()));
    }

    private void applyImageFitModes(Document document, ResolvedReportRequest request) {
        NodeList images = document.getElementsByTagName("image");
        for (int i = 0; i < images.getLength(); i++) {
            Element image = (Element) images.item(i);
            String expression = findImageExpression(image);
            if (expression.contains("BACKGROUND_IMAGE")) {
                image.setAttribute("scaleImage", toJasperScaleMode(request.assetConfig().getBackgroundFitMode()));
            } else if (expression.contains("PHOTO")) {
                image.setAttribute("scaleImage", toJasperScaleMode(request.assetConfig().getPhotoFitMode()));
            }
        }
    }

    private String toJasperScaleMode(String fitMode) {
        return switch (fitMode.toLowerCase()) {
            case "contain", "retainshape" -> "RetainShape";
            case "cover", "fillframe" -> "FillFrame";
            case "clip" -> "Clip";
            default -> "RetainShape";
        };
    }

    private String findImageExpression(Element image) {
        NodeList children = image.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element childElement && "imageExpression".equals(childElement.getTagName())) {
                return childElement.getTextContent() == null ? "" : childElement.getTextContent();
            }
        }
        return "";
    }

    private void scaleAttr(Element element, String attrName, float factor) {
        if (!element.hasAttribute(attrName)) {
            return;
        }
        int original = parseInt(element.getAttribute(attrName), -1);
        if (original < 0) {
            return;
        }
        int scaled = Math.max(0, Math.round(original * factor));
        element.setAttribute(attrName, String.valueOf(scaled));
    }

    private int parseInt(String text, int fallback) {
        try {
            return Integer.parseInt(text);
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private String toXml(Document document) throws Exception {
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        transformerFactory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        Transformer transformer = transformerFactory.newTransformer();
        transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        StringWriter writer = new StringWriter();
        transformer.transform(new DOMSource(document), new StreamResult(writer));
        return writer.toString();
    }
}

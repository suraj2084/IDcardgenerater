package com.example.IDCard.jasper.Service;

import org.springframework.stereotype.Service;

@Service
public class AIService {

    /**
     * Generates an enhanced dynamic JRXML for a student ID card.
     * The prompt is currently ignored, but the returned template is fully data-driven.
     *
     * @param prompt Prompt text (ignored for now)
     * @return JRXML as a string
     */
    public String generateJRXML(String prompt) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<jasperReport xmlns=\"http://jasperreports.sourceforge.net/jasperreports\"\n" +
                "    xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"\n" +
                "    xsi:schemaLocation=\"http://jasperreports.sourceforge.net/jasperreports http://jasperreports.sourceforge.net/xsd/jasperreport.xsd\"\n" +
                "    name=\"student_id_card_ai\" language=\"java\" pageWidth=\"300\" pageHeight=\"500\" columnWidth=\"300\"\n" +
                "    leftMargin=\"0\" rightMargin=\"0\" topMargin=\"0\" bottomMargin=\"0\">\n" +
                "    <style name=\"titleStyle\" fontName=\"Arial\" fontSize=\"12\" isBold=\"true\" forecolor=\"#ffffff\"/>\n" +
                "    <style name=\"labelStyle\" fontName=\"Arial\" fontSize=\"11\" isBold=\"true\" forecolor=\"#18466f\"/>\n" +
                "    <style name=\"valueStyle\" fontName=\"Arial\" fontSize=\"11\" forecolor=\"#1a1a1a\"/>\n" +
                "    <style name=\"nameStyle\" fontName=\"Arial\" fontSize=\"14\" isBold=\"true\" forecolor=\"#0f2747\"/>\n" +
                "    <parameter name=\"STUDENT_NAME\" class=\"java.lang.String\"/>\n" +
                "    <parameter name=\"STUDENT_ID\" class=\"java.lang.String\"/>\n" +
                "    <parameter name=\"CLASS\" class=\"java.lang.String\"/>\n" +
                "    <parameter name=\"DOB\" class=\"java.util.Date\"/>\n" +
                "    <parameter name=\"CONTACT\" class=\"java.lang.String\"/>\n" +
                "    <parameter name=\"ADDRESS\" class=\"java.lang.String\"/>\n" +
                "    <parameter name=\"ISSUE_DATE\" class=\"java.util.Date\"/>\n" +
                "    <parameter name=\"EXPIRY_DATE\" class=\"java.util.Date\"/>\n" +
                "    <parameter name=\"PHOTO\" class=\"java.io.InputStream\"/>\n" +
                "    <parameter name=\"BACKGROUND_IMAGE\" class=\"java.io.InputStream\"/>\n" +
                "    <background>\n" +
                "        <band height=\"500\">\n" +
                "            <image onErrorType=\"Blank\" scaleImage=\"FillFrame\">\n" +
                "                <reportElement x=\"0\" y=\"0\" width=\"300\" height=\"500\"/>\n" +
                "                <imageExpression><![CDATA[$P{BACKGROUND_IMAGE}]]></imageExpression>\n" +
                "            </image>\n" +
                "        </band>\n" +
                "    </background>\n" +
                "    <detail>\n" +
                "        <band height=\"500\">\n" +
                "            <rectangle>\n" +
                "                <reportElement x=\"0\" y=\"72\" width=\"300\" height=\"26\" backcolor=\"#0f4c81\" mode=\"Opaque\"/>\n" +
                "            </rectangle>\n" +
                "            <staticText>\n" +
                "                <reportElement x=\"0\" y=\"76\" width=\"300\" height=\"18\" style=\"titleStyle\"/>\n" +
                "                <text><![CDATA[STUDENT PROFILE]]></text>\n" +
                "            </staticText>\n" +
                "            <image scaleImage=\"FillFrame\" onErrorType=\"Blank\">\n" +
                "                <reportElement x=\"105\" y=\"108\" width=\"90\" height=\"110\" backcolor=\"#d6dde5\" mode=\"Opaque\"/>\n" +
                "                <imageExpression><![CDATA[$P{PHOTO}]]></imageExpression>\n" +
                "            </image>\n" +
                "            <staticText>\n" +
                "                <reportElement x=\"32\" y=\"232\" width=\"90\" height=\"18\" style=\"labelStyle\"/>\n" +
                "                <text><![CDATA[Student Name:]]></text>\n" +
                "            </staticText>\n" +
                "            <textField>\n" +
                "                <reportElement x=\"122\" y=\"232\" width=\"150\" height=\"18\" style=\"nameStyle\"/>\n" +
                "                <textFieldExpression><![CDATA[$P{STUDENT_NAME}]]></textFieldExpression>\n" +
                "            </textField>\n" +
                "            <staticText>\n" +
                "                <reportElement x=\"32\" y=\"256\" width=\"90\" height=\"18\" style=\"labelStyle\"/>\n" +
                "                <text><![CDATA[Student ID:]]></text>\n" +
                "            </staticText>\n" +
                "            <textField>\n" +
                "                <reportElement x=\"122\" y=\"256\" width=\"150\" height=\"18\" style=\"valueStyle\"/>\n" +
                "                <textFieldExpression><![CDATA[$P{STUDENT_ID}]]></textFieldExpression>\n" +
                "            </textField>\n" +
                "            <staticText>\n" +
                "                <reportElement x=\"32\" y=\"280\" width=\"90\" height=\"18\" style=\"labelStyle\"/>\n" +
                "                <text><![CDATA[Class:]]></text>\n" +
                "            </staticText>\n" +
                "            <textField>\n" +
                "                <reportElement x=\"122\" y=\"280\" width=\"150\" height=\"18\" style=\"valueStyle\"/>\n" +
                "                <textFieldExpression><![CDATA[$P{CLASS}]]></textFieldExpression>\n" +
                "            </textField>\n" +
                "            <staticText>\n" +
                "                <reportElement x=\"32\" y=\"304\" width=\"90\" height=\"18\" style=\"labelStyle\"/>\n" +
                "                <text><![CDATA[DOB:]]></text>\n" +
                "            </staticText>\n" +
                "            <textField pattern=\"yyyy-MM-dd\">\n" +
                "                <reportElement x=\"122\" y=\"304\" width=\"150\" height=\"18\" style=\"valueStyle\"/>\n" +
                "                <textFieldExpression><![CDATA[$P{DOB}]]></textFieldExpression>\n" +
                "            </textField>\n" +
                "            <staticText>\n" +
                "                <reportElement x=\"32\" y=\"328\" width=\"90\" height=\"18\" style=\"labelStyle\"/>\n" +
                "                <text><![CDATA[Contact:]]></text>\n" +
                "            </staticText>\n" +
                "            <textField>\n" +
                "                <reportElement x=\"122\" y=\"328\" width=\"150\" height=\"18\" style=\"valueStyle\"/>\n" +
                "                <textFieldExpression><![CDATA[$P{CONTACT}]]></textFieldExpression>\n" +
                "            </textField>\n" +
                "            <staticText>\n" +
                "                <reportElement x=\"32\" y=\"352\" width=\"90\" height=\"18\" style=\"labelStyle\"/>\n" +
                "                <text><![CDATA[Address:]]></text>\n" +
                "            </staticText>\n" +
                "            <textField textAdjust=\"StretchHeight\">\n" +
                "                <reportElement x=\"122\" y=\"352\" width=\"150\" height=\"24\" style=\"valueStyle\"/>\n" +
                "                <textFieldExpression><![CDATA[$P{ADDRESS}]]></textFieldExpression>\n" +
                "            </textField>\n" +
                "            <staticText>\n" +
                "                <reportElement x=\"32\" y=\"378\" width=\"90\" height=\"18\" style=\"labelStyle\"/>\n" +
                "                <text><![CDATA[Issued:]]></text>\n" +
                "            </staticText>\n" +
                "            <textField pattern=\"yyyy-MM-dd\">\n" +
                "                <reportElement x=\"122\" y=\"378\" width=\"150\" height=\"18\" style=\"valueStyle\"/>\n" +
                "                <textFieldExpression><![CDATA[$P{ISSUE_DATE}]]></textFieldExpression>\n" +
                "            </textField>\n" +
                "            <staticText>\n" +
                "                <reportElement x=\"32\" y=\"402\" width=\"90\" height=\"18\" style=\"labelStyle\"/>\n" +
                "                <text><![CDATA[Valid Till:]]></text>\n" +
                "            </staticText>\n" +
                "            <textField pattern=\"yyyy-MM-dd\">\n" +
                "                <reportElement x=\"122\" y=\"402\" width=\"150\" height=\"18\" style=\"valueStyle\"/>\n" +
                "                <textFieldExpression><![CDATA[$P{EXPIRY_DATE}]]></textFieldExpression>\n" +
                "            </textField>\n" +
                "        </band>\n" +
                "    </detail>\n" +
                "</jasperReport>\n";
    }
}

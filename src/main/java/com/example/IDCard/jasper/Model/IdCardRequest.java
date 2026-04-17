package com.example.IDCard.jasper.Model;

import java.util.Date;

public record IdCardRequest(
        String studentName,
        String studentId,
        String studentClass,
        Date dob,
        String contact,
        String address,
        Date issueDate,
        Date expiryDate,
        String photoImagePath,
        String backgroundImagePath) {

    public static IdCardRequest defaultRequest() {
        Date now = new Date();
        return new IdCardRequest(
                "Suraj Prakash",
                "STU123",
                "B.Tech CSE",
                now,
                "+91-9999999999",
                "City, State",
                now,
                now,
                "images/photo.png",
                "images/background.png");
    }
}

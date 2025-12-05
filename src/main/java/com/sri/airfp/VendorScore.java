package com.sri.airfp;

import lombok.Data;

@Data
public class VendorScore {
    private Long vendorResponseId;

    private double costScore;
    private double deliveryScore;
    private double warrantyScore;
    private double specsScore;

    private double totalScore; // weighted
    private String justification;
}


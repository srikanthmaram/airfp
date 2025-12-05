package com.sri.airfp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sri.airfp.email.VendorResponseEntity;
import com.sri.airfp.entity.RfpEntity;
import com.sri.airfp.entity.RfpItemEntity;
import com.sri.airfp.model.VendorResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.*;

import java.util.ArrayList;
import java.util.List;
@Service
public class VendorEvaluationService {

    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${evaluation.weight.cost:0.4}")
    private double COST_WEIGHT;

    @Value("${evaluation.weight.delivery:0.25}")
    private double DELIVERY_WEIGHT;

    @Value("${evaluation.weight.warranty:0.15}")
    private double WARRANTY_WEIGHT;

    @Value("${evaluation.weight.specs:0.20}")
    private double SPECS_WEIGHT;

    public List<VendorScore> evaluate(
            RfpEntity rfp,
            List<VendorResponseEntity> responses
    ) {

        // FIRST: parse JSON into usable POJOs
        List<VendorResponse> parsedResponses = responses.stream().map(resp -> {
            try {
                return mapper.readValue(resp.getNormalizedJson(), VendorResponse.class);
            } catch (Exception e) {
                throw new RuntimeException("Failed to parse vendor JSON", e);
            }
        }).toList();

        List<VendorScore> result = new ArrayList<>();

        // compute normalization helpers
        double minCost = parsedResponses.stream()
                .mapToDouble(VendorResponse::getTotal_price)
                .min().orElse(1);

        double maxDelivery = parsedResponses.stream()
                .mapToDouble(VendorResponse::getDelivery_timeline_days)
                .max().orElse(1);

        for (int i = 0; i < parsedResponses.size(); i++) {

            VendorResponseEntity respEntity = responses.get(i);
            VendorResponse parsed = parsedResponses.get(i);

            VendorScore s = new VendorScore();
            s.setVendorResponseId(respEntity.getId());

            // COST
            s.setCostScore(minCost / parsed.getTotal_price() * 10);

            // DELIVERY
            s.setDeliveryScore(maxDelivery / parsed.getDelivery_timeline_days() * 10);

            // WARRANTY
            int warrantyMonths = WarrantyParser.parse(parsed.getWarranty());
            s.setWarrantyScore(warrantyMonths / 24.0 * 10);

            // SPECS MATCHING (simple heuristic)
            s.setSpecsScore(calcSpecsScore(rfp, parsed));

            // weighted
            s.setTotalScore(
                    s.getCostScore() * COST_WEIGHT +
                            s.getDeliveryScore() * DELIVERY_WEIGHT +
                            s.getWarrantyScore() * WARRANTY_WEIGHT +
                            s.getSpecsScore() * SPECS_WEIGHT
            );

            // justification
            s.setJustification(
                    "Vendor " + parsed.getVendor_name() + " scored " + s.getTotalScore() +
                            " based on cost, delivery, warranty and item-spec matching."
            );

            result.add(s);
        }

        return result;
    }

    private double calcSpecsScore(RfpEntity rfp, VendorResponse parsed) {
        int match = 0;
        int total = rfp.getItems().size();

        for (var item : rfp.getItems()) {
            boolean exists = parsed.getItems().stream()
                    .anyMatch(v -> v.getItem_name().equalsIgnoreCase(item.getItemName()));

            if (exists) match++;
        }

        return (double) match / total * 10;
    }
}

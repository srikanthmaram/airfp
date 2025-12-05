package com.sri.airfp.email;


import com.sri.airfp.entity.RfpEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

@Entity
@Table(name = "vendor_response")
@Data
public class VendorResponseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // which rfp this response belongs to
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rfp_id")
    @ToString.Exclude
    private RfpEntity rfp;

    // pointer back to who we sent originally
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sent_record_id")
    @ToString.Exclude
    private VendorSentRecord sentRecord;

    private String vendorEmail;

    @Temporal(TemporalType.TIMESTAMP)
    private Date receivedDate;

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String rawLlmJson;     // raw LLM output (array or object) — helpful for audit

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String normalizedJson; // cleaned JSON mapped to canonical schema

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String notes;
}


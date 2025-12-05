package com.sri.airfp.email;

import com.sri.airfp.entity.RfpEntity;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Table(name = "vendor_sent_record")
@Data
public class VendorSentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private RfpEntity rfp;

    private String vendorEmail;
    private String trackingId; // unique

    private Date sentTimestamp;

    @OneToOne
    private VendorResponseEntity response; // null until vendor replies

    private String status; // SENT, RESPONDED, FAILED
}

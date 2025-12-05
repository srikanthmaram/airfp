package com.sri.airfp.email;



import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VendorSentRecordRepository extends JpaRepository<VendorSentRecord, Long> {
    Optional<VendorSentRecord> findByTrackingId(String trackingId);
}


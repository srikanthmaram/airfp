package com.sri.airfp.service;

import com.sri.airfp.entity.VendorEntity;
import com.sri.airfp.model.VendorRequest;
import com.sri.airfp.repo.VendorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VendorDaoService {
    private final VendorRepository vendorRepository;

    public VendorEntity saveVendor(VendorRequest vendorRequestResponse) {
        VendorEntity vendorEntity = new VendorEntity();
        vendorEntity.setCategory(vendorRequestResponse.category);
        vendorEntity.setName(vendorRequestResponse.name);
        vendorEntity.setPhone(vendorRequestResponse.phone);
        vendorEntity.setEmail(vendorRequestResponse.email);


        return vendorRepository.save(vendorEntity);

    }

    public List<VendorEntity> getVendors() {
        return vendorRepository.findAll();
    }

    public String getVendorEmail(Long id) {
        // Use Optional to handle cases where the ID does not exist in the database
        Optional<VendorEntity> vendorEntityOptional = vendorRepository.findById(id);

        if (vendorEntityOptional.isPresent()) {
            VendorEntity vendorEntity = vendorEntityOptional.get();
            // Assuming the Vendor entity has a getEmail() method
            return vendorEntity.getEmail();
        } else {
            // Handle the case where the vendor is not found
            return null; // Or throw an exception, depending on requirements
        }
    }
}

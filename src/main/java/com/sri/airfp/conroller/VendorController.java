package com.sri.airfp.conroller;

import com.sri.airfp.model.VendorSelectionRequest;
import com.sri.airfp.rfp.RfpProcessingService;
import com.sri.airfp.service.VendorDaoService;
import com.sri.airfp.entity.VendorEntity;
import com.sri.airfp.model.VendorRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendor")
@RequiredArgsConstructor
public class VendorController {
    private final VendorDaoService vendorDaoService;

    private final RfpProcessingService rfpProcessingService;
    @PostMapping("/add")
    public VendorEntity addVendor(@RequestBody VendorRequest vendorRequestResponse){
        return vendorDaoService.saveVendor(vendorRequestResponse);
    }

    @PostMapping("/{rfpId}/sendToVendorsHHH")
    public String sendRfpToVendors(
            @PathVariable Long rfpId,
            @RequestBody VendorSelectionRequest req) {

        rfpProcessingService.sendRfpToVendors(rfpId, req.getVendorIds());
        return "RFP sent to vendors";
    }


    @GetMapping("/getvendors")
    public List<VendorEntity> getVendors(){
        return vendorDaoService.getVendors();
    }
}

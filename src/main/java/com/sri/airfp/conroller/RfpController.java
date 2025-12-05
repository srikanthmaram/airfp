package com.sri.airfp.conroller;

import com.sri.airfp.VendorScore;
import com.sri.airfp.email.*;
import com.sri.airfp.entity.RfpEntity;
import com.sri.airfp.entity.VendorEntity;
import com.sri.airfp.model.VendorResponse;
import com.sri.airfp.model.RfpExtractRequest;
import com.sri.airfp.model.RfpResponse;
import com.sri.airfp.model.VendorSelectionRequest;
import com.sri.airfp.repo.RfpRepository;
import com.sri.airfp.repo.VendorRepository;
import com.sri.airfp.service.RfpDaoService;
import com.sri.airfp.rfp.RfpExtractionService;
import com.sri.airfp.service.VendorDaoService;
import jakarta.mail.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/rfp")
@RequiredArgsConstructor
public class RfpController {

    private final RfpExtractionService extractionService;

    private final RfpDaoService rfpDaoService;

    private final VendorMessagingService vendorMessagingService;

    private final EmailService emailService;
    private final EmailReceiverService emailReceiverService;
    private final VendorEmailProcessorService vendorEmailProcessorService;
    private final RfpRepository rfpRepository;
    private final VendorDaoService vendorDaoService;

    @PostMapping("/extract")
    public RfpResponse extract(@RequestBody RfpExtractRequest request) throws Exception {
        RfpResponse extracted = extractionService.extractRfp(request);
        rfpDaoService.saveRfp(extracted);

        return extracted;
    }

    @PostMapping("/{rfpId}/sendToVendors")
    public String sendToVendors(@PathVariable Long rfpId, @RequestBody VendorSelectionRequest vendorIds) {

        RfpEntity rfp = rfpRepository.findById(rfpId).orElseThrow(() -> new RuntimeException("RFP not found"));

        // convert vendorIds to VendorInfo; here you should fetch vendor emails from DB (VendorRepository)
        List<Long> vendor=vendorIds.getVendorIds();
        List<VendorMessagingService.VendorInfo> vendors = vendor.stream()
                .map(id -> {
                    String email=vendorDaoService.getVendorEmail(id);
                    return new VendorMessagingService.VendorInfo(id, email);
                }).toList();

        vendorMessagingService.sendRfpToVendors(rfp, vendors);
        return "OK";
    }


    @GetMapping("/testmail")
    public List<VendorResponse> testmail(){
        //emailService.sendSimpleMail("maramsrikanth08@gmail.com","test mail","heloo this is test mail");
        List<VendorResponse> vendorResponses=new ArrayList<>();
        try {
            List<Message> messages= emailReceiverService.fetchUnreadEmails();




            for(Message m:messages){
                 VendorResponse vR=vendorEmailProcessorService.processMessage(m);
                 vendorResponses.add(vR);

            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
         return vendorResponses;
    }
    @GetMapping("/rfp/{id}/recommendation")
    public VendorScore getRecommendation(@PathVariable Long id) {

        RfpEntity rfp =
                rfpRepository.findById(id).orElseThrow();
        List<VendorResponseEntity> responses = vendorResponseRepo.findByRfpId(id);

        List<VendorScore> scores = evaluationService.evaluate(rfp, responses);

        return scores.stream()
                .max(Comparator.comparingDouble(VendorScore::getTotalScore))
                .orElseThrow();
    }


}
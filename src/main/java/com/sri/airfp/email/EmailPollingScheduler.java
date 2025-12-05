//package com.sri.airfp.email;
//
//import jakarta.mail.Message;
//import lombok.RequiredArgsConstructor;
//import org.springframework.scheduling.annotation.EnableScheduling;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//@Component
//@EnableScheduling
//@RequiredArgsConstructor
//public class EmailPollingScheduler {
//
//    private final EmailReceiverService emailReceiver;
//    private final VendorEmailProcessorService vendorProcessor;
//    private final VendorStorageService storage;
//
//    @Scheduled(fixedDelay = 180000) // every 3 minutes
//    public void checkVendorReplies() {
//        try {
//            List<Message> newEmails = emailReceiver.fetchUnreadEmails();
//            for (Message msg : newEmails) {
//                VendorResponse vr = vendorProcessor.processMessage(msg);
//                storage.saveVendorResponse(vr);
//            }
//        } catch (Exception ex) {
//            ex.printStackTrace();
//        }
//    }
//}

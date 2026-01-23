package com.teleport.marketplace.controller;

import com.teleport.marketplace.entity.Document;
import com.teleport.marketplace.entity.IndividualProfile;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.repository.UserRepository;
import com.teleport.marketplace.security.UserDetailsImpl;
import com.teleport.marketplace.service.DocumentService;
import com.teleport.marketplace.service.KybVerificationService;
import com.teleport.marketplace.service.KycVerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@SuppressWarnings("null")
@RestController
@RequestMapping("/api/onboarding")
public class OnboardingController {
    @Autowired
    private KycVerificationService kycService;

    @Autowired
    private KybVerificationService kybService;

    @Autowired
    private DocumentService documentService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/kyc")
    public ResponseEntity<?> submitKyc(@AuthenticationPrincipal UserDetailsImpl userDetails, @RequestBody Map<String, String> request) {
        User user = userRepository.findById(userDetails.getId()).orElseThrow();
        IndividualProfile profile = kycService.submitKyc(user, 
                request.get("firstName"), request.get("lastName"), 
                request.get("idNumber"), request.get("address"), 
                request.get("tradeIntent"));
        return ResponseEntity.ok(profile);
    }

    @PostMapping("/kyb")
    public ResponseEntity<?> submitKyb(@AuthenticationPrincipal UserDetailsImpl userDetails, @RequestBody Map<String, String> request) {
        User user = userRepository.findById(userDetails.getId()).orElseThrow();
        // Initiate KYB for the user's company (front-end should call detailed submit endpoint separately)
        if (user.getCompany() == null) {
            return ResponseEntity.badRequest().body("User has no associated company");
        }
        Long companyId = user.getCompany().getId();
        com.teleport.marketplace.dto.KybDTO.KybResponse response = kybService.initiateKyb(companyId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/documents")
    public ResponseEntity<?> uploadDocument(@AuthenticationPrincipal UserDetailsImpl userDetails, 
                                          @RequestParam("file") MultipartFile file, 
                                          @RequestParam("docType") Document.DocumentType docType) {
        User user = userRepository.findById(userDetails.getId()).orElseThrow();
        try {
            Document doc = documentService.uploadDocument(user, file, docType);
            return ResponseEntity.ok(doc);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

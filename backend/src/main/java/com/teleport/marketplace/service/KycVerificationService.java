package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.IndividualProfile;
import com.teleport.marketplace.entity.User;
import com.teleport.marketplace.repository.IndividualProfileRepository;
import com.teleport.marketplace.entity.VerificationStatus;
import com.teleport.marketplace.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.teleport.marketplace.dto.KycDTO;

@SuppressWarnings({"null"})
@Service
public class KycVerificationService {
    @Autowired
    private IndividualProfileRepository individualProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Transactional
    public IndividualProfile submitKyc(User user, String firstName, String lastName, String idNumber, String address, String tradeIntent) {
        IndividualProfile profile = individualProfileRepository.findByUser(user)
                .orElse(new IndividualProfile());
        
        profile.setUser(user);
        profile.setFirstName(firstName);
        profile.setLastName(lastName);
        profile.setIdNumber(idNumber);
        profile.setAddress(address);
        profile.setTradeIntentDeclaration(tradeIntent);
        profile.setKycStatus(IndividualProfile.KycStatus.PENDING);

        user.setVerificationStatus(VerificationStatus.PENDING);
        userRepository.save(user);

        IndividualProfile saved = individualProfileRepository.save(profile);
        auditLogService.log(user, "KYC_SUBMITTED", "INDIVIDUAL_PROFILE", saved.getId(), "User submitted KYC details", null, null);
        return saved;
    }

    // Adapter methods used by controllers
    public KycDTO.KycResponse initiateKyc(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        user.setVerificationStatus(VerificationStatus.NOT_STARTED);
        userRepository.save(user);
        return KycDTO.KycResponse.builder()
                .userId(user.getId())
                .status(user.getVerificationStatus())
                .submittedAt(null)
                .build();
    }

    public KycDTO.KycResponse submitKyc(Long userId, KycDTO.KycSubmissionRequest request) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        // Simplified submission: mark pending and save minimal info
        user.setVerificationStatus(VerificationStatus.PENDING);
        userRepository.save(user);
        return KycDTO.KycResponse.builder()
                .userId(user.getId())
                .status(user.getVerificationStatus())
                .submittedAt(java.time.LocalDateTime.now())
                .build();
    }

    public KycDTO.KycResponse getKycStatus(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        return KycDTO.KycResponse.builder()
                .userId(user.getId())
                .status(user.getVerificationStatus())
                .build();
    }

    public KycDTO.KycStatusResponse getKycPermissions(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        boolean approved = user.getVerificationStatus() == VerificationStatus.APPROVED;
        return KycDTO.KycStatusResponse.builder()
                .status(user.getVerificationStatus())
                .canTrade(approved)
                .canMessage(true)
                .canTransact(approved)
                .message(approved ? "Verified" : "Not verified")
                .completionPercentage(approved ? 100 : 50)
                .build();
    }

    public Page<KycDTO.KycResponse> getPendingReviews(Pageable pageable) {
        return Page.empty(pageable);
    }

    public java.util.List<KycDTO.KycResponse> getHighRiskVerifications() {
        return java.util.Collections.emptyList();
    }

    public KycDTO.KycResponse reviewKyc(Long kycId, Long adminId, KycDTO.KycReviewRequest request) {
        User admin = userRepository.findById(adminId).orElseThrow(() -> new RuntimeException("Admin not found"));
        boolean approved = request.getDecision() == VerificationStatus.APPROVED;
        reviewKyc(kycId, approved, request.getVerificationNotes(), admin);
        return KycDTO.KycResponse.builder().id(kycId).status(approved ? VerificationStatus.APPROVED : VerificationStatus.REJECTED).build();
    }

    @Transactional
    public void reviewKyc(Long profileId, boolean approved, String notes, User reviewer) {
        IndividualProfile profile = individualProfileRepository.findById(profileId)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        profile.setKycStatus(approved ? IndividualProfile.KycStatus.APPROVED : IndividualProfile.KycStatus.REJECTED);
        
        User user = profile.getUser();
        user.setVerificationStatus(approved ? VerificationStatus.APPROVED : VerificationStatus.REJECTED);
        userRepository.save(user);

        individualProfileRepository.save(profile);
        auditLogService.log(reviewer, approved ? "KYC_APPROVED" : "KYC_REJECTED", "INDIVIDUAL_PROFILE", profile.getId(), notes, null, null);
    }
}

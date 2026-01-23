package com.teleport.marketplace.service;

import com.teleport.marketplace.dto.DisputeDTO;
import com.teleport.marketplace.entity.*;
import com.teleport.marketplace.exception.ResourceNotFoundException;
import com.teleport.marketplace.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@SuppressWarnings("null")
public class DisputeService {

        private final DisputeRepository disputeRepository;
        private final DisputeMessageRepository messageRepository;
        private final DisputeFileRepository fileRepository;
        private final CompanyRepository companyRepository;
        private final TrustScoreService trustScoreService;
        private final NotificationService notificationService;

        public DisputeService(DisputeRepository disputeRepository,
                        DisputeMessageRepository messageRepository,
                        DisputeFileRepository fileRepository,
                        CompanyRepository companyRepository,
                        TrustScoreService trustScoreService,
                        NotificationService notificationService) {
                this.disputeRepository = disputeRepository;
                this.messageRepository = messageRepository;
                this.fileRepository = fileRepository;
                this.companyRepository = companyRepository;
                this.trustScoreService = trustScoreService;
                this.notificationService = notificationService;
        }

        public List<DisputeDTO.DisputeResponse> getMyDisputes(Long userId) {
                List<Dispute> disputes = disputeRepository.findByOpenedById(userId);
                return disputes.stream().map(this::mapToResponse).collect(Collectors.toList());
        }

        public Page<DisputeDTO.DisputeResponse> getAllDisputes(int page, int size) {
                Pageable pageable = PageRequest.of(page, size);
                Page<Dispute> disputes = disputeRepository.findAll(pageable);
                return disputes.map(this::mapToResponse);
        }

        public Page<DisputeDTO.DisputeResponse> getDisputesByStatus(Dispute.DisputeStatus status, int page, int size) {
                Pageable pageable = PageRequest.of(page, size);
                Page<Dispute> disputes = disputeRepository.findByStatus(status, pageable);
                return disputes.map(this::mapToResponse);
        }

        public DisputeDTO.DisputeResponse getDisputeById(Long id, Long userId) {
                Dispute dispute = disputeRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Dispute", "id", id));
                return mapToResponse(dispute);
        }

        @Transactional
        public DisputeDTO.DisputeResponse createDispute(DisputeDTO.CreateDisputeRequest request, User user) {
                Company againstCompany = companyRepository.findById(request.getAgainstCompanyId())
                                .orElseThrow(() -> new ResourceNotFoundException("Company", "id",
                                                request.getAgainstCompanyId()));

                Dispute dispute = Dispute.builder()
                                .raisedBy(user)
                                .againstCompany(againstCompany)
                                .relatedTo(request.getRelatedTo())
                                .relatedId(request.getRelatedId())
                                .disputeType(request.getDisputeType())
                                .reason(request.getDescription()) // Mapped reason to description input
                                .title(request.getTitle())
                                .status(Dispute.DisputeStatus.OPEN)
                                .build();

                dispute = disputeRepository.save(dispute);

                // Update trust score stats
                trustScoreService.updateDisputeStats(againstCompany.getId(), false);

                // Send notification
                notificationService.createDisputeNotification(dispute, "New dispute opened against your company");

                return mapToResponse(dispute);
        }

        @Transactional
        public DisputeDTO.DisputeResponse updateDisputeStatus(Long id, DisputeDTO.UpdateDisputeStatusRequest request,
                        User user) {
                Dispute dispute = disputeRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Dispute", "id", id));

                dispute.setStatus(request.getStatus());
                dispute = disputeRepository.save(dispute);

                // Send notification
                notificationService.createDisputeNotification(dispute,
                                "Dispute status updated to " + request.getStatus());

                return mapToResponse(dispute);
        }

        @Transactional
        public DisputeDTO.DisputeResponse resolveDispute(Long id, DisputeDTO.ResolveDisputeRequest request,
                        User admin) {
                Dispute dispute = disputeRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Dispute", "id", id));

                dispute.setStatus(Dispute.DisputeStatus.RESOLVED);
                dispute.setResolution(request.getResolution());
                dispute.setResolutionNotes(request.getResolutionNotes());
                dispute.setResolvedBy(admin);
                dispute.setResolvedAt(LocalDateTime.now());

                dispute = disputeRepository.save(dispute);

                // Update trust score if dispute was lost by the company
                if (request.getResolution() == Dispute.DisputeResolution.RELEASE ||
                                request.getResolution() == Dispute.DisputeResolution.REFUND) {
                        trustScoreService.updateDisputeStats(dispute.getAgainstCompany().getId(), true);
                }

                // Send notification
                notificationService.createDisputeNotification(dispute, "Dispute resolved: " + request.getResolution());

                return mapToResponse(dispute);
        }

        @Transactional
        public DisputeDTO.DisputeMessageDTO sendMessage(Long disputeId, DisputeDTO.SendDisputeMessageRequest request,
                        User user, boolean isAdmin) {
                Dispute dispute = disputeRepository.findById(disputeId)
                                .orElseThrow(() -> new ResourceNotFoundException("Dispute", "id", disputeId));

                DisputeMessage message = DisputeMessage.builder()
                                .dispute(dispute)
                                .sender(user)
                                .content(request.getContent())
                                .isAdminMessage(isAdmin)
                                .build();

                message = messageRepository.save(message);
                return mapToMessageDTO(message);
        }

        public List<DisputeDTO.DisputeMessageDTO> getDisputeMessages(Long disputeId) {
                return messageRepository.findByDisputeIdOrderByCreatedAtAsc(disputeId).stream()
                                .map(this::mapToMessageDTO)
                                .collect(Collectors.toList());
        }

        @Transactional
        public DisputeDTO.DisputeFileDTO uploadFile(Long disputeId, DisputeDTO.UploadDisputeFileRequest request,
                        User user) {
                Dispute dispute = disputeRepository.findById(disputeId)
                                .orElseThrow(() -> new ResourceNotFoundException("Dispute", "id", disputeId));

                DisputeFile file = DisputeFile.builder()
                                .dispute(dispute)
                                .uploadedBy(user)
                                .fileName(request.getFileName())
                                .fileUrl(request.getFileUrl())
                                .fileType(request.getFileType())
                                .fileSize(request.getFileSize())
                                .description(request.getDescription())
                                .build();

                file = fileRepository.save(file);
                return mapToFileDTO(file);
        }

        public List<DisputeDTO.DisputeFileDTO> getDisputeFiles(Long disputeId) {
                return fileRepository.findByDisputeId(disputeId).stream()
                                .map(this::mapToFileDTO)
                                .collect(Collectors.toList());
        }

        public DisputeDTO.DisputeSummary getDisputeSummary() {
                long total = disputeRepository.count();
                long open = disputeRepository.findByStatus(Dispute.DisputeStatus.OPEN, PageRequest.of(0, 1))
                                .getTotalElements();
                long resolved = disputeRepository.findByStatus(Dispute.DisputeStatus.RESOLVED, PageRequest.of(0, 1))
                                .getTotalElements();
                long escalated = disputeRepository.findByStatus(Dispute.DisputeStatus.ESCALATED, PageRequest.of(0, 1))
                                .getTotalElements();

                return DisputeDTO.DisputeSummary.builder()
                                .totalDisputes(total)
                                .openDisputes(open)
                                .resolvedDisputes(resolved)
                                .escalatedDisputes(escalated)
                                .averageResolutionDays(0.0)
                                .build();
        }

        private DisputeDTO.DisputeResponse mapToResponse(Dispute dispute) {
                return DisputeDTO.DisputeResponse.builder()
                                .id(dispute.getId())
                                .openedById(dispute.getOpenedBy().getId())
                                .openedByName(dispute.getOpenedBy().getName())
                                .againstCompanyId(dispute.getAgainstCompany().getId())
                                .againstCompanyName(dispute.getAgainstCompany().getLegalName())
                                .relatedTo(dispute.getRelatedTo())
                                .relatedId(dispute.getRelatedId())
                                .disputeType(dispute.getDisputeType())
                                .title(dispute.getTitle())
                                .description(dispute.getDescription())
                                .status(dispute.getStatus())
                                .resolution(dispute.getResolution())
                                .resolutionNotes(dispute.getResolutionNotes())
                                .resolvedById(dispute.getResolvedBy() != null ? dispute.getResolvedBy().getId() : null)
                                .resolvedByName(dispute.getResolvedBy() != null ? dispute.getResolvedBy().getName()
                                                : null)
                                .resolvedAt(dispute.getResolvedAt())
                                .messages(dispute.getMessages().stream().map(this::mapToMessageDTO)
                                                .collect(Collectors.toList()))
                                .files(dispute.getFiles().stream().map(this::mapToFileDTO).collect(Collectors.toList()))
                                .createdAt(dispute.getCreatedAt())
                                .updatedAt(dispute.getUpdatedAt())
                                .build();
        }

        private DisputeDTO.DisputeMessageDTO mapToMessageDTO(DisputeMessage message) {
                return DisputeDTO.DisputeMessageDTO.builder()
                                .id(message.getId())
                                .disputeId(message.getDispute().getId())
                                .senderId(message.getSender().getId())
                                .senderName(message.getSender().getName())
                                .content(message.getContent())
                                .isAdminMessage(message.getIsAdminMessage())
                                .createdAt(message.getCreatedAt())
                                .build();
        }

        private DisputeDTO.DisputeFileDTO mapToFileDTO(DisputeFile file) {
                return DisputeDTO.DisputeFileDTO.builder()
                                .id(file.getId())
                                .disputeId(file.getDispute().getId())
                                .uploadedById(file.getUploadedBy().getId())
                                .uploadedByName(file.getUploadedBy().getName())
                                .fileName(file.getFileName())
                                .fileUrl(file.getFileUrl())
                                .fileType(file.getFileType())
                                .fileSize(file.getFileSize())
                                .description(file.getDescription())
                                .createdAt(file.getCreatedAt())
                                .build();
        }
}

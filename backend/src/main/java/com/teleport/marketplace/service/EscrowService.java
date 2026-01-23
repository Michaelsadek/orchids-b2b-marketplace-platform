package com.teleport.marketplace.service;

import com.teleport.marketplace.dto.EscrowDTO;
import com.teleport.marketplace.entity.*;
import com.teleport.marketplace.exception.BadRequestException;
import com.teleport.marketplace.exception.ResourceNotFoundException;
import com.teleport.marketplace.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@SuppressWarnings({"unused", "null"})
@Service
public class EscrowService {

    private final EscrowPaymentRepository escrowPaymentRepository;
    private final PaymentMilestoneRepository milestoneRepository;
    private final UserRepository userRepository;
    private final RFQRepository rfqRepository;
    private final ShipmentRepository shipmentRepository;
    private final NotificationService notificationService;
    private final TransactionCapService transactionCapService;
    private final VerificationDocumentRepository documentRepository;
    private final StripeService stripeService;
    private final EscrowApprovalRepository escrowApprovalRepository;
    private static final BigDecimal DUAL_CONTROL_THRESHOLD = new BigDecimal("50000");

    public EscrowService(EscrowPaymentRepository escrowPaymentRepository,
            PaymentMilestoneRepository milestoneRepository,
            UserRepository userRepository,
            RFQRepository rfqRepository,
            ShipmentRepository shipmentRepository,
            NotificationService notificationService,
            TransactionCapService transactionCapService,
            VerificationDocumentRepository documentRepository,
            StripeService stripeService,
            EscrowApprovalRepository escrowApprovalRepository) {
        this.escrowPaymentRepository = escrowPaymentRepository;
        this.milestoneRepository = milestoneRepository;
        this.userRepository = userRepository;
        this.rfqRepository = rfqRepository;
        this.shipmentRepository = shipmentRepository;
        this.notificationService = notificationService;
        this.transactionCapService = transactionCapService;
        this.documentRepository = documentRepository;
        this.stripeService = stripeService;
        this.escrowApprovalRepository = escrowApprovalRepository;
    }

    public EscrowDTO.EscrowPaymentDTO getEscrowById(Long id) {
        EscrowPayment escrow = escrowPaymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EscrowPayment", "id", id));
        return mapToDTO(escrow);
    }

    public List<EscrowDTO.EscrowPaymentDTO> getEscrowsByUser(Long userId) {
        return escrowPaymentRepository.findByUserInvolved(userId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public EscrowDTO.EscrowPaymentDTO getEscrowByRfq(Long rfqId) {
        EscrowPayment escrow = escrowPaymentRepository.findByRfqId(rfqId)
                .orElseThrow(() -> new ResourceNotFoundException("EscrowPayment", "rfqId", rfqId));
        return mapToDTO(escrow);
    }

    @Transactional
    public EscrowDTO.EscrowPaymentDTO createEscrow(EscrowDTO.CreateEscrowRequest request, User payer) {
        User payee = userRepository.findById(request.getPayeeId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getPayeeId()));

        EscrowPayment escrow = EscrowPayment.builder()
                .payer(payer)
                .payee(payee)
                .totalAmount(request.getTotalAmount())
                .releasedAmount(BigDecimal.ZERO)
                .heldAmount(request.getTotalAmount())
                .currency(request.getCurrency() != null ? request.getCurrency() : "USD")
                .status(EscrowPayment.EscrowStatus.PENDING)
                .milestones(new ArrayList<>())
                .build();

        if (request.getRfqId() != null) {
            RFQ rfq = rfqRepository.findById(request.getRfqId())
                    .orElseThrow(() -> new ResourceNotFoundException("RFQ", "id", request.getRfqId()));
            escrow.setRfq(rfq);
        }

        if (request.getShipmentId() != null) {
            Shipment shipment = shipmentRepository.findById(request.getShipmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Shipment", "id", request.getShipmentId()));
            escrow.setShipment(shipment);
        }

        escrow = escrowPaymentRepository.save(escrow);

        if (request.getMilestones() != null && !request.getMilestones().isEmpty()) {
            int order = 1;
            for (EscrowDTO.CreateMilestoneRequest milestoneRequest : request.getMilestones()) {
                PaymentMilestone milestone = PaymentMilestone.builder()
                        .escrowPayment(escrow)
                        .milestoneType(milestoneRequest.getMilestoneType())
                        .name(milestoneRequest.getName() != null ? milestoneRequest.getName()
                                : milestoneRequest.getMilestoneType().name())
                        .description(milestoneRequest.getDescription())
                        .amount(milestoneRequest.getAmount())
                        .percentage(milestoneRequest.getPercentage())
                        .sequenceOrder(milestoneRequest.getSequenceOrder() != null ? milestoneRequest.getSequenceOrder()
                                : order++)
                        .status(PaymentMilestone.MilestoneStatus.PENDING)
                        .build();
                milestoneRepository.save(milestone);
                escrow.getMilestones().add(milestone);
            }
        } else {
            createDefaultMilestones(escrow);
        }

        return mapToDTO(escrow);
    }

    @Transactional
    public EscrowDTO.EscrowPaymentDTO fundEscrow(Long escrowId, EscrowDTO.FundEscrowRequest request, User user)
            throws Exception {
        EscrowPayment escrow = escrowPaymentRepository.findById(escrowId)
                .orElseThrow(() -> new ResourceNotFoundException("EscrowPayment", "id", escrowId));

        if (!escrow.getPayer().getId().equals(user.getId())) {
            throw new BadRequestException("Only the payer can fund the escrow");
        }

        if (escrow.getStatus() != EscrowPayment.EscrowStatus.PENDING) {
            throw new BadRequestException("Escrow cannot be funded in current status");
        }

        transactionCapService.checkAndIncrementLimit(user, escrow.getTotalAmount());

        escrow.setStatus(EscrowPayment.EscrowStatus.FUNDED);
        escrow = escrowPaymentRepository.save(escrow);

        return mapToDTO(escrow);
    }

    @Transactional
    public EscrowDTO.MilestoneDTO completeMilestone(Long milestoneId, EscrowDTO.CompleteMilestoneRequest request,
            User user) {
        PaymentMilestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new ResourceNotFoundException("PaymentMilestone", "id", milestoneId));

        EscrowPayment escrow = milestone.getEscrowPayment();

        if (escrow.getStatus() != EscrowPayment.EscrowStatus.FUNDED &&
                escrow.getStatus() != EscrowPayment.EscrowStatus.PARTIALLY_RELEASED) {
            throw new BadRequestException("Escrow must be funded to complete milestones");
        }

        if (milestone.getStatus() != PaymentMilestone.MilestoneStatus.PENDING &&
                milestone.getStatus() != PaymentMilestone.MilestoneStatus.IN_PROGRESS) {
            throw new BadRequestException("Milestone cannot be completed in current status");
        }

        milestone.setStatus(PaymentMilestone.MilestoneStatus.COMPLETED);
        milestone.setCompletedAt(LocalDateTime.now());
        milestone.setCompletedBy(user);
        if (request.getNotes() != null) {
            milestone.setNotes(request.getNotes());
        }

        milestone = milestoneRepository.save(milestone);

        return mapToMilestoneDTO(milestone);
    }

    @Transactional
    public EscrowDTO.MilestoneDTO releaseMilestone(Long milestoneId, EscrowDTO.ReleaseMilestoneRequest request,
            User user) {
        PaymentMilestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new ResourceNotFoundException("PaymentMilestone", "id", milestoneId));

        if (milestone.getAmount().compareTo(DUAL_CONTROL_THRESHOLD) > 0) {
            List<EscrowApproval> approvals = escrowApprovalRepository.findByMilestoneId(milestoneId);
            long adminApprovals = approvals.stream()
                    .filter(a -> a.getApprover().getRole() == Role.ADMIN
                            && a.getAction() == EscrowApproval.ApprovalAction.APPROVE)
                    .map(EscrowApproval::getApprover)
                    .distinct()
                    .count();

            if (adminApprovals < 2) {
                throw new BadRequestException("Dual Control: Release of " + milestone.getAmount()
                        + " requires 2 distinct Admin approvals. Current: " + adminApprovals);
            }
        }

        EscrowPayment escrow = milestone.getEscrowPayment();

        if (milestone.getStatus() != PaymentMilestone.MilestoneStatus.COMPLETED) {
            throw new BadRequestException("Milestone must be completed before releasing payment");
        }

        milestone.setStatus(PaymentMilestone.MilestoneStatus.RELEASED);
        milestone.setReleasedAt(LocalDateTime.now());
        milestone.setReleasedBy(user);
        if (request.getNotes() != null) {
            milestone.setNotes(milestone.getNotes() != null ? milestone.getNotes() + "\n" + request.getNotes()
                    : request.getNotes());
        }

        BigDecimal newReleasedAmount = escrow.getReleasedAmount().add(milestone.getAmount());
        BigDecimal newHeldAmount = escrow.getHeldAmount().subtract(milestone.getAmount());

        escrow.setReleasedAmount(newReleasedAmount);
        escrow.setHeldAmount(newHeldAmount);

        if (newHeldAmount.compareTo(BigDecimal.ZERO) <= 0) {
            escrow.setStatus(EscrowPayment.EscrowStatus.FULLY_RELEASED);
        } else {
            escrow.setStatus(EscrowPayment.EscrowStatus.PARTIALLY_RELEASED);
        }

        escrowPaymentRepository.save(escrow);
        milestone = milestoneRepository.save(milestone);

        return mapToMilestoneDTO(milestone);
    }

    @Transactional
    public EscrowDTO.EscrowPaymentDTO disputeEscrow(Long escrowId, User user) {
        EscrowPayment escrow = escrowPaymentRepository.findById(escrowId)
                .orElseThrow(() -> new ResourceNotFoundException("EscrowPayment", "id", escrowId));

        escrow.setStatus(EscrowPayment.EscrowStatus.DISPUTED);
        escrow = escrowPaymentRepository.save(escrow);

        return mapToDTO(escrow);
    }

    @Transactional
    public EscrowDTO.EscrowPaymentDTO refundEscrow(Long escrowId, User admin) {
        EscrowPayment escrow = escrowPaymentRepository.findById(escrowId)
                .orElseThrow(() -> new ResourceNotFoundException("EscrowPayment", "id", escrowId));

        escrow.setStatus(EscrowPayment.EscrowStatus.REFUNDED);
        escrow.setReleasedAmount(BigDecimal.ZERO);
        escrow.setHeldAmount(BigDecimal.ZERO);

        escrow = escrowPaymentRepository.save(escrow);

        return mapToDTO(escrow);
    }

    public List<EscrowDTO.MilestoneDTO> getMilestones(Long escrowId) {
        return milestoneRepository.findByEscrowPaymentIdOrderBySequenceOrderAsc(escrowId).stream()
                .map(this::mapToMilestoneDTO)
                .collect(Collectors.toList());
    }

    private void createDefaultMilestones(EscrowPayment escrow) {
        BigDecimal totalAmount = escrow.getTotalAmount();

        PaymentMilestone m1 = PaymentMilestone.builder()
                .escrowPayment(escrow)
                .milestoneType(PaymentMilestone.MilestoneType.ORDER_CONFIRMED)
                .name("Order Confirmed")
                .description("Payment released when order is confirmed by both parties")
                .amount(totalAmount.multiply(new BigDecimal("0.30")))
                .percentage(new BigDecimal("30"))
                .sequenceOrder(1)
                .status(PaymentMilestone.MilestoneStatus.PENDING)
                .build();
        milestoneRepository.save(m1);

        PaymentMilestone m2 = PaymentMilestone.builder()
                .escrowPayment(escrow)
                .milestoneType(PaymentMilestone.MilestoneType.SHIPMENT_DISPATCHED)
                .name("Shipment Dispatched")
                .description("Payment released when goods are shipped")
                .amount(totalAmount.multiply(new BigDecimal("0.40")))
                .percentage(new BigDecimal("40"))
                .sequenceOrder(2)
                .status(PaymentMilestone.MilestoneStatus.PENDING)
                .build();
        milestoneRepository.save(m2);

        PaymentMilestone m3 = PaymentMilestone.builder()
                .escrowPayment(escrow)
                .milestoneType(PaymentMilestone.MilestoneType.DELIVERY_CONFIRMED)
                .name("Delivery Confirmed")
                .description("Final payment released when delivery is confirmed")
                .amount(totalAmount.multiply(new BigDecimal("0.30")))
                .percentage(new BigDecimal("30"))
                .sequenceOrder(3)
                .status(PaymentMilestone.MilestoneStatus.PENDING)
                .build();
        milestoneRepository.save(m3);

        escrow.getMilestones().add(m1);
        escrow.getMilestones().add(m2);
        escrow.getMilestones().add(m3);
    }

    @Transactional
    public void approveMilestoneRelease(Long milestoneId, User approver, String comments) {
        if (approver.getRole() != Role.ADMIN) {
            throw new BadRequestException("Only Admins can approve high-value releases");
        }

        PaymentMilestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new ResourceNotFoundException("Milestone", "id", milestoneId));

        if (escrowApprovalRepository.existsByMilestoneIdAndApproverId(milestoneId, approver.getId())) {
            throw new BadRequestException("You have already approved this milestone");
        }

        EscrowApproval approval = EscrowApproval.builder()
                .escrow(milestone.getEscrowPayment())
                .milestone(milestone)
                .approver(approver)
                .action(EscrowApproval.ApprovalAction.APPROVE)
                .comments(comments)
                .build();

        escrowApprovalRepository.save(approval);
    }

    public EscrowDTO.EscrowPaymentDTO mapToDTO(EscrowPayment escrow) {
        return EscrowDTO.EscrowPaymentDTO.builder()
                .id(escrow.getId())
                .rfqId(escrow.getRfq() != null ? escrow.getRfq().getId() : null)
                .shipmentId(escrow.getShipment() != null ? escrow.getShipment().getId() : null)
                .payerId(escrow.getPayer().getId())
                .payerName(escrow.getPayer().getName())
                .payeeId(escrow.getPayee().getId())
                .payeeName(escrow.getPayee().getName())
                .totalAmount(escrow.getTotalAmount())
                .releasedAmount(escrow.getReleasedAmount())
                .heldAmount(escrow.getHeldAmount())
                .platformFee(escrow.getPlatformFee())
                .platformFeePercent(escrow.getPlatformFeePercent())
                .currency(escrow.getCurrency())
                .status(escrow.getStatus())
                .stripePaymentIntentId(escrow.getStripePaymentIntentId())
                .stripeTransferGroup(escrow.getStripeTransferGroup())
                .milestones(escrow.getMilestones().stream().map(this::mapToMilestoneDTO).collect(Collectors.toList()))
                .createdAt(escrow.getCreatedAt())
                .updatedAt(escrow.getUpdatedAt())
                .fundedAt(escrow.getFundedAt())
                .build();
    }

    private EscrowDTO.MilestoneDTO mapToMilestoneDTO(PaymentMilestone milestone) {
        return EscrowDTO.MilestoneDTO.builder()
                .id(milestone.getId())
                .escrowPaymentId(milestone.getEscrowPayment().getId())
                .milestoneType(milestone.getMilestoneType())
                .name(milestone.getName())
                .description(milestone.getDescription())
                .amount(milestone.getAmount())
                .percentage(milestone.getPercentage())
                .sequenceOrder(milestone.getSequenceOrder())
                .status(milestone.getStatus())
                .completedAt(milestone.getCompletedAt())
                .completedByName(milestone.getCompletedBy() != null ? milestone.getCompletedBy().getName() : null)
                .releasedAt(milestone.getReleasedAt())
                .releasedByName(milestone.getReleasedBy() != null ? milestone.getReleasedBy().getName() : null)
                .notes(milestone.getNotes())
                .stripeTransferId(milestone.getStripeTransferId())
                .stripeTransferStatus(milestone.getStripeTransferStatus())
                .createdAt(milestone.getCreatedAt())
                .build();
    }
}

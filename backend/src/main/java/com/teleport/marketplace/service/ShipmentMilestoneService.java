package com.teleport.marketplace.service;

import com.teleport.marketplace.entity.*;
import com.teleport.marketplace.entity.DualControlApproval.ApprovalStatus;
import com.teleport.marketplace.entity.DualControlApproval.OperationType;
import com.teleport.marketplace.entity.ShipmentMilestone.MilestoneStatus;
import com.teleport.marketplace.entity.ShipmentMilestone.MilestoneType;
import com.teleport.marketplace.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Shipment Milestone Service
 * 
 * Manages shipment progress tracking and escrow release control.
 * Implements ICC Incoterms 2020 milestone tracking.
 * 
 * Escrow Control Rules:
 * - Partial release only after milestone proof verification
 * - Admin override requires dual control approval
 * - Full audit trail for all escrow operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ShipmentMilestoneService {

    private final ShipmentMilestoneRepository milestoneRepository;
    private final ShipmentRepository shipmentRepository;
    private final OrderRepository orderRepository;
    private final DualControlApprovalRepository dualControlRepository;
    private final AuditLogService auditLogService;

    // Default escrow release percentages per milestone
    private static final Map<MilestoneType, BigDecimal> DEFAULT_RELEASE_PERCENTAGES = Map.of(
            MilestoneType.GOODS_READY, new BigDecimal("20.00"),
            MilestoneType.SHIPPED, new BigDecimal("30.00"),
            MilestoneType.CUSTOMS_CLEARED, new BigDecimal("20.00"),
            MilestoneType.DELIVERED, new BigDecimal("20.00"),
            MilestoneType.ACCEPTED_BY_BUYER, new BigDecimal("10.00"));

    // Milestones that trigger escrow release
    private static final Set<MilestoneType> ESCROW_RELEASE_MILESTONES = Set.of(
            MilestoneType.GOODS_READY,
            MilestoneType.SHIPPED,
            MilestoneType.CUSTOMS_CLEARED,
            MilestoneType.DELIVERED,
            MilestoneType.ACCEPTED_BY_BUYER);

    // ============================================================
    // MILESTONE INITIALIZATION
    // ============================================================

    /**
     * Initialize milestones for a shipment.
     */
    @Transactional
    public List<ShipmentMilestone> initializeMilestones(Shipment shipment, Order order) {
        List<ShipmentMilestone> milestones = new ArrayList<>();

        for (MilestoneType type : MilestoneType.values()) {
            ShipmentMilestone milestone = ShipmentMilestone.builder()
                    .shipment(shipment)
                    .order(order)
                    .milestoneType(type)
                    .status(MilestoneStatus.PENDING)
                    .escrowReleasePercentage(DEFAULT_RELEASE_PERCENTAGES.getOrDefault(type, BigDecimal.ZERO))
                    .escrowReleased(false)
                    .build();

            // Set expected dates based on type
            setExpectedDate(milestone, order);

            milestones.add(milestoneRepository.save(milestone));
        }

        log.info("Initialized {} milestones for shipment: {}", milestones.size(), shipment.getId());
        return milestones;
    }

    private void setExpectedDate(ShipmentMilestone milestone, Order order) {
        LocalDate deliveryDate = order.getExpectedDeliveryDate();
        if (deliveryDate == null) {
            deliveryDate = LocalDate.now().plusDays(30); // Default 30 days
        }

        LocalDate expectedDate = switch (milestone.getMilestoneType()) {
            case ORDER_CONFIRMED -> LocalDate.now();
            case PAYMENT_RECEIVED -> LocalDate.now().plusDays(3);
            case PRODUCTION_STARTED -> LocalDate.now().plusDays(5);
            case GOODS_READY -> deliveryDate.minusDays(14);
            case INSPECTION_PASSED -> deliveryDate.minusDays(12);
            case SHIPPED -> deliveryDate.minusDays(10);
            case IN_TRANSIT -> deliveryDate.minusDays(7);
            case ARRIVED_AT_PORT -> deliveryDate.minusDays(5);
            case CUSTOMS_SUBMITTED -> deliveryDate.minusDays(4);
            case CUSTOMS_CLEARED -> deliveryDate.minusDays(2);
            case OUT_FOR_DELIVERY -> deliveryDate.minusDays(1);
            case DELIVERED -> deliveryDate;
            case ACCEPTED_BY_BUYER -> deliveryDate.plusDays(3);
        };

        milestone.setExpectedDate(expectedDate);
    }

    // ============================================================
    // MILESTONE COMPLETION
    // ============================================================

    /**
     * Complete a milestone with proof documentation.
     */
    @Transactional
    public ShipmentMilestone completeMilestone(
            Long milestoneId,
            OrderDocument proofDocument,
            String notes,
            User user) {

        ShipmentMilestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new IllegalArgumentException("Milestone not found"));

        // Validate proof if required
        if (milestone.getMilestoneType().requiresProof() && proofDocument == null) {
            throw new IllegalStateException("Proof document is required for this milestone");
        }

        milestone.complete(user, proofDocument, notes);
        ShipmentMilestone saved = milestoneRepository.save(milestone);

        // Audit log
        auditLogService.log(
                user,
                "SHIPMENT_MILESTONE_COMPLETED",
                "ShipmentMilestone",
                milestoneId,
                String.format("Milestone completed: %s", milestone.getMilestoneType()),
                null, null);

        log.info("Milestone completed: id={}, type={}, shipment={}",
                milestoneId, milestone.getMilestoneType(), milestone.getShipment().getId());

        return saved;
    }

    /**
     * Skip a milestone with reason.
     */
    @Transactional
    public ShipmentMilestone skipMilestone(Long milestoneId, String reason, User user) {
        ShipmentMilestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new IllegalArgumentException("Milestone not found"));

        milestone.skip(reason);
        ShipmentMilestone saved = milestoneRepository.save(milestone);

        auditLogService.log(
                user,
                "SHIPMENT_MILESTONE_SKIPPED",
                "ShipmentMilestone",
                milestoneId,
                String.format("Milestone skipped: %s. Reason: %s", milestone.getMilestoneType(), reason),
                null, null);

        log.info("Milestone skipped: id={}, type={}, reason={}",
                milestoneId, milestone.getMilestoneType(), reason);

        return saved;
    }

    // ============================================================
    // ESCROW RELEASE
    // ============================================================

    /**
     * Approve escrow release for a milestone.
     * For standard releases (non-override).
     */
    @Transactional
    public ShipmentMilestone approveEscrowRelease(Long milestoneId, User approver) {
        ShipmentMilestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new IllegalArgumentException("Milestone not found"));

        if (!ESCROW_RELEASE_MILESTONES.contains(milestone.getMilestoneType())) {
            throw new IllegalStateException("This milestone does not trigger escrow release");
        }

        if (milestone.getStatus() != MilestoneStatus.COMPLETED) {
            throw new IllegalStateException("Milestone must be completed before escrow release");
        }

        if (milestone.getEscrowReleased()) {
            throw new IllegalStateException("Escrow already released for this milestone");
        }

        milestone.approveEscrowRelease(approver, milestone.getEscrowReleasePercentage());
        ShipmentMilestone saved = milestoneRepository.save(milestone);

        auditLogService.log(
                approver,
                "ESCROW_MILESTONE_RELEASED",
                "ShipmentMilestone",
                milestoneId,
                String.format("Escrow released: %s%% for milestone %s",
                        milestone.getEscrowReleasePercentage(), milestone.getMilestoneType()),
                null, null);

        log.info("Escrow released: milestone={}, percentage={}",
                milestoneId, milestone.getEscrowReleasePercentage());

        return saved;
    }

    /**
     * Initiate admin override for escrow release.
     * Requires dual control approval.
     */
    @Transactional
    public DualControlApproval initiateEscrowOverride(
            Long milestoneId,
            BigDecimal overridePercentage,
            String reason,
            User firstApprover) {

        ShipmentMilestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new IllegalArgumentException("Milestone not found"));

        // Check if there's already a pending approval
        Optional<DualControlApproval> existing = dualControlRepository
                .findByReferenceTypeAndReferenceIdAndStatus(
                        "ShipmentMilestone", milestoneId, ApprovalStatus.PENDING_SECOND);

        if (existing.isPresent()) {
            throw new IllegalStateException("There is already a pending override approval");
        }

        DualControlApproval approval = DualControlApproval.initiate(
                OperationType.ESCROW_OVERRIDE_RELEASE,
                "ShipmentMilestone",
                milestoneId,
                firstApprover,
                String.format("Override release: %s%% for milestone %s. Reason: %s",
                        overridePercentage, milestone.getMilestoneType(), reason));

        DualControlApproval saved = dualControlRepository.save(approval);

        auditLogService.log(
                firstApprover,
                "ESCROW_OVERRIDE_INITIATED",
                "DualControlApproval",
                saved.getId(),
                String.format("Escrow override initiated for milestone %d: %s%%",
                        milestoneId, overridePercentage),
                null, null);

        log.info("Escrow override initiated: milestone={}, approver={}, percentage={}",
                milestoneId, firstApprover.getId(), overridePercentage);

        return saved;
    }

    /**
     * Complete dual control approval for escrow override.
     */
    @Transactional
    public ShipmentMilestone completeEscrowOverride(Long approvalId, User secondApprover, String notes) {
        DualControlApproval approval = dualControlRepository.findById(approvalId)
                .orElseThrow(() -> new IllegalArgumentException("Approval not found"));

        if (!approval.canSecondApprove(secondApprover)) {
            throw new IllegalStateException("Cannot approve: expired, or same approver");
        }

        approval.secondApprove(secondApprover, notes);
        dualControlRepository.save(approval);

        // Execute the escrow release
        ShipmentMilestone milestone = milestoneRepository.findById(approval.getReferenceId())
                .orElseThrow(() -> new IllegalStateException("Milestone not found"));

        // Parse the override percentage from approval notes
        BigDecimal percentage = parseOverridePercentage(approval.getFirstApprovalNotes());
        milestone.approveEscrowRelease(secondApprover, percentage);
        ShipmentMilestone saved = milestoneRepository.save(milestone);

        auditLogService.log(
                secondApprover,
                "ESCROW_OVERRIDE_COMPLETED",
                "ShipmentMilestone",
                milestone.getId(),
                String.format("Escrow override completed with dual control: %s%%", percentage),
                null, null);

        log.info("Escrow override completed: milestone={}, percentage={}, approvers=[{}, {}]",
                milestone.getId(), percentage, approval.getFirstApprover().getId(), secondApprover.getId());

        return saved;
    }

    private BigDecimal parseOverridePercentage(String notes) {
        // Extract percentage from notes like "Override release: 50.00% for
        // milestone..."
        try {
            int start = notes.indexOf(":") + 2;
            int end = notes.indexOf("%");
            return new BigDecimal(notes.substring(start, end).trim());
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    // ============================================================
    // PROGRESS QUERIES
    // ============================================================

    /**
     * Get milestone progress for a shipment.
     */
    public MilestoneProgress getMilestoneProgress(Long shipmentId) {
        List<ShipmentMilestone> milestones = milestoneRepository
                .findByShipmentIdOrderByMilestoneTypeAsc(shipmentId);

        long completed = milestones.stream()
                .filter(ShipmentMilestone::isComplete)
                .count();

        long total = milestones.size();

        BigDecimal escrowReleased = milestoneRepository.getTotalEscrowReleasedPercentage(shipmentId);
        if (escrowReleased == null) {
            escrowReleased = BigDecimal.ZERO;
        }

        MilestoneType currentMilestone = milestones.stream()
                .filter(m -> m.getStatus() == MilestoneStatus.PENDING ||
                        m.getStatus() == MilestoneStatus.IN_PROGRESS)
                .findFirst()
                .map(ShipmentMilestone::getMilestoneType)
                .orElse(null);

        return new MilestoneProgress(
                shipmentId,
                milestones,
                (int) completed,
                (int) total,
                escrowReleased,
                currentMilestone);
    }

    /**
     * Get next milestone requiring action.
     */
    public Optional<ShipmentMilestone> getNextPendingMilestone(Long shipmentId) {
        return milestoneRepository.findPendingMilestones(shipmentId).stream()
                .findFirst();
    }

    // ============================================================
    // INNER CLASSES
    // ============================================================

    public record MilestoneProgress(
            Long shipmentId,
            List<ShipmentMilestone> milestones,
            int completedCount,
            int totalCount,
            BigDecimal escrowReleasedPercent,
            MilestoneType currentMilestone) {
        public int getProgressPercent() {
            if (totalCount == 0)
                return 100;
            return (completedCount * 100) / totalCount;
        }

        public boolean isComplete() {
            return completedCount >= totalCount;
        }

        public BigDecimal getEscrowRemainingPercent() {
            return new BigDecimal("100.00").subtract(escrowReleasedPercent);
        }
    }
}

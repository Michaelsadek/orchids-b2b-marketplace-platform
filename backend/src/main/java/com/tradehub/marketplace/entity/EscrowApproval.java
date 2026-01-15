package com.tradehub.marketplace.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "escrow_approvals")
public class EscrowApproval {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "escrow_id", nullable = false)
    private EscrowPayment escrow;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "milestone_id")
    private PaymentMilestone milestone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approver_id", nullable = false)
    private User approver;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApprovalAction action;

    @Column(columnDefinition = "TEXT")
    private String comments;

    @CreationTimestamp
    private LocalDateTime createdAt;

    public enum ApprovalAction {
        APPROVE, REJECT
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EscrowPayment getEscrow() {
        return escrow;
    }

    public void setEscrow(EscrowPayment e) {
        this.escrow = e;
    }

    public PaymentMilestone getMilestone() {
        return milestone;
    }

    public void setMilestone(PaymentMilestone m) {
        this.milestone = m;
    }

    public User getApprover() {
        return approver;
    }

    public void setApprover(User u) {
        this.approver = u;
    }

    public ApprovalAction getAction() {
        return action;
    }

    public void setAction(ApprovalAction a) {
        this.action = a;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String c) {
        this.comments = c;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime t) {
        this.createdAt = t;
    }

    public static EscrowApprovalBuilder builder() {
        return new EscrowApprovalBuilder();
    }

    public static class EscrowApprovalBuilder {
        private EscrowApproval a = new EscrowApproval();

        public EscrowApprovalBuilder id(Long id) {
            a.id = id;
            return this;
        }

        public EscrowApprovalBuilder escrow(EscrowPayment e) {
            a.escrow = e;
            return this;
        }

        public EscrowApprovalBuilder milestone(PaymentMilestone m) {
            a.milestone = m;
            return this;
        }

        public EscrowApprovalBuilder approver(User u) {
            a.approver = u;
            return this;
        }

        public EscrowApprovalBuilder action(ApprovalAction ac) {
            a.action = ac;
            return this;
        }

        public EscrowApprovalBuilder comments(String c) {
            a.comments = c;
            return this;
        }

        public EscrowApproval build() {
            return a;
        }
    }
}

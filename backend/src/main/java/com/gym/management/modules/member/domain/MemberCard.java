package com.gym.management.modules.member.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "member_card")
public class MemberCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private MemberProfile member;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "card_type_id", nullable = false)
    private MembershipCardType cardType;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CardStatus status = CardStatus.ACTIVE;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected MemberCard() {
    }

    public MemberCard(MemberProfile member, MembershipCardType cardType, LocalDate startDate) {
        this.member = member;
        this.cardType = cardType;
        this.startDate = startDate;
        this.endDate = startDate.plusDays(cardType.getDurationDays());
    }

    public void markExpiredIfNeeded(LocalDate today) {
        if (status == CardStatus.ACTIVE && endDate.isBefore(today)) {
            status = CardStatus.EXPIRED;
        }
    }

    public void recharge(BigDecimal amount) {
        this.balance = this.balance.add(amount);
    }

    public void renew(int days, LocalDate today) {
        LocalDate base = endDate.isAfter(today) ? endDate : today;
        this.endDate = base.plusDays(days);
        this.status = CardStatus.ACTIVE;
    }

    public void changeStatus(CardStatus status) {
        if (status != CardStatus.ACTIVE && status != CardStatus.FROZEN && status != CardStatus.CANCELLED) {
            throw new IllegalArgumentException("不支持的会员卡状态");
        }
        this.status = status;
    }

    public Long getId() { return id; }
    public MemberProfile getMember() { return member; }
    public MembershipCardType getCardType() { return cardType; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public CardStatus getStatus() { return status; }
    public BigDecimal getBalance() { return balance; }
}

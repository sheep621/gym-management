package com.gym.management.modules.member.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "membership_card_type")
public class MembershipCardType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer durationDays;

    @Column(length = 255)
    private String description;

    @Column(nullable = false)
    private boolean active = true;

    protected MembershipCardType() {
    }

    public MembershipCardType(String name, BigDecimal price, Integer durationDays, String description) {
        this.name = name;
        this.price = price;
        this.durationDays = durationDays;
        this.description = description;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public Integer getDurationDays() { return durationDays; }
    public String getDescription() { return description; }
    public boolean isActive() { return active; }
}


package com.gym.management.modules.member.domain;

import com.gym.management.modules.user.domain.SystemUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "member_profile")
public class MemberProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private SystemUser user;

    @Column(length = 50)
    private String realName;

    @Column(length = 20)
    private String phone;

    @Column(length = 200)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Gender gender = Gender.UNKNOWN;

    private LocalDate birthday;
    private BigDecimal height;
    private BigDecimal weight;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    protected MemberProfile() {
    }

    public MemberProfile(SystemUser user) {
        this.user = user;
    }

    public MemberProfile(SystemUser user, String realName, String phone, String address) {
        this.user = user;
        this.realName = realName;
        this.phone = phone;
        this.address = address;
    }

    public void update(String realName, String phone, String address, Gender gender, LocalDate birthday,
                       BigDecimal height, BigDecimal weight) {
        this.realName = realName;
        this.phone = phone;
        this.address = address;
        this.gender = gender == null ? Gender.UNKNOWN : gender;
        this.birthday = birthday;
        this.height = height;
        this.weight = weight;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public SystemUser getUser() { return user; }
    public String getRealName() { return realName; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public Gender getGender() { return gender; }
    public LocalDate getBirthday() { return birthday; }
    public BigDecimal getHeight() { return height; }
    public BigDecimal getWeight() { return weight; }
}

package com.gym.management.modules.coach.domain;

import com.gym.management.modules.user.domain.SystemUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "coach_profile")
public class CoachProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private SystemUser user;

    @Column(nullable = false, length = 50)
    private String realName;

    @Column(length = 20)
    private String phone;

    @Column(length = 100)
    private String specialty;

    @Column(length = 500)
    private String bio;

    protected CoachProfile() {
    }

    public CoachProfile(SystemUser user, String realName, String phone, String specialty, String bio) {
        this.user = user;
        this.realName = realName;
        this.phone = phone;
        this.specialty = specialty;
        this.bio = bio;
    }

    public Long getId() { return id; }
    public SystemUser getUser() { return user; }
    public String getRealName() { return realName; }
    public String getPhone() { return phone; }
    public String getSpecialty() { return specialty; }
    public String getBio() { return bio; }
}


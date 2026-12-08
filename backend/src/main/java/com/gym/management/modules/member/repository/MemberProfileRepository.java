package com.gym.management.modules.member.repository;

import com.gym.management.modules.member.domain.MemberProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberProfileRepository extends JpaRepository<MemberProfile, Long> {
    Optional<MemberProfile> findByUserUsername(String username);
    boolean existsByPhone(String phone);
    boolean existsByPhoneAndUserUsernameNot(String phone, String username);
}

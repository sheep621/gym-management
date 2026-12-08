package com.gym.management.modules.member.repository;

import com.gym.management.modules.member.domain.MembershipCardType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MembershipCardTypeRepository extends JpaRepository<MembershipCardType, Long> {
    boolean existsByName(String name);
    List<MembershipCardType> findByActiveTrueOrderByIdDesc();
}


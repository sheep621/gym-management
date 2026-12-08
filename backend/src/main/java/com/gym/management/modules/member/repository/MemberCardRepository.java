package com.gym.management.modules.member.repository;

import com.gym.management.modules.member.domain.MemberCard;
import com.gym.management.modules.member.domain.CardStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MemberCardRepository extends JpaRepository<MemberCard, Long> {
    List<MemberCard> findByMemberIdOrderByEndDateDesc(Long memberId);
    long countByStatus(CardStatus status);
}

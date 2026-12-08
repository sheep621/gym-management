package com.gym.management.modules.member.service;

import com.gym.management.common.exception.BusinessException;
import com.gym.management.modules.member.domain.MemberCard;
import com.gym.management.modules.member.domain.MemberProfile;
import com.gym.management.modules.member.dto.MemberCardResponse;
import com.gym.management.modules.member.repository.MemberCardRepository;
import com.gym.management.modules.member.repository.MemberProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class MemberCardService {

    private final MemberProfileRepository profileRepository;
    private final MemberCardRepository cardRepository;

    public MemberCardService(MemberProfileRepository profileRepository, MemberCardRepository cardRepository) {
        this.profileRepository = profileRepository;
        this.cardRepository = cardRepository;
    }

    @Transactional
    public List<MemberCardResponse> getMyCards(String username) {
        MemberProfile profile = profileRepository.findByUserUsername(username)
                .orElseThrow(() -> new BusinessException("会员档案不存在"));
        return cardRepository.findByMemberIdOrderByEndDateDesc(profile.getId()).stream()
                .map(card -> {
                card.markExpiredIfNeeded(LocalDate.now());
                return toResponse(card);
                }).toList();
    }

    private MemberCardResponse toResponse(MemberCard card) {
        return new MemberCardResponse(card.getId(), card.getCardType().getId(), card.getCardType().getName(),
                card.getCardType().getPrice(), card.getStartDate(), card.getEndDate(), card.getStatus(),
                card.getBalance());
    }
}

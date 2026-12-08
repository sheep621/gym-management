package com.gym.management.modules.member.service;

import com.gym.management.common.exception.BusinessException;
import com.gym.management.modules.member.domain.MemberCard;
import com.gym.management.modules.member.domain.MemberProfile;
import com.gym.management.modules.member.dto.AdminMemberResponse;
import com.gym.management.modules.member.dto.MemberCardResponse;
import com.gym.management.modules.member.repository.MemberCardRepository;
import com.gym.management.modules.member.repository.MemberProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AdminMemberService {

    private final MemberProfileRepository profileRepository;
    private final MemberCardRepository cardRepository;

    public AdminMemberService(MemberProfileRepository profileRepository, MemberCardRepository cardRepository) {
        this.profileRepository = profileRepository;
        this.cardRepository = cardRepository;
    }

    @Transactional
    public List<AdminMemberResponse> list() {
        return profileRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public AdminMemberResponse detail(String username) {
        MemberProfile profile = profileRepository.findByUserUsername(username)
                .orElseThrow(() -> new BusinessException("会员档案不存在"));
        return toResponse(profile);
    }

    private AdminMemberResponse toResponse(MemberProfile profile) {
        List<MemberCardResponse> cards = cardRepository.findByMemberIdOrderByEndDateDesc(profile.getId()).stream()
                .map(this::toCardResponse).toList();
        return new AdminMemberResponse(profile.getId(), profile.getUser().getUsername(), profile.getRealName(),
                profile.getPhone(), profile.getAddress(), profile.getGender(), profile.getBirthday(),
                profile.getHeight(), profile.getWeight(), cards);
    }

    private MemberCardResponse toCardResponse(MemberCard card) {
        card.markExpiredIfNeeded(LocalDate.now());
        return new MemberCardResponse(card.getId(), card.getCardType().getId(), card.getCardType().getName(),
                card.getCardType().getPrice(), card.getStartDate(), card.getEndDate(), card.getStatus(),
                card.getBalance());
    }
}

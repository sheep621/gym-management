package com.gym.management.modules.member.service;

import com.gym.management.common.exception.BusinessException;
import com.gym.management.modules.member.domain.MemberCard;
import com.gym.management.modules.member.domain.MemberProfile;
import com.gym.management.modules.member.domain.MembershipCardType;
import com.gym.management.modules.member.dto.CardTypeRequest;
import com.gym.management.modules.member.dto.CardTypeResponse;
import com.gym.management.modules.member.dto.CardRechargeRequest;
import com.gym.management.modules.member.dto.CardRenewRequest;
import com.gym.management.modules.member.dto.CardStatusRequest;
import com.gym.management.modules.member.dto.IssueCardRequest;
import com.gym.management.modules.member.dto.MemberCardResponse;
import com.gym.management.modules.member.repository.MemberCardRepository;
import com.gym.management.modules.member.repository.MemberProfileRepository;
import com.gym.management.modules.member.repository.MembershipCardTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class MembershipCardAdminService {

    private final MembershipCardTypeRepository typeRepository;
    private final MemberProfileRepository profileRepository;
    private final MemberCardRepository cardRepository;

    public MembershipCardAdminService(MembershipCardTypeRepository typeRepository,
                                      MemberProfileRepository profileRepository,
                                      MemberCardRepository cardRepository) {
        this.typeRepository = typeRepository;
        this.profileRepository = profileRepository;
        this.cardRepository = cardRepository;
    }

    @Transactional
    public CardTypeResponse createType(CardTypeRequest request) {
        if (typeRepository.existsByName(request.name())) {
            throw new BusinessException("会员卡名称已存在");
        }
        MembershipCardType type = typeRepository.save(new MembershipCardType(request.name(), request.price(),
                request.durationDays(), request.description()));
        return toTypeResponse(type);
    }

    @Transactional(readOnly = true)
    public List<CardTypeResponse> listTypes() {
        return typeRepository.findByActiveTrueOrderByIdDesc().stream().map(this::toTypeResponse).toList();
    }

    @Transactional
    public MemberCardResponse issueCard(String username, IssueCardRequest request) {
        MemberProfile profile = profileRepository.findByUserUsername(username)
                .orElseThrow(() -> new BusinessException("会员档案不存在"));
        MembershipCardType type = typeRepository.findById(request.cardTypeId())
                .filter(MembershipCardType::isActive)
                .orElseThrow(() -> new BusinessException("会员卡类型不存在或已停用"));
        MemberCard card = cardRepository.save(new MemberCard(profile, type, LocalDate.now()));
        return new MemberCardResponse(card.getId(), type.getId(), type.getName(), type.getPrice(),
                card.getStartDate(), card.getEndDate(), card.getStatus(), card.getBalance());
    }

    @Transactional
    public MemberCardResponse recharge(String username, Long cardId, CardRechargeRequest request) {
        MemberCard card = getOwnedCard(username, cardId);
        if (card.getStatus() == com.gym.management.modules.member.domain.CardStatus.CANCELLED) {
            throw new BusinessException("已注销的会员卡不能充值");
        }
        card.recharge(request.amount());
        return toCardResponse(card);
    }

    @Transactional
    public MemberCardResponse renew(String username, Long cardId, CardRenewRequest request) {
        MemberCard card = getOwnedCard(username, cardId);
        if (card.getStatus() == com.gym.management.modules.member.domain.CardStatus.CANCELLED) {
            throw new BusinessException("已注销的会员卡不能续费");
        }
        card.renew(request.days(), LocalDate.now());
        return toCardResponse(card);
    }

    @Transactional
    public MemberCardResponse changeStatus(String username, Long cardId, CardStatusRequest request) {
        MemberCard card = getOwnedCard(username, cardId);
        try {
            card.changeStatus(request.status());
        } catch (IllegalArgumentException exception) {
            throw new BusinessException(exception.getMessage());
        }
        return toCardResponse(card);
    }

    private MemberCard getOwnedCard(String username, Long cardId) {
        MemberCard card = cardRepository.findById(cardId)
                .orElseThrow(() -> new BusinessException("会员卡不存在"));
        if (!card.getMember().getUser().getUsername().equals(username)) {
            throw new BusinessException("会员卡与会员不匹配");
        }
        return card;
    }

    private MemberCardResponse toCardResponse(MemberCard card) {
        return new MemberCardResponse(card.getId(), card.getCardType().getId(), card.getCardType().getName(),
                card.getCardType().getPrice(), card.getStartDate(), card.getEndDate(), card.getStatus(),
                card.getBalance());
    }

    private CardTypeResponse toTypeResponse(MembershipCardType type) {
        return new CardTypeResponse(type.getId(), type.getName(), type.getPrice(), type.getDurationDays(),
                type.getDescription(), type.isActive());
    }
}

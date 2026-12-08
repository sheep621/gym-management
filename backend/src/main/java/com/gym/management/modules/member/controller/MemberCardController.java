package com.gym.management.modules.member.controller;

import com.gym.management.common.api.ApiResponse;
import com.gym.management.modules.member.dto.MemberCardResponse;
import com.gym.management.modules.member.service.MemberCardService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/member/cards")
public class MemberCardController {

    private final MemberCardService cardService;

    public MemberCardController(MemberCardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping
    public ApiResponse<List<MemberCardResponse>> getMyCards(Authentication authentication) {
        return ApiResponse.success(cardService.getMyCards(authentication.getName()));
    }
}


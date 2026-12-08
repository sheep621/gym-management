package com.gym.management.modules.member.controller;

import com.gym.management.common.api.ApiResponse;
import com.gym.management.modules.member.dto.CardTypeRequest;
import com.gym.management.modules.member.dto.CardTypeResponse;
import com.gym.management.modules.member.dto.IssueCardRequest;
import com.gym.management.modules.member.dto.MemberCardResponse;
import com.gym.management.modules.member.service.MembershipCardAdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/membership")
public class MembershipCardAdminController {

    private final MembershipCardAdminService cardAdminService;

    public MembershipCardAdminController(MembershipCardAdminService cardAdminService) {
        this.cardAdminService = cardAdminService;
    }

    @PostMapping("/types")
    public ApiResponse<CardTypeResponse> createType(@Valid @RequestBody CardTypeRequest request) {
        return ApiResponse.success("会员卡类型创建成功", cardAdminService.createType(request));
    }

    @GetMapping("/types")
    public ApiResponse<List<CardTypeResponse>> listTypes() {
        return ApiResponse.success(cardAdminService.listTypes());
    }

    @PostMapping("/members/{username}/cards")
    public ApiResponse<MemberCardResponse> issueCard(@PathVariable String username,
                                                     @Valid @RequestBody IssueCardRequest request) {
        return ApiResponse.success("会员卡办理成功", cardAdminService.issueCard(username, request));
    }
}


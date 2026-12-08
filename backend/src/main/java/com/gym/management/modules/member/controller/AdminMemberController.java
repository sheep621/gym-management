package com.gym.management.modules.member.controller;

import com.gym.management.common.api.ApiResponse;
import com.gym.management.modules.member.dto.AdminMemberResponse;
import com.gym.management.modules.member.dto.CardTypeRequest;
import com.gym.management.modules.member.dto.CardTypeResponse;
import com.gym.management.modules.member.dto.CardRechargeRequest;
import com.gym.management.modules.member.dto.CardRenewRequest;
import com.gym.management.modules.member.dto.CardStatusRequest;
import com.gym.management.modules.member.dto.IssueCardRequest;
import com.gym.management.modules.member.dto.MemberCardResponse;
import com.gym.management.modules.member.service.AdminMemberService;
import com.gym.management.modules.member.service.MembershipCardAdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/members")
public class AdminMemberController {

    private final AdminMemberService memberService;
    private final MembershipCardAdminService cardService;

    public AdminMemberController(AdminMemberService memberService, MembershipCardAdminService cardService) {
        this.memberService = memberService;
        this.cardService = cardService;
    }

    @GetMapping
    public ApiResponse<List<AdminMemberResponse>> list() {
        return ApiResponse.success(memberService.list());
    }

    @GetMapping("/{username}")
    public ApiResponse<AdminMemberResponse> detail(@PathVariable String username) {
        return ApiResponse.success(memberService.detail(username));
    }

    @PostMapping("/{username}/cards")
    public ApiResponse<MemberCardResponse> issueCard(@PathVariable String username,
                                                     @Valid @RequestBody IssueCardRequest request) {
        return ApiResponse.success("会员卡办理成功", cardService.issueCard(username, request));
    }

    @PostMapping("/{username}/cards/{cardId}/recharge")
    public ApiResponse<MemberCardResponse> recharge(@PathVariable String username, @PathVariable Long cardId,
                                                     @Valid @RequestBody CardRechargeRequest request) {
        return ApiResponse.success("会员卡充值成功", cardService.recharge(username, cardId, request));
    }

    @PostMapping("/{username}/cards/{cardId}/renew")
    public ApiResponse<MemberCardResponse> renew(@PathVariable String username, @PathVariable Long cardId,
                                                  @Valid @RequestBody CardRenewRequest request) {
        return ApiResponse.success("会员卡续费成功", cardService.renew(username, cardId, request));
    }

    @PatchMapping("/{username}/cards/{cardId}/status")
    public ApiResponse<MemberCardResponse> changeStatus(@PathVariable String username, @PathVariable Long cardId,
                                                         @Valid @RequestBody CardStatusRequest request) {
        return ApiResponse.success("会员卡状态更新成功", cardService.changeStatus(username, cardId, request));
    }

    @GetMapping("/card-types")
    public ApiResponse<List<CardTypeResponse>> cardTypes() {
        return ApiResponse.success(cardService.listTypes());
    }

    @PostMapping("/card-types")
    public ApiResponse<CardTypeResponse> createCardType(@Valid @RequestBody CardTypeRequest request) {
        return ApiResponse.success("会员卡类型创建成功", cardService.createType(request));
    }
}

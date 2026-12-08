package com.gym.management.modules.member.controller;

import com.gym.management.common.api.ApiResponse;
import com.gym.management.modules.member.dto.MemberProfileResponse;
import com.gym.management.modules.member.dto.UpdateMemberProfileRequest;
import com.gym.management.modules.member.service.MemberProfileService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/member/profile")
public class MemberProfileController {

    private final MemberProfileService profileService;

    public MemberProfileController(MemberProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ApiResponse<MemberProfileResponse> getProfile(Authentication authentication) {
        return ApiResponse.success(profileService.getProfile(authentication.getName()));
    }

    @PutMapping
    public ApiResponse<MemberProfileResponse> updateProfile(Authentication authentication,
                                                            @Valid @RequestBody UpdateMemberProfileRequest request) {
        return ApiResponse.success("档案更新成功", profileService.updateProfile(authentication.getName(), request));
    }
}


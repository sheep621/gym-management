package com.gym.management.modules.feedback.controller;

import com.gym.management.common.api.ApiResponse;
import com.gym.management.modules.feedback.dto.FeedbackCreateRequest;
import com.gym.management.modules.feedback.dto.FeedbackReplyRequest;
import com.gym.management.modules.feedback.dto.TeachingFeedbackResponse;
import com.gym.management.modules.feedback.service.TeachingFeedbackService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TeachingFeedbackController {

    private final TeachingFeedbackService feedbackService;

    public TeachingFeedbackController(TeachingFeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping("/api/member/bookings/{bookingId}/feedback")
    public ApiResponse<TeachingFeedbackResponse> create(Authentication authentication,
                                                        @PathVariable Long bookingId,
                                                        @Valid @RequestBody FeedbackCreateRequest request) {
        return ApiResponse.success("评价提交成功", feedbackService.create(authentication.getName(), bookingId, request));
    }

    @GetMapping("/api/member/teaching-feedback")
    public ApiResponse<List<TeachingFeedbackResponse>> memberList(Authentication authentication) {
        return ApiResponse.success(feedbackService.memberFeedback(authentication.getName()));
    }

    @GetMapping("/api/coach/teaching-feedback")
    public ApiResponse<List<TeachingFeedbackResponse>> coachList(Authentication authentication) {
        return ApiResponse.success(feedbackService.coachFeedback(authentication.getName(), isAdmin(authentication)));
    }

    @PatchMapping("/api/coach/teaching-feedback/{feedbackId}/reply")
    public ApiResponse<TeachingFeedbackResponse> reply(Authentication authentication,
                                                       @PathVariable Long feedbackId,
                                                       @Valid @RequestBody FeedbackReplyRequest request) {
        return ApiResponse.success("教学反馈回复成功",
                feedbackService.reply(authentication.getName(), feedbackId, request, isAdmin(authentication)));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }
}

package com.gym.management.modules.member.service;

import com.gym.management.common.exception.BusinessException;
import com.gym.management.modules.member.domain.MemberProfile;
import com.gym.management.modules.member.dto.MemberProfileResponse;
import com.gym.management.modules.member.dto.UpdateMemberProfileRequest;
import com.gym.management.modules.member.repository.MemberProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberProfileService {

    private final MemberProfileRepository profileRepository;

    public MemberProfileService(MemberProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional(readOnly = true)
    public MemberProfileResponse getProfile(String username) {
        return toResponse(findProfile(username));
    }

    @Transactional
    public MemberProfileResponse updateProfile(String username, UpdateMemberProfileRequest request) {
        MemberProfile profile = findProfile(username);
        if (request.phone() != null && profileRepository.existsByPhoneAndUserUsernameNot(request.phone(), username)) {
            throw new BusinessException("手机号已被其他会员使用");
        }
        profile.update(request.realName(), request.phone(), request.address(), request.gender(), request.birthday(),
                request.height(), request.weight());
        return toResponse(profileRepository.save(profile));
    }

    private MemberProfile findProfile(String username) {
        return profileRepository.findByUserUsername(username)
                .orElseThrow(() -> new BusinessException("会员档案不存在"));
    }

    private MemberProfileResponse toResponse(MemberProfile profile) {
        return new MemberProfileResponse(profile.getUser().getId(), profile.getUser().getUsername(),
                profile.getRealName(), profile.getPhone(), profile.getAddress(), profile.getGender(), profile.getBirthday(),
                profile.getHeight(), profile.getWeight());
    }
}

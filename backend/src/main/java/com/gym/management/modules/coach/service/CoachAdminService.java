package com.gym.management.modules.coach.service;

import com.gym.management.common.exception.BusinessException;
import com.gym.management.modules.coach.domain.CoachProfile;
import com.gym.management.modules.coach.dto.CoachResponse;
import com.gym.management.modules.coach.dto.CreateCoachRequest;
import com.gym.management.modules.coach.repository.CoachProfileRepository;
import com.gym.management.modules.user.domain.SystemUser;
import com.gym.management.modules.user.domain.UserRole;
import com.gym.management.modules.user.repository.SystemUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CoachAdminService {

    private final SystemUserRepository userRepository;
    private final CoachProfileRepository coachRepository;
    private final PasswordEncoder passwordEncoder;

    public CoachAdminService(SystemUserRepository userRepository, CoachProfileRepository coachRepository,
                             PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.coachRepository = coachRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CoachResponse create(CreateCoachRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new BusinessException("教练账号已存在");
        }
        SystemUser user = userRepository.save(new SystemUser(request.username(),
                passwordEncoder.encode(request.password()), UserRole.COACH));
        CoachProfile coach = coachRepository.save(new CoachProfile(user, request.realName(), request.phone(),
                request.specialty(), request.bio()));
        return toResponse(coach);
    }

    @Transactional(readOnly = true)
    public List<CoachResponse> list() {
        return coachRepository.findAllByOrderByIdAsc().stream().map(this::toResponse).toList();
    }

    private CoachResponse toResponse(CoachProfile coach) {
        return new CoachResponse(coach.getUser().getId(), coach.getUser().getUsername(), coach.getRealName(),
                coach.getPhone(), coach.getSpecialty(), coach.getBio());
    }
}

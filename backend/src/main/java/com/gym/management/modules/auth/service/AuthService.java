package com.gym.management.modules.auth.service;

import com.gym.management.common.exception.BusinessException;
import com.gym.management.modules.auth.dto.AuthResponse;
import com.gym.management.modules.auth.dto.LoginRequest;
import com.gym.management.modules.auth.dto.RegisterRequest;
import com.gym.management.modules.auth.dto.UserResponse;
import com.gym.management.modules.user.domain.SystemUser;
import com.gym.management.modules.user.domain.UserRole;
import com.gym.management.modules.user.repository.SystemUserRepository;
import com.gym.management.modules.member.domain.MemberProfile;
import com.gym.management.modules.member.repository.MemberProfileRepository;
import com.gym.management.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final SystemUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final MemberProfileRepository memberProfileRepository;

    public AuthService(SystemUserRepository userRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService,
                       MemberProfileRepository memberProfileRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.memberProfileRepository = memberProfileRepository;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new BusinessException("用户名已存在");
        }
        if (memberProfileRepository.existsByPhone(request.phone())) {
            throw new BusinessException("手机号已注册");
        }
        SystemUser user = new SystemUser(
                request.username(),
                passwordEncoder.encode(request.password()),
                UserRole.MEMBER
        );
        SystemUser saved = userRepository.save(user);
        memberProfileRepository.save(new MemberProfile(saved, request.realName().trim(), request.phone(),
                request.address().trim()));
        return new UserResponse(saved.getId(), saved.getUsername(), saved.getRole().name());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password())
        );
        SystemUser user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BusinessException("用户名或密码错误"));
        return new AuthResponse(
                user.getId(), user.getUsername(), user.getRole().name(),
                jwtService.generateToken(user), "Bearer"
        );
    }
}

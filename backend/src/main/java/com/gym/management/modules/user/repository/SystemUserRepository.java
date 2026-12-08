package com.gym.management.modules.user.repository;

import com.gym.management.modules.user.domain.SystemUser;
import com.gym.management.modules.user.domain.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SystemUserRepository extends JpaRepository<SystemUser, Long> {
    Optional<SystemUser> findByUsername(String username);
    boolean existsByUsername(String username);
    long countByRole(UserRole role);
    List<SystemUser> findByRoleAndCreatedAtAfter(UserRole role, LocalDateTime after);
}

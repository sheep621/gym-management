package com.gym.management.modules.coach.repository;

import com.gym.management.modules.coach.domain.CoachProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface CoachProfileRepository extends JpaRepository<CoachProfile, Long> {
    Optional<CoachProfile> findByUserUsername(String username);
    List<CoachProfile> findAllByOrderByIdAsc();
}

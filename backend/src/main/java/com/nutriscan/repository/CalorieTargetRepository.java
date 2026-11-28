package com.nutriscan.repository;

import com.nutriscan.model.CalorieTarget;
import com.nutriscan.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CalorieTargetRepository extends JpaRepository<CalorieTarget, Long> {

    Optional<CalorieTarget> findByUser(User user);

    Optional<CalorieTarget> findByUserId(Long userId);
}

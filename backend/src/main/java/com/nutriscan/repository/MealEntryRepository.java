package com.nutriscan.repository;

import com.nutriscan.model.MealEntry;
import com.nutriscan.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MealEntryRepository extends JpaRepository<MealEntry, Long> {

    List<MealEntry> findByUserAndEntryDateOrderByCreatedAtAsc(User user, LocalDate entryDate);

    Optional<MealEntry> findByIdAndUser(Long id, User user);

    void deleteByIdAndUser(Long id, User user);
}

package com.argano.productivityPulseApi.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.argano.productivityPulseApi.model.Meditation;

@Repository
public interface MeditationRepository extends JpaRepository<Meditation, Integer> {
    Page<Meditation> findByPomodoroId(Integer pomodoroId, Pageable pageable);
}

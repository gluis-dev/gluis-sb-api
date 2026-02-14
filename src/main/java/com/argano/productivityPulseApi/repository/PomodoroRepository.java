package com.argano.productivityPulseApi.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.argano.productivityPulseApi.model.Pomodoro;

@Repository
public interface PomodoroRepository extends JpaRepository<Pomodoro, Integer> {
    Page<Pomodoro> findByTaskId(Integer taskId, Pageable pageable);
}

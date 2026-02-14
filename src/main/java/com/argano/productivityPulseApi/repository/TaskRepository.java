package com.argano.productivityPulseApi.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.argano.productivityPulseApi.model.Task;
import com.argano.productivityPulseApi.model.User;

@Repository
public interface TaskRepository extends JpaRepository<Task, Integer> {
    Page<Task> findByUserId(User user, Pageable pageable);
}

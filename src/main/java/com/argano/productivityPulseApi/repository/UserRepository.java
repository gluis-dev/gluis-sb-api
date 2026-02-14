package com.argano.productivityPulseApi.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.argano.productivityPulseApi.model.User;

public interface UserRepository extends JpaRepository<User, Integer> {
    Page<User> findByNameContaining(String name, Pageable pageable);
}

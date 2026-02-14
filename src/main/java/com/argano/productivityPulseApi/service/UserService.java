package com.argano.productivityPulseApi.service;

import org.springframework.data.domain.Page;

import com.argano.productivityPulseApi.model.User;

public interface UserService {
    User createUser(User user);

    Page<User> getAllUsers(Integer page, Integer pageSize, String name);

    User getUserById(Integer id);

    User updateUserById(User userUpdates);

    void deleteUser(Integer userId);

    boolean isValidEmail (String email);
}

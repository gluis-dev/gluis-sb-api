package com.argano.productivityPulseApi.service;

import org.springframework.data.domain.Page;

import com.argano.productivityPulseApi.model.Task;

public interface TaskService {
    Task createTask(Task task);

    Page<Task> getAllTasks(Integer page, Integer pageSize, Integer userId);

    Task getTaskById(Integer id);

    Task updateTaskById(Integer id, Task taskUpdates);

    void deleteTask(Integer id);
}

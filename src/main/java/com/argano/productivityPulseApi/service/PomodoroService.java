package com.argano.productivityPulseApi.service;

import org.springframework.data.domain.Page;

import com.argano.productivityPulseApi.model.Pomodoro;

public interface PomodoroService {

    Pomodoro createPomodoro(Pomodoro pomodoro);

    Page<Pomodoro> getAllPomodoros(Integer page, Integer pageSize, Integer taskId);

    Pomodoro getPomodoroById(Integer id);

    Pomodoro updatePomodoro(Integer id, Pomodoro pomodoroDetails);

    void deletePomodoro(Integer id);

}

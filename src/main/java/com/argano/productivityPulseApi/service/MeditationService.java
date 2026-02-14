package com.argano.productivityPulseApi.service;

import org.springframework.data.domain.Page;
import com.argano.productivityPulseApi.model.Meditation;

public interface MeditationService {
    Meditation createMeditation(Meditation meditation);

    Page<Meditation> getAllMeditations(Integer page, Integer pageSize, Integer pomodoroId);

    Meditation getMeditationById(Integer id);

    Meditation updateMeditation(Integer id, Meditation meditationDetails);

    void deleteMeditation(Integer id);
}

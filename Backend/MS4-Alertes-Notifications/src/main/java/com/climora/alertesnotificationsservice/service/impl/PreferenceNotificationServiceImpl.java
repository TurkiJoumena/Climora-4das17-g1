package com.climora.alertesnotificationsservice.service.impl;

import com.climora.alertesnotificationsservice.domain.PreferenceNotification;
import com.climora.alertesnotificationsservice.domain.enums.CanalNotification;
import com.climora.alertesnotificationsservice.exception.ResourceNotFoundException;
import com.climora.alertesnotificationsservice.repository.IPreferenceNotificationRepository;
import com.climora.alertesnotificationsservice.service.IPreferenceNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PreferenceNotificationServiceImpl implements IPreferenceNotificationService {

    private final IPreferenceNotificationRepository preferenceRepository;

    @Override
    public List<PreferenceNotification> findAll() {
        return preferenceRepository.findAll();
    }

    @Override
    public PreferenceNotification findByUserId(String userId) {
        // Si l'utilisateur n'a pas encore de préférences, on crée les valeurs par défaut
        return preferenceRepository.findByUserId(userId).orElseGet(() -> {
            PreferenceNotification preference = new PreferenceNotification();
            preference.setUserId(userId);
            preference.setEmailActif(false);
            return preferenceRepository.save(preference);
        });
    }

    @Override
    public PreferenceNotification create(PreferenceNotification preference) {
        if (preference.getUserId() == null || preference.getUserId().isBlank()) {
            throw new IllegalArgumentException("userId est obligatoire");
        }
        if (preferenceRepository.findByUserId(preference.getUserId()).isPresent()) {
            throw new IllegalArgumentException(
                    "Une préférence existe déjà pour l'utilisateur " + preference.getUserId());
        }
        preference.setId(null); // MongoDB génère l'id
        if (preference.getEmailActif() == null) {
            preference.setEmailActif(false);
        }
        return preferenceRepository.save(preference);
    }

    @Override
    public PreferenceNotification update(String userId, PreferenceNotification preference) {
        PreferenceNotification existante = findByUserId(userId);
        existante.setEmail(preference.getEmail());
        existante.setEmailActif(preference.getEmailActif());
        return preferenceRepository.save(existante);
    }

    @Override
    public void deleteByUserId(String userId) {
        // On n'utilise pas findByUserId ici : il recréerait une préférence par défaut
        PreferenceNotification existante = preferenceRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("PreferenceNotification", userId));
        preferenceRepository.delete(existante);
    }

    @Override
    public boolean accepte(PreferenceNotification preference, CanalNotification canal) {
        return canal == CanalNotification.APPLICATION
                || (Boolean.TRUE.equals(preference.getEmailActif()) && preference.getEmail() != null);
    }
}
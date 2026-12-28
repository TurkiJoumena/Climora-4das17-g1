package com.climora.alertesnotificationsservice.service;

import com.climora.alertesnotificationsservice.domain.PreferenceNotification;
import com.climora.alertesnotificationsservice.domain.enums.CanalNotification;

import java.util.List;

public interface IPreferenceNotificationService {
    List<PreferenceNotification> findAll();
    PreferenceNotification findByUserId(String userId);
    PreferenceNotification create(PreferenceNotification preference);
    PreferenceNotification update(String userId, PreferenceNotification preference);
    void deleteByUserId(String userId);
    boolean accepte(PreferenceNotification preference, CanalNotification canal);
}
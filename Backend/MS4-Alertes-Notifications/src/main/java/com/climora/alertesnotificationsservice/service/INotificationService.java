package com.climora.alertesnotificationsservice.service;

import com.climora.alertesnotificationsservice.domain.Notification;

import java.util.List;

public interface INotificationService {
    List<Notification> findAll();
    List<Notification> findByUserId(String userId);
    Notification findById(String id);
    Notification create(Notification notification);
    Notification update(String id, Notification notification);
    Notification marquerLue(String id);
    void deleteById(String id);
}
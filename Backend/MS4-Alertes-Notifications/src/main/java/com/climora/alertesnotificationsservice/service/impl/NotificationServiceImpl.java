package com.climora.alertesnotificationsservice.service.impl;

import com.climora.alertesnotificationsservice.domain.Notification;
import com.climora.alertesnotificationsservice.domain.enums.StatutNotification;
import com.climora.alertesnotificationsservice.exception.ResourceNotFoundException;
import com.climora.alertesnotificationsservice.repository.INotificationRepository;
import com.climora.alertesnotificationsservice.service.INotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements INotificationService {

    private final INotificationRepository notificationRepository;

    @Override
    public List<Notification> findAll() {
        return notificationRepository.findAll();
    }

    @Override
    public List<Notification> findByUserId(String userId) {
        return notificationRepository.findByUserId(userId);
    }

    @Override
    public Notification findById(String id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", id));
    }

    @Override
    public Notification create(Notification notification) {
        notification.setId(null);

        if (notification.getDateEnvoi() == null) {
            notification.setDateEnvoi(LocalDateTime.now());
        }

        return notificationRepository.save(notification);
    }

    @Override
    public Notification update(String id, Notification notification) {
        Notification existante = findById(id);
        notification.setId(id);
        notification.setAlerte(existante.getAlerte());
        return notificationRepository.save(notification);
    }

    @Override
    public Notification marquerLue(String id) {
        Notification notification = findById(id);
        notification.setStatut(StatutNotification.LUE);
        return notificationRepository.save(notification);
    }

    @Override
    public void deleteById(String id) {
        findById(id);
        notificationRepository.deleteById(id);
    }
}
package com.climora.alertesnotificationsservice.service;

import com.climora.alertesnotificationsservice.domain.AlerteDeclenchee;
import com.climora.alertesnotificationsservice.domain.Notification;

import java.util.List;

public interface IAlerteDeclencheeService {
    AlerteDeclenchee create(AlerteDeclenchee alerte);
    AlerteDeclenchee findById(String id);
    List<AlerteDeclenchee> findAll();
    AlerteDeclenchee update(String id, AlerteDeclenchee alerte);
    void deleteById(String id);
    Notification ajouterNotification(String alerteId, Notification notification);
}
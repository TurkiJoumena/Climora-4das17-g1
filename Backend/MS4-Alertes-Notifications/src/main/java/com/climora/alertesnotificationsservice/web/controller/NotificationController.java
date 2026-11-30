package com.climora.alertesnotificationsservice.web.controller;

import com.climora.alertesnotificationsservice.domain.Notification;
import com.climora.alertesnotificationsservice.service.INotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ms4/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final INotificationService notificationService;

    @GetMapping
    public List<Notification> findAll(@RequestParam(required = false) String userId) {
        if (userId != null) {
            return notificationService.findByUserId(userId);
        }
        return notificationService.findAll();
    }

    @GetMapping("/{id}")
    public Notification findById(@PathVariable String id) {
        return notificationService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Notification create(@RequestBody Notification notification) {
        return notificationService.create(notification);
    }

    @PutMapping("/{id}")
    public Notification update(@PathVariable String id, @RequestBody Notification notification) {
        return notificationService.update(id, notification);
    }

    @PatchMapping("/{id}/lue")
    public Notification marquerLue(@PathVariable String id) {
        return notificationService.marquerLue(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable String id) {
        notificationService.deleteById(id);
    }
}
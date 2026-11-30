package com.climora.alertesnotificationsservice.web.controller;

import com.climora.alertesnotificationsservice.domain.PreferenceNotification;
import com.climora.alertesnotificationsservice.service.IPreferenceNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ms4/preferences")
@RequiredArgsConstructor
public class PreferenceNotificationController {

    private final IPreferenceNotificationService preferenceService;

    @GetMapping
    public List<PreferenceNotification> findAll() {
        return preferenceService.findAll();
    }

    @GetMapping("/{userId}")
    public PreferenceNotification findByUserId(@PathVariable String userId) {
        return preferenceService.findByUserId(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PreferenceNotification create(@RequestBody PreferenceNotification preference) {
        return preferenceService.create(preference);
    }

    @PutMapping("/{userId}")
    public PreferenceNotification update(@PathVariable String userId,
                                         @RequestBody PreferenceNotification preference) {
        return preferenceService.update(userId, preference);
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteByUserId(@PathVariable String userId) {
        preferenceService.deleteByUserId(userId);
    }
}
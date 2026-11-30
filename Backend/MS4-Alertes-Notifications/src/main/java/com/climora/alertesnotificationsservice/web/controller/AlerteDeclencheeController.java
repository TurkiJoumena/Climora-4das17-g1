package com.climora.alertesnotificationsservice.web.controller;

import com.climora.alertesnotificationsservice.domain.AlerteDeclenchee;
import com.climora.alertesnotificationsservice.domain.Notification;
import com.climora.alertesnotificationsservice.service.IAlerteDeclencheeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ms4/alertes")
@RequiredArgsConstructor
public class AlerteDeclencheeController {

    private final IAlerteDeclencheeService alerteService;

    @GetMapping
    public List<AlerteDeclenchee> findAll() {
        return alerteService.findAll();
    }

    @GetMapping("/{id}")
    public AlerteDeclenchee findById(@PathVariable String id) {
        return alerteService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AlerteDeclenchee create(@RequestBody AlerteDeclenchee alerte) {
        return alerteService.create(alerte);
    }

    @PutMapping("/{id}")
    public AlerteDeclenchee update(@PathVariable String id, @RequestBody AlerteDeclenchee alerte) {
        return alerteService.update(id, alerte);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        alerteService.deleteById(id);
    }

    @PostMapping("/{alerteId}/notifications")
    @ResponseStatus(HttpStatus.CREATED)
    public Notification ajouterNotification(@PathVariable String alerteId,
                                            @RequestBody Notification notification) {
        return alerteService.ajouterNotification(alerteId, notification);
    }
}
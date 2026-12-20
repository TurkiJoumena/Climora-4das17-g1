package com.climora.alertesnotificationsservice.consumer;

import com.climora.alertesnotificationsservice.config.RabbitMQConfig;
import com.climora.alertesnotificationsservice.domain.AlerteDeclenchee;
import com.climora.alertesnotificationsservice.domain.Notification;
import com.climora.alertesnotificationsservice.domain.PreferenceNotification;
import com.climora.alertesnotificationsservice.domain.enums.CanalNotification;
import com.climora.alertesnotificationsservice.domain.enums.OrigineAlerte;
import com.climora.alertesnotificationsservice.domain.enums.StatutNotification;
import com.climora.alertesnotificationsservice.repository.IPreferenceNotificationRepository;
import com.climora.alertesnotificationsservice.service.EmailService;
import com.climora.alertesnotificationsservice.service.IAlerteDeclencheeService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PlanificationConsumer {

    private final IAlerteDeclencheeService alerteService;
    private final IPreferenceNotificationRepository preferenceRepository;
    private final EmailService emailService;

    @RabbitListener(queues = RabbitMQConfig.ALERTE_QUEUE)
    public void recevoirNotification(String message) {
        System.out.println("===========================");
        System.out.println("    NOUVELLE NOTIFICATION   ");
        System.out.println("===========================");
        System.out.println(message);
        System.out.println("===========================");

        // Format attendu : "userId|texte" ; sinon l'utilisateur est "inconnu"
        String userId = "inconnu";
        String texte = message;
        int separateur = message.indexOf('|');
        if (separateur > 0) {
            userId = message.substring(0, separateur).trim();
            texte = message.substring(separateur + 1).trim();
        }

        // 1. L'alerte déclenchée (origine : activité, événement de MS6)
        AlerteDeclenchee alerte = new AlerteDeclenchee();
        alerte.setOrigine(OrigineAlerte.ACTIVITE);
        alerte.setMessage(texte);
        String alerteId = alerteService.create(alerte).getId();

        // 2. La notification dans l'application
        Notification appli = new Notification();
        appli.setUserId(userId);
        appli.setCanal(CanalNotification.APPLICATION);
        appli.setStatut(StatutNotification.ENVOYEE);
        alerteService.ajouterNotification(alerteId, appli);
        System.out.println("Notification application enregistrée pour : " + userId);

        // 3. L'e-mail, seulement si l'utilisateur l'a activé
        final String user = userId;
        final String contenu = texte;
        preferenceRepository.findByUserId(userId)
                .filter(p -> Boolean.TRUE.equals(p.getEmailActif())
                        && p.getEmail() != null && !p.getEmail().isBlank())
                .ifPresent(p -> envoyerEmail(alerteId, user, p, contenu));
    }

    private void envoyerEmail(String alerteId, String userId,
                              PreferenceNotification preference, String texte) {
        Notification mail = new Notification();
        mail.setUserId(userId);
        mail.setCanal(CanalNotification.EMAIL);
        try {
            emailService.envoyer(preference.getEmail(), "Climora : nouvelle alerte", texte);
            mail.setStatut(StatutNotification.ENVOYEE);
            System.out.println("E-mail envoyé à : " + preference.getEmail());
        } catch (MailException e) {
            mail.setStatut(StatutNotification.ECHEC);
            System.out.println("Échec d'envoi de l'e-mail : " + e.getMessage());
        }
        alerteService.ajouterNotification(alerteId, mail);
    }
}
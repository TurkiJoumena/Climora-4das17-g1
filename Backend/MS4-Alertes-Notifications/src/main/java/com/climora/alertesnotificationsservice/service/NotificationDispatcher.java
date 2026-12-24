package com.climora.alertesnotificationsservice.service;
import com.climora.alertesnotificationsservice.domain.AlerteDeclenchee;
import com.climora.alertesnotificationsservice.domain.Notification;
import com.climora.alertesnotificationsservice.domain.PreferenceNotification;
import com.climora.alertesnotificationsservice.domain.RegleAlerte;
import com.climora.alertesnotificationsservice.domain.enums.CanalNotification;
import com.climora.alertesnotificationsservice.domain.enums.OrigineAlerte;
import com.climora.alertesnotificationsservice.domain.enums.StatutNotification;
import com.climora.alertesnotificationsservice.repository.IPreferenceNotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationDispatcher {

    private final IAlerteDeclencheeService alerteService;
    private final IPreferenceNotificationRepository preferenceRepository;
    private final EmailService emailService;

    // Crée l'alerte, la notification de l'application, puis l'e-mail si l'utilisateur l'a activé
    public void notifier(String userId, String texte, OrigineAlerte origine, RegleAlerte regle) {
        AlerteDeclenchee alerte = new AlerteDeclenchee();
        alerte.setOrigine(origine);
        alerte.setMessage(texte);
        alerte.setRegle(regle);
        String alerteId = alerteService.create(alerte).getId();

        Notification appli = new Notification();
        appli.setUserId(userId);
        appli.setCanal(CanalNotification.APPLICATION);
        appli.setStatut(StatutNotification.ENVOYEE);
        alerteService.ajouterNotification(alerteId, appli);
        System.out.println("Notification application enregistrée pour : " + userId);

        preferenceRepository.findByUserId(userId)
                .filter(p -> Boolean.TRUE.equals(p.getEmailActif())
                        && p.getEmail() != null && !p.getEmail().isBlank())
                .ifPresent(p -> envoyerEmail(alerteId, userId, p, texte));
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
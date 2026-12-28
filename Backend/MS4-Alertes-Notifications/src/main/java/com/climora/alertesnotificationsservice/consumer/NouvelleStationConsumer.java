package com.climora.alertesnotificationsservice.consumer;

import com.climora.alertesnotificationsservice.config.RabbitMQConfig;
import com.climora.alertesnotificationsservice.domain.enums.OrigineAlerte;
import com.climora.alertesnotificationsservice.repository.IPreferenceNotificationRepository;
import com.climora.alertesnotificationsservice.repository.IRegleAlerteRepository;
import com.climora.alertesnotificationsservice.service.NotificationDispatcher;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.Set;

// message de ms2 quand une nouvelle station a recu sa ville de ms1 :
// une notification pour chaque utilisateur connu de ms4 (ceux qui ont des alertes ou des preferences)
@Service
@RequiredArgsConstructor
public class NouvelleStationConsumer {

    private final IRegleAlerteRepository regleRepository;
    private final IPreferenceNotificationRepository preferenceRepository;
    private final NotificationDispatcher dispatcher;

    @RabbitListener(queues = RabbitMQConfig.STATION_ADDED_QUEUE)
    public void recevoirNouvelleStation(String texte) {
        System.out.println("=== Nouvelle station reçue : " + texte);
        Set<String> utilisateurs = new LinkedHashSet<>();
        regleRepository.findAll().forEach(regle -> utilisateurs.add(regle.getUserId()));
        preferenceRepository.findAll().forEach(preference -> utilisateurs.add(preference.getUserId()));
        utilisateurs.remove(null);
        utilisateurs.remove("inconnu");
        for (String userId : utilisateurs) {
            dispatcher.notifier(userId, texte, OrigineAlerte.STATION, null);
        }
        System.out.println("Nouvelle station : " + utilisateurs.size() + " utilisateur(s) prévenu(s)");
    }
}

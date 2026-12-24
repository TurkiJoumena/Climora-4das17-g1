package com.climora.alertesnotificationsservice.service;

import com.climora.alertesnotificationsservice.domain.RegleAlerte;
import com.climora.alertesnotificationsservice.domain.enums.OrigineAlerte;
import com.climora.alertesnotificationsservice.domain.enums.TypeMesure;
import com.climora.alertesnotificationsservice.repository.IRegleAlerteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SeuilService {

    private final IRegleAlerteRepository regleRepository;
    private final NotificationDispatcher dispatcher;

    // source : "Alerte" (mesure réelle) ou "Prévision"
    public void verifier(String source, Long villeId, double temperature, double vent) {
        verifierMesure(source, villeId, TypeMesure.TEMPERATURE, temperature);
        verifierMesure(source, villeId, TypeMesure.VENT, vent);
    }

    private void verifierMesure(String source, Long villeId, TypeMesure type, double valeur) {
        for (RegleAlerte regle : regleRepository
                .findByVilleIdAndTypeMesureAndActiveTrue(villeId, type)) {
            if (valeur >= regle.getSeuil()) {
                String texte = source + " " + type + " : " + valeur
                        + " (seuil " + regle.getSeuil() + ") pour la ville " + villeId;
                dispatcher.notifier(regle.getUserId(), texte, OrigineAlerte.SEUIL, regle);
            }
        }
    }
}
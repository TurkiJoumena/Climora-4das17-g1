package com.climora.alertesnotificationsservice.service;

import com.climora.alertesnotificationsservice.client.VilleClient;
import com.climora.alertesnotificationsservice.domain.enums.TypeMesure;
import com.climora.alertesnotificationsservice.web.dto.VilleDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

// textes des alertes et des e-mails : le nom de la ville a la place de son numero
@Service
@RequiredArgsConstructor
public class TexteAlerteService {

    private final VilleClient villeClient;

    // nom de la ville demande a ms1, "dans une de vos villes" si ms1 ne repond pas
    public String lieu(Long villeId) {
        try {
            VilleDto ville = villeClient.findById(villeId);
            if (ville != null && ville.name() != null && !ville.name().isBlank()) {
                return "à " + ville.name();
            }
        } catch (RuntimeException e) {
            System.out.println("Nom de la ville indisponible (MS1) : " + e.getMessage());
        }
        return "dans une de vos villes";
    }

    public String nomMesure(TypeMesure type) {
        return type == TypeMesure.TEMPERATURE ? "température" : "vent";
    }

    public String valeur(TypeMesure type, double valeur) {
        return nombre(valeur) + (type == TypeMesure.TEMPERATURE ? " °C" : " km/h");
    }

    // message de ms6 : "Évaluation de l'activité 12 : RISQUE (score : 45/100)"
    public String activite(String texte) {
        return texte.replaceAll("l'activité \\d+", "votre activité")
                .replace("FAVORABLE", "favorable")
                .replace("DECONSEILLE", "déconseillée")
                .replace("RISQUE", "risquée");
    }

    // message de ms2 : "Station indisponible : Tunis-Carthage (DTTA), statut MAINTENANCE"
    public String station(Long villeId, String detail) {
        String station = detail.replaceFirst("^Station indisponible : ", "")
                .replace(", statut MAINTENANCE", " est en maintenance")
                .replace(", statut HORS_SERVICE", " est hors service");
        return "Station météo " + lieu(villeId) + " : " + station + ", les relevés de cette ville peuvent manquer.";
    }

    // 12.0 donne "12", 18.25 donne "18.3"
    private String nombre(double valeur) {
        double arrondi = Math.round(valeur * 10) / 10.0;
        return arrondi == Math.rint(arrondi) ? String.valueOf((long) arrondi) : String.valueOf(arrondi);
    }
}

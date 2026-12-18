
package tn.climora.meteo.service;

import tn.climora.meteo.client.VilleClient;
import tn.climora.meteo.dto.VilleDTO;

import feign.FeignException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class VilleService {

    private final VilleClient villeClient;

    // Dernières villes récupérées avec succès
    private List<VilleDTO> dernieresVilles = List.of();

    public VilleService(VilleClient villeClient) {
        this.villeClient = villeClient;
    }

    public synchronized List<VilleDTO> getVillesSuivies() {

        try {
            // Appel de MS1 avec OpenFeign
            System.out.println("======================================");
            System.out.println("APPEL OPENFEIGN : MS3 -> MS1");
            System.out.println("Demande de récupération des villes suivies...");

            List<VilleDTO> villes =
                    villeClient.getVillesSuivies();

            // Sauvegarder les dernières données reçues
            dernieresVilles = List.copyOf(villes);

            System.out.println("Réponse reçue depuis MS1 avec succès !");
            System.out.println("Nombre de villes reçues : " + villes.size());
            System.out.println("======================================");

            return dernieresVilles;

        } catch (FeignException e) {

            System.out.println("ERREUR : MS1 est indisponible !");
            System.out.println("Code erreur : " + e.status());

            // Si MS1 est indisponible,
            // utiliser les dernières données connues
            if (!dernieresVilles.isEmpty()) {
                System.out.println("Utilisation du cache : "
                        + dernieresVilles.size() + " ville(s).");
                return dernieresVilles;
            }

            System.out.println("Aucune donnée précédente disponible.");

            // Aucune donnée disponible en mémoire
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "MS1 indisponible et aucune donnée précédente disponible"
            );
        }
    }
}

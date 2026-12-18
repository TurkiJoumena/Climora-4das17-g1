
package com.climora.previsions.service;

import com.climora.previsions.client.VilleClient;
import com.climora.previsions.web.dto.VilleDTO;

import feign.FeignException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class VilleService {

    private final VilleClient villeClient;

    public VilleService(VilleClient villeClient) {
        this.villeClient = villeClient;
    }

    public VilleDTO getVille(Long villeId) {

        try {
            System.out.println("======================================");
            System.out.println("APPEL OPENFEIGN : MS5 -> MS1");
            System.out.println("Recherche de la ville ID : " + villeId);

            VilleDTO ville = villeClient.getVilleById(villeId);

            System.out.println("Ville récupérée avec succès !");
            System.out.println("Nom : " + ville.getName());
            System.out.println("Latitude : " + ville.getLatitude());
            System.out.println("Longitude : " + ville.getLongitude());
            System.out.println("======================================");

            return ville;

        } catch (FeignException e) {

            System.out.println("Erreur lors de l'appel à MS1 !");
            System.out.println("Code erreur : " + e.status());

            throw new ResponseStatusException(
                    e.status() == 404
                            ? HttpStatus.NOT_FOUND
                            : HttpStatus.SERVICE_UNAVAILABLE,
                    "Impossible de récupérer la ville depuis MS1"
            );
        }
    }
}


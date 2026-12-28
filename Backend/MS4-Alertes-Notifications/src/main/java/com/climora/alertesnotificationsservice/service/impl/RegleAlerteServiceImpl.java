package com.climora.alertesnotificationsservice.service.impl;
import com.climora.alertesnotificationsservice.client.VilleClient;
import com.climora.alertesnotificationsservice.domain.RegleAlerte;
import com.climora.alertesnotificationsservice.domain.enums.TypeMesure;
import com.climora.alertesnotificationsservice.exception.ConflitException;
import com.climora.alertesnotificationsservice.exception.ResourceNotFoundException;
import com.climora.alertesnotificationsservice.repository.IAlerteDeclencheeRepository;
import com.climora.alertesnotificationsservice.repository.IRegleAlerteRepository;
import com.climora.alertesnotificationsservice.service.IRegleAlerteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RegleAlerteServiceImpl implements IRegleAlerteService {

    private final IRegleAlerteRepository regleAlerteRepository;
    private final IAlerteDeclencheeRepository alerteDeclencheeRepository;
    private final VilleClient villeClient;   // appel synchrone vers MS1 (Eureka + OpenFeign)

    @Override
    public RegleAlerte create(RegleAlerte regle) {
        if (regle.getId() != null) {
            throw new IllegalArgumentException(
                    "Un nouvel objet RegleAlerte ne doit pas avoir d'identifiant");
        }

        // 400 : données incohérentes
        validerRegle(regle);

        // 404 / 503 / 502 : la ville doit exister dans MS1 (appel synchrone)
        villeClient.findById(regle.getVilleId());

        // 409 : une règle identique existe déjà
        if (regleAlerteRepository.existsByUserIdAndVilleIdAndTypeMesure(
                regle.getUserId(), regle.getVilleId(), regle.getTypeMesure())) {
            throw new ConflitException("Une règle existe déjà pour l'utilisateur "
                    + regle.getUserId() + ", la ville " + regle.getVilleId()
                    + " et la mesure " + regle.getTypeMesure());
        }

        if (regle.getActive() == null) {
            regle.setActive(true);
        }
        if (regle.getAlertes() == null) {
            regle.setAlertes(new ArrayList<>());
        }
        return regleAlerteRepository.save(regle);
    }

    private void validerRegle(RegleAlerte regle) {
        if (regle.getUserId() == null || regle.getUserId().isBlank()) {
            throw new IllegalArgumentException("userId obligatoire");
        }
        if (regle.getVilleId() == null) {
            throw new IllegalArgumentException("villeId obligatoire");
        }
        if (regle.getTypeMesure() == null) {
            throw new IllegalArgumentException("typeMesure obligatoire (TEMPERATURE ou VENT)");
        }
        if (regle.getSeuil() == null) {
            throw new IllegalArgumentException("seuil obligatoire");
        }
        if (regle.getTypeMesure() == TypeMesure.TEMPERATURE
                && (regle.getSeuil() < -60 || regle.getSeuil() > 60)) {
            throw new IllegalArgumentException(
                    "Seuil de température incohérent : doit être entre -60 et 60");
        }
        if (regle.getTypeMesure() == TypeMesure.VENT
                && (regle.getSeuil() < 0 || regle.getSeuil() > 300)) {
            throw new IllegalArgumentException(
                    "Seuil de vent incohérent : doit être entre 0 et 300");
        }
    }

    @Override
    public RegleAlerte findById(String id) {
        return regleAlerteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RegleAlerte", id));
    }

    @Override
    public List<RegleAlerte> findAll() {
        return regleAlerteRepository.findAll();
    }

    @Override
    public List<RegleAlerte> findByUserId(String userId) {
        return regleAlerteRepository.findByUserId(userId);
    }

    @Override
    public RegleAlerte update(String id, RegleAlerte regle) {
        RegleAlerte existant = findById(id);
        existant.setVilleId(regle.getVilleId());
        existant.setTypeMesure(regle.getTypeMesure());
        existant.setSeuil(regle.getSeuil());
        if (regle.getActive() != null) {
            existant.setActive(regle.getActive());
        }
        return regleAlerteRepository.save(existant);
    }

    @Override
    public void deleteById(String id) {
        if (!regleAlerteRepository.existsById(id)) {
            throw new ResourceNotFoundException("RegleAlerte", id);
        }
        regleAlerteRepository.deleteById(id);
    }
}
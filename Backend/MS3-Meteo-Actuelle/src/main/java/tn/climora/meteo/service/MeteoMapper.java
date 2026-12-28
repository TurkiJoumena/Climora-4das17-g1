
package tn.climora.meteo.service;

import tn.climora.meteo.dto.CollecteDTO;
import tn.climora.meteo.dto.MesureMeteoDTO;
import tn.climora.meteo.entity.Collecte;
import tn.climora.meteo.entity.MesureMeteo;

public class MeteoMapper {

    private MeteoMapper() {
    }

    // Collecte Entity -> DTO
    public static CollecteDTO toDTO(Collecte entity) {
        if (entity == null) return null;

        CollecteDTO dto = new CollecteDTO();
        dto.setId(entity.getId());
        dto.setVilleId(entity.getVilleId());
        dto.setNomVille(entity.getNomVille());
        dto.setDateCollecte(entity.getDateCollecte());
        dto.setStatut(entity.getStatut());
        dto.setMesuresIds(entity.getMesuresIds());

        return dto;
    }

    // Collecte DTO -> Entity
    public static Collecte toEntity(CollecteDTO dto) {
        if (dto == null) return null;

        Collecte entity = new Collecte();
        entity.setId(dto.getId());
        entity.setVilleId(dto.getVilleId());
        entity.setNomVille(dto.getNomVille());
        entity.setDateCollecte(dto.getDateCollecte());
        entity.setStatut(dto.getStatut());
        entity.setMesuresIds(dto.getMesuresIds());

        return entity;
    }

    // MesureMeteo Entity -> DTO
    public static MesureMeteoDTO toDTO(MesureMeteo entity) {
        if (entity == null) return null;

        MesureMeteoDTO dto = new MesureMeteoDTO();
        dto.setId(entity.getId());
        dto.setCollecteId(entity.getCollecteId());
        dto.setVilleId(entity.getVilleId());
        dto.setNomVille(entity.getNomVille());
        dto.setTemperature(entity.getTemperature());
        dto.setHumidite(entity.getHumidite());
        dto.setVitesseVent(entity.getVitesseVent());
        dto.setPression(entity.getPression());
        dto.setCondition(entity.getCondition());
        dto.setDateMesure(entity.getDateMesure());

        return dto;
    }

    // MesureMeteo DTO -> Entity
    public static MesureMeteo toEntity(MesureMeteoDTO dto) {
        if (dto == null) return null;

        MesureMeteo entity = new MesureMeteo();
        entity.setId(dto.getId());
        entity.setCollecteId(dto.getCollecteId());
        entity.setVilleId(dto.getVilleId());
        entity.setNomVille(dto.getNomVille());
        entity.setTemperature(dto.getTemperature());
        entity.setHumidite(dto.getHumidite());
        entity.setVitesseVent(dto.getVitesseVent());
        entity.setPression(dto.getPression());
        entity.setCondition(dto.getCondition());
        entity.setDateMesure(dto.getDateMesure());

        return entity;
    }
}

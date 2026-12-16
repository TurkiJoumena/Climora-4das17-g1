
package tn.climora.meteo.dto;

import tn.climora.meteo.enums.StatutCollecte;

import java.time.LocalDateTime;
import java.util.List;

public class CollecteDTO {

    private String id;
    private String villeId;
    private String nomVille;
    private LocalDateTime dateCollecte;
    private StatutCollecte statut;
    private List<String> mesuresIds;

    public CollecteDTO() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getVilleId() {
        return villeId;
    }

    public void setVilleId(String villeId) {
        this.villeId = villeId;
    }

    public String getNomVille() {
        return nomVille;
    }

    public void setNomVille(String nomVille) {
        this.nomVille = nomVille;
    }

    public LocalDateTime getDateCollecte() {
        return dateCollecte;
    }

    public void setDateCollecte(LocalDateTime dateCollecte) {
        this.dateCollecte = dateCollecte;
    }

    public StatutCollecte getStatut() {
        return statut;
    }

    public void setStatut(StatutCollecte statut) {
        this.statut = statut;
    }

    public List<String> getMesuresIds() {
        return mesuresIds;
    }

    public void setMesuresIds(List<String> mesuresIds) {
        this.mesuresIds = mesuresIds;
    }
}

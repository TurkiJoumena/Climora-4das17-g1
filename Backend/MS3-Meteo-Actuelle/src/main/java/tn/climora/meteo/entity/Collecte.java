
package tn.climora.meteo.entity;

import tn.climora.meteo.enums.StatutCollecte;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "collectes")
public class Collecte {

    @Id
    private String id;

    private String villeId;
    private String nomVille;

    private LocalDateTime dateCollecte;

    private StatutCollecte statut;

    private List<String> mesuresIds;

    public Collecte() {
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

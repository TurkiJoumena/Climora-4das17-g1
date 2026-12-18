
package tn.climora.meteo.entity;

import tn.climora.meteo.enums.ConditionMeteo;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "mesures_meteo")
public class MesureMeteo {

    @Id
    private String id;

    private String collecteId;
    private String villeId;
    private String nomVille;

    private double temperature;
    private double humidite;
    private double vitesseVent;
    private double pression;

    private ConditionMeteo condition;

    private LocalDateTime dateMesure;

    public MesureMeteo() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCollecteId() {
        return collecteId;
    }

    public void setCollecteId(String collecteId) {
        this.collecteId = collecteId;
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

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public double getHumidite() {
        return humidite;
    }

    public void setHumidite(double humidite) {
        this.humidite = humidite;
    }

    public double getVitesseVent() {
        return vitesseVent;
    }

    public void setVitesseVent(double vitesseVent) {
        this.vitesseVent = vitesseVent;
    }

    public double getPression() {
        return pression;
    }

    public void setPression(double pression) {
        this.pression = pression;
    }

    public ConditionMeteo getCondition() {
        return condition;
    }

    public void setCondition(ConditionMeteo condition) {
        this.condition = condition;
    }

    public LocalDateTime getDateMesure() {
        return dateMesure;
    }

    public void setDateMesure(LocalDateTime dateMesure) {
        this.dateMesure = dateMesure;
    }
}

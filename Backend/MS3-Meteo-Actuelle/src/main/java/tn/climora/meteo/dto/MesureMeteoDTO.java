
package tn.climora.meteo.dto;

import tn.climora.meteo.enums.ConditionMeteo;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public class MesureMeteoDTO {

    private String id;
    private String collecteId;

    @NotBlank
    private String villeId;

    @NotBlank
    private String nomVille;

    @DecimalMin("-100.0")
    @DecimalMax("70.0")
    private double temperature;

    @DecimalMin("0.0")
    @DecimalMax("100.0")
    private double humidite;

    @PositiveOrZero
    private double vitesseVent;

    @PositiveOrZero
    private double pression;

    @NotNull
    private ConditionMeteo condition;

    private LocalDateTime dateMesure;

    public MesureMeteoDTO() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCollecteId() { return collecteId; }
    public void setCollecteId(String collecteId) { this.collecteId = collecteId; }

    public String getVilleId() { return villeId; }
    public void setVilleId(String villeId) { this.villeId = villeId; }

    public String getNomVille() { return nomVille; }
    public void setNomVille(String nomVille) { this.nomVille = nomVille; }

    public double getTemperature() { return temperature; }
    public void setTemperature(double temperature) { this.temperature = temperature; }

    public double getHumidite() { return humidite; }
    public void setHumidite(double humidite) { this.humidite = humidite; }

    public double getVitesseVent() { return vitesseVent; }
    public void setVitesseVent(double vitesseVent) { this.vitesseVent = vitesseVent; }

    public double getPression() { return pression; }
    public void setPression(double pression) { this.pression = pression; }

    public ConditionMeteo getCondition() { return condition; }
    public void setCondition(ConditionMeteo condition) { this.condition = condition; }

    public LocalDateTime getDateMesure() { return dateMesure; }
    public void setDateMesure(LocalDateTime dateMesure) { this.dateMesure = dateMesure; }
}

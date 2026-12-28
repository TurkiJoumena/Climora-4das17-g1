
package tn.climora.meteo.dto;

import java.util.List;

public class SourceDTO {

    private Long id;
    private String nom;
    private String urlApi;
    private String urlTest;
    private String typeDonnees;
    private String modeAcces;
    private Integer priorite;
    private String statut;
    private List<StationDTO> stations;

    public SourceDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getUrlApi() {
        return urlApi;
    }

    public void setUrlApi(String urlApi) {
        this.urlApi = urlApi;
    }

    public String getUrlTest() {
        return urlTest;
    }

    public void setUrlTest(String urlTest) {
        this.urlTest = urlTest;
    }

    public String getTypeDonnees() {
        return typeDonnees;
    }

    public void setTypeDonnees(String typeDonnees) {
        this.typeDonnees = typeDonnees;
    }

    public String getModeAcces() {
        return modeAcces;
    }

    public void setModeAcces(String modeAcces) {
        this.modeAcces = modeAcces;
    }

    public Integer getPriorite() {
        return priorite;
    }

    public void setPriorite(Integer priorite) {
        this.priorite = priorite;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public List<StationDTO> getStations() {
        return stations;
    }

    public void setStations(List<StationDTO> stations) {
        this.stations = stations;
    }
}


package tn.climora.meteo.service;

import tn.climora.meteo.client.VilleClient;
import tn.climora.meteo.dto.VilleDTO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VilleService {

    private final VilleClient villeClient;

    public VilleService(VilleClient villeClient) {
        this.villeClient = villeClient;
    }

    public List<VilleDTO> getVillesSuivies() {
        return villeClient.getVillesSuivies();
    }
}

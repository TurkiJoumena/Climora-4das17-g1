package tn.climora.ms1localisation;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class AtelierHealthIndicator implements HealthIndicator {

    private final boolean panneSimulee;

    public AtelierHealthIndicator(
            @Value("${atelier.panne-simulee:false}") boolean panneSimulee) {
        this.panneSimulee = panneSimulee;
    }

    @Override
    public Health health() {
        if (panneSimulee) {
            return Health.down()
                    .withDetail("message", "Panne simulée pour l'atelier")
                    .build();
        }

        return Health.up()
                .withDetail("message", "Vérification OK")
                .build();
    }
}
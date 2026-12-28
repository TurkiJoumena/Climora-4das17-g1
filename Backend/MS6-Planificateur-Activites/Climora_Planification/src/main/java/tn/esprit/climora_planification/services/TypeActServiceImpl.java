
package tn.esprit.climora_planification.services;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tn.esprit.climora_planification.domain.entities.TypeActivite;
import tn.esprit.climora_planification.exceptions.TypeActiviteNotFoundException;
import tn.esprit.climora_planification.repository.ITypeActiviteRepository;
import tn.esprit.climora_planification.repository.IActiviteRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TypeActServiceImpl implements ITypeActService {

    private final ITypeActiviteRepository typeActiviteRepository;
    private final IActiviteRepository activiteRepository;

    @Override
    public TypeActivite create(TypeActivite activityType) {
        return typeActiviteRepository.save(activityType);
    }

    @Override
    public TypeActivite findById(Long id) {
        return typeActiviteRepository.findById(id)
                .orElseThrow(() -> new TypeActiviteNotFoundException(
                        "Type activité introuvable avec ID : " + id
                ));
    }

    @Override
    public List<TypeActivite> findAll() {
        return typeActiviteRepository.findAll();
    }

    @Override
    public TypeActivite update(Long id, TypeActivite activityType) {
        TypeActivite existing = findById(id);

        existing.setNom(activityType.getNom());
        existing.setTempMin(activityType.getTempMin());
        existing.setTempMax(activityType.getTempMax());
        existing.setProbabilitePluieMax(
                activityType.getProbabilitePluieMax()
        );

        return typeActiviteRepository.save(existing);
    }

    @Override
    public void deleteById(Long id) {

        // 1. Verify that the activity type exists
        TypeActivite type = findById(id);

        // 2. Check whether activities use this type
        boolean isUsed = activiteRepository.existsByTypeActivite_Id(id);

        // 3. Prevent deletion if it is being used
        if (isUsed) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Impossible de supprimer ce type : des activités l'utilisent."
            );
        }

        // 4. Delete if it is not used
        typeActiviteRepository.delete(type);
    }
}

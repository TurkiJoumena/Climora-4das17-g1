package tn.esprit.climora_planification.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.climora_planification.domain.entities.TypeActivite;
import tn.esprit.climora_planification.repository.ITypeActiviteRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TypeActServiceImpl implements ITypeActService {

    private final ITypeActiviteRepository typeActiviteRepository;

    @Override
    public TypeActivite create(TypeActivite activityType) {
        return typeActiviteRepository.save(activityType);
    }

    @Override
    public TypeActivite findById(Long id) {
        return typeActiviteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Type activité introuvable"));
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
        existing.setProbabilitePluieMax(activityType.getProbabilitePluieMax());

        return typeActiviteRepository.save(existing);
    }

    @Override
    public void deleteById(Long id) {
        typeActiviteRepository.deleteById(id);
    }
}
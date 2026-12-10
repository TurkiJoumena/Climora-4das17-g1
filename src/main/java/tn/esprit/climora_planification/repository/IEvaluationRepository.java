package tn.esprit.climora_planification.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.climora_planification.domain.entities.Evaluation;

import java.util.List;

public interface IEvaluationRepository  extends JpaRepository<Evaluation, Long> {
    List<Evaluation> findByActivite_Id(Long activityId);}

package tn.climora.stationssources.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.climora.stationssources.domain.VerificationSource;

import java.util.List;

public interface IVerificationSourceRepository extends JpaRepository<VerificationSource, Long> {

    List<VerificationSource> findTop50BySourceIdOrderByDateVerificationDesc(Long sourceId);

    // les 3 dernieres verifications, pour savoir si une source a echoue 3 fois de suite
    List<VerificationSource> findTop3BySourceIdOrderByIdDesc(Long sourceId);
}

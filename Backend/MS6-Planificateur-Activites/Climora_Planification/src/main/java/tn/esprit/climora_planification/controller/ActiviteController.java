package tn.esprit.climora_planification.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import tn.esprit.climora_planification.dto.request.ActiviteRequestDTO;
import tn.esprit.climora_planification.dto.response.ActiviteResponseDTO;
import tn.esprit.climora_planification.dto.MesureMeteoDTO;
import tn.esprit.climora_planification.dto.PrevisionJourResponse;
import tn.esprit.climora_planification.mapper.ActiviteMapper;
import tn.esprit.climora_planification.services.IActivityService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/activites")
@RequiredArgsConstructor
public class ActiviteController {

    private final IActivityService activityService;
    private final ActiviteMapper mapper;

    @PostMapping
    public ActiviteResponseDTO planActivity(
            @RequestBody ActiviteRequestDTO dto,
            @AuthenticationPrincipal Jwt jwt) {

        var activity = mapper.toEntity(dto);
        activity.setUserId(jwt.getSubject());

        return mapper.toResponseDTO(
                activityService.planActivity(activity)
        );
    }

    @GetMapping("/me")
    public List<ActiviteResponseDTO> findMyActivities(
            @AuthenticationPrincipal Jwt jwt) {

        return activityService.findMyActivities(jwt.getSubject())
                .stream()
                .map(mapper::toResponseDTO)
                .toList();
    }

    @GetMapping("/{id}")
    public ActiviteResponseDTO findById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        return mapper.toResponseDTO(
                activityService.findById(id, jwt.getSubject())
        );
    }

    @PutMapping("/{id}")
    public ActiviteResponseDTO updateActivity(
            @PathVariable Long id,
            @RequestBody ActiviteRequestDTO dto,
            @AuthenticationPrincipal Jwt jwt) {

        return mapper.toResponseDTO(
                activityService.updateActivity(
                        id,
                        mapper.toEntity(dto),
                        jwt.getSubject()
                )
        );
    }

    @PutMapping("/{id}/cancel")
    public ActiviteResponseDTO cancelActivity(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        return mapper.toResponseDTO(
                activityService.cancelActivity(id, jwt.getSubject())
        );
    }

    @GetMapping("/test-prevision/{villeId}/{date}")
    public PrevisionJourResponse testPrevision(
            @PathVariable Long villeId,
            @PathVariable LocalDate date) {

        return activityService.consulterPrevision(villeId, date);
    }

    @GetMapping("/test-meteo-actuelle/{villeId}")
    public MesureMeteoDTO testMeteoActuelle(
            @PathVariable String villeId) {

        return activityService.consulterMeteoActuelle(villeId);
    }
}
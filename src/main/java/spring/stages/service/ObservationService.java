package spring.stages.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.exception.BusinessException;
import spring.stages.exception.ResourceNotFoundException;
import spring.stages.model.Enseignant;
import spring.stages.model.Observation;
import spring.stages.model.Stage;
import spring.stages.model.TypeObservation;
import spring.stages.repository.ObservationRepository;

/** Observations et recommandations de l'enseignant encadrant (consultables par l'étudiant). */
@Service
@Transactional(readOnly = true)
public class ObservationService {

	@Autowired
	private ObservationRepository observationRepos;

	@Autowired
	private StageService stageService;

	@Autowired
	private EnseignantService enseignantService;

	public List<Observation> findByStage(Long stageId) {
		return observationRepos.findByStageIdOrderByDateCreationDesc(stageId);
	}

	@Transactional
	public Observation ajouter(Long stageId, String emailEnseignant, TypeObservation type, String contenu) {
		Stage stage = stageService.getPourEnseignant(stageId, emailEnseignant);
		if (contenu == null || contenu.isBlank()) {
			throw new BusinessException("Le contenu de l'observation est obligatoire.");
		}
		Enseignant auteur = enseignantService.findByEmail(emailEnseignant);
		Observation o = new Observation(type == null ? TypeObservation.OBSERVATION : type, contenu.trim());
		o.setDateCreation(LocalDateTime.now());
		o.setAuteur(auteur);
		o.setStage(stage);
		stage.getObservations().add(o);
		return observationRepos.save(o);
	}

	@Transactional
	public void supprimer(Long observationId, String emailEnseignant) {
		Observation o = observationRepos.findById(observationId)
				.orElseThrow(() -> new ResourceNotFoundException("Observation", observationId));
		if (!o.getAuteur().getEmail().equalsIgnoreCase(emailEnseignant)) {
			throw new AccessDeniedException("Seul l'auteur peut supprimer cette observation.");
		}
		o.getStage().getObservations().remove(o);
	}
}

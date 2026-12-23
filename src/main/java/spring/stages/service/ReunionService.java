package spring.stages.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.exception.BusinessException;
import spring.stages.exception.ResourceNotFoundException;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;
import spring.stages.model.StatutReunion;
import spring.stages.repository.ReunionRepository;

/** Réunions de suivi, gérées par l'enseignant encadrant. */
@Service
@Transactional(readOnly = true)
public class ReunionService {

	@Autowired
	private ReunionRepository reunionRepos;

	@Autowired
	private StageService stageService;

	@Autowired
	private UtilisateurService utilisateurService;

	public List<Reunion> findByStage(Long stageId) {
		return reunionRepos.findByStageIdOrderByDateHeureDesc(stageId);
	}

	public Reunion findById(Long id) {
		return reunionRepos.findById(id).orElseThrow(() -> new ResourceNotFoundException("Reunion", id));
	}

	/** Prochaines réunions planifiées d'un enseignant (de la plus proche à la plus lointaine). */
	public List<Reunion> findProchaines(String emailEnseignant) {
		return reunionRepos.findByStageEtudiantEncadrantEmailAndStatutAndDateHeureAfterOrderByDateHeureAsc(
				utilisateurService.normaliser(emailEnseignant), StatutReunion.PLANIFIEE, LocalDateTime.now());
	}

	@Transactional
	public Reunion planifier(Long stageId, String emailEnseignant, Reunion reunion) {
		Stage stage = stageService.getPourEnseignant(stageId, emailEnseignant);
		if (reunion.getDateHeure() == null) {
			throw new BusinessException("La date et l'heure de la réunion sont obligatoires.");
		}
		reunion.setId(null);
		reunion.setStatut(StatutReunion.PLANIFIEE);
		reunion.setStage(stage);
		stage.getReunions().add(reunion);
		return reunionRepos.save(reunion);
	}

	@Transactional
	public Reunion modifier(Long reunionId, String emailEnseignant, Reunion donnees) {
		Reunion r = findById(reunionId);
		stageService.getPourEnseignant(r.getStage().getId(), emailEnseignant);
		if (donnees.getDateHeure() == null) {
			throw new BusinessException("La date et l'heure de la réunion sont obligatoires.");
		}
		r.setDateHeure(donnees.getDateHeure());
		r.setLieu(donnees.getLieu());
		r.setOrdreDuJour(donnees.getOrdreDuJour());
		r.setCompteRendu(donnees.getCompteRendu());
		if (donnees.getStatut() != null) {
			r.setStatut(donnees.getStatut());
		}
		return reunionRepos.save(r);
	}

	@Transactional
	public void supprimer(Long reunionId, String emailEnseignant) {
		Reunion r = findById(reunionId);
		Stage stage = stageService.getPourEnseignant(r.getStage().getId(), emailEnseignant);
		stage.getReunions().remove(r);
	}
}

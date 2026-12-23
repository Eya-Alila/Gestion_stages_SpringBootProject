package spring.stages.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.exception.BusinessException;
import spring.stages.exception.ResourceNotFoundException;
import spring.stages.model.EtapeStage;
import spring.stages.model.Stage;
import spring.stages.model.StatutEtape;
import spring.stages.model.StatutStage;
import spring.stages.repository.EtapeStageRepository;

/**
 * Etapes de progression d'un stage. L'encadrant les définit et les valide ;
 * l'étudiant déclare son avancement et soumet l'étape à validation.
 */
@Service
@Transactional(readOnly = true)
public class EtapeService {

	@Autowired
	private EtapeStageRepository etapeRepos;

	@Autowired
	private StageService stageService;

	@Autowired
	private UtilisateurService utilisateurService;

	public List<EtapeStage> findByStage(Long stageId) {
		return etapeRepos.findByStageIdOrderByDateEcheanceAsc(stageId);
	}

	public EtapeStage findById(Long id) {
		return etapeRepos.findById(id).orElseThrow(() -> new ResourceNotFoundException("Etape", id));
	}

	/** Etapes soumises par les étudiants d'un enseignant et en attente de sa validation. */
	public List<EtapeStage> findAValider(String emailEnseignant) {
		return etapeRepos.findByStatutAndStageEtudiantEncadrantEmail(StatutEtape.SOUMISE,
				utilisateurService.normaliser(emailEnseignant));
	}

	// ------------------------------------------------------------------ encadrant

	/** Ajoute une étape à un stage sans contrôle d'encadrement (administration, jeux de données). */
	@Transactional
	public EtapeStage ajouter(Long stageId, EtapeStage etape) {
		return enregistrer(stageService.findById(stageId), etape);
	}

	/** Ajoute une étape à un stage encadré par l'enseignant. */
	@Transactional
	public EtapeStage ajouterPourEnseignant(Long stageId, String emailEnseignant, EtapeStage etape) {
		return enregistrer(stageService.getPourEnseignant(stageId, emailEnseignant), etape);
	}

	private EtapeStage enregistrer(Stage stage, EtapeStage etape) {
		if (stage.getStatut() == StatutStage.ANNULE || stage.getStatut() == StatutStage.TERMINE) {
			throw new BusinessException("Impossible d'ajouter une étape à un stage « " + stage.getStatut().getLibelle() + " ».");
		}
		etape.setId(null);
		etape.setStatut(StatutEtape.A_FAIRE);
		etape.setAvancement(0);
		etape.setStage(stage);
		stage.getEtapes().add(etape);
		return etapeRepos.save(etape);
	}

	@Transactional
	public EtapeStage modifierPourEnseignant(Long etapeId, String emailEnseignant, EtapeStage donnees) {
		EtapeStage etape = findById(etapeId);
		stageService.getPourEnseignant(etape.getStage().getId(), emailEnseignant);
		etape.setTitre(donnees.getTitre());
		etape.setDescription(donnees.getDescription());
		etape.setDateEcheance(donnees.getDateEcheance());
		return etapeRepos.save(etape);
	}

	@Transactional
	public void supprimerPourEnseignant(Long etapeId, String emailEnseignant) {
		EtapeStage etape = findById(etapeId);
		Stage stage = stageService.getPourEnseignant(etape.getStage().getId(), emailEnseignant);
		stage.getEtapes().remove(etape);
	}

	/**
	 * Valide ou refuse une étape soumise par l'étudiant.
	 *
	 * @param accepter {@code true} : étape VALIDEE (100 %) ; {@code false} : REFUSEE (l'étudiant doit la reprendre)
	 */
	@Transactional
	public EtapeStage valider(Long etapeId, String emailEnseignant, boolean accepter, String commentaire) {
		EtapeStage etape = findById(etapeId);
		stageService.getPourEnseignant(etape.getStage().getId(), emailEnseignant);
		if (etape.getStatut() != StatutEtape.SOUMISE) {
			throw new BusinessException("Seule une étape soumise par l'étudiant peut être validée ou refusée.");
		}
		etape.setStatut(accepter ? StatutEtape.VALIDEE : StatutEtape.REFUSEE);
		if (accepter) {
			etape.setAvancement(100);
		}
		etape.setCommentaireEnseignant(commentaire);
		etape.setDateValidation(LocalDateTime.now());
		return etapeRepos.save(etape);
	}

	// ------------------------------------------------------------------ étudiant

	/**
	 * Déclare l'avancement d'une étape (0 à 100 %) et, si {@code soumettre}, la soumet à validation.
	 * Une étape validée n'est plus modifiable ; une étape refusée peut être reprise.
	 */
	@Transactional
	public EtapeStage declarerAvancement(Long etapeId, String emailEtudiant, int avancement, String commentaire,
			boolean soumettre) {
		EtapeStage etape = findById(etapeId);
		Stage stage = stageService.getPourEtudiant(etape.getStage().getId(), emailEtudiant);
		stageService.verifierStageActif(stage);
		if (etape.getStatut() == StatutEtape.VALIDEE) {
			throw new BusinessException("Cette étape est déjà validée par l'encadrant.");
		}
		if (etape.getStatut() == StatutEtape.SOUMISE) {
			throw new BusinessException("Cette étape est en attente de validation par l'encadrant.");
		}
		if (avancement < 0 || avancement > 100) {
			throw new BusinessException("L'avancement doit être compris entre 0 et 100 %.");
		}
		if (soumettre) {
			etape.setAvancement(100);
			etape.setStatut(StatutEtape.SOUMISE);
		} else {
			etape.setAvancement(avancement);
			etape.setStatut(avancement > 0 ? StatutEtape.EN_COURS : StatutEtape.A_FAIRE);
		}
		etape.setCommentaireEtudiant(commentaire);
		etape.setDateDeclaration(LocalDateTime.now());
		if (stage.getStatut() == StatutStage.PLANIFIE) {
			stage.setStatut(StatutStage.EN_COURS);
		}
		return etapeRepos.save(etape);
	}

	/** Vérifie qu'une étape appartient bien au stage donné. */
	public void verifierAppartenance(EtapeStage etape, Stage stage) {
		if (!etape.getStage().getId().equals(stage.getId())) {
			throw new AccessDeniedException("L'étape n'appartient pas à ce stage.");
		}
	}
}

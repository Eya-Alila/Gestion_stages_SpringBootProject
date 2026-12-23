package spring.stages.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.exception.BusinessException;
import spring.stages.exception.ResourceNotFoundException;
import spring.stages.model.Enseignant;
import spring.stages.model.Entreprise;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.model.StatutStage;
import spring.stages.repository.StageRepository;

/**
 * Gestion des stages + contrôle d'accès « métier » : un enseignant n'accède qu'aux stages de ses
 * étudiants, un étudiant qu'à ses propres stages. Ces contrôles sont réutilisés par tous les
 * autres services (étapes, livrables, réunions, observations).
 */
@Service
@Transactional(readOnly = true)
public class StageService {

	private static final List<StatutStage> STATUTS_ACTIFS = List.of(StatutStage.PLANIFIE, StatutStage.EN_COURS);

	@Autowired
	private StageRepository stageRepos;

	@Autowired
	private EtudiantService etudiantService;

	@Autowired
	private EntrepriseService entrepriseService;

	@Autowired
	private UtilisateurService utilisateurService;

	// ------------------------------------------------------------------ consultation

	public List<Stage> findAll() {
		return stageRepos.findAllByOrderByDateDebutDesc();
	}

	public Stage findById(Long id) {
		return stageRepos.findById(id).orElseThrow(() -> new ResourceNotFoundException("Stage", id));
	}

	public List<Stage> findByEtudiantId(Long etudiantId) {
		return stageRepos.findByEtudiantIdOrderByDateDebutDesc(etudiantId);
	}

	/** Stages d'un étudiant identifié par son email de connexion. */
	public List<Stage> findByEtudiant(String emailEtudiant) {
		return stageRepos.findByEtudiantEmailOrderByDateDebutDesc(utilisateurService.normaliser(emailEtudiant));
	}

	/** Stages des étudiants encadrés par l'enseignant identifié par son email de connexion. */
	public List<Stage> findByEncadrant(String emailEnseignant) {
		return stageRepos.findByEtudiantEncadrantEmailOrderByDateDebutDesc(utilisateurService.normaliser(emailEnseignant));
	}

	/**
	 * Stage « courant » d'un étudiant : le stage en cours, à défaut le planifié, à défaut le plus récent.
	 *
	 * @throws ResourceNotFoundException si l'étudiant n'a aucun stage
	 */
	public Stage findStageCourant(String emailEtudiant) {
		List<Stage> stages = findByEtudiant(emailEtudiant);
		for (StatutStage statut : STATUTS_ACTIFS.reversed()) {
			for (Stage s : stages) {
				if (s.getStatut() == statut) {
					return s;
				}
			}
		}
		if (stages.isEmpty()) {
			throw new ResourceNotFoundException("Aucun stage n'est enregistré pour " + emailEtudiant);
		}
		return stages.get(0);
	}

	// ------------------------------------------------------------------ contrôle d'accès

	/** Retourne le stage s'il appartient à un étudiant encadré par cet enseignant. */
	public Stage getPourEnseignant(Long stageId, String emailEnseignant) {
		Stage stage = findById(stageId);
		Enseignant encadrant = stage.getEncadrant();
		if (encadrant == null || !encadrant.getEmail().equalsIgnoreCase(emailEnseignant)) {
			throw new AccessDeniedException("Ce stage n'est pas encadré par " + emailEnseignant);
		}
		return stage;
	}

	/** Retourne le stage s'il appartient à cet étudiant. */
	public Stage getPourEtudiant(Long stageId, String emailEtudiant) {
		Stage stage = findById(stageId);
		if (!stage.getEtudiant().getEmail().equalsIgnoreCase(emailEtudiant)) {
			throw new AccessDeniedException("Ce stage n'appartient pas à " + emailEtudiant);
		}
		return stage;
	}

	/** Les actions de l'étudiant (avancement, livrables) ne sont possibles que sur un stage actif. */
	public void verifierStageActif(Stage stage) {
		if (!STATUTS_ACTIFS.contains(stage.getStatut())) {
			throw new BusinessException("Le stage est « " + stage.getStatut().getLibelle() + " » : aucune modification n'est possible.");
		}
	}

	// ------------------------------------------------------------------ écriture (administrateur)

	@Transactional
	public Stage creer(Long etudiantId, Long entrepriseId, Stage stage) {
		Etudiant etudiant = etudiantService.findById(etudiantId);
		Entreprise entreprise = entrepriseService.findById(entrepriseId);
		stage.setId(null);
		if (stage.getStatut() == null) {
			stage.setStatut(StatutStage.PLANIFIE);
		}
		verifierDates(stage);
		if (STATUTS_ACTIFS.contains(stage.getStatut())
				&& stageRepos.existsByEtudiantIdAndStatutIn(etudiantId, STATUTS_ACTIFS)) {
			throw new BusinessException("L'étudiant " + etudiant.getNomComplet() + " a déjà un stage planifié ou en cours.");
		}
		stage.setEtudiant(etudiant);
		stage.setEntreprise(entreprise);
		etudiant.getStages().add(stage);
		entreprise.getStages().add(stage);
		return stageRepos.save(stage);
	}

	@Transactional
	public Stage modifier(Long id, Long entrepriseId, Stage donnees) {
		Stage s = findById(id);
		verifierDates(donnees);
		StatutStage nouveauStatut = donnees.getStatut() == null ? s.getStatut() : donnees.getStatut();
		if (STATUTS_ACTIFS.contains(nouveauStatut)
				&& stageRepos.existsByEtudiantIdAndStatutInAndIdNot(s.getEtudiant().getId(), STATUTS_ACTIFS, id)) {
			throw new BusinessException("L'étudiant a déjà un autre stage planifié ou en cours.");
		}
		Entreprise nouvelle = entrepriseService.findById(entrepriseId);
		if (!nouvelle.getId().equals(s.getEntreprise().getId())) {
			s.getEntreprise().getStages().remove(s);
			nouvelle.getStages().add(s);
		}
		s.setEntreprise(nouvelle);
		s.setSujet(donnees.getSujet());
		s.setDescription(donnees.getDescription());
		s.setDateDebut(donnees.getDateDebut());
		s.setDateFin(donnees.getDateFin());
		s.setTuteurNom(donnees.getTuteurNom());
		s.setTuteurEmail(donnees.getTuteurEmail());
		s.setStatut(nouveauStatut);
		return stageRepos.save(s);
	}

	@Transactional
	public Stage changerStatut(Long id, StatutStage statut) {
		Stage s = findById(id);
		if (STATUTS_ACTIFS.contains(statut)
				&& stageRepos.existsByEtudiantIdAndStatutInAndIdNot(s.getEtudiant().getId(), STATUTS_ACTIFS, id)) {
			throw new BusinessException("L'étudiant a déjà un autre stage planifié ou en cours.");
		}
		s.setStatut(statut);
		return stageRepos.save(s);
	}

	@Transactional
	public void supprimer(Long id) {
		stageRepos.delete(findById(id));
	}

	private void verifierDates(Stage stage) {
		if (stage.getDateDebut() == null || stage.getDateFin() == null) {
			throw new BusinessException("Les dates de début et de fin sont obligatoires.");
		}
		if (!stage.getDateFin().isAfter(stage.getDateDebut())) {
			throw new BusinessException("La date de fin doit être postérieure à la date de début.");
		}
	}
}

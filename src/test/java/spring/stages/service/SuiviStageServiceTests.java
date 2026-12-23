package spring.stages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.exception.BusinessException;
import spring.stages.model.Enseignant;
import spring.stages.model.Entreprise;
import spring.stages.model.EtapeStage;
import spring.stages.model.Etudiant;
import spring.stages.model.Livrable;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;
import spring.stages.model.StatutEtape;
import spring.stages.model.StatutStage;
import spring.stages.model.TypeObservation;

/** Tests de la couche métier : règles de gestion, contrôle d'accès par encadrant / étudiant, statistiques. */
@SpringBootTest
@Transactional
class SuiviStageServiceTests {

	@Autowired
	private EtudiantService etudiantService;
	@Autowired
	private EnseignantService enseignantService;
	@Autowired
	private EntrepriseService entrepriseService;
	@Autowired
	private StageService stageService;
	@Autowired
	private EtapeService etapeService;
	@Autowired
	private LivrableService livrableService;
	@Autowired
	private ReunionService reunionService;
	@Autowired
	private ObservationService observationService;
	@Autowired
	private StatistiqueService statistiqueService;

	private Enseignant sami;
	private Enseignant leila;
	private Etudiant yassine;
	private Entreprise vermeg;
	private Stage stage;

	@BeforeEach
	void init() {
		sami = enseignantService.creer(new Enseignant("Ben Salah", "Sami", "sami@iit.tn", "Info", "GL"), "pwd");
		leila = enseignantService.creer(new Enseignant("Trabelsi", "Leila", "leila@iit.tn", "Info", "Reseaux"), "pwd");
		yassine = etudiantService.creer(new Etudiant("Gharbi", "Yassine", "yassine@iit.tn", "E001", "3GLID", "3"), "pwd");
		etudiantService.affecterEncadrant(yassine.getId(), sami.getId());
		vermeg = entrepriseService.creer(new Entreprise("Vermeg", "Finance", "Lac", "Tunis", "v@v.tn", "71"));

		Stage s = new Stage("Sujet", "Desc", LocalDate.now(), LocalDate.now().plusMonths(3));
		s.setStatut(StatutStage.EN_COURS);
		stage = stageService.creer(yassine.getId(), vermeg.getId(), s);
	}

	@Test
	void creationRefuseLesDoublonsEtLesDatesIncoherentes() {
		assertThatThrownBy(() -> etudiantService.creer(new Etudiant("X", "Y", "YASSINE@iit.tn", "E999", "f", "n"), "pwd"))
				.isInstanceOf(BusinessException.class).hasMessageContaining("déjà utilisée");
		assertThatThrownBy(() -> etudiantService.creer(new Etudiant("X", "Y", "x@iit.tn", "E001", "f", "n"), "pwd"))
				.isInstanceOf(BusinessException.class).hasMessageContaining("numéro étudiant");

		Etudiant autre = etudiantService.creer(new Etudiant("A", "B", "a@iit.tn", "E002", "f", "n"), "pwd");
		Stage dateKo = new Stage("S", "D", LocalDate.now().plusDays(10), LocalDate.now());
		assertThatThrownBy(() -> stageService.creer(autre.getId(), vermeg.getId(), dateKo))
				.isInstanceOf(BusinessException.class).hasMessageContaining("date de fin");
	}

	@Test
	void unEtudiantNaQuUnStageActif() {
		Stage deuxieme = new Stage("Autre", "D", LocalDate.now(), LocalDate.now().plusMonths(1));
		assertThatThrownBy(() -> stageService.creer(yassine.getId(), vermeg.getId(), deuxieme))
				.isInstanceOf(BusinessException.class).hasMessageContaining("déjà un stage");
	}

	@Test
	void accesLimiteAuxStagesDeSesEtudiants() {
		assertThat(stageService.getPourEnseignant(stage.getId(), "sami@iit.tn")).isNotNull();
		assertThatThrownBy(() -> stageService.getPourEnseignant(stage.getId(), "leila@iit.tn"))
				.isInstanceOf(AccessDeniedException.class);
		assertThatThrownBy(() -> stageService.getPourEtudiant(stage.getId(), "autre@iit.tn"))
				.isInstanceOf(AccessDeniedException.class);
		assertThat(stageService.findByEncadrant("sami@iit.tn")).hasSize(1);
		assertThat(stageService.findByEncadrant("leila@iit.tn")).isEmpty();
	}

	@Test
	void cycleDeVieDUneEtape_declarationPuisValidation() {
		EtapeStage etape = etapeService.ajouterPourEnseignant(stage.getId(), "sami@iit.tn",
				new EtapeStage("Conception", "UML", LocalDate.now().plusDays(7)));
		assertThat(etape.getStatut()).isEqualTo(StatutEtape.A_FAIRE);

		// l'étudiant déclare 40 % puis soumet
		etape = etapeService.declarerAvancement(etape.getId(), "yassine@iit.tn", 40, "en cours", false);
		assertThat(etape.getStatut()).isEqualTo(StatutEtape.EN_COURS);
		assertThat(etape.getAvancement()).isEqualTo(40);

		final Long etapeId = etape.getId();
		assertThatThrownBy(() -> etapeService.valider(etapeId, "sami@iit.tn", true, "ok"))
				.as("on ne valide pas une étape non soumise").isInstanceOf(BusinessException.class);
		assertThatThrownBy(() -> etapeService.declarerAvancement(etapeId, "yassine@iit.tn", 150, "", false))
				.isInstanceOf(BusinessException.class);

		etape = etapeService.declarerAvancement(etapeId, "yassine@iit.tn", 100, "terminé", true);
		assertThat(etape.getStatut()).isEqualTo(StatutEtape.SOUMISE);
		assertThat(etapeService.findAValider("sami@iit.tn")).hasSize(1);

		// seul l'encadrant peut valider
		assertThatThrownBy(() -> etapeService.valider(etapeId, "leila@iit.tn", true, "ok"))
				.isInstanceOf(AccessDeniedException.class);
		etape = etapeService.valider(etapeId, "sami@iit.tn", true, "Bien");
		assertThat(etape.getStatut()).isEqualTo(StatutEtape.VALIDEE);
		assertThat(etape.getCommentaireEnseignant()).isEqualTo("Bien");
		assertThat(stageService.findById(stage.getId()).getAvancementGlobal()).isEqualTo(100);

		assertThatThrownBy(() -> etapeService.declarerAvancement(etapeId, "yassine@iit.tn", 10, "", false))
				.isInstanceOf(BusinessException.class).hasMessageContaining("validée");
	}

	@Test
	void etapeRefuseePeutEtreReprise() {
		EtapeStage etape = etapeService.ajouter(stage.getId(), new EtapeStage("Dev", "d", LocalDate.now().plusDays(7)));
		etapeService.declarerAvancement(etape.getId(), "yassine@iit.tn", 100, "fini", true);
		etape = etapeService.valider(etape.getId(), "sami@iit.tn", false, "Incomplet");
		assertThat(etape.getStatut()).isEqualTo(StatutEtape.REFUSEE);

		etape = etapeService.declarerAvancement(etape.getId(), "yassine@iit.tn", 80, "repris", false);
		assertThat(etape.getStatut()).isEqualTo(StatutEtape.EN_COURS);
	}

	@Test
	void livrablesReunionsEtObservations() {
		Livrable l = livrableService.deposer(stage.getId(), "yassine@iit.tn",
				new Livrable("Rapport", "v1", "https://git.example/rapport"), null);
		assertThat(l.getId()).isNotNull();
		assertThat(livrableService.findByStage(stage.getId())).hasSize(1);
		assertThatThrownBy(() -> livrableService.deposer(stage.getId(), "yassine@iit.tn", new Livrable("Vide", null, null), null))
				.isInstanceOf(BusinessException.class);
		assertThatThrownBy(() -> livrableService.deposer(stage.getId(), "autre@iit.tn", new Livrable("X", "d", "l"), null))
				.isInstanceOf(AccessDeniedException.class);

		Reunion r = reunionService.planifier(stage.getId(), "sami@iit.tn",
				new Reunion(LocalDateTime.now().plusDays(3), "B12", "Point d'étape"));
		assertThat(reunionService.findProchaines("sami@iit.tn")).extracting(Reunion::getId).contains(r.getId());
		assertThatThrownBy(() -> reunionService.planifier(stage.getId(), "leila@iit.tn", new Reunion(LocalDateTime.now(), "x", "y")))
				.isInstanceOf(AccessDeniedException.class);

		observationService.ajouter(stage.getId(), "sami@iit.tn", TypeObservation.RECOMMANDATION, "Ecrire des tests");
		assertThat(observationService.findByStage(stage.getId())).hasSize(1);
		assertThatThrownBy(() -> observationService.ajouter(stage.getId(), "sami@iit.tn", TypeObservation.OBSERVATION, " "))
				.isInstanceOf(BusinessException.class);
	}

	@Test
	void suppressionsEtRegles() {
		assertThatThrownBy(() -> entrepriseService.supprimer(vermeg.getId()))
				.isInstanceOf(BusinessException.class).hasMessageContaining("stages");
		observationService.ajouter(stage.getId(), "sami@iit.tn", TypeObservation.OBSERVATION, "ras");
		assertThatThrownBy(() -> enseignantService.supprimer(sami.getId())).isInstanceOf(BusinessException.class);

		// Un enseignant sans observation peut être supprimé : ses étudiants redeviennent sans encadrant
		Etudiant autre = etudiantService.creer(new Etudiant("A", "B", "a@iit.tn", "E002", "f", "n"), "pwd");
		etudiantService.affecterEncadrant(autre.getId(), leila.getId());
		enseignantService.supprimer(leila.getId());
		assertThat(etudiantService.findById(autre.getId()).getEncadrant()).isNull();

		etudiantService.supprimer(yassine.getId());
		assertThat(stageService.findAll()).isEmpty();
	}

	@Test
	void statistiques() {
		etudiantService.creer(new Etudiant("A", "B", "a@iit.tn", "E002", "f", "n"), "pwd");
		EtapeStage etape = etapeService.ajouter(stage.getId(), new EtapeStage("E", "d", LocalDate.now().plusDays(5)));
		etapeService.declarerAvancement(etape.getId(), "yassine@iit.tn", 100, "ok", true);

		StatistiquesStages stats = statistiqueService.calculer();
		assertThat(stats.totalEtudiants()).isEqualTo(2);
		assertThat(stats.totalEnseignants()).isEqualTo(2);
		assertThat(stats.totalStages()).isEqualTo(1);
		assertThat(stats.stagesParStatut().get(StatutStage.EN_COURS)).isEqualTo(1);
		assertThat(stats.etudiantsSansEncadrant()).isEqualTo(1);
		assertThat(stats.etapesAValider()).isEqualTo(1);
		assertThat(stats.stagesParEntreprise()).hasSize(1);
		assertThat(stats.avancementMoyen()).isEqualTo(100.0);
	}
}

package spring.stages.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import spring.stages.model.Enseignant;
import spring.stages.model.Entreprise;
import spring.stages.model.EtapeStage;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.model.StatutStage;

/** Tests de persistance : mapping JPA, relations et requêtes dérivées. */
@DataJpaTest
class StageRepositoryTests {

	@Autowired
	private StageRepository stageRepos;
	@Autowired
	private EtudiantRepository etudiantRepos;
	@Autowired
	private EnseignantRepository enseignantRepos;
	@Autowired
	private EntrepriseRepository entrepriseRepos;
	@Autowired
	private UtilisateurRepository utilisateurRepos;

	private Etudiant etudiant;
	private Entreprise entreprise;

	@BeforeEach
	void init() {
		Enseignant enseignant = new Enseignant("Ben Salah", "Sami", "sami@iit.tn", "Informatique", "GL");
		enseignant.setMotDePasse("x");
		enseignant = enseignantRepos.save(enseignant);

		etudiant = new Etudiant("Gharbi", "Yassine", "yassine@iit.tn", "E001", "3GLID", "3");
		etudiant.setMotDePasse("x");
		etudiant.setEncadrant(enseignant);
		etudiant = etudiantRepos.save(etudiant);

		entreprise = entrepriseRepos.save(new Entreprise("Vermeg", "Finance", "Lac 2", "Tunis", "v@v.tn", "71"));
	}

	private Stage creerStage(StatutStage statut) {
		Stage s = new Stage("Sujet", "Description", LocalDate.now(), LocalDate.now().plusMonths(3));
		s.setStatut(statut);
		s.setEtudiant(etudiant);
		s.setEntreprise(entreprise);
		return stageRepos.save(s);
	}

	@Test
	void enregistreEtRetrouveUnStageParEmailEtudiantEtEncadrant() {
		creerStage(StatutStage.EN_COURS);

		assertThat(stageRepos.findByEtudiantEmailOrderByDateDebutDesc("yassine@iit.tn")).hasSize(1);
		assertThat(stageRepos.findByEtudiantEncadrantEmailOrderByDateDebutDesc("sami@iit.tn")).hasSize(1);
		assertThat(stageRepos.findByEtudiantEncadrantEmailOrderByDateDebutDesc("autre@iit.tn")).isEmpty();
	}

	@Test
	void comptageParStatutEtParEntreprise() {
		creerStage(StatutStage.TERMINE);
		creerStage(StatutStage.EN_COURS);

		assertThat(stageRepos.countByStatut(StatutStage.TERMINE)).isEqualTo(1);
		assertThat(stageRepos.existsByEtudiantIdAndStatutIn(etudiant.getId(), List.of(StatutStage.EN_COURS))).isTrue();
		assertThat(stageRepos.existsByEntrepriseId(entreprise.getId())).isTrue();

		List<Object[]> parEntreprise = stageRepos.compterParEntreprise();
		assertThat(parEntreprise).hasSize(1);
		assertThat(parEntreprise.get(0)[0]).isEqualTo("Vermeg");
		assertThat(((Number) parEntreprise.get(0)[1]).longValue()).isEqualTo(2);
	}

	@Test
	void cascadeEtapesEtCalculDeLAvancementGlobal() {
		Stage stage = creerStage(StatutStage.EN_COURS);
		EtapeStage e1 = new EtapeStage("E1", "d", LocalDate.now().plusDays(5));
		e1.setAvancement(100);
		EtapeStage e2 = new EtapeStage("E2", "d", LocalDate.now().plusDays(10));
		e2.setAvancement(50);
		e1.setStage(stage);
		e2.setStage(stage);
		stage.getEtapes().add(e1);
		stage.getEtapes().add(e2);
		stage = stageRepos.saveAndFlush(stage);

		assertThat(stage.getEtapes()).allSatisfy(e -> assertThat(e.getId()).isNotNull());
		assertThat(stage.getAvancementGlobal()).isEqualTo(75);
	}

	@Test
	void emailUniqueEtHeritageJoined() {
		assertThat(utilisateurRepos.existsByEmail("yassine@iit.tn")).isTrue();
		assertThat(utilisateurRepos.findByEmail("sami@iit.tn")).get().isInstanceOf(Enseignant.class);
		assertThat(etudiantRepos.findByEncadrantIsNullOrderByNomAsc()).isEmpty();
		assertThat(etudiantRepos.findByEncadrantEmailOrderByNomAsc("sami@iit.tn")).hasSize(1);
	}
}

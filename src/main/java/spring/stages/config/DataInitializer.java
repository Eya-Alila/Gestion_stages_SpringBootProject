package spring.stages.config;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import spring.stages.model.Enseignant;
import spring.stages.model.Entreprise;
import spring.stages.model.EtapeStage;
import spring.stages.model.Etudiant;
import spring.stages.model.Livrable;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;
import spring.stages.model.StatutStage;
import spring.stages.model.TypeObservation;
import spring.stages.service.EnseignantService;
import spring.stages.service.EntrepriseService;
import spring.stages.service.EtapeService;
import spring.stages.service.EtudiantService;
import spring.stages.service.LivrableService;
import spring.stages.service.ObservationService;
import spring.stages.service.ReunionService;
import spring.stages.service.StageService;
import spring.stages.service.UtilisateurService;

/**
 * Jeu de données de démonstration, créé au premier démarrage (base vide) si
 * {@code app.seed.enabled=true}. Il passe par la couche service, comme le reste de l'application.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

	@Autowired
	private UtilisateurService utilisateurService;
	@Autowired
	private EnseignantService enseignantService;
	@Autowired
	private EtudiantService etudiantService;
	@Autowired
	private EntrepriseService entrepriseService;
	@Autowired
	private StageService stageService;
	@Autowired
	private EtapeService etapeService;
	@Autowired
	private ReunionService reunionService;
	@Autowired
	private ObservationService observationService;
	@Autowired
	private LivrableService livrableService;

	@Override
	public void run(String... args) {
		if (utilisateurService.compterAdministrateurs() > 0) {
			return; // base déjà initialisée
		}

		utilisateurService.creerAdministrateur("Hamdi", "Nabil", "admin@iit.tn", "admin123");

		Enseignant sami = enseignantService.creer(
				new Enseignant("Ben Salah", "Sami", "sami.bensalah@iit.tn", "Informatique", "Génie logiciel"), "ens123");
		Enseignant leila = enseignantService.creer(
				new Enseignant("Trabelsi", "Leila", "leila.trabelsi@iit.tn", "Informatique", "Réseaux et cloud"), "ens123");

		Etudiant yassine = etudiantService.creer(
				new Etudiant("Gharbi", "Yassine", "yassine.gharbi@iit.tn", "E2026001", "3GLID", "3ème année"), "etu123");
		Etudiant ines = etudiantService.creer(
				new Etudiant("Mansouri", "Ines", "ines.mansouri@iit.tn", "E2026002", "3GLID", "3ème année"), "etu123");
		etudiantService.creer(
				new Etudiant("Jlassi", "Karim", "karim.jlassi@iit.tn", "E2026003", "3GLID", "3ème année"), "etu123");

		etudiantService.affecterEncadrant(yassine.getId(), sami.getId());
		etudiantService.affecterEncadrant(ines.getId(), leila.getId());

		Entreprise vermeg = entrepriseService.creer(new Entreprise("Vermeg", "Finance et assurance", "Lac 2", "Tunis",
				"stages@vermeg.example", "+216 71 000 001"));
		Entreprise talan = entrepriseService.creer(new Entreprise("Talan Tunisie", "Conseil et ingénierie IT",
				"Les Berges du Lac", "Tunis", "rh@talan.example", "+216 71 000 002"));
		entrepriseService.creer(new Entreprise("Sofrecom Tunisie", "Télécoms", "Centre Urbain Nord", "Tunis",
				"recrutement@sofrecom.example", "+216 71 000 003"));

		LocalDate aujourdhui = LocalDate.now();

		// --- Stage en cours de Yassine chez Vermeg, encadré par Sami Ben Salah
		Stage stageYassine = new Stage("Plateforme de suivi des déploiements applicatifs",
				"Conception et développement d'une plateforme web de suivi des déploiements (Spring Boot, Docker).",
				aujourdhui.minusMonths(1), aujourdhui.plusMonths(4));
		stageYassine.setStatut(StatutStage.EN_COURS);
		stageYassine.setTuteurNom("Mehdi Chaabane");
		stageYassine.setTuteurEmail("mehdi.chaabane@vermeg.example");
		stageYassine = stageService.creer(yassine.getId(), vermeg.getId(), stageYassine);

		EtapeStage analyse = etapeService.ajouter(stageYassine.getId(),
				new EtapeStage("Analyse et cahier des charges", "Recueil des besoins et rédaction du cahier des charges.", aujourdhui.minusDays(10)));
		EtapeStage conception = etapeService.ajouter(stageYassine.getId(),
				new EtapeStage("Conception UML", "Diagrammes de cas d'utilisation, de classes et de séquence.", aujourdhui.plusDays(10)));
		EtapeStage dev = etapeService.ajouter(stageYassine.getId(),
				new EtapeStage("Développement du backend", "API REST, persistance et sécurité.", aujourdhui.plusMonths(2)));
		etapeService.ajouter(stageYassine.getId(),
				new EtapeStage("Tests et déploiement", "Tests d'intégration et conteneurisation.", aujourdhui.plusMonths(3)));

		etapeService.declarerAvancement(analyse.getId(), yassine.getEmail(), 100, "Cahier des charges remis au tuteur.", true);
		etapeService.valider(analyse.getId(), sami.getEmail(), true, "Très bon travail, besoins bien formalisés.");
		etapeService.declarerAvancement(conception.getId(), yassine.getEmail(), 100, "Diagrammes de classes et de séquence terminés.", true);
		etapeService.declarerAvancement(dev.getId(), yassine.getEmail(), 40, "Entités JPA et premiers services réalisés.", false);

		Reunion reunion = new Reunion(LocalDateTime.now().minusDays(7).withHour(10).withMinute(0).withSecond(0).withNano(0),
				"IIT - Bureau B12", "Point sur l'analyse et planning de la conception");
		reunion.setCompteRendu("Analyse validée. Démarrer la conception UML et préparer le diagramme de paquetages.");
		reunion = reunionService.planifier(stageYassine.getId(), sami.getEmail(), reunion);
		reunion.setStatut(spring.stages.model.StatutReunion.TENUE);
		reunionService.modifier(reunion.getId(), sami.getEmail(), reunion);
		reunionService.planifier(stageYassine.getId(), sami.getEmail(),
				new Reunion(LocalDateTime.now().plusDays(6).withHour(14).withMinute(30).withSecond(0).withNano(0),
						"Visioconférence (Teams)", "Revue de la conception et début du développement"));

		observationService.ajouter(stageYassine.getId(), sami.getEmail(), TypeObservation.OBSERVATION,
				"Bonne autonomie. Pense à documenter tes choix d'architecture dans le rapport.");
		observationService.ajouter(stageYassine.getId(), sami.getEmail(), TypeObservation.RECOMMANDATION,
				"Prévoir des tests unitaires dès le développement des services métier.");

		livrableService.deposer(stageYassine.getId(), yassine.getEmail(),
				new Livrable("Cahier des charges v1", "Document PDF du cahier des charges.", "https://drive.example.com/cahier-des-charges-v1"),
				analyse.getId());
		livrableService.deposer(stageYassine.getId(), yassine.getEmail(),
				new Livrable("Dépôt Git du projet", "Code source de la plateforme.", "https://github.com/yassine-gharbi/suivi-deploiements"),
				null);

		// --- Stage planifié d'Ines chez Talan, encadré par Leila Trabelsi
		Stage stageInes = new Stage("Migration d'une application vers une architecture micro-services",
				"Etude de l'existant et migration progressive vers des micro-services conteneurisés.",
				aujourdhui.plusWeeks(2), aujourdhui.plusMonths(5));
		stageInes.setTuteurNom("Salma Riahi");
		stageInes.setTuteurEmail("salma.riahi@talan.example");
		stageInes = stageService.creer(ines.getId(), talan.getId(), stageInes);
		etapeService.ajouter(stageInes.getId(),
				new EtapeStage("Etude de l'existant", "Audit technique de l'application monolithique.", aujourdhui.plusMonths(1)));
		etapeService.ajouter(stageInes.getId(),
				new EtapeStage("Découpage en services", "Identification des domaines fonctionnels.", aujourdhui.plusMonths(2)));
	}
}

package spring.stages.service;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.model.Role;
import spring.stages.model.Stage;
import spring.stages.model.StatutEtape;
import spring.stages.model.StatutReunion;
import spring.stages.model.StatutStage;
import spring.stages.repository.EntrepriseRepository;
import spring.stages.repository.EtapeStageRepository;
import spring.stages.repository.EtudiantRepository;
import spring.stages.repository.ReunionRepository;
import spring.stages.repository.StageRepository;
import spring.stages.repository.UtilisateurRepository;
import spring.stages.service.StatistiquesStages.StagesParEntreprise;

@Service
@Transactional(readOnly = true)
public class StatistiqueService {

	@Autowired
	private UtilisateurRepository utilisateurRepos;

	@Autowired
	private EtudiantRepository etudiantRepos;

	@Autowired
	private EntrepriseRepository entrepriseRepos;

	@Autowired
	private StageRepository stageRepos;

	@Autowired
	private EtapeStageRepository etapeRepos;

	@Autowired
	private ReunionRepository reunionRepos;

	public StatistiquesStages calculer() {
		Map<StatutStage, Long> parStatut = new EnumMap<>(StatutStage.class);
		for (StatutStage statut : StatutStage.values()) {
			parStatut.put(statut, stageRepos.countByStatut(statut));
		}

		List<StagesParEntreprise> parEntreprise = new ArrayList<>();
		for (Object[] ligne : stageRepos.compterParEntreprise()) {
			parEntreprise.add(new StagesParEntreprise((String) ligne[0], ((Number) ligne[1]).longValue()));
		}

		// Avancement moyen des stages en cours
		double somme = 0;
		int nombre = 0;
		for (Stage s : stageRepos.findAll()) {
			if (s.getStatut() == StatutStage.EN_COURS) {
				somme += s.getAvancementGlobal();
				nombre++;
			}
		}

		return new StatistiquesStages(
				utilisateurRepos.countByRole(Role.ETUDIANT),
				utilisateurRepos.countByRole(Role.ENSEIGNANT),
				entrepriseRepos.count(),
				stageRepos.count(),
				parStatut,
				parEntreprise,
				etudiantRepos.countByEncadrantIsNull(),
				etapeRepos.countByStatut(StatutEtape.SOUMISE),
				reunionRepos.countByStatut(StatutReunion.PLANIFIEE),
				nombre == 0 ? 0 : Math.round(somme / nombre * 10) / 10.0);
	}
}

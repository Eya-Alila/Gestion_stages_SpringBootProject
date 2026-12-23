package spring.stages.service;

import java.util.List;
import java.util.Map;

import spring.stages.model.StatutStage;

/** Tableau de bord statistique de l'administrateur pédagogique. */
public record StatistiquesStages(
		long totalEtudiants,
		long totalEnseignants,
		long totalEntreprises,
		long totalStages,
		Map<StatutStage, Long> stagesParStatut,
		List<StagesParEntreprise> stagesParEntreprise,
		long etudiantsSansEncadrant,
		long etapesAValider,
		long reunionsPlanifiees,
		double avancementMoyen) {

	/** Nombre de stages accueillis par une entreprise. */
	public record StagesParEntreprise(String entreprise, long nombre) {
	}
}

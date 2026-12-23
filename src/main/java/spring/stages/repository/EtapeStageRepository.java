package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.EtapeStage;
import spring.stages.model.StatutEtape;

public interface EtapeStageRepository extends JpaRepository<EtapeStage, Long> {

	List<EtapeStage> findByStageIdOrderByDateEcheanceAsc(Long stageId);

	long countByStatut(StatutEtape statut);

	// Etapes a valider par un enseignant
	List<EtapeStage> findByStatutAndStageEtudiantEncadrantEmail(StatutEtape statut, String email);

	long countByStatutAndStageEtudiantEncadrantEmail(StatutEtape statut, String email);
}

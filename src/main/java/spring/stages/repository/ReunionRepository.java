package spring.stages.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Reunion;
import spring.stages.model.StatutReunion;

public interface ReunionRepository extends JpaRepository<Reunion, Long> {

	List<Reunion> findByStageIdOrderByDateHeureDesc(Long stageId);

	long countByStatut(StatutReunion statut);

	// Prochaines reunions d'un enseignant
	List<Reunion> findByStageEtudiantEncadrantEmailAndStatutAndDateHeureAfterOrderByDateHeureAsc(String email,
			StatutReunion statut, LocalDateTime date);
}

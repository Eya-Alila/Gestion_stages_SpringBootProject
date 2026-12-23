package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import spring.stages.model.Stage;
import spring.stages.model.StatutStage;

public interface StageRepository extends JpaRepository<Stage, Long> {

	List<Stage> findAllByOrderByDateDebutDesc();

	// Stages d'un etudiant (identifie par son email de connexion)
	List<Stage> findByEtudiantEmailOrderByDateDebutDesc(String email);

	List<Stage> findByEtudiantIdOrderByDateDebutDesc(Long etudiantId);

	// Stages des etudiants encadres par un enseignant
	List<Stage> findByEtudiantEncadrantEmailOrderByDateDebutDesc(String email);

	boolean existsByEntrepriseId(Long entrepriseId);

	boolean existsByEtudiantIdAndStatutIn(Long etudiantId, List<StatutStage> statuts);

	boolean existsByEtudiantIdAndStatutInAndIdNot(Long etudiantId, List<StatutStage> statuts, Long id);

	long countByStatut(StatutStage statut);

	// Statistiques : nombre de stages par entreprise
	@Query("select s.entreprise.nom, count(s) from Stage s group by s.entreprise.nom order by count(s) desc, s.entreprise.nom")
	List<Object[]> compterParEntreprise();
}

package spring.stages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

	Optional<Etudiant> findByEmail(String email);

	boolean existsByNumeroEtudiant(String numeroEtudiant);

	boolean existsByNumeroEtudiantAndIdNot(String numeroEtudiant, Long id);

	List<Etudiant> findAllByOrderByNomAscPrenomAsc();

	// Etudiants affectes a un enseignant
	List<Etudiant> findByEncadrantEmailOrderByNomAsc(String email);

	// Etudiants sans enseignant encadrant
	List<Etudiant> findByEncadrantIsNullOrderByNomAsc();

	long countByEncadrantIsNull();
}

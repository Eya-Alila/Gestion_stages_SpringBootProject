package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Entreprise;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

	boolean existsByNomIgnoreCase(String nom);

	boolean existsByNomIgnoreCaseAndIdNot(String nom, Long id);

	List<Entreprise> findAllByOrderByNomAsc();
}

package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Observation;

public interface ObservationRepository extends JpaRepository<Observation, Long> {

	List<Observation> findByStageIdOrderByDateCreationDesc(Long stageId);

	boolean existsByAuteurId(Long enseignantId);
}

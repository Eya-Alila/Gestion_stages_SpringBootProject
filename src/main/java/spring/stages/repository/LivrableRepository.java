package spring.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Livrable;

public interface LivrableRepository extends JpaRepository<Livrable, Long> {

	List<Livrable> findByStageIdOrderByDateDepotDesc(Long stageId);
}

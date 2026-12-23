package spring.stages.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.exception.BusinessException;
import spring.stages.exception.ResourceNotFoundException;
import spring.stages.model.EtapeStage;
import spring.stages.model.Livrable;
import spring.stages.model.Stage;
import spring.stages.repository.LivrableRepository;

/** Livrables (informations ou liens) déposés par l'étudiant sur son stage. */
@Service
@Transactional(readOnly = true)
public class LivrableService {

	@Autowired
	private LivrableRepository livrableRepos;

	@Autowired
	private StageService stageService;

	@Autowired
	private EtapeService etapeService;

	public List<Livrable> findByStage(Long stageId) {
		return livrableRepos.findByStageIdOrderByDateDepotDesc(stageId);
	}

	public Livrable findById(Long id) {
		return livrableRepos.findById(id).orElseThrow(() -> new ResourceNotFoundException("Livrable", id));
	}

	/**
	 * Dépose un livrable sur le stage de l'étudiant.
	 *
	 * @param etapeId étape concernée (facultatif)
	 */
	@Transactional
	public Livrable deposer(Long stageId, String emailEtudiant, Livrable livrable, Long etapeId) {
		Stage stage = stageService.getPourEtudiant(stageId, emailEtudiant);
		stageService.verifierStageActif(stage);
		if ((livrable.getLien() == null || livrable.getLien().isBlank())
				&& (livrable.getDescription() == null || livrable.getDescription().isBlank())) {
			throw new BusinessException("Un livrable doit comporter un lien ou une description.");
		}
		if (etapeId != null) {
			EtapeStage etape = etapeService.findById(etapeId);
			etapeService.verifierAppartenance(etape, stage);
			livrable.setEtape(etape);
		}
		livrable.setId(null);
		livrable.setDateDepot(LocalDateTime.now());
		livrable.setStage(stage);
		stage.getLivrables().add(livrable);
		return livrableRepos.save(livrable);
	}

	@Transactional
	public void supprimer(Long livrableId, String emailEtudiant) {
		Livrable livrable = findById(livrableId);
		if (!livrable.getStage().getEtudiant().getEmail().equalsIgnoreCase(emailEtudiant)) {
			throw new AccessDeniedException("Ce livrable n'appartient pas à " + emailEtudiant);
		}
		livrable.getStage().getLivrables().remove(livrable);
	}
}

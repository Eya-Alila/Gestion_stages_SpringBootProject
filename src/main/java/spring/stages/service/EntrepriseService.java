package spring.stages.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.exception.BusinessException;
import spring.stages.exception.ResourceNotFoundException;
import spring.stages.model.Entreprise;
import spring.stages.repository.EntrepriseRepository;
import spring.stages.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class EntrepriseService {

	@Autowired
	private EntrepriseRepository entrepriseRepos;

	@Autowired
	private StageRepository stageRepos;

	public List<Entreprise> findAll() {
		return entrepriseRepos.findAllByOrderByNomAsc();
	}

	public Entreprise findById(Long id) {
		return entrepriseRepos.findById(id).orElseThrow(() -> new ResourceNotFoundException("Entreprise", id));
	}

	@Transactional
	public Entreprise creer(Entreprise entreprise) {
		entreprise.setId(null);
		if (entrepriseRepos.existsByNomIgnoreCase(entreprise.getNom())) {
			throw new BusinessException("L'entreprise '" + entreprise.getNom() + "' existe déjà.");
		}
		return entrepriseRepos.save(entreprise);
	}

	@Transactional
	public Entreprise modifier(Long id, Entreprise donnees) {
		Entreprise e = findById(id);
		if (entrepriseRepos.existsByNomIgnoreCaseAndIdNot(donnees.getNom(), id)) {
			throw new BusinessException("L'entreprise '" + donnees.getNom() + "' existe déjà.");
		}
		e.setNom(donnees.getNom());
		e.setSecteur(donnees.getSecteur());
		e.setAdresse(donnees.getAdresse());
		e.setVille(donnees.getVille());
		e.setEmail(donnees.getEmail());
		e.setTelephone(donnees.getTelephone());
		e.setSiteWeb(donnees.getSiteWeb());
		return entrepriseRepos.save(e);
	}

	@Transactional
	public void supprimer(Long id) {
		Entreprise e = findById(id);
		if (stageRepos.existsByEntrepriseId(id)) {
			throw new BusinessException("Impossible de supprimer l'entreprise '" + e.getNom() + "' : des stages y sont rattachés.");
		}
		entrepriseRepos.delete(e);
	}
}

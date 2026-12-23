package spring.stages.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.exception.BusinessException;
import spring.stages.exception.ResourceNotFoundException;
import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;
import spring.stages.model.Role;
import spring.stages.repository.EnseignantRepository;
import spring.stages.repository.ObservationRepository;

@Service
@Transactional(readOnly = true)
public class EnseignantService {

	@Autowired
	private EnseignantRepository enseignantRepos;

	@Autowired
	private ObservationRepository observationRepos;

	@Autowired
	private UtilisateurService utilisateurService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	public List<Enseignant> findAll() {
		return enseignantRepos.findAllByOrderByNomAscPrenomAsc();
	}

	public Enseignant findById(Long id) {
		return enseignantRepos.findById(id).orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));
	}

	public Enseignant findByEmail(String email) {
		return enseignantRepos.findByEmail(utilisateurService.normaliser(email))
				.orElseThrow(() -> new ResourceNotFoundException("Enseignant introuvable (email = " + email + ")"));
	}

	@Transactional
	public Enseignant creer(Enseignant enseignant, String motDePasse) {
		enseignant.setId(null);
		enseignant.setRole(Role.ENSEIGNANT);
		enseignant.setEmail(utilisateurService.normaliser(enseignant.getEmail()));
		utilisateurService.verifierEmailDisponible(enseignant.getEmail(), null);
		enseignant.setMotDePasse(passwordEncoder.encode(motDePasse));
		return enseignantRepos.save(enseignant);
	}

	/** Met à jour l'enseignant ; le mot de passe n'est changé que si {@code nouveauMotDePasse} est renseigné. */
	@Transactional
	public Enseignant modifier(Long id, Enseignant donnees, String nouveauMotDePasse) {
		Enseignant e = findById(id);
		String email = utilisateurService.normaliser(donnees.getEmail());
		utilisateurService.verifierEmailDisponible(email, id);
		e.setNom(donnees.getNom());
		e.setPrenom(donnees.getPrenom());
		e.setEmail(email);
		e.setDepartement(donnees.getDepartement());
		e.setSpecialite(donnees.getSpecialite());
		if (nouveauMotDePasse != null && !nouveauMotDePasse.isBlank()) {
			e.setMotDePasse(passwordEncoder.encode(nouveauMotDePasse));
		}
		return enseignantRepos.save(e);
	}

	/** Supprime l'enseignant : ses étudiants redeviennent « sans encadrant ». */
	@Transactional
	public void supprimer(Long id) {
		Enseignant e = findById(id);
		if (observationRepos.existsByAuteurId(id)) {
			throw new BusinessException("Impossible de supprimer cet enseignant : il a rédigé des observations de suivi.");
		}
		for (Etudiant etudiant : e.getEtudiants()) {
			etudiant.setEncadrant(null);
		}
		enseignantRepos.delete(e);
	}
}

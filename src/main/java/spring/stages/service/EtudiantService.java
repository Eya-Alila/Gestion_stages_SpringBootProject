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
import spring.stages.repository.EtudiantRepository;

@Service
@Transactional(readOnly = true)
public class EtudiantService {

	@Autowired
	private EtudiantRepository etudiantRepos;

	@Autowired
	private EnseignantService enseignantService;

	@Autowired
	private UtilisateurService utilisateurService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	public List<Etudiant> findAll() {
		return etudiantRepos.findAllByOrderByNomAscPrenomAsc();
	}

	public Etudiant findById(Long id) {
		return etudiantRepos.findById(id).orElseThrow(() -> new ResourceNotFoundException("Etudiant", id));
	}

	public Etudiant findByEmail(String email) {
		return etudiantRepos.findByEmail(utilisateurService.normaliser(email))
				.orElseThrow(() -> new ResourceNotFoundException("Etudiant introuvable (email = " + email + ")"));
	}

	/** Etudiants affectés à l'enseignant identifié par son email. */
	public List<Etudiant> findByEncadrant(String emailEnseignant) {
		return etudiantRepos.findByEncadrantEmailOrderByNomAsc(utilisateurService.normaliser(emailEnseignant));
	}

	public List<Etudiant> findSansEncadrant() {
		return etudiantRepos.findByEncadrantIsNullOrderByNomAsc();
	}

	@Transactional
	public Etudiant creer(Etudiant etudiant, String motDePasse) {
		etudiant.setId(null);
		etudiant.setRole(Role.ETUDIANT);
		etudiant.setEmail(utilisateurService.normaliser(etudiant.getEmail()));
		utilisateurService.verifierEmailDisponible(etudiant.getEmail(), null);
		if (etudiantRepos.existsByNumeroEtudiant(etudiant.getNumeroEtudiant())) {
			throw new BusinessException("Le numéro étudiant '" + etudiant.getNumeroEtudiant() + "' existe déjà.");
		}
		etudiant.setMotDePasse(passwordEncoder.encode(motDePasse));
		return etudiantRepos.save(etudiant);
	}

	/** Met à jour l'étudiant ; le mot de passe n'est changé que si {@code nouveauMotDePasse} est renseigné. */
	@Transactional
	public Etudiant modifier(Long id, Etudiant donnees, String nouveauMotDePasse) {
		Etudiant e = findById(id);
		String email = utilisateurService.normaliser(donnees.getEmail());
		utilisateurService.verifierEmailDisponible(email, id);
		if (etudiantRepos.existsByNumeroEtudiantAndIdNot(donnees.getNumeroEtudiant(), id)) {
			throw new BusinessException("Le numéro étudiant '" + donnees.getNumeroEtudiant() + "' existe déjà.");
		}
		e.setNom(donnees.getNom());
		e.setPrenom(donnees.getPrenom());
		e.setEmail(email);
		e.setNumeroEtudiant(donnees.getNumeroEtudiant());
		e.setFiliere(donnees.getFiliere());
		e.setNiveau(donnees.getNiveau());
		if (nouveauMotDePasse != null && !nouveauMotDePasse.isBlank()) {
			e.setMotDePasse(passwordEncoder.encode(nouveauMotDePasse));
		}
		return etudiantRepos.save(e);
	}

	/** Supprime l'étudiant et, en cascade, ses stages (étapes, livrables, réunions, observations). */
	@Transactional
	public void supprimer(Long id) {
		etudiantRepos.delete(findById(id));
	}

	/**
	 * Affecte un enseignant encadrant à un étudiant.
	 *
	 * @param enseignantId identifiant de l'enseignant, ou {@code null} pour retirer l'affectation
	 */
	@Transactional
	public Etudiant affecterEncadrant(Long etudiantId, Long enseignantId) {
		Etudiant e = findById(etudiantId);
		Enseignant enseignant = enseignantId == null ? null : enseignantService.findById(enseignantId);
		// maintien des deux côtés de l'association bidirectionnelle
		Enseignant ancien = e.getEncadrant();
		if (ancien != null) {
			ancien.getEtudiants().remove(e);
		}
		if (enseignant != null) {
			enseignant.getEtudiants().add(e);
		}
		e.setEncadrant(enseignant);
		return etudiantRepos.save(e);
	}
}

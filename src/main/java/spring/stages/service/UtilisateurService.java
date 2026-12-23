package spring.stages.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.exception.BusinessException;
import spring.stages.exception.ResourceNotFoundException;
import spring.stages.model.Role;
import spring.stages.model.Utilisateur;
import spring.stages.repository.UtilisateurRepository;

/** Fonctions communes à tous les utilisateurs (unicité de l'email, administrateurs). */
@Service
@Transactional(readOnly = true)
public class UtilisateurService {

	@Autowired
	private UtilisateurRepository utilisateurRepos;

	@Autowired
	private PasswordEncoder passwordEncoder;

	public List<Utilisateur> findAll() {
		return utilisateurRepos.findAll();
	}

	public Utilisateur findByEmail(String email) {
		return utilisateurRepos.findByEmail(normaliser(email))
				.orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable (email = " + email + ")"));
	}

	/** Normalise un email (espaces et casse) avant stockage ou recherche. */
	public String normaliser(String email) {
		return email == null ? null : email.trim().toLowerCase();
	}

	/** Lève une {@link BusinessException} si l'email est déjà pris par un autre utilisateur. */
	public void verifierEmailDisponible(String email, Long idExclu) {
		boolean pris = idExclu == null ? utilisateurRepos.existsByEmail(email)
				: utilisateurRepos.existsByEmailAndIdNot(email, idExclu);
		if (pris) {
			throw new BusinessException("L'adresse email '" + email + "' est déjà utilisée.");
		}
	}

	@Transactional
	public Utilisateur creerAdministrateur(String nom, String prenom, String email, String motDePasse) {
		String mail = normaliser(email);
		verifierEmailDisponible(mail, null);
		Utilisateur admin = new Utilisateur(nom, prenom, mail, Role.ADMIN);
		admin.setMotDePasse(passwordEncoder.encode(motDePasse));
		return utilisateurRepos.save(admin);
	}

	public long compterAdministrateurs() {
		return utilisateurRepos.countByRole(Role.ADMIN);
	}
}

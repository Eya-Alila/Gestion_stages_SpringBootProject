package spring.stages.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import spring.stages.model.Utilisateur;
import spring.stages.repository.UtilisateurRepository;

/**
 * Charge les utilisateurs depuis la base de données pour Spring Security.
 * Le nom d'utilisateur est l'adresse email ; l'autorité est ROLE_ADMIN, ROLE_ENSEIGNANT ou ROLE_ETUDIANT.
 * Partagé par la connexion par formulaire (SSR) et par l'authentification de l'API (JWT).
 */
@Service
public class UtilisateurDetailsService implements UserDetailsService {

	@Autowired
	private UtilisateurRepository utilisateurRepos;

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Utilisateur u = utilisateurRepos.findByEmail(username == null ? "" : username.trim().toLowerCase())
				.orElseThrow(() -> new UsernameNotFoundException("Utilisateur inconnu : " + username));
		return User.withUsername(u.getEmail()).password(u.getMotDePasse()).roles(u.getRole().name())
				.disabled(!u.isActif()).build();
	}
}

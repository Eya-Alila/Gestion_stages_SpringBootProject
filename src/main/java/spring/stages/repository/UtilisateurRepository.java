package spring.stages.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import spring.stages.model.Role;
import spring.stages.model.Utilisateur;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

	Optional<Utilisateur> findByEmail(String email);

	boolean existsByEmail(String email);

	boolean existsByEmailAndIdNot(String email, Long id);

	long countByRole(Role role);
}

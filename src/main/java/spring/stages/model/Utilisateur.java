package spring.stages.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/**
 * Utilisateur de l'application (classe mère). Un administrateur pédagogique est un
 * simple {@code Utilisateur} de rôle ADMIN ; {@link Etudiant} et {@link Enseignant} la spécialisent
 * (héritage JPA de type JOINED : une table par classe).
 */
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "utilisateur")
public class Utilisateur
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(length = 50, nullable = false)
	private String nom;

	@Column(length = 50, nullable = false)
	private String prenom;

	@Column(length = 100, nullable = false, unique = true)
	private String email;

	@Column(nullable = false)
	private String motDePasse;

	@Enumerated(EnumType.STRING)
	@Column(length = 20, nullable = false)
	private Role role;

	private boolean actif = true;

	public Utilisateur() {
		super();
	}

	public Utilisateur(String nom, String prenom, String email, Role role) {
		super();
		this.nom = nom;
		this.prenom = prenom;
		this.email = email;
		this.role = role;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getNom() {
		return nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public String getPrenom() {
		return prenom;
	}

	public void setPrenom(String prenom) {
		this.prenom = prenom;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getMotDePasse() {
		return motDePasse;
	}

	public void setMotDePasse(String motDePasse) {
		this.motDePasse = motDePasse;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public boolean isActif() {
		return actif;
	}

	public void setActif(boolean actif) {
		this.actif = actif;
	}

	public String getNomComplet() {
		return prenom + " " + nom;
	}

	@Override
	public String toString() {
		return getClass().getSimpleName() + " [id=" + id + ", nom=" + nom + ", prenom=" + prenom
				+ ", email=" + email + ", role=" + role + "]";
	}

}

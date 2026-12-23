package spring.stages.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/** Etudiant stagiaire. L'enseignant encadrant lui est affecté par l'administrateur pédagogique. */
@Entity
@Table(name = "etudiant")
public class Etudiant extends Utilisateur
{
	@Column(length = 20, nullable = false, unique = true)
	private String numeroEtudiant;

	@Column(length = 50)
	private String filiere;

	@Column(length = 30)
	private String niveau;

	@ManyToOne(fetch = FetchType.LAZY)
	private Enseignant encadrant;

	@OneToMany(mappedBy = "etudiant", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("dateDebut DESC")
	private List<Stage> stages = new ArrayList<Stage>();

	public Etudiant() {
		super();
		setRole(Role.ETUDIANT);
	}

	public Etudiant(String nom, String prenom, String email, String numeroEtudiant, String filiere, String niveau) {
		super(nom, prenom, email, Role.ETUDIANT);
		this.numeroEtudiant = numeroEtudiant;
		this.filiere = filiere;
		this.niveau = niveau;
	}

	public String getNumeroEtudiant() {
		return numeroEtudiant;
	}

	public void setNumeroEtudiant(String numeroEtudiant) {
		this.numeroEtudiant = numeroEtudiant;
	}

	public String getFiliere() {
		return filiere;
	}

	public void setFiliere(String filiere) {
		this.filiere = filiere;
	}

	public String getNiveau() {
		return niveau;
	}

	public void setNiveau(String niveau) {
		this.niveau = niveau;
	}

	public Enseignant getEncadrant() {
		return encadrant;
	}

	public void setEncadrant(Enseignant encadrant) {
		this.encadrant = encadrant;
	}

	public List<Stage> getStages() {
		return stages;
	}

	public void setStages(List<Stage> stages) {
		this.stages = stages;
	}

}

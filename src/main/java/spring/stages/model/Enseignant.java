package spring.stages.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/** Enseignant encadrant. */
@Entity
@Table(name = "enseignant")
public class Enseignant extends Utilisateur
{
	@Column(length = 80)
	private String departement;

	@Column(length = 80)
	private String specialite;

	@OneToMany(mappedBy = "encadrant")
	private List<Etudiant> etudiants = new ArrayList<Etudiant>();

	public Enseignant() {
		super();
		setRole(Role.ENSEIGNANT);
	}

	public Enseignant(String nom, String prenom, String email, String departement, String specialite) {
		super(nom, prenom, email, Role.ENSEIGNANT);
		this.departement = departement;
		this.specialite = specialite;
	}

	public String getDepartement() {
		return departement;
	}

	public void setDepartement(String departement) {
		this.departement = departement;
	}

	public String getSpecialite() {
		return specialite;
	}

	public void setSpecialite(String specialite) {
		this.specialite = specialite;
	}

	public List<Etudiant> getEtudiants() {
		return etudiants;
	}

	public void setEtudiants(List<Etudiant> etudiants) {
		this.etudiants = etudiants;
	}

}

package spring.stages.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/** Entreprise d'accueil des stagiaires. */
@Entity
@Table(name = "entreprise")
public class Entreprise
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(length = 100, nullable = false, unique = true)
	private String nom;

	@Column(length = 80)
	private String secteur;

	@Column(length = 150)
	private String adresse;

	@Column(length = 60)
	private String ville;

	@Column(length = 100)
	private String email;

	@Column(length = 30)
	private String telephone;

	@Column(length = 150)
	private String siteWeb;

	@OneToMany(mappedBy = "entreprise")
	private List<Stage> stages = new ArrayList<Stage>();

	public Entreprise() {
		super();
	}

	public Entreprise(String nom, String secteur, String adresse, String ville, String email, String telephone) {
		super();
		this.nom = nom;
		this.secteur = secteur;
		this.adresse = adresse;
		this.ville = ville;
		this.email = email;
		this.telephone = telephone;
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

	public String getSecteur() {
		return secteur;
	}

	public void setSecteur(String secteur) {
		this.secteur = secteur;
	}

	public String getAdresse() {
		return adresse;
	}

	public void setAdresse(String adresse) {
		this.adresse = adresse;
	}

	public String getVille() {
		return ville;
	}

	public void setVille(String ville) {
		this.ville = ville;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getTelephone() {
		return telephone;
	}

	public void setTelephone(String telephone) {
		this.telephone = telephone;
	}

	public String getSiteWeb() {
		return siteWeb;
	}

	public void setSiteWeb(String siteWeb) {
		this.siteWeb = siteWeb;
	}

	public List<Stage> getStages() {
		return stages;
	}

	public void setStages(List<Stage> stages) {
		this.stages = stages;
	}

	@Override
	public String toString() {
		return "Entreprise [id=" + id + ", nom=" + nom + ", ville=" + ville + "]";
	}

}

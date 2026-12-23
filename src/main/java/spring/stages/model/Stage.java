package spring.stages.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Stage d'un étudiant dans une entreprise d'accueil. L'enseignant encadrant du stage est
 * celui de l'étudiant ({@code etudiant.encadrant}).
 */
@Entity
@Table(name = "stage")
public class Stage
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(length = 150, nullable = false)
	private String sujet;

	@Column(length = 2000)
	private String description;

	@Column(nullable = false)
	private LocalDate dateDebut;

	@Column(nullable = false)
	private LocalDate dateFin;

	@Enumerated(EnumType.STRING)
	@Column(length = 20, nullable = false)
	private StatutStage statut = StatutStage.PLANIFIE;

	@Column(length = 100)
	private String tuteurNom;

	@Column(length = 100)
	private String tuteurEmail;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "etudiant_id")
	private Etudiant etudiant;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "entreprise_id")
	private Entreprise entreprise;

	@OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("dateEcheance ASC")
	private List<EtapeStage> etapes = new ArrayList<EtapeStage>();

	@OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("dateDepot DESC")
	private List<Livrable> livrables = new ArrayList<Livrable>();

	@OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("dateHeure DESC")
	private List<Reunion> reunions = new ArrayList<Reunion>();

	@OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("dateCreation DESC")
	private List<Observation> observations = new ArrayList<Observation>();

	public Stage() {
		super();
	}

	public Stage(String sujet, String description, LocalDate dateDebut, LocalDate dateFin) {
		super();
		this.sujet = sujet;
		this.description = description;
		this.dateDebut = dateDebut;
		this.dateFin = dateFin;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getSujet() {
		return sujet;
	}

	public void setSujet(String sujet) {
		this.sujet = sujet;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public LocalDate getDateDebut() {
		return dateDebut;
	}

	public void setDateDebut(LocalDate dateDebut) {
		this.dateDebut = dateDebut;
	}

	public LocalDate getDateFin() {
		return dateFin;
	}

	public void setDateFin(LocalDate dateFin) {
		this.dateFin = dateFin;
	}

	public StatutStage getStatut() {
		return statut;
	}

	public void setStatut(StatutStage statut) {
		this.statut = statut;
	}

	public String getTuteurNom() {
		return tuteurNom;
	}

	public void setTuteurNom(String tuteurNom) {
		this.tuteurNom = tuteurNom;
	}

	public String getTuteurEmail() {
		return tuteurEmail;
	}

	public void setTuteurEmail(String tuteurEmail) {
		this.tuteurEmail = tuteurEmail;
	}

	public Etudiant getEtudiant() {
		return etudiant;
	}

	public void setEtudiant(Etudiant etudiant) {
		this.etudiant = etudiant;
	}

	public Entreprise getEntreprise() {
		return entreprise;
	}

	public void setEntreprise(Entreprise entreprise) {
		this.entreprise = entreprise;
	}

	public List<EtapeStage> getEtapes() {
		return etapes;
	}

	public void setEtapes(List<EtapeStage> etapes) {
		this.etapes = etapes;
	}

	public List<Livrable> getLivrables() {
		return livrables;
	}

	public void setLivrables(List<Livrable> livrables) {
		this.livrables = livrables;
	}

	public List<Reunion> getReunions() {
		return reunions;
	}

	public void setReunions(List<Reunion> reunions) {
		this.reunions = reunions;
	}

	public List<Observation> getObservations() {
		return observations;
	}

	public void setObservations(List<Observation> observations) {
		this.observations = observations;
	}

	/** Enseignant encadrant du stage (celui de l'étudiant), ou {@code null} si non affecté. */
	public Enseignant getEncadrant() {
		return etudiant == null ? null : etudiant.getEncadrant();
	}

	/** Avancement global en % : moyenne de l'avancement des étapes (0 si aucune étape). */
	public int getAvancementGlobal() {
		if (etapes.isEmpty()) {
			return 0;
		}
		int somme = 0;
		for (EtapeStage e : etapes) {
			somme += e.getAvancement();
		}
		return Math.round((float) somme / etapes.size());
	}

	@Override
	public String toString() {
		return "Stage [id=" + id + ", sujet=" + sujet + ", dateDebut=" + dateDebut + ", dateFin=" + dateFin
				+ ", statut=" + statut + "]";
	}

}

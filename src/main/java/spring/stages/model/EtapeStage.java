package spring.stages.model;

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
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Etape de progression d'un stage : déclarée par l'étudiant, validée par l'encadrant. */
@Entity
@Table(name = "etape_stage")
public class EtapeStage
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(length = 120, nullable = false)
	private String titre;

	@Column(length = 1000)
	private String description;

	private LocalDate dateEcheance;

	@Enumerated(EnumType.STRING)
	@Column(length = 20, nullable = false)
	private StatutEtape statut = StatutEtape.A_FAIRE;

	private int avancement;

	@Column(length = 1000)
	private String commentaireEtudiant;

	@Column(length = 1000)
	private String commentaireEnseignant;

	private LocalDateTime dateDeclaration;

	private LocalDateTime dateValidation;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "stage_id")
	private Stage stage;

	public EtapeStage() {
		super();
	}

	public EtapeStage(String titre, String description, LocalDate dateEcheance) {
		super();
		this.titre = titre;
		this.description = description;
		this.dateEcheance = dateEcheance;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitre() {
		return titre;
	}

	public void setTitre(String titre) {
		this.titre = titre;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public LocalDate getDateEcheance() {
		return dateEcheance;
	}

	public void setDateEcheance(LocalDate dateEcheance) {
		this.dateEcheance = dateEcheance;
	}

	public StatutEtape getStatut() {
		return statut;
	}

	public void setStatut(StatutEtape statut) {
		this.statut = statut;
	}

	public int getAvancement() {
		return avancement;
	}

	public void setAvancement(int avancement) {
		this.avancement = avancement;
	}

	public String getCommentaireEtudiant() {
		return commentaireEtudiant;
	}

	public void setCommentaireEtudiant(String commentaireEtudiant) {
		this.commentaireEtudiant = commentaireEtudiant;
	}

	public String getCommentaireEnseignant() {
		return commentaireEnseignant;
	}

	public void setCommentaireEnseignant(String commentaireEnseignant) {
		this.commentaireEnseignant = commentaireEnseignant;
	}

	public LocalDateTime getDateDeclaration() {
		return dateDeclaration;
	}

	public void setDateDeclaration(LocalDateTime dateDeclaration) {
		this.dateDeclaration = dateDeclaration;
	}

	public LocalDateTime getDateValidation() {
		return dateValidation;
	}

	public void setDateValidation(LocalDateTime dateValidation) {
		this.dateValidation = dateValidation;
	}

	public Stage getStage() {
		return stage;
	}

	public void setStage(Stage stage) {
		this.stage = stage;
	}

	@Override
	public String toString() {
		return "EtapeStage [id=" + id + ", titre=" + titre + ", statut=" + statut + ", avancement=" + avancement + "]";
	}

}

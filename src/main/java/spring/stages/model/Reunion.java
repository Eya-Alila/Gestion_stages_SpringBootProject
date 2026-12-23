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
import java.time.LocalDateTime;

/** Réunion de suivi d'un stage, planifiée par l'enseignant encadrant. */
@Entity
@Table(name = "reunion")
public class Reunion
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private LocalDateTime dateHeure;

	@Column(length = 150)
	private String lieu;

	@Column(length = 1000)
	private String ordreDuJour;

	@Column(length = 2000)
	private String compteRendu;

	@Enumerated(EnumType.STRING)
	@Column(length = 20, nullable = false)
	private StatutReunion statut = StatutReunion.PLANIFIEE;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "stage_id")
	private Stage stage;

	public Reunion() {
		super();
	}

	public Reunion(LocalDateTime dateHeure, String lieu, String ordreDuJour) {
		super();
		this.dateHeure = dateHeure;
		this.lieu = lieu;
		this.ordreDuJour = ordreDuJour;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public LocalDateTime getDateHeure() {
		return dateHeure;
	}

	public void setDateHeure(LocalDateTime dateHeure) {
		this.dateHeure = dateHeure;
	}

	public String getLieu() {
		return lieu;
	}

	public void setLieu(String lieu) {
		this.lieu = lieu;
	}

	public String getOrdreDuJour() {
		return ordreDuJour;
	}

	public void setOrdreDuJour(String ordreDuJour) {
		this.ordreDuJour = ordreDuJour;
	}

	public String getCompteRendu() {
		return compteRendu;
	}

	public void setCompteRendu(String compteRendu) {
		this.compteRendu = compteRendu;
	}

	public StatutReunion getStatut() {
		return statut;
	}

	public void setStatut(StatutReunion statut) {
		this.statut = statut;
	}

	public Stage getStage() {
		return stage;
	}

	public void setStage(Stage stage) {
		this.stage = stage;
	}

}

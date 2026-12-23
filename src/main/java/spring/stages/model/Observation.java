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

/** Observation ou recommandation ajoutée par l'enseignant encadrant sur un stage. */
@Entity
@Table(name = "observation")
public class Observation
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	@Column(length = 20, nullable = false)
	private TypeObservation type = TypeObservation.OBSERVATION;

	@Column(length = 2000, nullable = false)
	private String contenu;

	private LocalDateTime dateCreation = LocalDateTime.now();

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "stage_id")
	private Stage stage;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "auteur_id")
	private Enseignant auteur;

	public Observation() {
		super();
	}

	public Observation(TypeObservation type, String contenu) {
		super();
		this.type = type;
		this.contenu = contenu;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public TypeObservation getType() {
		return type;
	}

	public void setType(TypeObservation type) {
		this.type = type;
	}

	public String getContenu() {
		return contenu;
	}

	public void setContenu(String contenu) {
		this.contenu = contenu;
	}

	public LocalDateTime getDateCreation() {
		return dateCreation;
	}

	public void setDateCreation(LocalDateTime dateCreation) {
		this.dateCreation = dateCreation;
	}

	public Stage getStage() {
		return stage;
	}

	public void setStage(Stage stage) {
		this.stage = stage;
	}

	public Enseignant getAuteur() {
		return auteur;
	}

	public void setAuteur(Enseignant auteur) {
		this.auteur = auteur;
	}

}

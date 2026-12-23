package spring.stages.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Livrable d'un stage : informations ou lien (dépôt Git, drive, rapport...) déposés par l'étudiant. */
@Entity
@Table(name = "livrable")
public class Livrable
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(length = 120, nullable = false)
	private String titre;

	@Column(length = 1000)
	private String description;

	@Column(length = 500)
	private String lien;

	private LocalDateTime dateDepot = LocalDateTime.now();

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "stage_id")
	private Stage stage;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "etape_id")
	private EtapeStage etape;

	public Livrable() {
		super();
	}

	public Livrable(String titre, String description, String lien) {
		super();
		this.titre = titre;
		this.description = description;
		this.lien = lien;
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

	public String getLien() {
		return lien;
	}

	public void setLien(String lien) {
		this.lien = lien;
	}

	public LocalDateTime getDateDepot() {
		return dateDepot;
	}

	public void setDateDepot(LocalDateTime dateDepot) {
		this.dateDepot = dateDepot;
	}

	public Stage getStage() {
		return stage;
	}

	public void setStage(Stage stage) {
		this.stage = stage;
	}

	public EtapeStage getEtape() {
		return etape;
	}

	public void setEtape(EtapeStage etape) {
		this.etape = etape;
	}

}

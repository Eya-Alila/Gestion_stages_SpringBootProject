package spring.stages.model;

/** Cycle de vie d'un stage. */
public enum StatutStage {
	PLANIFIE("Planifié"),
	EN_COURS("En cours"),
	TERMINE("Terminé"),
	ANNULE("Annulé");

	private final String libelle;

	StatutStage(String libelle) {
		this.libelle = libelle;
	}

	public String getLibelle() {
		return libelle;
	}
}

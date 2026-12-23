package spring.stages.model;

/** Etat d'une réunion de suivi. */
public enum StatutReunion {
	PLANIFIEE("Planifiée"),
	TENUE("Tenue"),
	ANNULEE("Annulée");

	private final String libelle;

	StatutReunion(String libelle) {
		this.libelle = libelle;
	}

	public String getLibelle() {
		return libelle;
	}
}

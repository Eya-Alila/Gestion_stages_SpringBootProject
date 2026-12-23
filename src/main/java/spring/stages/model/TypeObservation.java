package spring.stages.model;

/** Nature d'un commentaire de l'encadrant. */
public enum TypeObservation {
	OBSERVATION("Observation"),
	RECOMMANDATION("Recommandation");

	private final String libelle;

	TypeObservation(String libelle) {
		this.libelle = libelle;
	}

	public String getLibelle() {
		return libelle;
	}
}

package spring.stages.model;

/** Etat d'avancement d'une étape du stage. */
public enum StatutEtape {
	A_FAIRE("À faire"),
	EN_COURS("En cours"),
	SOUMISE("Soumise pour validation"),
	VALIDEE("Validée"),
	REFUSEE("Refusée");

	private final String libelle;

	StatutEtape(String libelle) {
		this.libelle = libelle;
	}

	public String getLibelle() {
		return libelle;
	}
}

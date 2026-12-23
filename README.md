# Gestion des stages et du suivi des étudiants

Mini-projet **Architectures logicielles évoluées : Framework Spring** (IIT, A.U. 2026/2027).

Application Spring Boot permettant à un établissement universitaire de gérer les étudiants en stage,
les entreprises d'accueil, les enseignants encadrants et les étapes du suivi des stages.

* **SSR** : interface web Spring MVC + Thymeleaf (connexion par formulaire, session) — `/`
* **API REST** sécurisée par **JWT** (stateless) — `/api/**`
* **CSR** : interface JavaScript qui consomme l'API REST — `/csr/index.html`
* **Persistance** : Spring Data JPA / Hibernate sur MySQL (H2 pour le profil `h2` et les tests)
* **Déploiement** : Docker + Docker Compose

## Technologies

Java 21 · Spring Boot 4.0.9 · Spring MVC · Spring Data JPA · Thymeleaf · Spring Security 7 (formulaire + JWT) ·
Bean Validation · MySQL 8 · H2 · Docker · Maven.

## Prérequis

* JDK 21, Maven (ou le wrapper `mvnw`)
* MySQL 8 **ou** Docker, **ou** rien du tout (profil `h2`)

## Démarrage rapide

```bash
# 1) Sans MySQL (base H2 en mémoire)
mvnw spring-boot:run -Dspring-boot.run.profiles=h2

# 2) Avec MySQL local (base "gestion_stages" créée automatiquement, root sans mot de passe)
mvnw spring-boot:run
#    variables possibles : DB_URL, DB_USERNAME, DB_PASSWORD, JWT_SECRET

# 3) Avec Docker (application + MySQL)
docker compose up --build
```

Application : <http://localhost:8080> — comptes de démonstration dans [docs/TRAVAIL_EQUIPE.md](docs/TRAVAIL_EQUIPE.md).

## Tests

```bash
mvnw test
```

## Organisation de l'équipe

Voir [docs/TRAVAIL_EQUIPE.md](docs/TRAVAIL_EQUIPE.md) (répartition, branches, Pull Requests).

# Déploiement et exécution

## 1. Avec Docker Compose (recommandé)

Prérequis : Docker Desktop (ou Docker Engine + Compose v2).

```bash
cp .env.example .env        # facultatif : personnaliser mots de passe / port
docker compose up --build
```

* `db` : MySQL 8.4, volume nommé `mysql_data` (les données survivent aux redémarrages).
* `app` : application Spring Boot (image multi-étapes : compilation Maven, puis JRE 21 seul, utilisateur non privilégié).
  Elle attend que MySQL soit « healthy » avant de démarrer ; son `HEALTHCHECK` interroge `/actuator/health`.
* Application : <http://localhost:8080> — CSR : <http://localhost:8080/csr/index.html>
* Arrêt : `docker compose down` (ajouter `-v` pour supprimer aussi la base).

Au premier démarrage (base vide), les comptes et données de démonstration sont créés
(`app.seed.enabled=true`, voir [TRAVAIL_EQUIPE.md](TRAVAIL_EQUIPE.md)). Pour une vraie mise en production,
mettre `APP_SEED_ENABLED=false` et changer `JWT_SECRET`.

## 2. Sans Docker

| Mode | Commande | Base |
|------|----------|------|
| Démonstration rapide | `mvnw spring-boot:run -Dspring-boot.run.profiles=h2` | H2 en mémoire |
| MySQL local | `mvnw spring-boot:run` | MySQL `localhost:3306`, base `gestion_stages` créée automatiquement |
| Jar | `mvnw clean package` puis `java -jar target/gestion-stages-1.0.0.jar` | idem |

Variables d'environnement reconnues : `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`.

## 3. Tests

```bash
mvnw test        # H2 en mémoire, aucune base externe nécessaire
```

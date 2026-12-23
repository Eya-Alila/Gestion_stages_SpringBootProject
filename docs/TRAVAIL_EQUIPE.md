# Organisation du travail collaboratif (équipe de 3)

Projet : **Gestion des stages et du suivi des étudiants** — IIT, Framework Spring.

## 1. Architecture et propriété du code

Application monolithique modulaire, organisée **en couches** (un paquetage par responsabilité).
Chaque étudiant est propriétaire de paquetages distincts : cela limite les conflits Git au minimum.

```
spring.stages
├── model/                 ──► Étudiant 3   entités JPA + énumérations
├── repository/            ──► Étudiant 3   Spring Data JPA
├── service/               ──► Étudiant 3   logique métier, règles d'accès, statistiques
├── exception/             ──► Étudiant 3   exceptions métier
├── config/DataInitializer ──► Étudiant 3   données de démonstration
│
├── controller/web/        ──► Étudiant 1   contrôleurs MVC (SSR)
├── web/form/              ──► Étudiant 1   objets formulaires
├── config/WebSecurityConfig, WebMvcConfig ► Étudiant 1  (connexion par formulaire, stateful)
├── resources/templates/   ──► Étudiant 1   pages Thymeleaf
├── resources/static/css/app.css ► Étudiant 1
│
├── dto/                   ──► Étudiant 2   DTO (records) + validation + mappers
├── controller/rest/       ──► Étudiant 2   contrôleurs REST + gestion des erreurs
├── security/              ──► Étudiant 2   JWT
├── config/ApiSecurityConfig ► Étudiant 2   (API stateless)
└── resources/static/csr/  ──► Étudiant 2   interface CSR (HTML + JavaScript, fetch)
```

| Étudiant | Rôle | Branche | Contenu |
|----------|------|---------|---------|
| **1** | SSR et interface web | `feature/ssr-web` | Pages Thymeleaf, contrôleurs MVC, formulaires, navigation, sécurité par session |
| **2** | API REST et CSR | `feature/api-rest-csr` | Contrôleurs REST, DTO, JWT, interface CSR, tests de l'API |
| **3** | Métier, persistance, intégration | `feature/metier-persistance` | Entités JPA, repositories, services, tests de persistance, Docker |

La branche `main` contient uniquement le squelette commun (pom.xml, classe principale, configuration).

## 2. Règles Git

* `main` est **protégée** : aucun commit direct, uniquement des Pull Requests relues par un autre membre.
* Une branche par étudiant (`feature/...`), des commits fréquents et atomiques.
* Convention de messages : `type(portée): message` — ex. `feat(service): ajout de la validation des étapes`,
  `fix(rest): code 404 sur étudiant inconnu`, `test(persistance): tests des repositories`, `docs: ...`.
* Fusion des Pull Requests avec **« Create a merge commit »** (pas de squash) afin que les branches
  dépendantes restent propres.

### Ordre d'intégration

1. **PR n°1** `feature/metier-persistance` → `main` (le métier est le socle des deux autres parties).
2. Les étudiants 1 et 2 font `git pull origin main` dans leur branche (résolution des conflits éventuels).
3. **PR n°2** `feature/ssr-web` → `main` et **PR n°3** `feature/api-rest-csr` → `main`.

### Commandes de base

```bash
git clone <url-du-depot>
git checkout feature/<ma-branche>
# ... développement ...
git add .
git commit -m "feat(...): ..."
git push -u origin feature/<ma-branche>
# puis ouvrir la Pull Request sur GitHub
git pull origin main          # récupérer le travail des autres
```

### Contrat d'interface entre les parties

Les étudiants 1 et 2 ne manipulent **jamais** les repositories : ils passent uniquement par les
services (`spring.stages.service`). Les services reçoivent et retournent des entités ; la conversion
vers les formulaires (SSR) ou les DTO (REST) est faite dans la couche contrôleur de chaque partie.

## 3. Comptes de démonstration

| Rôle | Email | Mot de passe |
|------|-------|--------------|
| Administrateur pédagogique | `admin@iit.tn` | `admin123` |
| Enseignant encadrant | `sami.bensalah@iit.tn` | `ens123` |
| Enseignant encadrant | `leila.trabelsi@iit.tn` | `ens123` |
| Étudiant stagiaire | `yassine.gharbi@iit.tn` | `etu123` |
| Étudiant stagiaire | `ines.mansouri@iit.tn` | `etu123` |
| Étudiant stagiaire | `karim.jlassi@iit.tn` | `etu123` |

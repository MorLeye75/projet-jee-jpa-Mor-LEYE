# Projet JEE / JPA — Boutique de DVD

Projet DIC2 GIT — École Polytechnique de Thiès — 2026/2027 — **Mor LEYE**.

Le rapport complet est dans [RAPPORT.md](RAPPORT.md) (versions [PDF](rapport/Rapport_Projet_JPA.pdf) et
[Word](rapport/Rapport_Projet_JPA.docx)).

## Contenu

| Dossier | Contenu | Questions |
|---|---|---|
| [`sql/`](sql) | Sauvegarde fournie (`01_schema.sql`, `02_data.sql`) et insertion d'un film (`03_insert_film.sql`) | I-1, I-2, I-3 |
| [`TestJpa/`](TestJpa) | Projet JPA standalone : entités générées depuis la base, `TestJpa`, `ListActeur` | I-4, I-5 |
| [`dvdshop/`](dvdshop) | Projet Spring Boot multi-boutiques (mapping, génération du schéma, API REST) | II-2, II-3 |
| [`outils/workbench/`](outils/workbench) | Script MySQL Workbench : reverse engineering → diagramme EER PNG/PDF + modèle `.mwb` | II-4 |
| [`docs/`](docs) | Sorties d'exécution, DDL généré, diagrammes Workbench ([`docs/workbench/`](docs/workbench)) | — |

## Prérequis

MySQL 8, JDK 21+, Maven 3.9+, MySQL Workbench 8.0 (diagrammes), pandoc + Node.js (export du rapport).

## Exécution

```bash
# I-1 : restauration
mysql -u root -p < sql/01_schema.sql
mysql -u root -p < sql/02_data.sql

# Utilisateur applicatif (à exécuter en root)
mysql -u root -p -e "CREATE USER 'jpa_user'@'localhost' IDENTIFIED BY 'jpa_pass';
  GRANT ALL PRIVILEGES ON stock.* TO 'jpa_user'@'localhost';
  GRANT ALL PRIVILEGES ON client.* TO 'jpa_user'@'localhost';
  GRANT ALL PRIVILEGES ON boutique.* TO 'jpa_user'@'localhost';
  GRANT ALL PRIVILEGES ON dvdshop.* TO 'jpa_user'@'localhost';"

# I-2 / I-3 : insertion d'un film et vérifications
mysql -u root -p < sql/03_insert_film.sql

# I-4 : (re)générer les entités depuis la base, puis vérifier le mapping
cd TestJpa
mvn hibernate-tools:hbm2java
mvn -q compile exec:java -Dexec.mainClass=sn.ept.testjpa.TestJpa

# I-5 : liste des acteurs
mvn -q compile exec:java

# II-3 : lancer Spring Boot (crée la base dvdshop et ses tables)
cd ../dvdshop
./mvnw spring-boot:run
# API : http://localhost:8080/api/boutiques  et  http://localhost:8080/api/boutiques/1/catalogue

# II-4 : reverse engineering MySQL Workbench (Workbench fermé) -> PNG + PDF + .mwb dans docs/workbench
cd ../outils/workbench
powershell -File run_reverse.ps1 -Schemas dvdshop -Nom II-4_workbench_dvdshop
powershell -File run_reverse.ps1 -Schemas "client,boutique,stock" -Nom I_workbench_modele_existant

# Rapport PDF + Word
cd ../rapport && npm install && cd ../..
bash outils/rapport/build.sh
```

Les identifiants `jpa_user` / `jpa_pass` sont des identifiants de développement local uniquement.

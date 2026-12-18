---
title: "Projet JEE / JPA — Boutique de DVD"
subtitle: "DIC2 Génie Informatique et Télécommunications — École Polytechnique de Thiès — 2026/2027"
author: "Mor LEYE"
date: "18 décembre 2026"
lang: fr
---

**Dépôt GitHub :** <https://github.com/MorLeye75/projet-jee-jpa-Mor-LEYE>

**Environnement utilisé :** Windows 11, MySQL Server 8.0.44, JDK 25 (compilation en Java 21), Maven 3.9.12,
Hibernate ORM 7.4.18, Hibernate Tools 7.3.13, Spring Boot 4.2.1.

**Organisation du dépôt :**

| Dossier | Contenu | Questions |
|---|---|---|
| `sql/` | Scripts de restauration fournis + script d'insertion du nouveau film | I-1, I-2, I-3 |
| `TestJpa/` | Projet JPA standalone (entités générées depuis la base, `ListActeur`) | I-4, I-5 |
| `dvdshop/` | Projet Spring Boot « from scratch » multi-boutiques | II-2, II-3 |
| `outils/workbench/` | Script MySQL Workbench : reverse engineering → diagramme EER PNG/PDF + modèle `.mwb` | II-4 |
| `docs/` | Sorties d'exécution, DDL généré, diagrammes Workbench (`docs/workbench/`) | toutes |

# Partie I — Restauration et accès JPA à la base existante

## I-1) Restauration de la base de données (10 pts)

La sauvegarde est composée de deux scripts :

* `01_schema.sql` : crée les 3 schémas (`client`, `boutique`, `stock`), les 16 tables, les 3 triggers sur `film`,
  les 7 vues, 2 fonctions et 2 procédures stockées ;
* `02_data.sql` (3,3 Mo, 46 413 lignes) : insère les données. Il désactive temporairement les contrôles de clés
  étrangères (`FOREIGN_KEY_CHECKS=0`), car les tables sont chargées dans l'ordre alphabétique (par exemple `customer`
  avant `store`), puis crée 3 triggers supplémentaires (`customer_create_date`, `payment_date`, `rental_date`).

L'ordre d'exécution est important : le schéma d'abord, puis les données.

```bash
mysql -u root -p < sql/01_schema.sql
mysql -u root -p < sql/02_data.sql
```

Vérification après restauration (nombre de lignes par table) :

| Schéma | Table | Lignes | Schéma | Table | Lignes |
|---|---|---:|---|---|---:|
| stock | actor | 200 | client | country | 109 |
| stock | category | 16 | client | city | 600 |
| stock | film | 1 000 | client | address | 603 |
| stock | film_text | 1 000 | client | customer | 599 |
| stock | film_actor | 5 462 | boutique | store | 2 |
| stock | film_category | 1 000 | boutique | staff | 2 |
| stock | inventory | 4 581 | boutique | rental | 16 044 |
| stock | language | 6 | boutique | payment | 16 044 |

Les 16 tables, 7 vues, 6 triggers, 2 fonctions et 2 procédures sont présents.

**Remarque importante :** `02_data.sql` ne contient **aucun** `INSERT` dans `stock.film_text`, et pourtant la table
contient 1 000 lignes après la restauration. Elles ont été créées par le trigger `ins_film` (voir I-3).

**Anomalie détectée dans la sauvegarde :** la fonction `stock.inventory_in_stock` utilise la table `rental` sans
préciser son schéma. Dans une routine stockée, un nom non qualifié est résolu dans le schéma de la routine (`stock`),
alors que `rental` est dans `boutique` :

```text
mysql> SELECT stock.inventory_in_stock(1);
ERROR 1146 (42S02): Table 'stock.rental' doesn't exist
```

La création passe (MySQL ne vérifie pas les tables à la création d'une routine) mais tout appel échoue, ainsi que
les procédures `film_in_stock` et `film_not_in_stock` qui l'utilisent. C'est une conséquence directe du découpage
en 3 schémas (voir II-1).

**Bonne pratique appliquée :** un utilisateur MySQL dédié à l'application a été créé, avec des droits limités aux
schémas du projet, pour ne pas utiliser `root` dans le code Java :

```sql
CREATE USER 'jpa_user'@'localhost' IDENTIFIED BY 'jpa_pass';
GRANT ALL PRIVILEGES ON stock.*    TO 'jpa_user'@'localhost';
GRANT ALL PRIVILEGES ON client.*   TO 'jpa_user'@'localhost';
GRANT ALL PRIVILEGES ON boutique.* TO 'jpa_user'@'localhost';
GRANT ALL PRIVILEGES ON dvdshop.*  TO 'jpa_user'@'localhost';   -- base de la partie II
```

## I-2) Insertion d'un nouveau film dans `stock.film` (5 pts)

Script `sql/03_insert_film.sql`. L'insertion se fait **uniquement** dans `stock.film` ; `film_id` est
`AUTO_INCREMENT` et `last_update` a une valeur par défaut.

```sql
INSERT INTO stock.film
    (title, description, release_year, language_id, original_language_id,
     rental_duration, rental_rate, length, replacement_cost, rating, special_features)
VALUES
    ('TERANGA EXPRESS',
     'A Thrilling Journey of a DVD Seller And a Student who must Restore a Crashed Database in Thies',
     2026, 5, NULL, 5, 2.99, 105, 19.99, 'PG-13', 'Trailers,Behind the Scenes');
```

Résultat : le film reçoit l'identifiant **1001** (langue 5 = French).

```text
+---------+-----------------+--------------+-------------+--------+
| film_id | title           | release_year | language_id | rating |
+---------+-----------------+--------------+-------------+--------+
|    1001 | TERANGA EXPRESS |         2026 |           5 | PG-13  |
+---------+-----------------+--------------+-------------+--------+
```

## I-3) Pourquoi le nouveau film apparaît dans `film_list` et `film_text` (10 pts)

Avant l'insertion, une recherche du titre dans `film` et `film_text` renvoie 0 ligne. Après l'insertion dans
`film` seulement, on le retrouve dans les deux :

```text
-- stock.film_text
+---------+-----------------+------------------------------------------------------------------+
| film_id | title           | description                                                      |
+---------+-----------------+------------------------------------------------------------------+
|    1001 | TERANGA EXPRESS | A Thrilling Journey of a DVD Seller And a Student who must ...   |
+---------+-----------------+------------------------------------------------------------------+
-- stock.film_list
+------+-----------------+----------+-------+--------+--------+--------+
| FID  | title           | category | price | length | rating | actors |
+------+-----------------+----------+-------+--------+--------+--------+
| 1001 | TERANGA EXPRESS | NULL     |  2.99 |    105 | PG-13  | NULL   |
+------+-----------------+----------+-------+--------+--------+--------+
```

Les deux mécanismes sont **différents** :

### `film_text` : une table remplie par un trigger

`film_text` est une vraie table (elle stocke des données). Elle est alimentée automatiquement par le trigger
`stock.ins_film`, défini dans `01_schema.sql` :

```sql
CREATE TRIGGER stock.ins_film AFTER INSERT ON stock.film FOR EACH ROW BEGIN
    INSERT INTO stock.film_text (film_id, title, description)
        VALUES (new.film_id, new.title, new.description);
END;
```

Après chaque `INSERT` dans `film`, MySQL exécute ce trigger, qui copie `film_id`, `title` et `description`
(pseudo-ligne `NEW`) dans `film_text`. Deux autres triggers maintiennent la copie à jour : `upd_film`
(`AFTER UPDATE`, recopie le titre et la description s'ils changent) et `del_film` (`AFTER DELETE`).

C'est aussi pour cela que `film_text` contient 1 000 lignes après la restauration sans aucun `INSERT` explicite :
le trigger a été créé par `01_schema.sql` **avant** le chargement des films par `02_data.sql`, il s'est donc
déclenché 1 000 fois.

Pourquoi cette copie ? `film_text` possède un index `FULLTEXT (title, description)` pour la recherche plein texte.
Historiquement (MySQL < 5.6), seul le moteur MyISAM supportait `FULLTEXT` : on dupliquait donc les colonnes
texte de `film` (InnoDB, transactionnel) dans une table séparée. C'est une **dénormalisation contrôlée** par triggers.

### `film_list` : une vue, donc aucune donnée stockée

`film_list` est une **vue** (`CREATE VIEW stock.film_list AS SELECT ...`) : une requête enregistrée, pas une table.
Elle ne contient aucune donnée ; à chaque `SELECT * FROM film_list`, MySQL réexécute la requête sur les tables
réelles `film`, `film_category`, `category`, `film_actor` et `actor`. Tout film présent dans `film` apparaît donc
immédiatement dans la vue, sans trigger ni copie.

Le film apparaît **même sans catégorie ni acteur** parce que la vue utilise des jointures externes :

```sql
FROM stock.film
LEFT JOIN stock.film_category ON film_category.film_id = film.film_id
LEFT JOIN stock.category      ON category.category_id = film_category.category_id
LEFT JOIN stock.film_actor    ON film.film_id = film_actor.film_id
LEFT JOIN stock.actor         ON film_actor.actor_id = actor.actor_id
GROUP BY film.film_id, category.name;
```

Un `LEFT JOIN` conserve toutes les lignes de `film`, même sans correspondance : les colonnes `category` et `actors`
valent alors `NULL`. Avec des `INNER JOIN`, le nouveau film n'apparaîtrait pas dans la vue tant qu'on ne lui aurait
pas associé une catégorie et un acteur.

| | `film_text` | `film_list` |
|---|---|---|
| Nature | Table (données stockées) | Vue (requête) |
| Mise à jour | Trigger `ins_film` / `upd_film` / `del_film` | Calcul à chaque lecture |
| Pourquoi le film y est | Copie faite par le trigger après l'INSERT | `LEFT JOIN` depuis `film` |
| Intérêt | Index FULLTEXT | Présentation (catégorie, liste d'acteurs) |

## I-4) Projet TestJpa : génération des entités depuis la base (5 pts)

### Outil utilisé

L'assistant IntelliJ **« New → JPA Entities from DB »** n'est disponible que dans IntelliJ IDEA Ultimate (il
s'appuie sur la fenêtre *Database*), qui n'était pas installé sur le poste. J'ai utilisé l'outil équivalent en
ligne de commande, **Hibernate Tools** (`hibernate-tools-maven`, goal `hbm2java`), qui fait le même travail :
il se connecte à la base, lit les métadonnées JDBC (tables, colonnes, clés primaires et étrangères) et génère une
classe `@Entity` par table, avec ses relations.

Procédure équivalente sous IntelliJ Ultimate, pour référence :

1. *View → Tool Windows → Database → + → Data Source → MySQL*, saisir `localhost:3306`, `jpa_user` / `jpa_pass`,
   *Test Connection* ;
2. dans l'onglet *Schemas*, cocher `client`, `boutique` et `stock` ;
3. clic droit sur le package `sn.ept.testjpa.entities` → *New → JPA Entities from DB* ;
4. choisir la data source, cocher les 16 tables (pas les vues), cocher la génération des relations, *OK*.

### Configuration

`TestJpa/pom.xml` déclare Hibernate 7.4 (Jakarta Persistence), le driver MySQL et le plugin de reverse engineering :

```xml
<plugin>
    <groupId>org.hibernate.tool</groupId>
    <artifactId>hibernate-tools-maven</artifactId>
    <version>7.3.13.Final</version>
    <configuration>
        <packageName>sn.ept.testjpa.entities</packageName>
        <revengFile>${project.basedir}/src/main/resources/hibernate.reveng.xml</revengFile>
        <outputDirectory>${project.basedir}/src/main/java</outputDirectory>
        <ejb3>true</ejb3>   <!-- annotations jakarta.persistence -->
    </configuration>
</plugin>
```

`hibernate.reveng.xml` sélectionne les 3 schémas et exclut les 7 vues (une vue n'a pas de clé primaire et
n'est pas une entité) :

```xml
<schema-selection match-catalog="client"/>
<schema-selection match-catalog="boutique"/>
<schema-selection match-catalog="stock"/>
<table-filter match-catalog="stock" match-name="film_list" exclude="true"/>
<!-- ... idem pour les 6 autres vues -->
```

Génération : `mvn hibernate-tools:hbm2java` → **18 classes** dans `sn.ept.testjpa.entities` :
16 entités (une par table) + 2 classes de clé composée `FilmActorId` et `FilmCategoryId` (`@EmbeddedId`).

Extrait généré (`Actor.java`) :

```java
@Entity
@Table(name="actor", catalog="stock")
public class Actor implements java.io.Serializable {
    private Short actorId;
    private String firstName;
    private String lastName;
    private Date lastUpdate;
    private Set<FilmActor> filmActors = new HashSet<FilmActor>(0);

    @Id @GeneratedValue(strategy=IDENTITY)
    @Column(name="actor_id", unique=true, nullable=false)
    public Short getActorId() { return this.actorId; }
    // ...
}
```

### Analyse du code généré

* **Schéma → `catalog`** : sous MySQL, un « schéma » est un *catalog* au sens JDBC. Chaque entité porte donc
  `@Table(catalog="stock")`, ce qui permet à une **seule** unité de persistance d'accéder aux 3 schémas
  (l'URL JDBC ne précise pas de base par défaut).
* **Relations** : chaque clé étrangère produit un `@ManyToOne` côté enfant et un `@OneToMany` (`Set<>`) côté
  parent, par exemple `Film.languageByLanguageId` et `Film.languageByOriginalLanguageId` pour les deux clés
  vers `language`.
* **Tables d'association** : `film_actor` et `film_category` ne sont **pas** converties en `@ManyToMany`, car
  elles ont une colonne en plus de la clé (`last_update`). Elles deviennent des entités (`FilmActor`) avec une
  clé composée `@EmbeddedId FilmActorId(actorId, filmId)`.
* **Types MySQL sans équivalent Java direct** :

| Colonne MySQL | Type Java généré | Commentaire |
|---|---|---|
| `TINYINT UNSIGNED` (ids) | `Byte` | Java `byte` va jusqu'à 127, MySQL jusqu'à 255 |
| `SMALLINT UNSIGNED` (ids) | `Short` | 32 767 en Java contre 65 535 en MySQL |
| `YEAR` (`release_year`) | `Date` | à convertir en `Integer`/`Year` si besoin |
| `ENUM` (`rating`), `SET` (`special_features`) | `String` | pas de contrôle des valeurs côté Java |
| `GEOMETRY` (`location`) | `byte[]` | nécessiterait hibernate-spatial |
| `BLOB` (`picture`) | `byte[]` | |
| `TIMESTAMP` | `Date` + `@Temporal` | `@Temporal` est déprécié en JPA 3.2 (préférer `LocalDateTime`) |

`persistence.xml` (unité `dvdPU`, `RESOURCE_LOCAL`) liste les 16 entités et fixe
`schema-generation.database.action = none` : la base existe déjà, Hibernate ne doit rien créer ni modifier.

### Vérification

Le programme `TestJpa` compte les lignes de **chaque** entité en JPQL (toute erreur de mapping ferait échouer
la requête), puis relit le film inséré en I-2 en naviguant dans une relation :

```text
=== Nombre de lignes par entité ===
Actor             200      FilmText         1001
Address           603      Inventory        4581
Category           16      Language            6
City              600      Payment         16044
Country           109      Rental          16044
Customer          599      Staff               2
Film             1001      Store               2
FilmActor        5462      FilmCategory     1000

=== Film inséré en I-2 (navigation dans les relations) ===
id=1001, titre=TERANGA EXPRESS, langue=French, note=PG-13, bonus=Trailers,Behind the Scenes
```

Les 16 entités sont opérationnelles et les compteurs correspondent à la base (1 001 films avec le film ajouté).

## I-5) Programme `ListActeur` (5 pts)

```java
public class ListActeur {
    public static void main(String[] args) {
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("dvdPU");
             EntityManager em = emf.createEntityManager()) {

            List<Actor> acteurs = em
                    .createQuery("SELECT a FROM Actor a ORDER BY a.actorId", Actor.class)
                    .getResultList();

            System.out.printf("%-5s %-15s %-15s%n", "ID", "PRENOM", "NOM");
            for (Actor a : acteurs) {
                System.out.printf("%-5d %-15s %-15s%n", a.getActorId(), a.getFirstName(), a.getLastName());
            }
            System.out.println("Total : " + acteurs.size() + " acteurs");
        }
    }
}
```

* `Persistence.createEntityManagerFactory("dvdPU")` lit `META-INF/persistence.xml` ;
* la requête est en **JPQL** : elle porte sur l'entité `Actor` et ses attributs, pas sur la table SQL ;
  Hibernate la traduit en `select ... from stock.actor a order by a.actor_id` ;
* `try-with-resources` ferme l'`EntityManager` et l'`EntityManagerFactory` (ils implémentent `AutoCloseable`
  depuis JPA 3.1).

Exécution : `mvn -q compile exec:java` (classe principale par défaut : `ListActeur`).

```text
=== Liste des acteurs (stock.actor) ===
ID    PRENOM          NOM
-------------------------------------
1     PENELOPE        GUINESS
2     NICK            WAHLBERG
3     ED              CHASE
...
199   JULIA           FAWCETT
200   THORA           TEMPLE
-------------------------------------
Total : 200 acteurs
```

La sortie complète est dans `docs/I-5_ListActeur_sortie.txt`.

# Partie II — Refonte multi-boutiques avec Spring Boot

## II-1) Limites du modèle existant (20 pts)

![Modèle existant (schémas client, boutique, stock) obtenu par reverse engineering avec MySQL Workbench](docs/workbench/I_workbench_modele_existant.png)

Le propriétaire veut gérer **plusieurs boutiques** avec une application Spring Boot + Angular. Le modèle actuel
pose des problèmes de conception, de gestion multi-boutiques, de capacité, de portabilité et de sécurité.

### 1. Découpage en 3 schémas

* Les clés étrangères traversent les schémas (`customer` → `boutique.store`, `rental` → `stock.inventory`...).
  Le découpage ne correspond à aucune frontière réelle : on ne peut ni sauvegarder, ni restaurer, ni déplacer
  un schéma indépendamment des autres.
* Il provoque des bugs : la fonction `inventory_in_stock` cherche `stock.rental` qui n'existe pas
  (ERROR 1146, voir I-1). Les procédures `film_in_stock` et `film_not_in_stock` sont donc inutilisables.
* Sous MySQL, un schéma est un *catalog* JDBC : il faut `@Table(catalog=...)` sur chaque entité, et ce
  n'est pas portable (sous PostgreSQL ou Oracle, schéma et catalog sont deux notions différentes).
  Spring Boot ne génère pas facilement un schéma réparti sur plusieurs bases.

### 2. Modèle pensé pour une seule chaîne figée, pas pour plusieurs boutiques

* **Prix uniques pour toutes les boutiques** : `rental_rate`, `rental_duration` et `replacement_cost` sont des
  colonnes de `film`. Une boutique de Thiès ne peut pas avoir des prix différents d'une boutique de Dakar.
* **Pas de devise** : aucun champ ne précise la monnaie des montants.
* **Client lié à une seule boutique** (`customer.store_id NOT NULL`) : un client ne peut pas être client de la
  chaîne, il appartient à un magasin. S'il loue dans une autre boutique, il faut le recréer (doublon).
* **Employé lié à une seule boutique** (`staff.store_id`) et **dépendance circulaire** `store.manager_staff_id →
  staff` et `staff.store_id → store`. Impossible de créer la première boutique et son gérant sans passer par une
  colonne `NULL` puis un `UPDATE`. La contrainte `UNIQUE (manager_staff_id)` empêche aussi un gérant de
  superviser deux boutiques.
* **Paiements non rattachés à une boutique** : `payment` référence `staff` et `rental` mais pas `store`. Le chiffre
  d'affaires par boutique (vue `sales_by_store`) exige 6 jointures (`payment → rental → inventory → store → ...`).
* **Pas de vente** : l'entreprise est une « boutique de **vente** de DVD », mais le modèle ne gère que la
  **location** (`rental`). Il n'existe ni commande, ni ligne de vente, ni prix de vente.
* Pas de transfert de stock entre boutiques, ni de mode de paiement (espèces, carte, Mobile Money).

### 3. Capacité : des types trop petits

| Colonne | Type | Maximum | Problème |
|---|---|---|---|
| `store_id`, `staff_id` | `TINYINT UNSIGNED` | 255 | 255 boutiques / employés au total |
| `customer_id`, `film_id`, `address_id` | `SMALLINT UNSIGNED` | 65 535 | limite vite atteinte à l'échelle d'une chaîne |
| `payment_id` | `SMALLINT UNSIGNED` | 65 535 | **16 044 déjà utilisés** ; alors que `rental_id` est un `INT` |
| `rental_rate` | `DECIMAL(4,2)` | 99,99 | une location à 1 500 F CFA est impossible |
| `amount` (paiement) | `DECIMAL(5,2)` | 999,99 | idem |
| `last_update` | `TIMESTAMP` | 19/01/2038 | problème de l'an 2038 |

De plus, ces types non signés ne correspondent pas aux types Java (`Byte` va jusqu'à 127, `Short` jusqu'à 32 767).

### 4. Normalisation et types propriétaires MySQL

* `special_features` est un `SET` (plusieurs valeurs dans une colonne) : **violation de la 1re forme normale**,
  impossible d'indexer ou de joindre proprement sur un bonus.
* `rating ENUM(...)`, `SET`, `YEAR`, `GEOMETRY` sont propres à MySQL. Ajouter une valeur à un `ENUM` impose un
  `ALTER TABLE` (verrouillage de la table). Ces types n'ont pas d'équivalent JPA direct (voir I-4).
* `film_text` **duplique** `title` et `description` de `film` (redondance maintenue par triggers). Depuis
  MySQL 5.6, InnoDB supporte `FULLTEXT` : la table n'est plus utile.
* `address.location GEOMETRY NOT NULL` impose une coordonnée pour toute adresse ; le téléphone est dans
  `address` alors qu'il appartient à la personne.

### 5. Logique métier cachée dans la base

* Les triggers `rental_date`, `payment_date` et `customer_create_date` **écrasent** les valeurs fournies par
  `NOW()` : impossible d'importer un historique ou de saisir une location à une date donnée. Côté JPA, l'entité
  en mémoire ne connaît pas la valeur écrite par le trigger (il faut un `refresh`).
* La disponibilité d'un DVD est calculée par une fonction stockée (et elle est boguée) au lieu d'être un état
  explicite de l'exemplaire.
* Les vues `GROUP BY` non strictes (`film_list`) dupliquent un film par catégorie.

### 6. Sécurité et intégrité

* `staff.username` n'est **pas unique** : deux employés peuvent avoir le même identifiant de connexion.
* `staff.password VARCHAR(40)` correspond à un hash SHA-1, aujourd'hui considéré comme faible ; il n'y a pas de rôles.
* `customer.email` n'est pas unique, aucune colonne `created_at`, aucun verrouillage optimiste pour des
  modifications concurrentes depuis plusieurs boutiques.

## II-2) Solution « from scratch » : projet Spring Boot et mapping (20 pts)

### Principes de la nouvelle conception

1. **Une seule base** `dvdshop` : plus de dépendances entre schémas, sauvegarde et déploiement simples.
2. **Le catalogue est commun, les prix et le stock sont propres à chaque boutique** :
   `film` décrit l'œuvre ; `tarif_film (boutique, film)` porte les prix ; `exemplaire` est un DVD physique situé dans
   une boutique.
3. **Client unique pour toute la chaîne** (la boutique d'inscription n'est qu'une information).
4. **Location et vente** : `location` et `vente` + `ligne_vente` ; `paiement` est rattaché à la boutique, avec
   un mode de paiement.
5. **Plus de logique en base** : les dates sont gérées par Hibernate (`@CreationTimestamp`), la disponibilité est
   un statut (`DISPONIBLE`, `EN_LOCATION`, `VENDU`...), le catalogue est une requête JPQL.
6. **Types larges et portables** : identifiants `BIGINT`, montants `DECIMAL(12,2)` + devise ISO (XOF),
   énumérations en `VARCHAR`, dates en `LocalDate`/`LocalDateTime`/`Instant`.
7. **Plus de référence circulaire** : le gérant est l'employé de rôle `GERANT`.

### Projet

Créé avec Spring Initializr (Spring Boot 4.2.1, Java 21) avec les dépendances *Spring Data JPA*, *MySQL Driver*,
*Spring Web MVC* et *Validation*, auxquelles s'ajoute **Lombok** (1.18.48).

Lombok génère à la compilation le code répétitif : `@Getter` / `@Setter` sur les entités (les collections n'ont
qu'un getter, grâce à `@Setter(AccessLevel.NONE)`, et `BaseEntity` n'expose pas de setter pour `id`, les dates et
la version), `@NoArgsConstructor(access = PROTECTED)` pour le constructeur sans argument exigé par JPA,
`@RequiredArgsConstructor` pour l'injection des dépendances par constructeur et `@Slf4j` pour le logger. Les
entités passent ainsi de 1 472 à 833 lignes, sans changement du schéma généré ni de l'API. Depuis le JDK 23, le
processeur d'annotations Lombok doit être déclaré explicitement dans `maven-compiler-plugin`
(`annotationProcessorPaths`).

```text
dvdshop/src/main/java/sn/ept/dvdshop/
├── DvdshopApplication.java
├── model/        BaseEntity, Pays, Ville, Adresse (@Embeddable), Boutique, Employe, Client,
│                 Langue, Categorie, Acteur, Film, TarifFilm, Exemplaire, Location, Vente,
│                 LigneVente, Paiement, Enums
├── repository/   14 interfaces Spring Data JPA (JpaRepository<Entite, Long>)
├── config/       DonneesDemo (CommandLineRunner : jeu d'essai Dakar / Thiès)
└── web/          BoutiqueController (API REST pour Angular) + DTO
```

### Mapping : techniques JPA utilisées

| Technique | Où | Rôle |
|---|---|---|
| `@MappedSuperclass` | `BaseEntity` | `id`, `created_at`, `updated_at`, `version` hérités par toutes les entités |
| `@Version` | `BaseEntity` | verrouillage optimiste (plusieurs boutiques modifient les mêmes données) |
| `@CreationTimestamp` / `@UpdateTimestamp` | `BaseEntity` | remplacent les triggers et `ON UPDATE CURRENT_TIMESTAMP` |
| `@Embeddable` / `@Embedded` | `Adresse` dans `Boutique`, `Employe`, `Client` | adresse sans table dédiée |
| `@ManyToOne(fetch = LAZY)` | toutes les clés étrangères | chargement à la demande |
| `@ManyToMany` + `@JoinTable` | `Film.acteurs`, `Film.categories` | tables `film_acteur`, `film_categorie` |
| `@ElementCollection` | `Film.bonus` | remplace la colonne `SET` par une table `film_bonus` (1FN) |
| `@Enumerated(STRING)` + `@JdbcTypeCode(VARCHAR)` | classification, rôle, statut, mode | énumérations lisibles, sans type `ENUM` MySQL |
| `@OneToMany(cascade = ALL, orphanRemoval = true)` | `Vente.lignes` | les lignes vivent et meurent avec la vente |
| `@UniqueConstraint` | `tarif_film (boutique_id, film_id)`, `ligne_vente (exemplaire_id)` | un prix par film et par boutique ; un DVD vendu une seule fois |
| `@Index` | titre, nom, (boutique, date)... | performances des recherches et statistiques |

Extrait — le prix par boutique, impossible dans l'ancien modèle :

```java
@Entity
@Table(name = "tarif_film",
       uniqueConstraints = @UniqueConstraint(name = "uk_tarif_boutique_film",
                                             columnNames = {"boutique_id", "film_id"}))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TarifFilm extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_id", nullable = false, foreignKey = @ForeignKey(name = "fk_tarif_boutique"))
    private Boutique boutique;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "film_id", nullable = false, foreignKey = @ForeignKey(name = "fk_tarif_film"))
    private Film film;

    @Column(name = "prix_location", nullable = false, precision = 12, scale = 2)
    private BigDecimal prixLocation;

    @Column(name = "duree_location_jours", nullable = false)
    private int dureeLocationJours = 3;

    @Column(name = "prix_vente", precision = 12, scale = 2)
    private BigDecimal prixVente;
    // ...
}
```

Le catalogue d'une boutique (qui remplace la vue `film_list` et la fonction `inventory_in_stock`) est une requête
JPQL avec projection dans un DTO :

```java
@Query("""
    select new sn.ept.dvdshop.web.CatalogueItemDto(
        f.id, f.titre, t.prixLocation, t.dureeLocationJours, t.prixVente, b.devise,
        (select count(e) from Exemplaire e
          where e.film = f and e.boutique = b
            and e.statut = sn.ept.dvdshop.model.Enums.StatutExemplaire.DISPONIBLE))
    from TarifFilm t join t.film f join t.boutique b
    where b.id = :boutiqueId order by f.titre
    """)
List<CatalogueItemDto> catalogue(@Param("boutiqueId") Long boutiqueId);
```

### Préparation du front Angular

`BoutiqueController` expose une API REST minimale, autorisée pour `http://localhost:4200` (`@CrossOrigin`) :

* `GET /api/boutiques` : liste des boutiques ;
* `GET /api/boutiques/{id}/catalogue` : catalogue de la boutique avec **ses** prix et son stock disponible.

L'API renvoie des DTO (`record`) et jamais les entités, pour éviter les erreurs de chargement `LAZY` et les
références circulaires lors de la sérialisation JSON (`spring.jpa.open-in-view=false`).

Le même film n'a pas le même prix ni le même stock selon la boutique :

```text
GET /api/boutiques/1/catalogue   (Dakar)
{"filmId":1,"titre":"Teranga Express","prixLocation":1500.00,"dureeLocationJours":3,
 "prixVente":7500.00,"devise":"XOF","exemplairesDisponibles":1}

GET /api/boutiques/2/catalogue   (Thiès)
{"filmId":1,"titre":"Teranga Express","prixLocation":1000.00,"dureeLocationJours":5,
 "prixVente":6000.00,"devise":"XOF","exemplairesDisponibles":0}
```

## II-3) Exécution et génération automatique du schéma (5 pts)

Configuration (`dvdshop/src/main/resources/application.properties`) :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/dvdshop?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=jpa_user
spring.datasource.password=jpa_pass
spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
```

* `createDatabaseIfNotExist=true` : le driver crée la base `dvdshop` si elle n'existe pas ;
* `ddl-auto=update` : au démarrage, Hibernate compare les entités au schéma et crée les tables, colonnes, index
  et clés étrangères manquants (sans supprimer de données). `create` recréerait tout à chaque démarrage,
  `validate` vérifierait seulement ; en production on utiliserait plutôt Flyway ou Liquibase.

Exécution (base `dvdshop` supprimée au préalable) :

```bash
cd dvdshop
./mvnw spring-boot:run            # ou : ./mvnw package && java -jar target/dvdshop-0.0.1-SNAPSHOT.jar
```

Le journal (`docs/II-3_demarrage.log`, avec `logging.level.org.hibernate.SQL=debug`) montre **18 ordres
`create table`** suivis des `alter table ... add constraint ... foreign key`, puis :

```text
Started DvdshopApplication in 30.51 seconds
```

Résultat dans MySQL : **18 tables** et **31 clés étrangères** dans `dvdshop`, ainsi que le jeu d'essai inséré
par `DonneesDemo` (2 boutiques, 4 employés, 2 clients, 3 films, 5 tarifs, 6 exemplaires, 2 locations, 1 vente,
3 paiements). Le DDL complet exporté avec `mysqldump --no-data` est dans `docs/II-3_dvdshop_schema_genere.sql`.
Exemple :

```sql
CREATE TABLE `tarif_film` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `cout_remplacement` decimal(12,2) NOT NULL,
  `duree_location_jours` int NOT NULL,
  `prix_location` decimal(12,2) NOT NULL,
  `prix_vente` decimal(12,2) DEFAULT NULL,
  `boutique_id` bigint NOT NULL,
  `film_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tarif_boutique_film` (`boutique_id`,`film_id`),
  CONSTRAINT `fk_tarif_boutique` FOREIGN KEY (`boutique_id`) REFERENCES `boutique` (`id`),
  CONSTRAINT `fk_tarif_film` FOREIGN KEY (`film_id`) REFERENCES `film` (`id`)
) ENGINE=InnoDB;
```

Le test `DvdshopApplicationTests` (`./mvnw test`) démarre le contexte Spring complet sur la base : **1 test, 0 échec**.

## II-4) Affichage et export du schéma en PNG / PDF (10 pts)

Le schéma a été obtenu avec **MySQL Workbench 8.0.44**, par la fonction *Database → Reverse Engineer*, puis exporté
en PNG et en PDF.

### Procédure dans Workbench

1. *Database → Reverse Engineer…* ; connexion `127.0.0.1:3306`, utilisateur `jpa_user` ;
2. sélection du schéma `dvdshop` ; import des objets **tables** (les vues, triggers et routines ne sont pas
   nécessaires pour le diagramme) ; option « placer les objets importés sur un diagramme » ;
3. Workbench crée un modèle EER contenant les 18 tables et leurs 31 relations, disposées automatiquement
   (*Arrange → Autolayout*) ;
4. *File → Export → Export as PNG…* et *Export as Single-Page PDF…* ; *File → Save Model* pour le fichier `.mwb`.

### Automatisation

Pour que le résultat soit reproductible, ces étapes ont été scriptées avec le moteur Python intégré à Workbench
(`outils/workbench/reverse_engineer_wb.py`). Le script appelle les mêmes modules que l'assistant :
`DbMySQLRE.connect` et `DbMySQLRE.reverseEngineer` pour le reverse engineering,
`WbModel.createDiagramWithCatalog` et `WbModel.autolayout` pour le diagramme, puis `Workbench.exportDiagramToPng`,
`Workbench.exportPDF` et `Workbench.saveModelAs` pour les exports. Workbench doit être fermé (une seule instance
autorisée) :

```powershell
cd outils\workbench
.\run_reverse.ps1 -Schemas dvdshop -Nom II-4_workbench_dvdshop
# lance : MySQLWorkbench.exe --run-script reverse_engineer_wb.py --quit-when-done
```

Journal d'exécution (`docs/workbench/II-4_workbench_dvdshop.log`) :

```text
OK   DbMySQLRE.connect -> 1
OK   DbMySQLRE.reverseEngineer
     schéma dvdshop : 18 tables, 31 clés étrangères
OK   Workbench.newDocument
OK   WbModel.createDiagramWithCatalog
     diagramme 'EER dvdshop' : 18 figures
OK   WbModel.autolayout
OK   Workbench.exportDiagramToPng
OK   Workbench.exportPDF
OK   Workbench.saveModelAs
```

Fichiers produits dans `docs/workbench/` :

| Fichier | Contenu |
|---|---|
| `II-4_workbench_dvdshop.png` | diagramme EER de la base `dvdshop` (PNG) |
| `II-4_workbench_dvdshop.pdf` | même diagramme en PDF (une page) |
| `II-4_workbench_dvdshop.mwb` | modèle Workbench, à ouvrir avec *File → Open Model* |
| `I_workbench_modele_existant.*` | même traitement sur l'ancienne base (`client`, `boutique`, `stock`) |

![Diagramme EER de la base dvdshop, obtenu par reverse engineering avec MySQL Workbench](docs/workbench/II-4_workbench_dvdshop.png)

Lecture du diagramme (notation Workbench) : la clé jaune indique la clé primaire ; le losange bleu une colonne
obligatoire (`NOT NULL`), le losange blanc une colonne facultative ; le losange rouge une clé étrangère (plein si
obligatoire, évidé si facultative, par exemple `vente.client_id`) ; un trait plein relie
une table dont la clé étrangère fait partie de la clé primaire (`film_acteur`, `film_categorie`), un trait
pointillé une relation non identifiante ; la « patte d'oie » marque le côté « plusieurs ».

On retrouve sur le diagramme les choix de II-2 : `tarif_film` et `exemplaire` relient `film` et `boutique`, le
client est indépendant de la boutique, `vente`/`ligne_vente` s'ajoutent à `location`, `paiement` est rattaché à
la boutique, et il n'y a plus de cycle entre `boutique` et `employe`.

# Conclusion

* **Partie I** : la base a été restaurée (16 tables, plus de 47 000 lignes). L'insertion d'un film a montré la
  différence entre une table alimentée par trigger (`film_text`) et une vue calculée (`film_list`). Les 16 entités
  JPA générées par reverse engineering sont fonctionnelles et `ListActeur` affiche les 200 acteurs.
* **Partie II** : l'analyse a relevé des limites de conception (3 schémas, prix et clients liés à une
  boutique, référence circulaire, absence de vente), de capacité (`TINYINT`/`SMALLINT`, `DECIMAL(4,2)`), de
  portabilité (`ENUM`, `SET`, logique en triggers et une fonction stockée défectueuse) et de sécurité. La nouvelle
  base `dvdshop`, générée par Spring Boot à partir de 16 entités, sépare catalogue commun, prix et stock par
  boutique, et expose une première API REST prête pour le front Angular.

**Pistes d'amélioration :** Spring Security (BCrypt, rôles `VENDEUR`/`GERANT`/`ADMIN`), migrations Flyway au lieu de
`ddl-auto`, script de migration des données de l'ancienne base vers `dvdshop`, et développement du front Angular
consommant l'API.

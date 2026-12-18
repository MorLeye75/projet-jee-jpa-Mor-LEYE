
/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `acteur` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `nom` varchar(60) NOT NULL,
  `prenom` varchar(60) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_acteur_nom` (`nom`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `boutique` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `active` bit(1) NOT NULL,
  `code_postal` varchar(10) DEFAULT NULL,
  `adresse_ligne1` varchar(120) DEFAULT NULL,
  `adresse_ligne2` varchar(120) DEFAULT NULL,
  `quartier` varchar(60) DEFAULT NULL,
  `code` varchar(10) NOT NULL,
  `devise` varchar(3) NOT NULL,
  `nom` varchar(80) NOT NULL,
  `telephone` varchar(20) DEFAULT NULL,
  `ville_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6jqhb1tc85wdogv1c2uvglmhp` (`code`),
  KEY `FKbr0uq9am2w4uini8v2tpyx1w9` (`ville_id`),
  CONSTRAINT `FKbr0uq9am2w4uini8v2tpyx1w9` FOREIGN KEY (`ville_id`) REFERENCES `ville` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categorie` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `nom` varchar(40) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK89y3d23ia9ruhfhdmya9aspq7` (`nom`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `client` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `actif` bit(1) NOT NULL,
  `code_postal` varchar(10) DEFAULT NULL,
  `adresse_ligne1` varchar(120) DEFAULT NULL,
  `adresse_ligne2` varchar(120) DEFAULT NULL,
  `quartier` varchar(60) DEFAULT NULL,
  `date_inscription` date NOT NULL,
  `email` varchar(120) DEFAULT NULL,
  `nom` varchar(60) NOT NULL,
  `prenom` varchar(60) NOT NULL,
  `telephone` varchar(20) DEFAULT NULL,
  `ville_id` bigint DEFAULT NULL,
  `boutique_inscription_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKbfgjs3fem0hmjhvih80158x29` (`email`),
  KEY `idx_client_nom` (`nom`),
  KEY `FKacdpdqoo2kra7incvinascg7` (`ville_id`),
  KEY `fk_client_boutique` (`boutique_inscription_id`),
  CONSTRAINT `fk_client_boutique` FOREIGN KEY (`boutique_inscription_id`) REFERENCES `boutique` (`id`),
  CONSTRAINT `FKacdpdqoo2kra7incvinascg7` FOREIGN KEY (`ville_id`) REFERENCES `ville` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `employe` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `actif` bit(1) NOT NULL,
  `code_postal` varchar(10) DEFAULT NULL,
  `adresse_ligne1` varchar(120) DEFAULT NULL,
  `adresse_ligne2` varchar(120) DEFAULT NULL,
  `quartier` varchar(60) DEFAULT NULL,
  `email` varchar(120) DEFAULT NULL,
  `login` varchar(50) NOT NULL,
  `mot_de_passe_hash` varchar(100) DEFAULT NULL,
  `nom` varchar(60) NOT NULL,
  `prenom` varchar(60) NOT NULL,
  `role` varchar(20) NOT NULL,
  `telephone` varchar(20) DEFAULT NULL,
  `ville_id` bigint DEFAULT NULL,
  `boutique_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKmdhj664mx045boi1nic5i8o68` (`login`),
  UNIQUE KEY `UK13xeyi3ex32ti4t6i4sotp28i` (`email`),
  KEY `idx_employe_boutique` (`boutique_id`),
  KEY `FKhjkclyd0f06b8pk2dy2t13o44` (`ville_id`),
  CONSTRAINT `fk_employe_boutique` FOREIGN KEY (`boutique_id`) REFERENCES `boutique` (`id`),
  CONSTRAINT `FKhjkclyd0f06b8pk2dy2t13o44` FOREIGN KEY (`ville_id`) REFERENCES `ville` (`id`),
  CONSTRAINT `employe_chk_1` CHECK ((`role` in (_utf8mb4'VENDEUR',_utf8mb4'GERANT',_utf8mb4'ADMIN')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `exemplaire` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `code_barre` varchar(30) NOT NULL,
  `date_acquisition` date DEFAULT NULL,
  `statut` varchar(20) NOT NULL,
  `boutique_id` bigint NOT NULL,
  `film_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK73x6usray4pxxdjy6ydxh2g0s` (`code_barre`),
  KEY `idx_exemplaire_boutique_film` (`boutique_id`,`film_id`),
  KEY `idx_exemplaire_statut` (`statut`),
  KEY `fk_exemplaire_film` (`film_id`),
  CONSTRAINT `fk_exemplaire_boutique` FOREIGN KEY (`boutique_id`) REFERENCES `boutique` (`id`),
  CONSTRAINT `fk_exemplaire_film` FOREIGN KEY (`film_id`) REFERENCES `film` (`id`),
  CONSTRAINT `exemplaire_chk_1` CHECK ((`statut` in (_utf8mb4'DISPONIBLE',_utf8mb4'EN_LOCATION',_utf8mb4'VENDU',_utf8mb4'PERDU',_utf8mb4'HORS_SERVICE')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `film` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `annee_sortie` int DEFAULT NULL,
  `classification` varchar(10) DEFAULT NULL,
  `description` varchar(2000) DEFAULT NULL,
  `duree_minutes` int DEFAULT NULL,
  `titre` varchar(200) NOT NULL,
  `langue_id` bigint NOT NULL,
  `langue_originale_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_film_titre` (`titre`),
  KEY `fk_film_langue` (`langue_id`),
  KEY `fk_film_langue_originale` (`langue_originale_id`),
  CONSTRAINT `fk_film_langue` FOREIGN KEY (`langue_id`) REFERENCES `langue` (`id`),
  CONSTRAINT `fk_film_langue_originale` FOREIGN KEY (`langue_originale_id`) REFERENCES `langue` (`id`),
  CONSTRAINT `film_chk_1` CHECK ((`classification` in (_utf8mb4'G',_utf8mb4'PG',_utf8mb4'PG_13',_utf8mb4'R',_utf8mb4'NC_17')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `film_acteur` (
  `film_id` bigint NOT NULL,
  `acteur_id` bigint NOT NULL,
  PRIMARY KEY (`film_id`,`acteur_id`),
  KEY `FKjh5mfawynid8ha8nxr1025yt0` (`acteur_id`),
  CONSTRAINT `FKaw599el44o5vetympyw5pmd49` FOREIGN KEY (`film_id`) REFERENCES `film` (`id`),
  CONSTRAINT `FKjh5mfawynid8ha8nxr1025yt0` FOREIGN KEY (`acteur_id`) REFERENCES `acteur` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `film_bonus` (
  `film_id` bigint NOT NULL,
  `bonus` varchar(20) DEFAULT NULL,
  UNIQUE KEY `UKn4exnuvlsk33h3wcpchuf2ham` (`film_id`,`bonus`),
  CONSTRAINT `FKh9vqeapebt97x80msnud6gj9q` FOREIGN KEY (`film_id`) REFERENCES `film` (`id`),
  CONSTRAINT `film_bonus_chk_1` CHECK ((`bonus` in (_utf8mb4'BANDE_ANNONCE',_utf8mb4'COMMENTAIRES',_utf8mb4'SCENES_COUPEES',_utf8mb4'MAKING_OF')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `film_categorie` (
  `film_id` bigint NOT NULL,
  `categorie_id` bigint NOT NULL,
  PRIMARY KEY (`film_id`,`categorie_id`),
  KEY `FKhlwrf0rcwejn5uxs343ooedyd` (`categorie_id`),
  CONSTRAINT `FKbry19jyum4dgibm90ea0udeb4` FOREIGN KEY (`film_id`) REFERENCES `film` (`id`),
  CONSTRAINT `FKhlwrf0rcwejn5uxs343ooedyd` FOREIGN KEY (`categorie_id`) REFERENCES `categorie` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `langue` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `code` varchar(5) NOT NULL,
  `nom` varchar(40) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKp2tarqa4jloj55g8xau1fr5x2` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ligne_vente` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `prix_unitaire` decimal(12,2) NOT NULL,
  `exemplaire_id` bigint NOT NULL,
  `vente_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ligne_vente_exemplaire` (`exemplaire_id`),
  KEY `fk_ligne_vente_vente` (`vente_id`),
  CONSTRAINT `fk_ligne_vente_exemplaire` FOREIGN KEY (`exemplaire_id`) REFERENCES `exemplaire` (`id`),
  CONSTRAINT `fk_ligne_vente_vente` FOREIGN KEY (`vente_id`) REFERENCES `vente` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `location` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `date_location` datetime(6) NOT NULL,
  `date_retour` datetime(6) DEFAULT NULL,
  `date_retour_prevue` datetime(6) NOT NULL,
  `montant` decimal(12,2) NOT NULL,
  `boutique_id` bigint NOT NULL,
  `client_id` bigint NOT NULL,
  `employe_id` bigint NOT NULL,
  `exemplaire_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_location_client` (`client_id`),
  KEY `idx_location_boutique_date` (`boutique_id`,`date_location`),
  KEY `fk_location_employe` (`employe_id`),
  KEY `fk_location_exemplaire` (`exemplaire_id`),
  CONSTRAINT `fk_location_boutique` FOREIGN KEY (`boutique_id`) REFERENCES `boutique` (`id`),
  CONSTRAINT `fk_location_client` FOREIGN KEY (`client_id`) REFERENCES `client` (`id`),
  CONSTRAINT `fk_location_employe` FOREIGN KEY (`employe_id`) REFERENCES `employe` (`id`),
  CONSTRAINT `fk_location_exemplaire` FOREIGN KEY (`exemplaire_id`) REFERENCES `exemplaire` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `paiement` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `date_paiement` datetime(6) NOT NULL,
  `mode` varchar(20) NOT NULL,
  `montant` decimal(12,2) NOT NULL,
  `boutique_id` bigint NOT NULL,
  `client_id` bigint DEFAULT NULL,
  `employe_id` bigint NOT NULL,
  `location_id` bigint DEFAULT NULL,
  `vente_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_paiement_boutique_date` (`boutique_id`,`date_paiement`),
  KEY `fk_paiement_client` (`client_id`),
  KEY `fk_paiement_employe` (`employe_id`),
  KEY `fk_paiement_location` (`location_id`),
  KEY `fk_paiement_vente` (`vente_id`),
  CONSTRAINT `fk_paiement_boutique` FOREIGN KEY (`boutique_id`) REFERENCES `boutique` (`id`),
  CONSTRAINT `fk_paiement_client` FOREIGN KEY (`client_id`) REFERENCES `client` (`id`),
  CONSTRAINT `fk_paiement_employe` FOREIGN KEY (`employe_id`) REFERENCES `employe` (`id`),
  CONSTRAINT `fk_paiement_location` FOREIGN KEY (`location_id`) REFERENCES `location` (`id`),
  CONSTRAINT `fk_paiement_vente` FOREIGN KEY (`vente_id`) REFERENCES `vente` (`id`),
  CONSTRAINT `paiement_chk_1` CHECK ((`mode` in (_utf8mb4'ESPECES',_utf8mb4'CARTE',_utf8mb4'MOBILE_MONEY',_utf8mb4'VIREMENT')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pays` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `code_iso` varchar(2) NOT NULL,
  `nom` varchar(60) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKjppuup1fkte2ygqu9mdifr4t4` (`code_iso`),
  UNIQUE KEY `UK6ajgh321y23jmclan9ulbi4oa` (`nom`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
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
  KEY `fk_tarif_film` (`film_id`),
  CONSTRAINT `fk_tarif_boutique` FOREIGN KEY (`boutique_id`) REFERENCES `boutique` (`id`),
  CONSTRAINT `fk_tarif_film` FOREIGN KEY (`film_id`) REFERENCES `film` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `vente` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `date_vente` datetime(6) NOT NULL,
  `montant_total` decimal(12,2) NOT NULL,
  `boutique_id` bigint NOT NULL,
  `client_id` bigint DEFAULT NULL,
  `employe_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_vente_boutique_date` (`boutique_id`,`date_vente`),
  KEY `fk_vente_client` (`client_id`),
  KEY `fk_vente_employe` (`employe_id`),
  CONSTRAINT `fk_vente_boutique` FOREIGN KEY (`boutique_id`) REFERENCES `boutique` (`id`),
  CONSTRAINT `fk_vente_client` FOREIGN KEY (`client_id`) REFERENCES `client` (`id`),
  CONSTRAINT `fk_vente_employe` FOREIGN KEY (`employe_id`) REFERENCES `employe` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ville` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `nom` varchar(80) NOT NULL,
  `pays_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ville_nom_pays` (`nom`,`pays_id`),
  KEY `fk_ville_pays` (`pays_id`),
  CONSTRAINT `fk_ville_pays` FOREIGN KEY (`pays_id`) REFERENCES `pays` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;


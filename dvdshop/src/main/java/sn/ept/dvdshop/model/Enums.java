package sn.ept.dvdshop.model;

/**
 * Énumérations du domaine. Stockées en VARCHAR (@Enumerated(STRING)) au lieu des types
 * MySQL ENUM / SET de l'ancien modèle : ajouter une valeur ne demande plus d'ALTER TABLE.
 */
public final class Enums {
    private Enums() {
    }

    /** Classification MPAA (ancien film.rating ENUM). */
    public enum Classification { G, PG, PG_13, R, NC_17 }

    /** Bonus DVD (ancien film.special_features SET, non conforme à la 1re forme normale). */
    public enum Bonus { BANDE_ANNONCE, COMMENTAIRES, SCENES_COUPEES, MAKING_OF }

    /** Rôle d'un employé dans sa boutique (remplace store.manager_staff_id). */
    public enum Role { VENDEUR, GERANT, ADMIN }

    /** État d'un exemplaire physique (remplace la fonction stockée inventory_in_stock). */
    public enum StatutExemplaire { DISPONIBLE, EN_LOCATION, VENDU, PERDU, HORS_SERVICE }

    /** Mode de paiement (absent de l'ancien modèle). */
    public enum ModePaiement { ESPECES, CARTE, MOBILE_MONEY, VIREMENT }
}

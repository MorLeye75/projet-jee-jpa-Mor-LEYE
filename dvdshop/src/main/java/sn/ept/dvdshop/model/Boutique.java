package sn.ept.dvdshop.model;

import jakarta.persistence.*;

/**
 * Une boutique de la chaîne. Plus de clé étrangère circulaire vers l'employé gérant
 * (ancien store.manager_staff_id) : le gérant est l'employé qui a le rôle GERANT.
 */
@Entity
@Table(name = "boutique")
public class Boutique extends BaseEntity {

    @Column(nullable = false, unique = true, length = 10)
    private String code;

    @Column(nullable = false, length = 80)
    private String nom;

    @Embedded
    private Adresse adresse;

    @Column(length = 20)
    private String telephone;

    /** Devise ISO 4217 des prix de la boutique, ex. XOF. */
    @Column(nullable = false, length = 3)
    private String devise = "XOF";

    @Column(nullable = false)
    private boolean active = true;

    protected Boutique() {
    }

    public Boutique(String code, String nom, Adresse adresse, String telephone, String devise) {
        this.code = code;
        this.nom = nom;
        this.adresse = adresse;
        this.telephone = telephone;
        this.devise = devise;
    }

    // --- accesseurs ---

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Adresse getAdresse() {
        return adresse;
    }

    public void setAdresse(Adresse adresse) {
        this.adresse = adresse;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getDevise() {
        return devise;
    }

    public void setDevise(String devise) {
        this.devise = devise;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}

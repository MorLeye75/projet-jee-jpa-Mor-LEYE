package sn.ept.dvdshop.model;

import jakarta.persistence.*;

@Entity
@Table(name = "langue")
public class Langue extends BaseEntity {

    /** Code ISO 639-1, ex. fr, en, wo. */
    @Column(nullable = false, unique = true, length = 5)
    private String code;

    @Column(nullable = false, length = 40)
    private String nom;

    protected Langue() {
    }

    public Langue(String code, String nom) {
        this.code = code;
        this.nom = nom;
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
}

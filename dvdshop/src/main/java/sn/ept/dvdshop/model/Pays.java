package sn.ept.dvdshop.model;

import jakarta.persistence.*;

@Entity
@Table(name = "pays")
public class Pays extends BaseEntity {

    @Column(nullable = false, unique = true, length = 60)
    private String nom;

    /** Code ISO 3166-1 alpha-2, ex. SN. */
    @Column(name = "code_iso", nullable = false, unique = true, length = 2)
    private String codeIso;

    protected Pays() {
    }

    public Pays(String nom, String codeIso) {
        this.nom = nom;
        this.codeIso = codeIso;
    }

    // --- accesseurs ---

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getCodeIso() {
        return codeIso;
    }

    public void setCodeIso(String codeIso) {
        this.codeIso = codeIso;
    }
}

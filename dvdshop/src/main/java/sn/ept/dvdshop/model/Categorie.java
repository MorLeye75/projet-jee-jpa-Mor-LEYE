package sn.ept.dvdshop.model;

import jakarta.persistence.*;

@Entity
@Table(name = "categorie")
public class Categorie extends BaseEntity {

    @Column(nullable = false, unique = true, length = 40)
    private String nom;

    protected Categorie() {
    }

    public Categorie(String nom) {
        this.nom = nom;
    }

    // --- accesseurs ---

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }
}

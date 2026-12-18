package sn.ept.dvdshop.model;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "acteur", indexes = @Index(name = "idx_acteur_nom", columnList = "nom"))
public class Acteur extends BaseEntity {

    @Column(nullable = false, length = 60)
    private String prenom;

    @Column(nullable = false, length = 60)
    private String nom;

    /** Côté inverse de Film.acteurs. */
    @ManyToMany(mappedBy = "acteurs")
    private Set<Film> films = new HashSet<>();

    protected Acteur() {
    }

    public Acteur(String prenom, String nom) {
        this.prenom = prenom;
        this.nom = nom;
    }

    // --- accesseurs ---

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Set<Film> getFilms() {
        return films;
    }
}

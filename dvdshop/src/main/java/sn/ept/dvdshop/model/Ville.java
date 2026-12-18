package sn.ept.dvdshop.model;

import jakarta.persistence.*;

@Entity
@Table(name = "ville", uniqueConstraints = @UniqueConstraint(name = "uk_ville_nom_pays", columnNames = {"nom", "pays_id"}))
public class Ville extends BaseEntity {

    @Column(nullable = false, length = 80)
    private String nom;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pays_id", nullable = false, foreignKey = @ForeignKey(name = "fk_ville_pays"))
    private Pays pays;

    protected Ville() {
    }

    public Ville(String nom, Pays pays) {
        this.nom = nom;
        this.pays = pays;
    }

    // --- accesseurs ---

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Pays getPays() {
        return pays;
    }

    public void setPays(Pays pays) {
        this.pays = pays;
    }
}

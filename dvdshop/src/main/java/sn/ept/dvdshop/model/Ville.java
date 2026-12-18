package sn.ept.dvdshop.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ville", uniqueConstraints = @UniqueConstraint(name = "uk_ville_nom_pays", columnNames = {"nom", "pays_id"}))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ville extends BaseEntity {

    @Column(nullable = false, length = 80)
    private String nom;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pays_id", nullable = false, foreignKey = @ForeignKey(name = "fk_ville_pays"))
    private Pays pays;

    public Ville(String nom, Pays pays) {
        this.nom = nom;
        this.pays = pays;
    }
}

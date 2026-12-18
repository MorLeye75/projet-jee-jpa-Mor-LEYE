package sn.ept.dvdshop.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "acteur", indexes = @Index(name = "idx_acteur_nom", columnList = "nom"))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Acteur extends BaseEntity {

    @Column(nullable = false, length = 60)
    private String prenom;

    @Column(nullable = false, length = 60)
    private String nom;

    /** Côté inverse de Film.acteurs. */
    @ManyToMany(mappedBy = "acteurs")
    @Setter(AccessLevel.NONE)
    private Set<Film> films = new HashSet<>();

    public Acteur(String prenom, String nom) {
        this.prenom = prenom;
        this.nom = nom;
    }
}

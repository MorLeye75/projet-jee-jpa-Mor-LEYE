package sn.ept.dvdshop.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Adresse "embarquée" dans Boutique, Employe et Client (@Embeddable) :
 * plus de table address partagée, ni de colonne GEOMETRY obligatoire.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Adresse {

    @Column(name = "adresse_ligne1", length = 120)
    private String ligne1;

    @Column(name = "adresse_ligne2", length = 120)
    private String ligne2;

    @Column(length = 60)
    private String quartier;

    @Column(name = "code_postal", length = 10)
    private String codePostal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ville_id")
    private Ville ville;

    public Adresse(String ligne1, String quartier, Ville ville) {
        this.ligne1 = ligne1;
        this.quartier = quartier;
        this.ville = ville;
    }
}

package sn.ept.dvdshop.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "categorie")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Categorie extends BaseEntity {

    @Column(nullable = false, unique = true, length = 40)
    private String nom;

    public Categorie(String nom) {
        this.nom = nom;
    }
}

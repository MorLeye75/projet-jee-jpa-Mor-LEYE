package sn.ept.dvdshop.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Une boutique de la chaîne. Plus de clé étrangère circulaire vers l'employé gérant
 * (ancien store.manager_staff_id) : le gérant est l'employé qui a le rôle GERANT.
 */
@Entity
@Table(name = "boutique")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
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

    public Boutique(String code, String nom, Adresse adresse, String telephone, String devise) {
        this.code = code;
        this.nom = nom;
        this.adresse = adresse;
        this.telephone = telephone;
        this.devise = devise;
    }
}

package sn.ept.dvdshop.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Client commun à toute la chaîne : il peut louer ou acheter dans n'importe quelle boutique
 * (dans l'ancien modèle, customer.store_id le liait à une seule boutique).
 */
@Entity
@Table(name = "client", indexes = @Index(name = "idx_client_nom", columnList = "nom"))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Client extends BaseEntity {

    @Column(nullable = false, length = 60)
    private String prenom;

    @Column(nullable = false, length = 60)
    private String nom;

    @Column(unique = true, length = 120)
    private String email;

    @Column(length = 20)
    private String telephone;

    @Embedded
    private Adresse adresse;

    @Column(name = "date_inscription", nullable = false)
    private LocalDate dateInscription = LocalDate.now();

    /** Boutique où le client s'est inscrit (information, pas une restriction). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "boutique_inscription_id", foreignKey = @ForeignKey(name = "fk_client_boutique"))
    private Boutique boutiqueInscription;

    @Column(nullable = false)
    private boolean actif = true;

    public Client(String prenom, String nom, String email, String telephone, Boutique boutiqueInscription) {
        this.prenom = prenom;
        this.nom = nom;
        this.email = email;
        this.telephone = telephone;
        this.boutiqueInscription = boutiqueInscription;
    }
}

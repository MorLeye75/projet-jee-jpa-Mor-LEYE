package sn.ept.dvdshop.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Location d'un exemplaire par un client (ancien boutique.rental). */
@Entity
@Table(name = "location", indexes = {
        @Index(name = "idx_location_client", columnList = "client_id"),
        @Index(name = "idx_location_boutique_date", columnList = "boutique_id, date_location")})
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Location extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exemplaire_id", nullable = false, foreignKey = @ForeignKey(name = "fk_location_exemplaire"))
    private Exemplaire exemplaire;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false, foreignKey = @ForeignKey(name = "fk_location_client"))
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employe_id", nullable = false, foreignKey = @ForeignKey(name = "fk_location_employe"))
    private Employe employe;

    /** Boutique où la location a lieu : permet les statistiques par boutique sans jointure. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_id", nullable = false, foreignKey = @ForeignKey(name = "fk_location_boutique"))
    private Boutique boutique;

    @Column(name = "date_location", nullable = false)
    private LocalDateTime dateLocation;

    @Column(name = "date_retour_prevue", nullable = false)
    private LocalDateTime dateRetourPrevue;

    @Column(name = "date_retour")
    private LocalDateTime dateRetour;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    public Location(Exemplaire exemplaire, Client client, Employe employe, LocalDateTime dateLocation,
                    int dureeJours, BigDecimal montant) {
        this.exemplaire = exemplaire;
        this.client = client;
        this.employe = employe;
        this.boutique = exemplaire.getBoutique();
        this.dateLocation = dateLocation;
        this.dateRetourPrevue = dateLocation.plusDays(dureeJours);
        this.montant = montant;
    }
}

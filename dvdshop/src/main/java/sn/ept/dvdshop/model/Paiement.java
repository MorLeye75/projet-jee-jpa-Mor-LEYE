package sn.ept.dvdshop.model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import sn.ept.dvdshop.model.Enums.ModePaiement;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Paiement d'une location OU d'une vente, rattaché à la boutique qui l'encaisse.
 * Identifiant BIGINT (l'ancien payment_id SMALLINT était limité à 65 535 paiements).
 */
@Entity
@Table(name = "paiement", indexes = @Index(name = "idx_paiement_boutique_date", columnList = "boutique_id, date_paiement"))
public class Paiement extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_id", nullable = false, foreignKey = @ForeignKey(name = "fk_paiement_boutique"))
    private Boutique boutique;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", foreignKey = @ForeignKey(name = "fk_paiement_client"))
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employe_id", nullable = false, foreignKey = @ForeignKey(name = "fk_paiement_employe"))
    private Employe employe;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", foreignKey = @ForeignKey(name = "fk_paiement_location"))
    private Location location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vente_id", foreignKey = @ForeignKey(name = "fk_paiement_vente"))
    private Vente vente;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // VARCHAR et non le type MySQL ENUM
    @Column(nullable = false, length = 20)
    private ModePaiement mode;

    @Column(name = "date_paiement", nullable = false)
    private LocalDateTime datePaiement;

    protected Paiement() {
    }

    public static Paiement pourLocation(Location location, ModePaiement mode) {
        Paiement p = new Paiement();
        p.location = location;
        p.boutique = location.getBoutique();
        p.client = location.getClient();
        p.employe = location.getEmploye();
        p.montant = location.getMontant();
        p.mode = mode;
        p.datePaiement = location.getDateLocation();
        return p;
    }

    public static Paiement pourVente(Vente vente, ModePaiement mode) {
        Paiement p = new Paiement();
        p.vente = vente;
        p.boutique = vente.getBoutique();
        p.client = vente.getClient();
        p.employe = vente.getEmploye();
        p.montant = vente.getMontantTotal();
        p.mode = mode;
        p.datePaiement = vente.getDateVente();
        return p;
    }

    // --- accesseurs ---

    public Boutique getBoutique() {
        return boutique;
    }

    public void setBoutique(Boutique boutique) {
        this.boutique = boutique;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Employe getEmploye() {
        return employe;
    }

    public void setEmploye(Employe employe) {
        this.employe = employe;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public Vente getVente() {
        return vente;
    }

    public void setVente(Vente vente) {
        this.vente = vente;
    }

    public ModePaiement getMode() {
        return mode;
    }

    public void setMode(ModePaiement mode) {
        this.mode = mode;
    }

    public LocalDateTime getDatePaiement() {
        return datePaiement;
    }

    public void setDatePaiement(LocalDateTime datePaiement) {
        this.datePaiement = datePaiement;
    }
}

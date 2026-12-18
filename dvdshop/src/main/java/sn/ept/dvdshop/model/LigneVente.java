package sn.ept.dvdshop.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "ligne_vente",
        uniqueConstraints = @UniqueConstraint(name = "uk_ligne_vente_exemplaire", columnNames = "exemplaire_id"))
public class LigneVente extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vente_id", nullable = false, foreignKey = @ForeignKey(name = "fk_ligne_vente_vente"))
    private Vente vente;

    /** Un exemplaire ne peut être vendu qu'une seule fois (contrainte d'unicité). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exemplaire_id", nullable = false, foreignKey = @ForeignKey(name = "fk_ligne_vente_exemplaire"))
    private Exemplaire exemplaire;

    @Column(name = "prix_unitaire", nullable = false, precision = 12, scale = 2)
    private BigDecimal prixUnitaire;

    protected LigneVente() {
    }

    LigneVente(Vente vente, Exemplaire exemplaire, BigDecimal prixUnitaire) {
        this.vente = vente;
        this.exemplaire = exemplaire;
        this.prixUnitaire = prixUnitaire;
    }

    // --- accesseurs ---

    public Vente getVente() {
        return vente;
    }

    public void setVente(Vente vente) {
        this.vente = vente;
    }

    public Exemplaire getExemplaire() {
        return exemplaire;
    }

    public void setExemplaire(Exemplaire exemplaire) {
        this.exemplaire = exemplaire;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(BigDecimal prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }
}

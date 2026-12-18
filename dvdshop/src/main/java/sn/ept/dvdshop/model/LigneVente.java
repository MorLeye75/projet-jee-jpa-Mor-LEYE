package sn.ept.dvdshop.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "ligne_vente",
        uniqueConstraints = @UniqueConstraint(name = "uk_ligne_vente_exemplaire", columnNames = "exemplaire_id"))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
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

    LigneVente(Vente vente, Exemplaire exemplaire, BigDecimal prixUnitaire) {
        this.vente = vente;
        this.exemplaire = exemplaire;
        this.prixUnitaire = prixUnitaire;
    }
}

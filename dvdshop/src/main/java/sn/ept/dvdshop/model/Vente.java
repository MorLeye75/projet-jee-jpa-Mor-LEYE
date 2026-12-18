package sn.ept.dvdshop.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Vente de DVD : l'ancien modèle ne gérait que la location alors que l'entreprise est
 * une "boutique de vente de DVD".
 */
@Entity
@Table(name = "vente", indexes = @Index(name = "idx_vente_boutique_date", columnList = "boutique_id, date_vente"))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Vente extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_id", nullable = false, foreignKey = @ForeignKey(name = "fk_vente_boutique"))
    private Boutique boutique;

    /** Client facultatif (vente au comptoir à un client anonyme). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", foreignKey = @ForeignKey(name = "fk_vente_client"))
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employe_id", nullable = false, foreignKey = @ForeignKey(name = "fk_vente_employe"))
    private Employe employe;

    @Column(name = "date_vente", nullable = false)
    private LocalDateTime dateVente;

    @Column(name = "montant_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal montantTotal = BigDecimal.ZERO;

    @OneToMany(mappedBy = "vente", cascade = CascadeType.ALL, orphanRemoval = true)
    @Setter(AccessLevel.NONE)
    private List<LigneVente> lignes = new ArrayList<>();

    public Vente(Boutique boutique, Client client, Employe employe, LocalDateTime dateVente) {
        this.boutique = boutique;
        this.client = client;
        this.employe = employe;
        this.dateVente = dateVente;
    }

    public void ajouterLigne(Exemplaire exemplaire, BigDecimal prix) {
        lignes.add(new LigneVente(this, exemplaire, prix));
        montantTotal = montantTotal.add(prix);
        exemplaire.setStatut(Enums.StatutExemplaire.VENDU);
    }
}

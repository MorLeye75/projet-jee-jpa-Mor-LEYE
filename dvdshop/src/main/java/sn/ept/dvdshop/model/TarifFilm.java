package sn.ept.dvdshop.model;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * Prix d'un film DANS une boutique donnée (dans l'ancien modèle, rental_rate, rental_duration
 * et replacement_cost étaient sur film : même prix partout). DECIMAL(12,2) au lieu de DECIMAL(4,2)
 * pour supporter les montants en francs CFA.
 */
@Entity
@Table(name = "tarif_film",
        uniqueConstraints = @UniqueConstraint(name = "uk_tarif_boutique_film", columnNames = {"boutique_id", "film_id"}))
public class TarifFilm extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_id", nullable = false, foreignKey = @ForeignKey(name = "fk_tarif_boutique"))
    private Boutique boutique;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "film_id", nullable = false, foreignKey = @ForeignKey(name = "fk_tarif_film"))
    private Film film;

    @Column(name = "prix_location", nullable = false, precision = 12, scale = 2)
    private BigDecimal prixLocation;

    @Column(name = "duree_location_jours", nullable = false)
    private int dureeLocationJours = 3;

    @Column(name = "prix_vente", precision = 12, scale = 2)
    private BigDecimal prixVente;

    @Column(name = "cout_remplacement", nullable = false, precision = 12, scale = 2)
    private BigDecimal coutRemplacement;

    protected TarifFilm() {
    }

    public TarifFilm(Boutique boutique, Film film, BigDecimal prixLocation, int dureeLocationJours,
                     BigDecimal prixVente, BigDecimal coutRemplacement) {
        this.boutique = boutique;
        this.film = film;
        this.prixLocation = prixLocation;
        this.dureeLocationJours = dureeLocationJours;
        this.prixVente = prixVente;
        this.coutRemplacement = coutRemplacement;
    }

    // --- accesseurs ---

    public Boutique getBoutique() {
        return boutique;
    }

    public void setBoutique(Boutique boutique) {
        this.boutique = boutique;
    }

    public Film getFilm() {
        return film;
    }

    public void setFilm(Film film) {
        this.film = film;
    }

    public BigDecimal getPrixLocation() {
        return prixLocation;
    }

    public void setPrixLocation(BigDecimal prixLocation) {
        this.prixLocation = prixLocation;
    }

    public int getDureeLocationJours() {
        return dureeLocationJours;
    }

    public void setDureeLocationJours(int dureeLocationJours) {
        this.dureeLocationJours = dureeLocationJours;
    }

    public BigDecimal getPrixVente() {
        return prixVente;
    }

    public void setPrixVente(BigDecimal prixVente) {
        this.prixVente = prixVente;
    }

    public BigDecimal getCoutRemplacement() {
        return coutRemplacement;
    }

    public void setCoutRemplacement(BigDecimal coutRemplacement) {
        this.coutRemplacement = coutRemplacement;
    }
}

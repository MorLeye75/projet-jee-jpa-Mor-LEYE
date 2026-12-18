package sn.ept.dvdshop.model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import sn.ept.dvdshop.model.Enums.StatutExemplaire;

import java.time.LocalDate;

/**
 * Un DVD physique (ancien stock.inventory). Son statut est stocké : plus besoin de la fonction
 * stockée inventory_in_stock (qui ne fonctionnait d'ailleurs pas, voir le rapport).
 */
@Entity
@Table(name = "exemplaire", indexes = {
        @Index(name = "idx_exemplaire_boutique_film", columnList = "boutique_id, film_id"),
        @Index(name = "idx_exemplaire_statut", columnList = "statut")})
public class Exemplaire extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "film_id", nullable = false, foreignKey = @ForeignKey(name = "fk_exemplaire_film"))
    private Film film;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_id", nullable = false, foreignKey = @ForeignKey(name = "fk_exemplaire_boutique"))
    private Boutique boutique;

    @Column(name = "code_barre", nullable = false, unique = true, length = 30)
    private String codeBarre;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // VARCHAR et non le type MySQL ENUM
    @Column(nullable = false, length = 20)
    private StatutExemplaire statut = StatutExemplaire.DISPONIBLE;

    @Column(name = "date_acquisition")
    private LocalDate dateAcquisition;

    protected Exemplaire() {
    }

    public Exemplaire(Film film, Boutique boutique, String codeBarre) {
        this.film = film;
        this.boutique = boutique;
        this.codeBarre = codeBarre;
        this.dateAcquisition = LocalDate.now();
    }

    // --- accesseurs ---

    public Film getFilm() {
        return film;
    }

    public void setFilm(Film film) {
        this.film = film;
    }

    public Boutique getBoutique() {
        return boutique;
    }

    public void setBoutique(Boutique boutique) {
        this.boutique = boutique;
    }

    public String getCodeBarre() {
        return codeBarre;
    }

    public void setCodeBarre(String codeBarre) {
        this.codeBarre = codeBarre;
    }

    public StatutExemplaire getStatut() {
        return statut;
    }

    public void setStatut(StatutExemplaire statut) {
        this.statut = statut;
    }

    public LocalDate getDateAcquisition() {
        return dateAcquisition;
    }

    public void setDateAcquisition(LocalDate dateAcquisition) {
        this.dateAcquisition = dateAcquisition;
    }
}

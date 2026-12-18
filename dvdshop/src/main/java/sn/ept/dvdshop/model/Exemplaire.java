package sn.ept.dvdshop.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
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
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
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

    public Exemplaire(Film film, Boutique boutique, String codeBarre) {
        this.film = film;
        this.boutique = boutique;
        this.codeBarre = codeBarre;
        this.dateAcquisition = LocalDate.now();
    }
}

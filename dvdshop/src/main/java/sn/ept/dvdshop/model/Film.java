package sn.ept.dvdshop.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import sn.ept.dvdshop.model.Enums.Bonus;
import sn.ept.dvdshop.model.Enums.Classification;

import java.util.HashSet;
import java.util.Set;

/**
 * Fiche catalogue d'un film, commune à toutes les boutiques.
 * Les prix ne sont plus ici (voir TarifFilm, par boutique) et film_text disparaît :
 * la recherche plein texte se fait directement sur cette table.
 */
@Entity
@Table(name = "film", indexes = @Index(name = "idx_film_titre", columnList = "titre"))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Film extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(length = 2000)
    private String description;

    @Column(name = "annee_sortie")
    private Integer anneeSortie;

    @Column(name = "duree_minutes")
    private Integer dureeMinutes;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // VARCHAR et non le type MySQL ENUM
    @Column(length = 10)
    private Classification classification;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "langue_id", nullable = false, foreignKey = @ForeignKey(name = "fk_film_langue"))
    private Langue langue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "langue_originale_id", foreignKey = @ForeignKey(name = "fk_film_langue_originale"))
    private Langue langueOriginale;

    /** Table d'association film_categorie (clé primaire composée film_id + categorie_id). */
    @ManyToMany
    @JoinTable(name = "film_categorie",
            joinColumns = @JoinColumn(name = "film_id"),
            inverseJoinColumns = @JoinColumn(name = "categorie_id"))
    @Setter(AccessLevel.NONE)
    private Set<Categorie> categories = new HashSet<>();

    /** Table d'association film_acteur (clé primaire composée film_id + acteur_id). */
    @ManyToMany
    @JoinTable(name = "film_acteur",
            joinColumns = @JoinColumn(name = "film_id"),
            inverseJoinColumns = @JoinColumn(name = "acteur_id"))
    @Setter(AccessLevel.NONE)
    private Set<Acteur> acteurs = new HashSet<>();

    /** Remplace la colonne SET special_features par une vraie table film_bonus (1FN). */
    @ElementCollection(targetClass = Bonus.class)
    @CollectionTable(name = "film_bonus", joinColumns = @JoinColumn(name = "film_id"))
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // VARCHAR et non le type MySQL ENUM
    @Column(name = "bonus", length = 20)
    @Setter(AccessLevel.NONE)
    private Set<Bonus> bonus = new HashSet<>();

    public Film(String titre, String description, Integer anneeSortie, Integer dureeMinutes,
                Classification classification, Langue langue) {
        this.titre = titre;
        this.description = description;
        this.anneeSortie = anneeSortie;
        this.dureeMinutes = dureeMinutes;
        this.classification = classification;
        this.langue = langue;
    }

    public void ajouterActeur(Acteur acteur) {
        acteurs.add(acteur);
        acteur.getFilms().add(this);
    }
}

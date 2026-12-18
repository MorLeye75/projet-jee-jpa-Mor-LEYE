package sn.ept.dvdshop.model;

import jakarta.persistence.*;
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
    private Set<Categorie> categories = new HashSet<>();

    /** Table d'association film_acteur (clé primaire composée film_id + acteur_id). */
    @ManyToMany
    @JoinTable(name = "film_acteur",
            joinColumns = @JoinColumn(name = "film_id"),
            inverseJoinColumns = @JoinColumn(name = "acteur_id"))
    private Set<Acteur> acteurs = new HashSet<>();

    /** Remplace la colonne SET special_features par une vraie table film_bonus (1FN). */
    @ElementCollection(targetClass = Bonus.class)
    @CollectionTable(name = "film_bonus", joinColumns = @JoinColumn(name = "film_id"))
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // VARCHAR et non le type MySQL ENUM
    @Column(name = "bonus", length = 20)
    private Set<Bonus> bonus = new HashSet<>();

    protected Film() {
    }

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

    // --- accesseurs ---

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getAnneeSortie() {
        return anneeSortie;
    }

    public void setAnneeSortie(Integer anneeSortie) {
        this.anneeSortie = anneeSortie;
    }

    public Integer getDureeMinutes() {
        return dureeMinutes;
    }

    public void setDureeMinutes(Integer dureeMinutes) {
        this.dureeMinutes = dureeMinutes;
    }

    public Classification getClassification() {
        return classification;
    }

    public void setClassification(Classification classification) {
        this.classification = classification;
    }

    public Langue getLangue() {
        return langue;
    }

    public void setLangue(Langue langue) {
        this.langue = langue;
    }

    public Langue getLangueOriginale() {
        return langueOriginale;
    }

    public void setLangueOriginale(Langue langueOriginale) {
        this.langueOriginale = langueOriginale;
    }

    public Set<Categorie> getCategories() {
        return categories;
    }

    public Set<Acteur> getActeurs() {
        return acteurs;
    }

    public Set<Bonus> getBonus() {
        return bonus;
    }
}

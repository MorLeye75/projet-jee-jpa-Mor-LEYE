package sn.ept.dvdshop.model;

import jakarta.persistence.*;

/**
 * Adresse "embarquée" dans Boutique, Employe et Client (@Embeddable) :
 * plus de table address partagée, ni de colonne GEOMETRY obligatoire.
 */
@Embeddable
public class Adresse {

    @Column(name = "adresse_ligne1", length = 120)
    private String ligne1;

    @Column(name = "adresse_ligne2", length = 120)
    private String ligne2;

    @Column(length = 60)
    private String quartier;

    @Column(name = "code_postal", length = 10)
    private String codePostal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ville_id")
    private Ville ville;

    protected Adresse() {
    }

    public Adresse(String ligne1, String quartier, Ville ville) {
        this.ligne1 = ligne1;
        this.quartier = quartier;
        this.ville = ville;
    }

    // --- accesseurs ---

    public String getLigne1() {
        return ligne1;
    }

    public void setLigne1(String ligne1) {
        this.ligne1 = ligne1;
    }

    public String getLigne2() {
        return ligne2;
    }

    public void setLigne2(String ligne2) {
        this.ligne2 = ligne2;
    }

    public String getQuartier() {
        return quartier;
    }

    public void setQuartier(String quartier) {
        this.quartier = quartier;
    }

    public String getCodePostal() {
        return codePostal;
    }

    public void setCodePostal(String codePostal) {
        this.codePostal = codePostal;
    }

    public Ville getVille() {
        return ville;
    }

    public void setVille(Ville ville) {
        this.ville = ville;
    }
}

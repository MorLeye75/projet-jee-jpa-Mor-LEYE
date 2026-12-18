package sn.ept.dvdshop.model;

import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * Client commun à toute la chaîne : il peut louer ou acheter dans n'importe quelle boutique
 * (dans l'ancien modèle, customer.store_id le liait à une seule boutique).
 */
@Entity
@Table(name = "client", indexes = @Index(name = "idx_client_nom", columnList = "nom"))
public class Client extends BaseEntity {

    @Column(nullable = false, length = 60)
    private String prenom;

    @Column(nullable = false, length = 60)
    private String nom;

    @Column(unique = true, length = 120)
    private String email;

    @Column(length = 20)
    private String telephone;

    @Embedded
    private Adresse adresse;

    @Column(name = "date_inscription", nullable = false)
    private LocalDate dateInscription = LocalDate.now();

    /** Boutique où le client s'est inscrit (information, pas une restriction). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "boutique_inscription_id", foreignKey = @ForeignKey(name = "fk_client_boutique"))
    private Boutique boutiqueInscription;

    @Column(nullable = false)
    private boolean actif = true;

    protected Client() {
    }

    public Client(String prenom, String nom, String email, String telephone, Boutique boutiqueInscription) {
        this.prenom = prenom;
        this.nom = nom;
        this.email = email;
        this.telephone = telephone;
        this.boutiqueInscription = boutiqueInscription;
    }

    // --- accesseurs ---

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public Adresse getAdresse() {
        return adresse;
    }

    public void setAdresse(Adresse adresse) {
        this.adresse = adresse;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }

    public void setDateInscription(LocalDate dateInscription) {
        this.dateInscription = dateInscription;
    }

    public Boutique getBoutiqueInscription() {
        return boutiqueInscription;
    }

    public void setBoutiqueInscription(Boutique boutiqueInscription) {
        this.boutiqueInscription = boutiqueInscription;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}

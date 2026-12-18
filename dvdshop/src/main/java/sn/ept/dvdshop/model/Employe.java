package sn.ept.dvdshop.model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import sn.ept.dvdshop.model.Enums.Role;

@Entity
@Table(name = "employe", indexes = @Index(name = "idx_employe_boutique", columnList = "boutique_id"))
public class Employe extends BaseEntity {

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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "boutique_id", nullable = false, foreignKey = @ForeignKey(name = "fk_employe_boutique"))
    private Boutique boutique;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // VARCHAR et non le type MySQL ENUM
    @Column(nullable = false, length = 20)
    private Role role = Role.VENDEUR;

    /** Identifiant de connexion : UNIQUE (ce n'était pas le cas de staff.username). */
    @Column(nullable = false, unique = true, length = 50)
    private String login;

    /** Hash BCrypt (60 caractères) calculé par Spring Security, jamais le mot de passe en clair. */
    @Column(name = "mot_de_passe_hash", length = 100)
    private String motDePasseHash;

    @Column(nullable = false)
    private boolean actif = true;

    protected Employe() {
    }

    public Employe(String prenom, String nom, String email, Boutique boutique, Role role, String login) {
        this.prenom = prenom;
        this.nom = nom;
        this.email = email;
        this.boutique = boutique;
        this.role = role;
        this.login = login;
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

    public Boutique getBoutique() {
        return boutique;
    }

    public void setBoutique(Boutique boutique) {
        this.boutique = boutique;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getMotDePasseHash() {
        return motDePasseHash;
    }

    public void setMotDePasseHash(String motDePasseHash) {
        this.motDePasseHash = motDePasseHash;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}

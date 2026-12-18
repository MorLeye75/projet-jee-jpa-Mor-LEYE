package sn.ept.dvdshop.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import sn.ept.dvdshop.model.Enums.Role;

@Entity
@Table(name = "employe", indexes = @Index(name = "idx_employe_boutique", columnList = "boutique_id"))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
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

    public Employe(String prenom, String nom, String email, Boutique boutique, Role role, String login) {
        this.prenom = prenom;
        this.nom = nom;
        this.email = email;
        this.boutique = boutique;
        this.role = role;
        this.login = login;
    }
}

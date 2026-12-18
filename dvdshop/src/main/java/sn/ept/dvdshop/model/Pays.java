package sn.ept.dvdshop.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pays")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Pays extends BaseEntity {

    @Column(nullable = false, unique = true, length = 60)
    private String nom;

    /** Code ISO 3166-1 alpha-2, ex. SN. */
    @Column(name = "code_iso", nullable = false, unique = true, length = 2)
    private String codeIso;

    public Pays(String nom, String codeIso) {
        this.nom = nom;
        this.codeIso = codeIso;
    }
}

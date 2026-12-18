package sn.ept.dvdshop.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "langue")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Langue extends BaseEntity {

    /** Code ISO 639-1, ex. fr, en, wo. */
    @Column(nullable = false, unique = true, length = 5)
    private String code;

    @Column(nullable = false, length = 40)
    private String nom;

    public Langue(String code, String nom) {
        this.code = code;
        this.nom = nom;
    }
}

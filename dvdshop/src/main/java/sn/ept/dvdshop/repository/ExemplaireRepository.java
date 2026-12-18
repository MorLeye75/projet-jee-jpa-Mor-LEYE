package sn.ept.dvdshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.ept.dvdshop.model.*;

import java.util.List;
import java.util.Optional;

public interface ExemplaireRepository extends JpaRepository<Exemplaire, Long> {

    long countByBoutiqueIdAndStatut(Long boutiqueId, Enums.StatutExemplaire statut);

    List<Exemplaire> findByBoutiqueIdAndFilmIdAndStatut(Long boutiqueId, Long filmId, Enums.StatutExemplaire statut);
}

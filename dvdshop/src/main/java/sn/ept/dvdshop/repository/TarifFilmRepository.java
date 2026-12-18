package sn.ept.dvdshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sn.ept.dvdshop.model.TarifFilm;
import sn.ept.dvdshop.web.CatalogueItemDto;

import java.util.List;
import java.util.Optional;

public interface TarifFilmRepository extends JpaRepository<TarifFilm, Long> {

    Optional<TarifFilm> findByBoutiqueIdAndFilmId(Long boutiqueId, Long filmId);

    /**
     * Catalogue d'une boutique : prix propres à la boutique + nombre d'exemplaires disponibles.
     * Remplace la vue film_list et la fonction stockée inventory_in_stock de l'ancien modèle.
     */
    @Query("""
            select new sn.ept.dvdshop.web.CatalogueItemDto(
                f.id, f.titre, t.prixLocation, t.dureeLocationJours, t.prixVente, b.devise,
                (select count(e) from Exemplaire e
                  where e.film = f and e.boutique = b
                    and e.statut = sn.ept.dvdshop.model.Enums.StatutExemplaire.DISPONIBLE))
            from TarifFilm t join t.film f join t.boutique b
            where b.id = :boutiqueId
            order by f.titre
            """)
    List<CatalogueItemDto> catalogue(@Param("boutiqueId") Long boutiqueId);
}

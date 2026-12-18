package sn.ept.dvdshop.web;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import sn.ept.dvdshop.model.Boutique;
import sn.ept.dvdshop.repository.BoutiqueRepository;
import sn.ept.dvdshop.repository.TarifFilmRepository;

import java.util.List;

/**
 * API REST minimale destinée au front Angular (http://localhost:4200).
 * On renvoie des DTO (records) et jamais les entités, pour éviter les problèmes de
 * chargement paresseux (LAZY) et de références circulaires lors de la sérialisation JSON.
 */
@RestController
@RequestMapping("/api/boutiques")
@CrossOrigin(origins = "http://localhost:4200")
public class BoutiqueController {

    public record BoutiqueDto(Long id, String code, String nom, String ville, String devise) {
        static BoutiqueDto of(Boutique b) {
            String ville = b.getAdresse() != null && b.getAdresse().getVille() != null
                    ? b.getAdresse().getVille().getNom() : null;
            return new BoutiqueDto(b.getId(), b.getCode(), b.getNom(), ville, b.getDevise());
        }
    }

    private final BoutiqueRepository boutiques;
    private final TarifFilmRepository tarifs;

    public BoutiqueController(BoutiqueRepository boutiques, TarifFilmRepository tarifs) {
        this.boutiques = boutiques;
        this.tarifs = tarifs;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<BoutiqueDto> lister() {
        return boutiques.findAll().stream().map(BoutiqueDto::of).toList();
    }

    @GetMapping("/{id}/catalogue")
    public List<CatalogueItemDto> catalogue(@PathVariable Long id) {
        return tarifs.catalogue(id);
    }
}

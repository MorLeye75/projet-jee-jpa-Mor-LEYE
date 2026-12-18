package sn.ept.dvdshop.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import sn.ept.dvdshop.model.*;
import sn.ept.dvdshop.model.Enums.*;
import sn.ept.dvdshop.repository.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Jeu de données de démonstration inséré au premier démarrage (base vide) :
 * deux boutiques (Dakar et Thiès) qui partagent le catalogue mais ont leurs propres
 * prix, stocks, employés, locations et ventes.
 */
@Component
public class DonneesDemo implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DonneesDemo.class);

    private final PaysRepository pays;
    private final VilleRepository villes;
    private final BoutiqueRepository boutiques;
    private final EmployeRepository employes;
    private final ClientRepository clients;
    private final LangueRepository langues;
    private final CategorieRepository categories;
    private final ActeurRepository acteurs;
    private final FilmRepository films;
    private final TarifFilmRepository tarifs;
    private final ExemplaireRepository exemplaires;
    private final LocationRepository locations;
    private final VenteRepository ventes;
    private final PaiementRepository paiements;

    public DonneesDemo(PaysRepository pays, VilleRepository villes, BoutiqueRepository boutiques,
                       EmployeRepository employes, ClientRepository clients, LangueRepository langues,
                       CategorieRepository categories, ActeurRepository acteurs, FilmRepository films,
                       TarifFilmRepository tarifs, ExemplaireRepository exemplaires,
                       LocationRepository locations, VenteRepository ventes, PaiementRepository paiements) {
        this.pays = pays;
        this.villes = villes;
        this.boutiques = boutiques;
        this.employes = employes;
        this.clients = clients;
        this.langues = langues;
        this.categories = categories;
        this.acteurs = acteurs;
        this.films = films;
        this.tarifs = tarifs;
        this.exemplaires = exemplaires;
        this.locations = locations;
        this.ventes = ventes;
        this.paiements = paiements;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (boutiques.count() > 0) {
            log.info("Données déjà présentes : pas d'insertion de démonstration.");
            return;
        }

        // Référentiel géographique
        Pays senegal = pays.save(new Pays("Sénégal", "SN"));
        Ville dakar = villes.save(new Ville("Dakar", senegal));
        Ville thies = villes.save(new Ville("Thiès", senegal));

        // Deux boutiques
        Boutique bDakar = boutiques.save(new Boutique("DKR01", "DVD Shop Plateau",
                new Adresse("12 avenue Léopold Sédar Senghor", "Plateau", dakar), "+221338000001", "XOF"));
        Boutique bThies = boutiques.save(new Boutique("THS01", "DVD Shop Thiès",
                new Adresse("Route de Dakar", "Grand Standing", thies), "+221339510001", "XOF"));

        // Employés : un gérant et un vendeur par boutique
        Employe gDakar = employes.save(new Employe("Awa", "Ndiaye", "awa.ndiaye@dvdshop.sn", bDakar, Role.GERANT, "andiaye"));
        Employe vDakar = employes.save(new Employe("Moussa", "Diop", "moussa.diop@dvdshop.sn", bDakar, Role.VENDEUR, "mdiop"));
        employes.save(new Employe("Fatou", "Sarr", "fatou.sarr@dvdshop.sn", bThies, Role.GERANT, "fsarr"));
        Employe vThies = employes.save(new Employe("Ibrahima", "Fall", "ibrahima.fall@dvdshop.sn", bThies, Role.VENDEUR, "ifall"));

        // Clients communs à la chaîne
        Client c1 = clients.save(new Client("Aminata", "Ba", "aminata.ba@example.sn", "+221770000001", bDakar));
        Client c2 = clients.save(new Client("Cheikh", "Gueye", "cheikh.gueye@example.sn", "+221770000002", bThies));

        // Catalogue commun
        Langue fr = langues.save(new Langue("fr", "Français"));
        Langue en = langues.save(new Langue("en", "Anglais"));
        Categorie action = categories.save(new Categorie("Action"));
        Categorie drame = categories.save(new Categorie("Drame"));
        Categorie comedie = categories.save(new Categorie("Comédie"));
        Acteur a1 = acteurs.save(new Acteur("Omar", "Sy"));
        Acteur a2 = acteurs.save(new Acteur("Penelope", "Guiness"));

        Film f1 = new Film("Teranga Express", "Un vendeur de DVD restaure une base de données après un crash.",
                2026, 105, Classification.PG_13, fr);
        f1.getCategories().add(action);
        f1.getBonus().add(Bonus.BANDE_ANNONCE);
        f1.getBonus().add(Bonus.MAKING_OF);
        f1.ajouterActeur(a1);
        Film f2 = new Film("Academy Dinosaur", "A Epic Drama of a Feminist And a Mad Scientist.",
                2006, 86, Classification.PG, en);
        f2.setLangueOriginale(en);
        f2.getCategories().add(drame);
        f2.getBonus().add(Bonus.SCENES_COUPEES);
        f2.ajouterActeur(a2);
        Film f3 = new Film("Le Roi de Thiès", "Comédie familiale tournée au Sénégal.", 2024, 95, Classification.G, fr);
        f3.getCategories().add(comedie);
        f3.ajouterActeur(a1);
        films.save(f1);
        films.save(f2);
        films.save(f3);

        // Tarifs PROPRES à chaque boutique (impossible dans l'ancien modèle)
        tarifs.save(new TarifFilm(bDakar, f1, bd(1500), 3, bd(7500), bd(10000)));
        tarifs.save(new TarifFilm(bThies, f1, bd(1000), 5, bd(6000), bd(10000)));
        tarifs.save(new TarifFilm(bDakar, f2, bd(1000), 3, bd(5000), bd(8000)));
        tarifs.save(new TarifFilm(bThies, f2, bd(750), 4, null, bd(8000)));
        tarifs.save(new TarifFilm(bThies, f3, bd(1000), 3, bd(5500), bd(9000)));

        // Exemplaires physiques par boutique
        Exemplaire e1 = exemplaires.save(new Exemplaire(f1, bDakar, "DKR-000001"));
        exemplaires.save(new Exemplaire(f1, bDakar, "DKR-000002"));
        Exemplaire e3 = exemplaires.save(new Exemplaire(f2, bDakar, "DKR-000003"));
        Exemplaire e4 = exemplaires.save(new Exemplaire(f1, bThies, "THS-000001"));
        exemplaires.save(new Exemplaire(f2, bThies, "THS-000002"));
        exemplaires.save(new Exemplaire(f3, bThies, "THS-000003"));

        // Une location à Dakar, payée en Mobile Money
        LocalDateTime maintenant = LocalDateTime.now().withNano(0);
        e1.setStatut(StatutExemplaire.EN_LOCATION);
        Location loc = locations.save(new Location(e1, c1, vDakar, maintenant, 3, bd(1500)));
        paiements.save(Paiement.pourLocation(loc, ModePaiement.MOBILE_MONEY));

        // Le client inscrit à Thiès loue aussi à Thiès, puis achète un DVD à Dakar
        e4.setStatut(StatutExemplaire.EN_LOCATION);
        Location loc2 = locations.save(new Location(e4, c2, vThies, maintenant, 5, bd(1000)));
        paiements.save(Paiement.pourLocation(loc2, ModePaiement.ESPECES));

        Vente vente = new Vente(bDakar, c2, gDakar, maintenant);
        vente.ajouterLigne(e3, bd(5000));
        ventes.save(vente);
        paiements.save(Paiement.pourVente(vente, ModePaiement.CARTE));

        log.info("Données de démonstration insérées : {} boutiques, {} films, {} exemplaires.",
                boutiques.count(), films.count(), exemplaires.count());
    }

    private static BigDecimal bd(long montant) {
        return BigDecimal.valueOf(montant);
    }
}

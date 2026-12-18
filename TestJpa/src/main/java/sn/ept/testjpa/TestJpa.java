package sn.ept.testjpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.metamodel.EntityType;
import sn.ept.testjpa.entities.Film;

import java.util.Comparator;

/**
 * I-4) Vérifie que les entités générées sont correctement mappées :
 * pour chaque entité, on compte ses lignes en JPQL (une erreur de mapping ferait échouer la requête),
 * puis on lit le film inséré à la question I-2 en naviguant dans les relations.
 *
 * Lancement : mvn -q compile exec:java -Dexec.mainClass=sn.ept.testjpa.TestJpa
 */
public class TestJpa {

    // Réduit les logs Hibernate (java.util.logging) pour garder une sortie lisible
    private static final java.util.logging.Logger HIBERNATE_LOG = java.util.logging.Logger.getLogger("org.hibernate");
    static { HIBERNATE_LOG.setLevel(java.util.logging.Level.SEVERE); }

    public static void main(String[] args) {
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("dvdPU");
             EntityManager em = emf.createEntityManager()) {

            System.out.println();
            System.out.println("=== Nombre de lignes par entité ===");
            em.getMetamodel().getEntities().stream()
                    .sorted(Comparator.comparing(EntityType::getName))
                    .forEach(e -> {
                        Long n = em.createQuery("SELECT COUNT(x) FROM " + e.getName() + " x", Long.class)
                                   .getSingleResult();
                        System.out.printf("%-14s %6d%n", e.getName(), n);
                    });

            System.out.println();
            System.out.println("=== Film inséré en I-2 (navigation dans les relations) ===");
            Film f = em.createQuery("SELECT f FROM Film f WHERE f.title = :t", Film.class)
                       .setParameter("t", "TERANGA EXPRESS")
                       .getResultStream().findFirst().orElse(null);
            if (f == null) {
                System.out.println("Film TERANGA EXPRESS introuvable (exécuter sql/03_insert_film.sql)");
            } else {
                System.out.println("id=" + f.getFilmId() + ", titre=" + f.getTitle()
                        + ", langue=" + f.getLanguageByLanguageId().getName().trim()
                        + ", note=" + f.getRating()
                        + ", bonus=" + f.getSpecialFeatures());
            }
        }
    }
}

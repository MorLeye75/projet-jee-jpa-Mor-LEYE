package sn.ept.testjpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import sn.ept.testjpa.entities.Actor;

import java.util.List;

/**
 * I-5) Affiche la liste des acteurs de la table stock.actor via JPA.
 *
 * Lancement : mvn -q compile exec:java -Dexec.mainClass=sn.ept.testjpa.ListActeur
 */
public class ListActeur {

    // Réduit les logs Hibernate (java.util.logging) pour garder une sortie lisible
    private static final java.util.logging.Logger HIBERNATE_LOG = java.util.logging.Logger.getLogger("org.hibernate");
    static { HIBERNATE_LOG.setLevel(java.util.logging.Level.SEVERE); }

    public static void main(String[] args) {
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("dvdPU");
             EntityManager em = emf.createEntityManager()) {

            List<Actor> acteurs = em
                    .createQuery("SELECT a FROM Actor a ORDER BY a.actorId", Actor.class)
                    .getResultList();

            System.out.println();
            System.out.println("=== Liste des acteurs (stock.actor) ===");
            System.out.printf("%-5s %-15s %-15s%n", "ID", "PRENOM", "NOM");
            System.out.println("-".repeat(37));
            for (Actor a : acteurs) {
                System.out.printf("%-5d %-15s %-15s%n", a.getActorId(), a.getFirstName(), a.getLastName());
            }
            System.out.println("-".repeat(37));
            System.out.println("Total : " + acteurs.size() + " acteurs");
        }
    }
}

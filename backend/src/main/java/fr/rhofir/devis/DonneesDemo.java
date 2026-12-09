package fr.rhofir.devis;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Données fictives pour essayer l'application : mvn spring-boot:run -Dspring-boot.run.profiles=demo */
@Component
@Profile("demo")
public class DonneesDemo implements CommandLineRunner {

    private final ClientRepository clients;
    private final DocumentRepository documents;

    public DonneesDemo(ClientRepository clients, DocumentRepository documents) {
        this.clients = clients;
        this.documents = documents;
    }

    @Override
    public void run(String... args) {
        Client c1 = client("Boulangerie Exemple", "contact@exemple.test", "12 rue des Lilas, 75000 Ville");
        Client c2 = client("Atelier Démo SARL", "bonjour@demo.test", "5 avenue du Test, 69000 Ville");

        document(TypeDocument.DEVIS, Statut.ACCEPTE, c1,
                ligne("Création d'un site vitrine", "1", "1200", "20"),
                ligne("Rédaction des pages", "3", "80", "20"));
        document(TypeDocument.FACTURE, Statut.PAYE, c2,
                ligne("Maintenance mensuelle", "2", "150", "20"));
        document(TypeDocument.DEVIS, Statut.ENVOYE, c2,
                ligne("Application de gestion de stock", "5", "400", "20"));
    }

    private Client client(String nom, String email, String adresse) {
        Client c = new Client();
        c.setNom(nom);
        c.setEmail(email);
        c.setAdresse(adresse);
        return clients.save(c);
    }

    private Ligne ligne(String description, String quantite, String prix, String tva) {
        Ligne l = new Ligne();
        l.setDescription(description);
        l.setQuantite(new BigDecimal(quantite));
        l.setPrixUnitaireHt(new BigDecimal(prix));
        l.setTauxTva(new BigDecimal(tva));
        return l;
    }

    private void document(TypeDocument type, Statut statut, Client client, Ligne... lignes) {
        Document d = new Document();
        d.setType(type);
        d.setStatut(statut);
        d.setClient(client);
        d.setLignes(new java.util.ArrayList<>(List.of(lignes)));
        d = documents.save(d);
        d.setNumero(String.format("%s-%d-%04d", type.getPrefixe(), d.getDate().getYear(), d.getId()));
        documents.save(d);
    }
}

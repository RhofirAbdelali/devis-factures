package fr.rhofir.devis;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin
public class DocumentController {

    private final DocumentRepository documents;
    private final ClientRepository clients;
    private final PdfService pdfService;

    public DocumentController(DocumentRepository documents, ClientRepository clients, PdfService pdfService) {
        this.documents = documents;
        this.clients = clients;
        this.pdfService = pdfService;
    }

    @GetMapping
    public List<Document> lister() {
        return documents.findAllByOrderByIdDesc();
    }

    @GetMapping("/{id}")
    public Document lire(@PathVariable Long id) {
        return trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Document creer(@Valid @RequestBody DocumentRequest requete) {
        Client client = clients.findById(requete.getClientId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client introuvable"));
        Document doc = new Document();
        doc.setType(requete.getType());
        doc.setClient(client);
        doc.setLignes(new ArrayList<>(requete.getLignes()));
        return enregistrer(doc);
    }

    @PatchMapping("/{id}/statut")
    public Document changerStatut(@PathVariable Long id, @RequestBody Map<String, String> corps) {
        Document doc = trouver(id);
        Statut statut;
        try {
            statut = Statut.valueOf(corps.getOrDefault("statut", ""));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Statut inconnu");
        }
        if (doc.getType() == TypeDocument.DEVIS && statut == Statut.PAYE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un devis ne peut pas être payé");
        }
        if (doc.getType() == TypeDocument.FACTURE && (statut == Statut.ACCEPTE || statut == Statut.REFUSE)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Statut invalide pour une facture");
        }
        doc.setStatut(statut);
        return documents.save(doc);
    }

    @PostMapping("/{id}/facture")
    @ResponseStatus(HttpStatus.CREATED)
    public Document transformerEnFacture(@PathVariable Long id) {
        Document devis = trouver(id);
        if (devis.getType() != TypeDocument.DEVIS || devis.getStatut() != Statut.ACCEPTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Seul un devis accepté peut devenir une facture");
        }
        Document facture = new Document();
        facture.setType(TypeDocument.FACTURE);
        facture.setClient(devis.getClient());
        facture.setLignes(new ArrayList<>(devis.getLignes()));
        return enregistrer(facture);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable Long id) {
        Document doc = trouver(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + doc.getNumero() + ".pdf\"")
                .body(pdfService.generer(doc));
    }

    private Document trouver(Long id) {
        return documents.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document introuvable"));
    }

    private Document enregistrer(Document doc) {
        doc.setDate(LocalDate.now());
        doc = documents.save(doc);
        doc.setNumero(String.format("%s-%d-%04d", doc.getType().getPrefixe(), doc.getDate().getYear(), doc.getId()));
        return documents.save(doc);
    }
}

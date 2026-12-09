package fr.rhofir.devis;

import java.util.List;
import javax.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/clients")
@CrossOrigin
public class ClientController {

    private final ClientRepository clients;
    private final DocumentRepository documents;

    public ClientController(ClientRepository clients, DocumentRepository documents) {
        this.clients = clients;
        this.documents = documents;
    }

    @GetMapping
    public List<Client> lister() {
        return clients.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Client creer(@Valid @RequestBody Client client) {
        client.setId(null);
        return clients.save(client);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        if (!clients.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable");
        }
        boolean utilise = documents.findAll().stream().anyMatch(d -> d.getClient().getId().equals(id));
        if (utilise) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce client a des devis ou factures");
        }
        clients.deleteById(id);
    }
}

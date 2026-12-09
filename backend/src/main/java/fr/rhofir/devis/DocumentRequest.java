package fr.rhofir.devis;

import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

public class DocumentRequest {

    @NotNull(message = "Le type est obligatoire")
    private TypeDocument type;

    @NotNull(message = "Le client est obligatoire")
    private Long clientId;

    @NotEmpty(message = "Ajoutez au moins une ligne")
    @Valid
    private List<Ligne> lignes;

    public TypeDocument getType() { return type; }
    public void setType(TypeDocument type) { this.type = type; }
    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
    public List<Ligne> getLignes() { return lignes; }
    public void setLignes(List<Ligne> lignes) { this.lignes = lignes; }
}

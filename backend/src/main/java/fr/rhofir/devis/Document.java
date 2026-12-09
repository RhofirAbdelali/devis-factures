package fr.rhofir.devis;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.*;

@Entity
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TypeDocument type;

    private String numero;

    @Enumerated(EnumType.STRING)
    private Statut statut = Statut.BROUILLON;

    private LocalDate date = LocalDate.now();

    @ManyToOne(optional = false)
    private Client client;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<Ligne> lignes = new ArrayList<>();

    public BigDecimal getTotalHt() {
        return lignes.stream().map(Ligne::totalHt).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalTva() {
        return lignes.stream().map(Ligne::totalTva).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalTtc() {
        return getTotalHt().add(getTotalTva());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public TypeDocument getType() { return type; }
    public void setType(TypeDocument type) { this.type = type; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Statut getStatut() { return statut; }
    public void setStatut(Statut statut) { this.statut = statut; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public List<Ligne> getLignes() { return lignes; }
    public void setLignes(List<Ligne> lignes) { this.lignes = lignes; }
}

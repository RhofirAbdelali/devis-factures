package fr.rhofir.devis;

import java.math.BigDecimal;
import java.math.RoundingMode;
import javax.persistence.Embeddable;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Embeddable
public class Ligne {

    @NotBlank(message = "La description est obligatoire")
    private String description;

    @NotNull
    @DecimalMin(value = "0.01", message = "La quantité doit être positive")
    private BigDecimal quantite;

    @NotNull
    @DecimalMin(value = "0", message = "Le prix ne peut pas être négatif")
    private BigDecimal prixUnitaireHt;

    @NotNull
    @DecimalMin(value = "0", message = "Le taux de TVA ne peut pas être négatif")
    private BigDecimal tauxTva;

    public BigDecimal totalHt() {
        return quantite.multiply(prixUnitaireHt).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal totalTva() {
        return totalHt().multiply(tauxTva).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getQuantite() { return quantite; }
    public void setQuantite(BigDecimal quantite) { this.quantite = quantite; }
    public BigDecimal getPrixUnitaireHt() { return prixUnitaireHt; }
    public void setPrixUnitaireHt(BigDecimal prixUnitaireHt) { this.prixUnitaireHt = prixUnitaireHt; }
    public BigDecimal getTauxTva() { return tauxTva; }
    public void setTauxTva(BigDecimal tauxTva) { this.tauxTva = tauxTva; }
}

package fr.rhofir.devis;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class DocumentTest {

    private Ligne ligne(String quantite, String prix, String tva) {
        Ligne l = new Ligne();
        l.setDescription("Prestation");
        l.setQuantite(new BigDecimal(quantite));
        l.setPrixUnitaireHt(new BigDecimal(prix));
        l.setTauxTva(new BigDecimal(tva));
        return l;
    }

    @Test
    void calculeLesTotauxHtTvaEtTtc() {
        Document doc = new Document();
        doc.setLignes(List.of(ligne("2", "100", "20"), ligne("1", "50", "10")));

        assertEquals(new BigDecimal("250.00"), doc.getTotalHt());
        assertEquals(new BigDecimal("45.00"), doc.getTotalTva());
        assertEquals(new BigDecimal("295.00"), doc.getTotalTtc());
    }

    @Test
    void arrondiLesCentimes() {
        Document doc = new Document();
        doc.setLignes(List.of(ligne("3", "0.333", "20")));

        assertEquals(new BigDecimal("1.00"), doc.getTotalHt());
        assertEquals(new BigDecimal("0.20"), doc.getTotalTva());
        assertEquals(new BigDecimal("1.20"), doc.getTotalTtc());
    }
}

package fr.rhofir.devis;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.text.NumberFormat;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class PdfService {

    private final NumberFormat euro = NumberFormat.getCurrencyInstance(Locale.FRANCE);

    public byte[] generer(fr.rhofir.devis.Document doc) {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        Document pdf = new Document(PageSize.A4, 40, 40, 40, 40);
        try {
            PdfWriter.getInstance(pdf, sortie);
            pdf.open();
            Font titre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
            Font gras = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
            Font normal = FontFactory.getFont(FontFactory.HELVETICA, 11);

            String nomType = doc.getType() == TypeDocument.DEVIS ? "Devis" : "Facture";
            pdf.add(new Paragraph(nomType + " " + doc.getNumero(), titre));
            pdf.add(new Paragraph("Date : " + doc.getDate(), normal));
            pdf.add(new Paragraph("Client : " + doc.getClient().getNom(), normal));
            if (doc.getClient().getAdresse() != null) {
                pdf.add(new Paragraph(doc.getClient().getAdresse(), normal));
            }
            pdf.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(new float[] {5, 1.5f, 2, 1.5f, 2});
            table.setWidthPercentage(100);
            for (String entete : new String[] {"Description", "Qté", "PU HT", "TVA", "Total HT"}) {
                table.addCell(new PdfPCell(new Phrase(entete, gras)));
            }
            for (Ligne l : doc.getLignes()) {
                table.addCell(new Phrase(l.getDescription(), normal));
                table.addCell(new Phrase(l.getQuantite().stripTrailingZeros().toPlainString(), normal));
                table.addCell(new Phrase(euro.format(l.getPrixUnitaireHt()), normal));
                table.addCell(new Phrase(l.getTauxTva().stripTrailingZeros().toPlainString() + " %", normal));
                table.addCell(new Phrase(euro.format(l.totalHt()), normal));
            }
            pdf.add(table);

            pdf.add(new Paragraph(" "));
            pdf.add(droite("Total HT : " + euro.format(doc.getTotalHt()), normal));
            pdf.add(droite("TVA : " + euro.format(doc.getTotalTva()), normal));
            pdf.add(droite("Total TTC : " + euro.format(doc.getTotalTtc()), gras));
        } catch (DocumentException e) {
            throw new IllegalStateException("Erreur de génération du PDF", e);
        } finally {
            pdf.close();
        }
        return sortie.toByteArray();
    }

    private Paragraph droite(String texte, Font police) {
        Paragraph p = new Paragraph(texte, police);
        p.setAlignment(Element.ALIGN_RIGHT);
        return p;
    }
}

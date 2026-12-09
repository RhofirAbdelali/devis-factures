package fr.rhofir.devis;

public enum TypeDocument {
    DEVIS("DEV"),
    FACTURE("FAC");

    private final String prefixe;

    TypeDocument(String prefixe) {
        this.prefixe = prefixe;
    }

    public String getPrefixe() {
        return prefixe;
    }
}

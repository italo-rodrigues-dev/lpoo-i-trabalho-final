package locadora.modelo;

/** Modelos de vans. */
public enum ModeloVan {
    KOMBI("Kombi"), SPRINTER("Sprinter"), DUCATO("Ducato"), MASTER("Master");

    private final String nome;

    ModeloVan(String nome) {
        this.nome = nome;
    }

    @Override
    public String toString() {
        return nome;
    }
}

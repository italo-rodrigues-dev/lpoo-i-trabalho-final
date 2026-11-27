package locadora.modelo;

/** Modelos de automóveis. */
public enum ModeloAutomovel {
    GOL("Gol"), CELTA("Celta"), PALIO("Palio"), ONIX("Onix"), HB20("HB20"),
    CIVIC("Civic"), COROLLA("Corolla"), CLASSE_C("Classe C");

    private final String nome;

    ModeloAutomovel(String nome) {
        this.nome = nome;
    }

    @Override
    public String toString() {
        return nome;
    }
}

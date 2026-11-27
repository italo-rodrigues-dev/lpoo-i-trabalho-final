package locadora.modelo;

/** Estados possíveis no ciclo de vida de um veículo. */
public enum Estado {
    NOVO("Novo"), LOCADO("Locado"), DISPONIVEL("Disponível"), VENDIDO("Vendido");

    private final String nome;

    Estado(String nome) {
        this.nome = nome;
    }

    @Override
    public String toString() {
        return nome;
    }
}

package locadora.modelo;

/** Categoria do veículo. Define o preço da diária (junto com o tipo do veículo). */
public enum Categoria {
    POPULAR("Popular"), INTERMEDIARIO("Intermediário"), LUXO("Luxo");

    private final String nome;

    Categoria(String nome) {
        this.nome = nome;
    }

    @Override
    public String toString() {
        return nome;
    }
}

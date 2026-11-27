package locadora.modelo;

/** Marcas de veículos que a locadora trabalha. */
public enum Marca {
    VW("VW"), GM("GM"), FIAT("Fiat"), FORD("Ford"), HONDA("Honda"), MERCEDES("Mercedes"),
    TOYOTA("Toyota"), YAMAHA("Yamaha"), RENAULT("Renault"), HYUNDAI("Hyundai");

    private final String nome;

    Marca(String nome) {
        this.nome = nome;
    }

    @Override
    public String toString() {
        return nome;
    }
}

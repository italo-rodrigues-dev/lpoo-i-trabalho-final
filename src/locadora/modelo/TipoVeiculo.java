package locadora.modelo;

/**
 * Tipo de veículo. Usado nas telas (filtros e cadastro) para evitar espalhar
 * "instanceof" e "switch" pelo código da interface gráfica.
 */
public enum TipoVeiculo {
    AUTOMOVEL("Automóvel"), MOTOCICLETA("Motocicleta"), VAN("Van");

    private final String nome;

    TipoVeiculo(String nome) {
        this.nome = nome;
    }

    /** Valores do enum de modelos correspondente a este tipo (alimenta o ComboBox de Modelo). */
    public Object[] getModelos() {
        switch (this) {
            case AUTOMOVEL: return ModeloAutomovel.values();
            case MOTOCICLETA: return ModeloMotocicleta.values();
            default: return ModeloVan.values();
        }
    }

    /** Informa se o veículo é deste tipo. */
    public boolean isTipoDe(Veiculo v) {
        switch (this) {
            case AUTOMOVEL: return v instanceof Automovel;
            case MOTOCICLETA: return v instanceof Motocicleta;
            default: return v instanceof Van;
        }
    }

    /** Descobre o tipo de um veículo. */
    public static TipoVeiculo de(Veiculo v) {
        if (v instanceof Automovel) return AUTOMOVEL;
        if (v instanceof Motocicleta) return MOTOCICLETA;
        return VAN;
    }

    /** Nome do modelo de qualquer veículo (cada subclasse tem seu próprio enum de modelo). */
    public static String nomeDoModelo(Veiculo v) {
        if (v instanceof Automovel) return ((Automovel) v).getModelo().toString();
        if (v instanceof Motocicleta) return ((Motocicleta) v).getModelo().toString();
        return ((Van) v).getModelo().toString();
    }

    /** Fábrica: instancia a subclasse correta. O parâmetro modelo deve ser do enum deste tipo. */
    public Veiculo criar(Marca marca, Estado estado, Categoria categoria,
                         double valorDeCompra, String placa, int ano, Object modelo) {
        switch (this) {
            case AUTOMOVEL:
                return new Automovel(marca, estado, null, categoria, valorDeCompra, placa, ano, (ModeloAutomovel) modelo);
            case MOTOCICLETA:
                return new Motocicleta(marca, estado, null, categoria, valorDeCompra, placa, ano, (ModeloMotocicleta) modelo);
            default:
                return new Van(marca, estado, null, categoria, valorDeCompra, placa, ano, (ModeloVan) modelo);
        }
    }

    @Override
    public String toString() {
        return nome;
    }
}

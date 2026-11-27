package locadora.modelo;

public class Automovel extends Veiculo {

    private final ModeloAutomovel modelo;

    public Automovel(Marca marca, Estado estado, Locacao locacao, Categoria categoria,
                     double valorDeCompra, String placa, int ano, ModeloAutomovel modelo) {
        super(marca, estado, locacao, categoria, valorDeCompra, placa, ano);
        if (modelo == null) {
            throw new IllegalArgumentException("O modelo é obrigatório.");
        }
        this.modelo = modelo;
    }

    public ModeloAutomovel getModelo() { return modelo; }

    @Override
    public double getValorDiariaLocacao() {
        switch (getCategoria()) {
            case POPULAR: return 100.00;
            case INTERMEDIARIO: return 300.00;
            case LUXO: return 450.00;
            default: throw new IllegalStateException("Categoria inválida.");
        }
    }
}

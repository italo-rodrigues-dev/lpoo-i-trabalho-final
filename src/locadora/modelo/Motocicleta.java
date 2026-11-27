package locadora.modelo;

public class Motocicleta extends Veiculo {

    private final ModeloMotocicleta modelo;

    public Motocicleta(Marca marca, Estado estado, Locacao locacao, Categoria categoria,
                       double valorDeCompra, String placa, int ano, ModeloMotocicleta modelo) {
        super(marca, estado, locacao, categoria, valorDeCompra, placa, ano);
        if (modelo == null) {
            throw new IllegalArgumentException("O modelo é obrigatório.");
        }
        this.modelo = modelo;
    }

    public ModeloMotocicleta getModelo() { return modelo; }

    @Override
    public double getValorDiariaLocacao() {
        switch (getCategoria()) {
            case POPULAR: return 70.00;
            case INTERMEDIARIO: return 200.00;
            case LUXO: return 350.00;
            default: throw new IllegalStateException("Categoria inválida.");
        }
    }
}

package locadora.ui.tabela;

import locadora.modelo.TipoVeiculo;
import locadora.modelo.Veiculo;
import locadora.ui.Formatador;

/** Tabela de conferência da tela de cadastro: todos os veículos e seus estados. */
public class VeiculoEstoqueTableModel extends VeiculoTableModel {

    public VeiculoEstoqueTableModel() {
        super("Tipo", "Placa", "Marca", "Modelo", "Ano", "Categoria", "Estado");
    }

    @Override
    protected Object valorDaCelula(Veiculo v, int coluna) {
        switch (coluna) {
            case 0: return TipoVeiculo.de(v);
            case 1: return v.getPlaca();
            case 2: return v.getMarca();
            case 3: return TipoVeiculo.nomeDoModelo(v);
            case 4: return Formatador.ano(v.getAno());
            case 5: return v.getCategoria();
            default: return v.getEstado();
        }
    }
}

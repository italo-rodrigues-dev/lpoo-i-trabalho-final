package locadora.ui.tabela;

import locadora.modelo.TipoVeiculo;
import locadora.modelo.Veiculo;
import locadora.ui.Formatador;

/** Tabela da tela de venda: Placa, Marca, Modelo, Ano, Preço para venda. */
public class VeiculoVendaTableModel extends VeiculoTableModel {

    public VeiculoVendaTableModel() {
        super("Placa", "Marca", "Modelo", "Ano", "Preço para venda");
    }

    @Override
    protected Object valorDaCelula(Veiculo v, int coluna) {
        switch (coluna) {
            case 0: return v.getPlaca();
            case 1: return v.getMarca();
            case 2: return TipoVeiculo.nomeDoModelo(v);
            case 3: return Formatador.ano(v.getAno());
            default: return Formatador.moeda(v.getValorParaVenda());
        }
    }
}

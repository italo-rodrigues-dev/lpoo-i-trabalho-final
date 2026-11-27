package locadora.ui.tabela;

import locadora.modelo.Locacao;
import locadora.modelo.TipoVeiculo;
import locadora.modelo.Veiculo;
import locadora.ui.Formatador;

/** Tabela da tela de devolução (veículos locados). */
public class VeiculoLocadoTableModel extends VeiculoTableModel {

    public VeiculoLocadoTableModel() {
        super("Nome do Cliente", "Placa", "Marca", "Modelo", "Ano", "Data Locação",
              "Preço Diária", "Quantidade de dias locado", "Valor Locação");
    }

    @Override
    protected Object valorDaCelula(Veiculo v, int coluna) {
        Locacao l = v.getLocacao();
        switch (coluna) {
            case 0: return l.getCliente().getNome() + " " + l.getCliente().getSobrenome();
            case 1: return v.getPlaca();
            case 2: return v.getMarca();
            case 3: return TipoVeiculo.nomeDoModelo(v);
            case 4: return Formatador.ano(v.getAno());
            case 5: return Formatador.data(l.getData());
            case 6: return Formatador.moeda(v.getValorDiariaLocacao());
            case 7: return l.getDias();
            default: return Formatador.moeda(l.getValor());
        }
    }
}

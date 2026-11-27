package locadora.ui.tabela;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import locadora.modelo.Veiculo;

/**
 * Base das tabelas de veículos. Guarda a lista (tipo Veiculo: polimorfismo) e deixa
 * para as subclasses apenas o nome das colunas e o valor de cada célula.
 */
public abstract class VeiculoTableModel extends AbstractTableModel {

    private final String[] colunas;
    private List<Veiculo> veiculos = new ArrayList<Veiculo>();

    protected VeiculoTableModel(String... colunas) {
        this.colunas = colunas;
    }

    protected abstract Object valorDaCelula(Veiculo veiculo, int coluna);

    public void setVeiculos(List<Veiculo> veiculos) {
        this.veiculos = new ArrayList<Veiculo>(veiculos);
        fireTableDataChanged();
    }

    public Veiculo getVeiculo(int linha) {
        return veiculos.get(linha);
    }

    @Override
    public int getRowCount() { return veiculos.size(); }

    @Override
    public int getColumnCount() { return colunas.length; }

    @Override
    public String getColumnName(int coluna) { return colunas[coluna]; }

    @Override
    public Object getValueAt(int linha, int coluna) {
        return valorDaCelula(veiculos.get(linha), coluna);
    }
}

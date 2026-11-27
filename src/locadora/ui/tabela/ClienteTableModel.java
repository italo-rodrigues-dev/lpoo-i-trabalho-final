package locadora.ui.tabela;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import locadora.modelo.Cliente;

/** Modelo da tabela de clientes (AbstractTableModel). */
public class ClienteTableModel extends AbstractTableModel {

    private static final String[] COLUNAS = {"Nome", "Sobrenome", "RG", "CPF", "Endereço"};

    private List<Cliente> clientes = new ArrayList<Cliente>();

    public void setClientes(List<Cliente> clientes) {
        this.clientes = new ArrayList<Cliente>(clientes);
        fireTableDataChanged();
    }

    public Cliente getCliente(int linha) {
        return clientes.get(linha);
    }

    @Override
    public int getRowCount() { return clientes.size(); }

    @Override
    public int getColumnCount() { return COLUNAS.length; }

    @Override
    public String getColumnName(int coluna) { return COLUNAS[coluna]; }

    @Override
    public Object getValueAt(int linha, int coluna) {
        Cliente c = clientes.get(linha);
        switch (coluna) {
            case 0: return c.getNome();
            case 1: return c.getSobrenome();
            case 2: return c.getRg();
            case 3: return c.getCpf();
            default: return c.getEndereco();
        }
    }
}

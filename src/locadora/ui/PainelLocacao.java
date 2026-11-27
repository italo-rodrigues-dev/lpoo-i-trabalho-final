package locadora.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.text.ParseException;
import java.util.Calendar;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

import locadora.dados.Repositorio;
import locadora.modelo.Cliente;
import locadora.modelo.Estado;
import locadora.modelo.Veiculo;
import locadora.ui.tabela.VeiculoLocacaoTableModel;

/** Tela 3: locar veículos. Um cliente pode locar um veículo por vez. */
public class PainelLocacao extends JPanel implements Atualizavel {

    private final Repositorio repo = Repositorio.getInstancia();
    private final VeiculoLocacaoTableModel modeloTabela = new VeiculoLocacaoTableModel();
    private final JTable tabela = UiUtil.criarTabela(modeloTabela);

    private final JTextField txtBusca = new JTextField(20);
    private final JComboBox<Cliente> cmbClientes = new JComboBox<Cliente>();
    private final PainelFiltroVeiculos filtro = new PainelFiltroVeiculos(new Runnable() {
        @Override
        public void run() {
            atualizarVeiculos();
        }
    });
    private final JTextField txtDias = new JTextField(5);
    private final JFormattedTextField txtData = UiUtil.campoMascara("##/##/####");
    private final JButton btnLocar = new JButton("Locar");

    public PainelLocacao() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel painelCliente = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelCliente.setBorder(BorderFactory.createTitledBorder("Cliente (busque por nome, sobrenome ou CPF)"));
        painelCliente.add(new JLabel("Buscar:"));
        painelCliente.add(txtBusca);
        painelCliente.add(new JLabel("Cliente:"));
        cmbClientes.setPrototypeDisplayValue(new Cliente("XXXXXXXXXXXXXXXX", "XXXXXXXXXXXXXXXX", "", "000.000.000-00", ""));
        painelCliente.add(cmbClientes);

        JPanel norte = new JPanel(new GridLayout(2, 1));
        norte.add(painelCliente);
        norte.add(filtro);

        JPanel sul = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sul.setBorder(BorderFactory.createTitledBorder("Dados da locação"));
        sul.add(new JLabel("Dias:"));
        sul.add(txtDias);
        sul.add(new JLabel("Data da locação:"));
        sul.add(txtData);
        sul.add(btnLocar);

        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(sul, BorderLayout.SOUTH);

        UiUtil.aoAlterarTexto(txtBusca, new Runnable() {
            @Override
            public void run() {
                atualizarClientes();
            }
        });
        btnLocar.addActionListener(e -> locar());

        txtData.setText(Formatador.data(Calendar.getInstance()));
        atualizar();
    }

    @Override
    public void atualizar() {
        atualizarClientes();
        atualizarVeiculos();
    }

    private void atualizarClientes() {
        Object anterior = cmbClientes.getSelectedItem();
        List<Cliente> encontrados = repo.buscarClientes(txtBusca.getText());
        cmbClientes.setModel(new DefaultComboBoxModel<Cliente>(encontrados.toArray(new Cliente[0])));
        if (anterior != null && encontrados.contains(anterior)) {
            cmbClientes.setSelectedItem(anterior);
        }
    }

    private void atualizarVeiculos() {
        modeloTabela.setVeiculos(repo.listarVeiculos(Estado.DISPONIVEL, filtro.getTipo(), filtro.getMarca(), filtro.getCategoria()));
    }

    private void locar() {
        Cliente cliente = (Cliente) cmbClientes.getSelectedItem();
        if (cliente == null) {
            UiUtil.aviso(this, "Selecione um cliente.");
            return;
        }
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            UiUtil.aviso(this, "Selecione um veículo na tabela.");
            return;
        }
        int dias;
        try {
            dias = Integer.parseInt(txtDias.getText().trim());
        } catch (NumberFormatException ex) {
            UiUtil.aviso(this, "Informe o número de dias da locação (número inteiro).");
            return;
        }
        if (dias <= 0) {
            UiUtil.aviso(this, "O número de dias deve ser maior que zero.");
            return;
        }
        Calendar data;
        try {
            data = UiUtil.lerData(txtData.getText());
        } catch (ParseException ex) {
            UiUtil.aviso(this, "Data inválida. Use o formato dd/mm/aaaa.");
            return;
        }
        if (repo.clienteTemVeiculoLocado(cliente)) {
            UiUtil.aviso(this, "Este cliente já possui um veículo locado. Cada cliente pode locar um veículo por vez.");
            return;
        }
        Veiculo veiculo = modeloTabela.getVeiculo(linha);
        try {
            veiculo.locar(dias, data, cliente); // polimorfismo: a diária vem da subclasse
        } catch (IllegalStateException | IllegalArgumentException ex) {
            UiUtil.aviso(this, ex.getMessage());
            atualizarVeiculos();
            return;
        }
        atualizarVeiculos();
        txtDias.setText("");
        UiUtil.info(this, "Veículo " + veiculo.getPlaca() + " locado para " + cliente.getNome()
                + " por " + dias + " dia(s).\nValor total: " + Formatador.moeda(veiculo.getLocacao().getValor()));
    }

    // usados pelos testes
    JTextField getTxtBusca() { return txtBusca; }
    JComboBox<Cliente> getCmbClientes() { return cmbClientes; }
    PainelFiltroVeiculos getFiltro() { return filtro; }
    JTextField getTxtDias() { return txtDias; }
    JFormattedTextField getTxtData() { return txtData; }
    JButton getBtnLocar() { return btnLocar; }
    JTable getTabela() { return tabela; }
}

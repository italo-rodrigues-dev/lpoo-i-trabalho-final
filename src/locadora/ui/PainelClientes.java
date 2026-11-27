package locadora.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFormattedTextField;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

import locadora.dados.Repositorio;
import locadora.modelo.Cliente;
import locadora.ui.tabela.ClienteTableModel;

/** Tela 1: manter clientes (incluir, atualizar, excluir e listar). */
public class PainelClientes extends JPanel implements Atualizavel {

    private final Repositorio repo = Repositorio.getInstancia();
    private final ClienteTableModel modeloTabela = new ClienteTableModel();
    private final JTable tabela = UiUtil.criarTabela(modeloTabela);

    private final JTextField txtNome = new JTextField(20);
    private final JTextField txtSobrenome = new JTextField(20);
    private final JTextField txtRg = new JTextField(20);
    private final JFormattedTextField txtCpf = UiUtil.campoMascara("###.###.###-##");
    private final JTextField txtEndereco = new JTextField(30);

    private final JButton btnIncluir = new JButton("Incluir");
    private final JButton btnAtualizar = new JButton("Atualizar");
    private final JButton btnExcluir = new JButton("Excluir");
    private final JButton btnLimpar = new JButton("Limpar");

    public PainelClientes() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new java.awt.GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Dados do cliente"));
        UiUtil.adicionarLinha(form, 0, "Nome:", txtNome);
        UiUtil.adicionarLinha(form, 1, "Sobrenome:", txtSobrenome);
        UiUtil.adicionarLinha(form, 2, "RG:", txtRg);
        UiUtil.adicionarLinha(form, 3, "CPF:", txtCpf);
        UiUtil.adicionarLinha(form, 4, "Endereço:", txtEndereco);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnIncluir);
        botoes.add(btnAtualizar);
        botoes.add(btnExcluir);
        botoes.add(btnLimpar);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(form, BorderLayout.CENTER);
        norte.add(botoes, BorderLayout.SOUTH);

        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) {
                carregarFormulario(modeloTabela.getCliente(tabela.getSelectedRow()));
            }
        });
        btnIncluir.addActionListener(e -> incluir());
        btnAtualizar.addActionListener(e -> atualizarCliente());
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limpar());

        atualizar();
    }

    @Override
    public void atualizar() {
        modeloTabela.setClientes(repo.getClientes());
    }

    private void carregarFormulario(Cliente c) {
        txtNome.setText(c.getNome());
        txtSobrenome.setText(c.getSobrenome());
        txtRg.setText(c.getRg());
        txtCpf.setText(c.getCpf());
        txtEndereco.setText(c.getEndereco());
    }

    private void limpar() {
        tabela.clearSelection();
        txtNome.setText("");
        txtSobrenome.setText("");
        txtRg.setText("");
        txtCpf.setValue(null);
        txtEndereco.setText("");
        txtNome.requestFocusInWindow();
    }

    /** Lê e valida o formulário. Retorna {nome, sobrenome, rg, cpf, endereco}. */
    private String[] lerFormulario() {
        String nome = txtNome.getText().trim();
        String sobrenome = txtSobrenome.getText().trim();
        String rg = txtRg.getText().trim();
        String cpf = txtCpf.getText().trim();
        String endereco = txtEndereco.getText().trim();
        if (nome.isEmpty() || sobrenome.isEmpty() || rg.isEmpty() || endereco.isEmpty()) {
            throw new IllegalArgumentException("Preencha nome, sobrenome, RG e endereço.");
        }
        if (!cpf.matches("\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}")) {
            throw new IllegalArgumentException("Informe o CPF completo (000.000.000-00).");
        }
        return new String[] {nome, sobrenome, rg, cpf, endereco};
    }

    private void incluir() {
        try {
            String[] d = lerFormulario();
            repo.adicionarCliente(new Cliente(d[0], d[1], d[2], d[3], d[4]));
            atualizar();
            limpar();
        } catch (IllegalArgumentException ex) {
            UiUtil.aviso(this, ex.getMessage());
        }
    }

    private void atualizarCliente() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            UiUtil.aviso(this, "Selecione um cliente na tabela para atualizar.");
            return;
        }
        try {
            String[] d = lerFormulario();
            Cliente c = modeloTabela.getCliente(linha);
            if (repo.existeCpf(d[3], c)) {
                throw new IllegalArgumentException("Já existe outro cliente com este CPF.");
            }
            c.setNome(d[0]);
            c.setSobrenome(d[1]);
            c.setRg(d[2]);
            c.setCpf(d[3]);
            c.setEndereco(d[4]);
            atualizar();
            limpar();
        } catch (IllegalArgumentException ex) {
            UiUtil.aviso(this, ex.getMessage());
        }
    }

    private void excluir() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            UiUtil.aviso(this, "Selecione um cliente na tabela para excluir.");
            return;
        }
        Cliente c = modeloTabela.getCliente(linha);
        if (!UiUtil.confirmar(this, "Excluir o cliente " + c.getNome() + " " + c.getSobrenome() + "?")) {
            return;
        }
        try {
            repo.removerCliente(c);
            atualizar();
            limpar();
        } catch (IllegalStateException ex) {
            // cliente com veículo locado: o sistema informa que não pode ser excluído
            UiUtil.aviso(this, ex.getMessage());
        }
    }

    // usados pelos testes
    JTextField getTxtNome() { return txtNome; }
    JTextField getTxtSobrenome() { return txtSobrenome; }
    JTextField getTxtRg() { return txtRg; }
    JFormattedTextField getTxtCpf() { return txtCpf; }
    JTextField getTxtEndereco() { return txtEndereco; }
    JButton getBtnIncluir() { return btnIncluir; }
    JButton getBtnAtualizar() { return btnAtualizar; }
    JButton getBtnExcluir() { return btnExcluir; }
    JTable getTabela() { return tabela; }
}

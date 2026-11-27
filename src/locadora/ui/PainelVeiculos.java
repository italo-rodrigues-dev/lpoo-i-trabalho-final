package locadora.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Calendar;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import locadora.dados.Repositorio;
import locadora.modelo.Categoria;
import locadora.modelo.Estado;
import locadora.modelo.Marca;
import locadora.modelo.TipoVeiculo;
import locadora.modelo.Veiculo;
import locadora.ui.tabela.VeiculoEstoqueTableModel;

/** Tela 2: incluir veículos comprados. */
public class PainelVeiculos extends JPanel implements Atualizavel {

    private final Repositorio repo = Repositorio.getInstancia();
    private final VeiculoEstoqueTableModel modeloTabela = new VeiculoEstoqueTableModel();
    private final JTable tabela = UiUtil.criarTabela(modeloTabela);

    private final JComboBox<TipoVeiculo> cmbTipo = new JComboBox<TipoVeiculo>(TipoVeiculo.values());
    private final JComboBox<Marca> cmbMarca = new JComboBox<Marca>(Marca.values());
    private final JComboBox<Estado> cmbEstado = new JComboBox<Estado>(Estado.values());
    private final JComboBox<Categoria> cmbCategoria = new JComboBox<Categoria>(Categoria.values());
    private final JComboBox<Object> cmbModelo = new JComboBox<Object>();
    private final CampoMonetario txtValor = new CampoMonetario(12);
    private final JFormattedTextField txtPlaca = UiUtil.campoMascara("UUU-####");
    private final JFormattedTextField txtAno = UiUtil.campoMascara("####");
    private final JButton btnIncluir = new JButton("Incluir veículo");

    public PainelVeiculos() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        cmbEstado.setSelectedItem(Estado.DISPONIVEL);
        trocarModelos();

        JPanel form = new JPanel(new java.awt.GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Novo veículo"));
        UiUtil.adicionarLinha(form, 0, "Tipo:", cmbTipo);
        UiUtil.adicionarLinha(form, 1, "Marca:", cmbMarca);
        UiUtil.adicionarLinha(form, 2, "Modelo:", cmbModelo);
        UiUtil.adicionarLinha(form, 3, "Categoria:", cmbCategoria);
        UiUtil.adicionarLinha(form, 4, "Estado:", cmbEstado);
        UiUtil.adicionarLinha(form, 5, "Valor de compra:", txtValor);
        UiUtil.adicionarLinha(form, 6, "Placa:", txtPlaca);
        UiUtil.adicionarLinha(form, 7, "Ano:", txtAno);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnIncluir);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(form, BorderLayout.CENTER);
        norte.add(botoes, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBorder(BorderFactory.createTitledBorder("Veículos cadastrados"));
        centro.add(new JScrollPane(tabela), BorderLayout.CENTER);

        add(norte, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);

        // O combo de modelos depende do tipo escolhido
        cmbTipo.addActionListener(e -> trocarModelos());
        btnIncluir.addActionListener(e -> incluir());

        atualizar();
    }

    @Override
    public void atualizar() {
        modeloTabela.setVeiculos(repo.getVeiculos());
    }

    private void trocarModelos() {
        TipoVeiculo tipo = (TipoVeiculo) cmbTipo.getSelectedItem();
        cmbModelo.setModel(new DefaultComboBoxModel<Object>(tipo.getModelos()));
    }

    private void incluir() {
        try {
            String placa = txtPlaca.getText().trim();
            if (!placa.matches("[A-Z]{3}-\\d{4}")) {
                throw new IllegalArgumentException("Informe a placa completa (XXX-0000).");
            }
            String textoAno = txtAno.getText().trim();
            if (!textoAno.matches("\\d{4}")) {
                throw new IllegalArgumentException("Informe o ano com 4 dígitos.");
            }
            double valor = txtValor.getValor();
            if (valor <= 0) {
                throw new IllegalArgumentException("Informe o valor de compra.");
            }
            TipoVeiculo tipo = (TipoVeiculo) cmbTipo.getSelectedItem();
            Veiculo v = tipo.criar((Marca) cmbMarca.getSelectedItem(), (Estado) cmbEstado.getSelectedItem(),
                    (Categoria) cmbCategoria.getSelectedItem(), valor, placa, Integer.parseInt(textoAno),
                    cmbModelo.getSelectedItem());
            repo.adicionarVeiculo(v);
            atualizar();
            limpar();
            UiUtil.info(this, "Veículo " + v.getPlaca() + " incluído com sucesso.");
        } catch (IllegalArgumentException ex) {
            UiUtil.aviso(this, ex.getMessage());
        }
    }

    private void limpar() {
        txtValor.setValor(0);
        txtPlaca.setValue(null);
        txtAno.setValue(null);
        cmbEstado.setSelectedItem(Estado.DISPONIVEL);
    }

    // usados pelos testes
    JComboBox<TipoVeiculo> getCmbTipo() { return cmbTipo; }
    JComboBox<Marca> getCmbMarca() { return cmbMarca; }
    JComboBox<Object> getCmbModelo() { return cmbModelo; }
    JComboBox<Categoria> getCmbCategoria() { return cmbCategoria; }
    JComboBox<Estado> getCmbEstado() { return cmbEstado; }
    CampoMonetario getTxtValor() { return txtValor; }
    JFormattedTextField getTxtPlaca() { return txtPlaca; }
    JFormattedTextField getTxtAno() { return txtAno; }
    JButton getBtnIncluir() { return btnIncluir; }
    JTable getTabela() { return tabela; }
}

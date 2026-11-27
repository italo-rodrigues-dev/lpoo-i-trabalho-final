package locadora.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import locadora.dados.Repositorio;
import locadora.modelo.Estado;
import locadora.modelo.Veiculo;
import locadora.ui.tabela.VeiculoLocadoTableModel;

/** Tela 4: devolver veículos locados. */
public class PainelDevolucao extends JPanel implements Atualizavel {

    private final Repositorio repo = Repositorio.getInstancia();
    private final VeiculoLocadoTableModel modeloTabela = new VeiculoLocadoTableModel();
    private final JTable tabela = UiUtil.criarTabela(modeloTabela);
    private final JButton btnDevolver = new JButton("Devolver veículo");

    public PainelDevolucao() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBorder(BorderFactory.createTitledBorder("Veículos locados"));
        centro.add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel sul = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sul.add(btnDevolver);

        add(centro, BorderLayout.CENTER);
        add(sul, BorderLayout.SOUTH);

        btnDevolver.addActionListener(e -> devolver());
        atualizar();
    }

    @Override
    public void atualizar() {
        modeloTabela.setVeiculos(repo.listarVeiculos(Estado.LOCADO, null, null, null));
    }

    private void devolver() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            UiUtil.aviso(this, "Selecione um veículo locado na tabela.");
            return;
        }
        Veiculo v = modeloTabela.getVeiculo(linha);
        try {
            v.devolver(); // locacao = null e estado = DISPONIVEL
        } catch (IllegalStateException ex) {
            UiUtil.aviso(this, ex.getMessage());
        }
        atualizar();
    }

    // usados pelos testes
    JButton getBtnDevolver() { return btnDevolver; }
    JTable getTabela() { return tabela; }
}

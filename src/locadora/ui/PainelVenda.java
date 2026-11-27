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
import locadora.ui.tabela.VeiculoVendaTableModel;

/** Tela 5: vender veículos disponíveis. */
public class PainelVenda extends JPanel implements Atualizavel {

    private final Repositorio repo = Repositorio.getInstancia();
    private final VeiculoVendaTableModel modeloTabela = new VeiculoVendaTableModel();
    private final JTable tabela = UiUtil.criarTabela(modeloTabela);
    private final PainelFiltroVeiculos filtro = new PainelFiltroVeiculos(new Runnable() {
        @Override
        public void run() {
            atualizar();
        }
    });
    private final JButton btnVender = new JButton("Vender");

    public PainelVenda() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel sul = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sul.add(btnVender);

        add(filtro, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(sul, BorderLayout.SOUTH);

        btnVender.addActionListener(e -> vender());
        atualizar();
    }

    @Override
    public void atualizar() {
        modeloTabela.setVeiculos(repo.listarVeiculos(Estado.DISPONIVEL, filtro.getTipo(), filtro.getMarca(), filtro.getCategoria()));
    }

    private void vender() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            UiUtil.aviso(this, "Selecione um veículo na tabela.");
            return;
        }
        Veiculo v = modeloTabela.getVeiculo(linha);
        String preco = Formatador.moeda(v.getValorParaVenda());
        if (!UiUtil.confirmar(this, "Vender o veículo " + v.getPlaca() + " por " + preco + "?")) {
            return;
        }
        try {
            v.vender();
        } catch (IllegalStateException ex) {
            UiUtil.aviso(this, ex.getMessage());
        }
        atualizar();
    }

    // usados pelos testes
    PainelFiltroVeiculos getFiltro() { return filtro; }
    JButton getBtnVender() { return btnVender; }
    JTable getTabela() { return tabela; }
}

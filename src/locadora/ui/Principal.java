package locadora.ui;

import java.awt.Component;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import locadora.dados.Repositorio;

/** Janela principal do sistema da locadora. Cada funcionalidade é uma aba. */
public class Principal extends JFrame {

    private final JTabbedPane abas = new JTabbedPane();

    public Principal() {
        super("Locadora de Veículos");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        abas.addTab("Clientes", new PainelClientes());
        abas.addTab("Incluir veículo", new PainelVeiculos());
        abas.addTab("Locar", new PainelLocacao());
        abas.addTab("Devolver", new PainelDevolucao());
        abas.addTab("Vender", new PainelVenda());
        // sempre que o usuário troca de aba, os dados da aba são recarregados
        abas.addChangeListener(e -> atualizarAbaSelecionada());
        add(abas);

        JMenuBar barra = new JMenuBar();
        JMenu menuArquivo = new JMenu("Arquivo");
        JMenuItem itemExemplo = new JMenuItem("Carregar dados de exemplo");
        itemExemplo.addActionListener(e -> {
            Repositorio.getInstancia().carregarDadosExemplo();
            atualizarAbaSelecionada();
            UiUtil.info(this, "Clientes e veículos de exemplo carregados.");
        });
        JMenuItem itemSair = new JMenuItem("Sair");
        itemSair.addActionListener(e -> dispose());
        menuArquivo.add(itemExemplo);
        menuArquivo.addSeparator();
        menuArquivo.add(itemSair);
        barra.add(menuArquivo);
        setJMenuBar(barra);

        setSize(1000, 650);
        setLocationRelativeTo(null);
    }

    private void atualizarAbaSelecionada() {
        Component c = abas.getSelectedComponent();
        if (c instanceof Atualizavel) {
            ((Atualizavel) c).atualizar();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ex) {
                    // segue com o visual padrão
                }
                new Principal().setVisible(true);
            }
        });
    }
}

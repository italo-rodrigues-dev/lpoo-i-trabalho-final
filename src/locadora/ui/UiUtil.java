package locadora.ui;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.text.MaskFormatter;
import javax.swing.text.JTextComponent;

/** Métodos auxiliares para montar as telas. */
public final class UiUtil {

    /**
     * Usado apenas pelos testes automatizados, que rodam sem interface gráfica:
     * quando true, mensagens não abrem diálogos e confirmações respondem "sim".
     */
    public static boolean modoTeste = false;
    public static String ultimaMensagem = null;

    private UiUtil() {
    }

    // ---------------------------------------------------------------- mensagens

    public static void info(Component pai, String mensagem) {
        mostrar(pai, mensagem, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void aviso(Component pai, String mensagem) {
        mostrar(pai, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirmar(Component pai, String mensagem) {
        if (modoTeste) {
            ultimaMensagem = mensagem;
            return true;
        }
        return JOptionPane.showConfirmDialog(pai, mensagem, "Confirmação", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private static void mostrar(Component pai, String mensagem, String titulo, int tipo) {
        if (modoTeste) {
            ultimaMensagem = mensagem;
            return;
        }
        JOptionPane.showMessageDialog(pai, mensagem, titulo, tipo);
    }

    // ---------------------------------------------------------------- componentes

    /** Adiciona "rótulo + campo" em uma linha de um painel com GridBagLayout. */
    public static void adicionarLinha(JPanel painel, int linha, String rotulo, JComponent campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 5, 3, 5);
        c.gridy = linha;
        c.gridx = 0;
        c.anchor = GridBagConstraints.EAST;
        painel.add(new JLabel(rotulo), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        painel.add(campo, c);
    }

    public static JTable criarTabela(TableModel modelo) {
        JTable tabela = new JTable(modelo);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(22);
        tabela.getTableHeader().setReorderingAllowed(false);
        return tabela;
    }

    /** ComboBox cujo primeiro item é "Todos"/"Todas" (significa sem filtro). */
    public static JComboBox<Object> comboComTodos(String rotuloTodos, Object[] valores) {
        JComboBox<Object> combo = new JComboBox<Object>();
        combo.addItem(rotuloTodos);
        for (Object v : valores) {
            combo.addItem(v);
        }
        return combo;
    }

    /** Item escolhido em um combo criado por comboComTodos, ou null se for "Todos". */
    public static Object selecionado(JComboBox<Object> combo) {
        return combo.getSelectedIndex() <= 0 ? null : combo.getSelectedItem();
    }

    /** Campo com máscara. Em máscaras, # = dígito e U = letra maiúscula. */
    public static JFormattedTextField campoMascara(String mascara) {
        try {
            MaskFormatter formatador = new MaskFormatter(mascara);
            formatador.setPlaceholderCharacter('_');
            return new JFormattedTextField(formatador);
        } catch (ParseException e) {
            throw new IllegalArgumentException("Máscara inválida: " + mascara, e);
        }
    }

    /** Executa a ação sempre que o texto do componente mudar. */
    public static void aoAlterarTexto(JTextComponent campo, final Runnable acao) {
        campo.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { acao.run(); }

            @Override
            public void removeUpdate(DocumentEvent e) { acao.run(); }

            @Override
            public void changedUpdate(DocumentEvent e) { acao.run(); }
        });
    }

    // ---------------------------------------------------------------- datas

    /** Converte "dd/MM/aaaa" em Calendar. Lança ParseException se a data não existir. */
    public static Calendar lerData(String texto) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        sdf.setLenient(false);
        Date d = sdf.parse(texto);
        Calendar c = Calendar.getInstance();
        c.setTime(d);
        return c;
    }
}

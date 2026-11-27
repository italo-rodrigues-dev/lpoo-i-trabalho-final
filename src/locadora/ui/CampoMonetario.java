package locadora.ui;

import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.text.AbstractDocument;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/**
 * Campo de texto com máscara monetária. O usuário digita apenas números e o campo
 * formata sozinho: digitar 1 2 3 4 5 resulta em "R$123,45".
 */
public class CampoMonetario extends JTextField {

    private static final int MAX_DIGITOS = 10;

    public CampoMonetario(int colunas) {
        super(colunas);
        setHorizontalAlignment(SwingConstants.RIGHT);
        ((AbstractDocument) getDocument()).setDocumentFilter(new FiltroMonetario());
        setValor(0);
    }

    /** Valor numérico digitado (em reais). */
    public double getValor() {
        String digitos = getText().replaceAll("\\D", "");
        return digitos.isEmpty() ? 0 : Long.parseLong(digitos) / 100.0;
    }

    public void setValor(double valor) {
        setText(Formatador.moeda(valor));
    }

    private class FiltroMonetario extends DocumentFilter {

        @Override
        public void insertString(FilterBypass fb, int offset, String texto, javax.swing.text.AttributeSet attr)
                throws BadLocationException {
            replace(fb, offset, 0, texto, attr);
        }

        @Override
        public void remove(FilterBypass fb, int offset, int tamanho) throws BadLocationException {
            replace(fb, offset, tamanho, "", null);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int tamanho, String texto, javax.swing.text.AttributeSet attr)
                throws BadLocationException {
            StringBuilder sb = new StringBuilder(fb.getDocument().getText(0, fb.getDocument().getLength()));
            sb.replace(offset, offset + tamanho, texto == null ? "" : texto);
            String digitos = sb.toString().replaceAll("\\D", "");
            if (digitos.length() > MAX_DIGITOS) {
                return; // ignora o que ultrapassa o limite
            }
            long centavos = digitos.isEmpty() ? 0 : Long.parseLong(digitos);
            String formatado = Formatador.moeda(centavos / 100.0);
            fb.replace(0, fb.getDocument().getLength(), formatado, null);
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    setCaretPosition(getDocument().getLength());
                }
            });
        }
    }
}

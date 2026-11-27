package locadora.ui;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/** Formatação de valores exibidos nas telas. */
public final class Formatador {

    private Formatador() {
    }

    /** Ex.: 1234.5 vira "R$1.234,50". */
    public static String moeda(double valor) {
        DecimalFormat df = new DecimalFormat("'R$'#,##0.00", new DecimalFormatSymbols(Locale.forLanguageTag("pt-BR")));
        return df.format(valor);
    }

    /** Ano sempre com 4 dígitos. */
    public static String ano(int ano) {
        return String.format("%04d", ano);
    }

    /** dd/MM/aaaa */
    public static String data(Calendar data) {
        return new SimpleDateFormat("dd/MM/yyyy").format(data.getTime());
    }
}

package locadora.modelo;

import java.util.Calendar;

/** Locação de um veículo por um cliente. */
public class Locacao {

    private final int dias;
    private final double valor;
    private final Calendar data;
    private final Cliente cliente;

    public Locacao(int dias, double valor, Calendar data, Cliente cliente) {
        this.dias = dias;
        this.valor = valor;
        this.data = (Calendar) data.clone(); // cópia defensiva
        this.cliente = cliente;
    }

    /** Número de dias da locação (necessário para a tela de devolução). */
    public int getDias() { return dias; }

    public double getValor() { return valor; }

    public Calendar getData() { return (Calendar) data.clone(); }

    public Cliente getCliente() { return cliente; }
}

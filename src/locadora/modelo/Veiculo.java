package locadora.modelo;

import java.util.Calendar;
import java.util.regex.Pattern;

/**
 * Classe abstrata que representa qualquer veículo da locadora.
 * Implementa a interface VeiculoI e deixa getValorDiariaLocacao() para as subclasses,
 * pois o preço da diária depende do tipo do veículo (automóvel, moto ou van).
 */
public abstract class Veiculo implements VeiculoI {

    private static final Pattern PADRAO_PLACA = Pattern.compile("[A-Z]{3}-[0-9]{4}");

    private final Marca marca;
    private Estado estado;
    private Locacao locacao;
    private final Categoria categoria;
    private final double valorDeCompra;
    private final String placa;
    private final int ano;

    public Veiculo(Marca marca, Estado estado, Locacao locacao, Categoria categoria,
                   double valorDeCompra, String placa, int ano) {
        if (marca == null || estado == null || categoria == null) {
            throw new IllegalArgumentException("Marca, estado e categoria são obrigatórios.");
        }
        if (valorDeCompra <= 0) {
            throw new IllegalArgumentException("O valor de compra deve ser maior que zero.");
        }
        if (placa == null || !PADRAO_PLACA.matcher(placa.toUpperCase()).matches()) {
            throw new IllegalArgumentException("Placa inválida. Use o formato XXX-0000.");
        }
        int anoAtual = Calendar.getInstance().get(Calendar.YEAR);
        if (ano < 1900 || ano > anoAtual + 1) {
            throw new IllegalArgumentException("Ano inválido: " + ano + ".");
        }
        if ((estado == Estado.LOCADO) != (locacao != null)) {
            throw new IllegalArgumentException("A locação só existe quando o estado é LOCADO.");
        }
        this.marca = marca;
        this.estado = estado;
        this.locacao = locacao;
        this.categoria = categoria;
        this.valorDeCompra = valorDeCompra;
        this.placa = placa.toUpperCase();
        this.ano = ano;
    }

    @Override
    public void locar(int dias, Calendar data, Cliente cliente) {
        if (estado != Estado.DISPONIVEL) {
            throw new IllegalStateException("Só é possível locar um veículo DISPONÍVEL (estado atual: " + estado + ").");
        }
        if (dias <= 0) {
            throw new IllegalArgumentException("O número de dias deve ser maior que zero.");
        }
        if (data == null || cliente == null) {
            throw new IllegalArgumentException("Data e cliente são obrigatórios.");
        }
        double valor = dias * getValorDiariaLocacao(); // polimorfismo: cada subclasse tem sua diária
        this.locacao = new Locacao(dias, valor, data, cliente);
        this.estado = Estado.LOCADO;
    }

    @Override
    public void vender() {
        if (estado == Estado.LOCADO) {
            throw new IllegalStateException("Veículo locado não pode ser vendido.");
        }
        if (estado == Estado.VENDIDO) {
            throw new IllegalStateException("Veículo já foi vendido.");
        }
        this.estado = Estado.VENDIDO;
    }

    @Override
    public void devolver() {
        if (estado != Estado.LOCADO) {
            throw new IllegalStateException("Só é possível devolver um veículo LOCADO.");
        }
        this.locacao = null;
        this.estado = Estado.DISPONIVEL;
    }

    @Override
    public Estado getEstado() { return estado; }

    @Override
    public Marca getMarca() { return marca; }

    @Override
    public Categoria getCategoria() { return categoria; }

    @Override
    public Locacao getLocacao() { return locacao; }

    @Override
    public String getPlaca() { return placa; }

    @Override
    public int getAno() { return ano; }

    @Override
    public double getValorParaVenda() {
        int idade = Math.max(0, Calendar.getInstance().get(Calendar.YEAR) - ano);
        double valor = valorDeCompra - idade * 0.15 * valorDeCompra;
        double minimo = valorDeCompra * 0.1;
        if (valor < minimo) { // cobre também o caso de valor negativo
            valor = minimo;
        }
        return valor;
    }

    @Override
    public abstract double getValorDiariaLocacao();
}

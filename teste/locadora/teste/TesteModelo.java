package locadora.teste;

import java.util.Calendar;

import locadora.dados.Repositorio;
import locadora.modelo.*;

/**
 * Testes de console das regras de negócio (sem interface gráfica).
 * Executar: java -cp bin locadora.teste.TesteModelo
 */
public class TesteModelo {

    private static int falhas = 0;
    private static int total = 0;

    private static void confere(String descricao, boolean condicao) {
        total++;
        if (!condicao) falhas++;
        System.out.println((condicao ? "[OK]    " : "[FALHA] ") + descricao);
    }

    private static boolean lanca(Class<? extends Exception> tipo, Runnable r) {
        try {
            r.run();
            return false;
        } catch (Exception e) {
            return tipo.isInstance(e);
        }
    }

    public static void main(String[] args) {
        int anoAtual = Calendar.getInstance().get(Calendar.YEAR);
        Cliente ana = new Cliente("Ana", "Souza", "1", "529.982.247-25", "Rua A");

        // ---- diárias (tabelas do enunciado)
        double[][] esperado = {{100, 300, 450}, {70, 200, 350}, {200, 400, 600}};
        Categoria[] cats = Categoria.values();
        for (int i = 0; i < 3; i++) {
            Veiculo a = new Automovel(Marca.VW, Estado.DISPONIVEL, null, cats[i], 50000, "AAA-0001", anoAtual, ModeloAutomovel.GOL);
            Veiculo m = new Motocicleta(Marca.HONDA, Estado.DISPONIVEL, null, cats[i], 50000, "AAA-0002", anoAtual, ModeloMotocicleta.CG_125);
            Veiculo v = new Van(Marca.VW, Estado.DISPONIVEL, null, cats[i], 50000, "AAA-0003", anoAtual, ModeloVan.KOMBI);
            confere("Diária automóvel " + cats[i] + " = " + esperado[0][i], a.getValorDiariaLocacao() == esperado[0][i]);
            confere("Diária moto " + cats[i] + " = " + esperado[1][i], m.getValorDiariaLocacao() == esperado[1][i]);
            confere("Diária van " + cats[i] + " = " + esperado[2][i], v.getValorDiariaLocacao() == esperado[2][i]);
        }

        // ---- valor para venda
        Veiculo novo = new Automovel(Marca.VW, Estado.DISPONIVEL, null, Categoria.POPULAR, 100000, "BBB-0001", anoAtual, ModeloAutomovel.GOL);
        confere("Venda: veículo do ano = valor de compra", Math.abs(novo.getValorParaVenda() - 100000) < 0.01);
        Veiculo dois = new Automovel(Marca.VW, Estado.DISPONIVEL, null, Categoria.POPULAR, 100000, "BBB-0002", anoAtual - 2, ModeloAutomovel.GOL);
        confere("Venda: 2 anos = 70% do valor", Math.abs(dois.getValorParaVenda() - 70000) < 0.01);
        Veiculo velho = new Automovel(Marca.VW, Estado.DISPONIVEL, null, Categoria.POPULAR, 100000, "BBB-0003", anoAtual - 10, ModeloAutomovel.GOL);
        confere("Venda: resultado negativo vira 10% do valor", Math.abs(velho.getValorParaVenda() - 10000) < 0.01);
        Veiculo seis = new Automovel(Marca.VW, Estado.DISPONIVEL, null, Categoria.POPULAR, 100000, "BBB-0004", anoAtual - 6, ModeloAutomovel.GOL);
        confere("Venda: abaixo de 10% (6 anos = 10%) mantém 10%", Math.abs(seis.getValorParaVenda() - 10000) < 0.01);

        // ---- ciclo locar / devolver / vender
        final Veiculo v = new Van(Marca.MERCEDES, Estado.DISPONIVEL, null, Categoria.LUXO, 300000, "CCC-0001", anoAtual, ModeloVan.SPRINTER);
        final Cliente cl = ana;
        confere("Veículo disponível não tem locação", v.getLocacao() == null);
        v.locar(3, Calendar.getInstance(), ana);
        confere("Após locar: estado LOCADO", v.getEstado() == Estado.LOCADO);
        confere("Após locar: valor = 3 x 600", v.getLocacao().getValor() == 1800.0);
        confere("Após locar: cliente e dias corretos", v.getLocacao().getCliente() == ana && v.getLocacao().getDias() == 3);
        confere("Não pode locar veículo já locado", lanca(IllegalStateException.class, new Runnable() {
            public void run() { v.locar(1, Calendar.getInstance(), cl); }
        }));
        confere("Não pode vender veículo locado", lanca(IllegalStateException.class, new Runnable() {
            public void run() { v.vender(); }
        }));
        v.devolver();
        confere("Após devolver: DISPONIVEL e locação nula", v.getEstado() == Estado.DISPONIVEL && v.getLocacao() == null);
        v.vender();
        confere("Após vender: VENDIDO", v.getEstado() == Estado.VENDIDO);
        confere("Veículo vendido não pode ser locado", lanca(IllegalStateException.class, new Runnable() {
            public void run() { v.locar(1, Calendar.getInstance(), cl); }
        }));

        // ---- validações
        confere("Placa inválida é rejeitada", lanca(IllegalArgumentException.class, new Runnable() {
            public void run() { new Van(Marca.VW, Estado.DISPONIVEL, null, Categoria.POPULAR, 1000, "12-ABCD", 2020, ModeloVan.KOMBI); }
        }));
        confere("Valor de compra zero é rejeitado", lanca(IllegalArgumentException.class, new Runnable() {
            public void run() { new Van(Marca.VW, Estado.DISPONIVEL, null, Categoria.POPULAR, 0, "ABC-1234", 2020, ModeloVan.KOMBI); }
        }));
        confere("Dias <= 0 é rejeitado", lanca(IllegalArgumentException.class, new Runnable() {
            public void run() {
                new Van(Marca.VW, Estado.DISPONIVEL, null, Categoria.POPULAR, 1000, "ABC-1234", 2020, ModeloVan.KOMBI)
                        .locar(0, Calendar.getInstance(), cl);
            }
        }));

        // ---- repositório
        final Repositorio repo = Repositorio.getInstancia();
        repo.carregarDadosExemplo();
        int clientes = repo.getClientes().size();
        int veiculos = repo.getVeiculos().size();
        repo.carregarDadosExemplo();
        confere("Dados de exemplo não duplicam", repo.getClientes().size() == clientes && repo.getVeiculos().size() == veiculos);
        confere("Filtro por tipo Van = 3", repo.listarVeiculos(Estado.DISPONIVEL, TipoVeiculo.VAN, null, null).size() == 3);
        confere("Filtro por marca Honda = 3", repo.listarVeiculos(Estado.DISPONIVEL, null, Marca.HONDA, null).size() == 3);
        confere("Filtro por categoria Luxo = 4", repo.listarVeiculos(Estado.DISPONIVEL, null, null, Categoria.LUXO).size() == 4);
        confere("Filtros combinados (moto + Honda + Popular) = 1",
                repo.listarVeiculos(Estado.DISPONIVEL, TipoVeiculo.MOTOCICLETA, Marca.HONDA, Categoria.POPULAR).size() == 1);
        confere("Busca de cliente por nome", repo.buscarClientes("ana").size() == 1);
        confere("Busca de cliente por sobrenome", repo.buscarClientes("lima").size() == 1);
        confere("Busca de cliente por CPF", repo.buscarClientes("52998224725").size() == 1);

        final Cliente c = repo.buscarClientes("bruno").get(0);
        Veiculo disponivel = repo.listarVeiculos(Estado.DISPONIVEL, TipoVeiculo.AUTOMOVEL, null, null).get(0);
        disponivel.locar(2, Calendar.getInstance(), c);
        confere("Cliente com veículo locado é detectado", repo.clienteTemVeiculoLocado(c));
        confere("Exclusão de cliente com veículo locado é bloqueada", lanca(IllegalStateException.class, new Runnable() {
            public void run() { repo.removerCliente(c); }
        }));
        disponivel.devolver();
        repo.removerCliente(c);
        confere("Após devolver, o cliente pode ser excluído", repo.buscarClientes("bruno").isEmpty());
        confere("CPF duplicado é rejeitado", lanca(IllegalArgumentException.class, new Runnable() {
            public void run() { repo.adicionarCliente(new Cliente("X", "Y", "9", "529.982.247-25", "Z")); }
        }));
        confere("Placa duplicada é rejeitada", lanca(IllegalArgumentException.class, new Runnable() {
            public void run() {
                repo.adicionarVeiculo(new Van(Marca.VW, Estado.DISPONIVEL, null, Categoria.POPULAR, 1000, "ABC-1234", 2020, ModeloVan.KOMBI));
            }
        }));

        System.out.println();
        System.out.println(total - falhas + " de " + total + " verificações passaram.");
        if (falhas > 0) {
            System.exit(1);
        }
    }
}

package locadora.dados;

import java.util.ArrayList;
import java.util.List;

import locadora.modelo.*;

/**
 * "Banco de dados" em memória.
 * Guarda a lista de clientes e a lista de veículos. Padrão Singleton: existe uma única
 * instância, compartilhada por todas as telas.
 */
public class Repositorio {

    private static final Repositorio INSTANCIA = new Repositorio();

    private final List<Cliente> clientes = new ArrayList<Cliente>();
    private final List<Veiculo> veiculos = new ArrayList<Veiculo>();

    private Repositorio() {
    }

    public static Repositorio getInstancia() {
        return INSTANCIA;
    }

    // ------------------------------------------------------------ clientes

    public List<Cliente> getClientes() {
        return new ArrayList<Cliente>(clientes);
    }

    public boolean existeCpf(String cpf, Cliente ignorar) {
        for (Cliente c : clientes) {
            if (c != ignorar && c.getCpf().equals(cpf)) {
                return true;
            }
        }
        return false;
    }

    public void adicionarCliente(Cliente cliente) {
        if (existeCpf(cliente.getCpf(), null)) {
            throw new IllegalArgumentException("Já existe um cliente cadastrado com este CPF.");
        }
        clientes.add(cliente);
    }

    /** Um cliente com veículo locado não pode ser excluído. */
    public void removerCliente(Cliente cliente) {
        if (clienteTemVeiculoLocado(cliente)) {
            throw new IllegalStateException("O cliente não pode ser excluído, pois possui veículo locado.");
        }
        clientes.remove(cliente);
    }

    public boolean clienteTemVeiculoLocado(Cliente cliente) {
        for (Veiculo v : veiculos) {
            if (v.getEstado() == Estado.LOCADO && v.getLocacao().getCliente() == cliente) {
                return true;
            }
        }
        return false;
    }

    /** Busca por nome, sobrenome ou CPF (texto parcial, sem diferenciar maiúsculas). */
    public List<Cliente> buscarClientes(String texto) {
        String t = texto == null ? "" : texto.trim().toLowerCase();
        String digitos = t.replaceAll("\\D", "");
        List<Cliente> resultado = new ArrayList<Cliente>();
        for (Cliente c : clientes) {
            String nomeCompleto = (c.getNome() + " " + c.getSobrenome()).toLowerCase();
            boolean achou = t.isEmpty()
                    || nomeCompleto.contains(t)
                    || (!digitos.isEmpty() && c.getCpf().replaceAll("\\D", "").contains(digitos));
            if (achou) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    // ------------------------------------------------------------ veículos

    public boolean existePlaca(String placa) {
        for (Veiculo v : veiculos) {
            if (v.getPlaca().equalsIgnoreCase(placa)) {
                return true;
            }
        }
        return false;
    }

    public void adicionarVeiculo(Veiculo veiculo) {
        if (existePlaca(veiculo.getPlaca())) {
            throw new IllegalArgumentException("Já existe um veículo cadastrado com a placa " + veiculo.getPlaca() + ".");
        }
        veiculos.add(veiculo);
    }

    /** Todos os veículos, de qualquer estado. */
    public List<Veiculo> getVeiculos() {
        return new ArrayList<Veiculo>(veiculos);
    }

    /** Filtra veículos. Qualquer parâmetro null significa "sem filtro" naquele critério. */
    public List<Veiculo> listarVeiculos(Estado estado, TipoVeiculo tipo, Marca marca, Categoria categoria) {
        List<Veiculo> resultado = new ArrayList<Veiculo>();
        for (Veiculo v : veiculos) {
            if (estado != null && v.getEstado() != estado) continue;
            if (tipo != null && !tipo.isTipoDe(v)) continue;
            if (marca != null && v.getMarca() != marca) continue;
            if (categoria != null && v.getCategoria() != categoria) continue;
            resultado.add(v);
        }
        return resultado;
    }

    // ------------------------------------------------------------ dados de exemplo

    /** Carrega clientes e veículos de exemplo (ignora os que já existem). */
    public void carregarDadosExemplo() {
        String[][] cli = {
            {"Ana", "Souza", "1.234.567-8", "529.982.247-25", "Rua das Flores, 100 - Curitiba"},
            {"Bruno", "Lima", "2.345.678-9", "111.444.777-35", "Av. Brasil, 250 - Curitiba"},
            {"Carla", "Mendes", "3.456.789-0", "935.411.347-80", "Rua XV de Novembro, 45 - Curitiba"},
            {"Diego", "Rocha", "4.567.890-1", "390.533.447-05", "Rua Paraná, 78 - São José dos Pinhais"}
        };
        for (String[] c : cli) {
            if (!existeCpf(c[3], null)) {
                clientes.add(new Cliente(c[0], c[1], c[2], c[3], c[4]));
            }
        }
        Veiculo[] exemplos = {
            new Automovel(Marca.VW, Estado.DISPONIVEL, null, Categoria.POPULAR, 45000, "ABC-1234", 2020, ModeloAutomovel.GOL),
            new Automovel(Marca.GM, Estado.DISPONIVEL, null, Categoria.POPULAR, 60000, "DEF-5678", 2022, ModeloAutomovel.ONIX),
            new Automovel(Marca.FIAT, Estado.DISPONIVEL, null, Categoria.INTERMEDIARIO, 52000, "GHI-9012", 2019, ModeloAutomovel.PALIO),
            new Automovel(Marca.HONDA, Estado.DISPONIVEL, null, Categoria.LUXO, 130000, "JKL-3456", 2023, ModeloAutomovel.CIVIC),
            new Automovel(Marca.MERCEDES, Estado.DISPONIVEL, null, Categoria.LUXO, 250000, "MNO-7890", 2021, ModeloAutomovel.CLASSE_C),
            new Motocicleta(Marca.HONDA, Estado.DISPONIVEL, null, Categoria.POPULAR, 14000, "PQR-1111", 2021, ModeloMotocicleta.CG_125),
            new Motocicleta(Marca.HONDA, Estado.DISPONIVEL, null, Categoria.INTERMEDIARIO, 38000, "STU-2222", 2022, ModeloMotocicleta.CBR_500),
            new Motocicleta(Marca.YAMAHA, Estado.DISPONIVEL, null, Categoria.LUXO, 60000, "VWX-3333", 2023, ModeloMotocicleta.FAZER_250),
            new Van(Marca.MERCEDES, Estado.DISPONIVEL, null, Categoria.LUXO, 320000, "YZA-4444", 2022, ModeloVan.SPRINTER),
            new Van(Marca.VW, Estado.DISPONIVEL, null, Categoria.POPULAR, 60000, "BCD-5555", 2018, ModeloVan.KOMBI),
            new Van(Marca.RENAULT, Estado.DISPONIVEL, null, Categoria.INTERMEDIARIO, 210000, "EFG-6666", 2021, ModeloVan.MASTER)
        };
        for (Veiculo v : exemplos) {
            if (!existePlaca(v.getPlaca())) {
                veiculos.add(v);
            }
        }
    }
}

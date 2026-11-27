# Locadora de Veículos (LPOO I)

Sistema em Java com interface Swing para gerenciar clientes e veículos (automóveis, vans e motos): compra, locação, devolução e venda. Os dados ficam em memória, como pede o enunciado.

## Como executar

Softwares necessários:
  - JDK 8 ou superior
  - Eclipse IDE for Java Developers (ou VS Code, o Eclipse foi pedido pelo professor).

**Só rodar:** `java -jar dist/LocadoraVeiculos.jar` (ou dar duplo clique em `executar.bat`). Precisa de Java 8 ou superior.

Dica: no menu **Arquivo > Carregar dados de exemplo** aparecem 4 clientes e 11 veículos para testar rápido.

**Abrir no Eclipse:** File > Import > Existing Projects into Workspace, escolha a pasta `LocadoraVeiculos`. O projeto já traz `.project` e `.classpath`. Execute `locadora.ui.Principal` (Run As > Java Application).

**Gerar o .jar de novo (importante ao alterar o código):** `compilar.bat` (Windows) ou `./compilar.sh` (Linux/Mac). Compila, roda os testes de console e gera `dist/LocadoraVeiculos.jar`.

## Estrutura

```
src/locadora/modelo     Regras de negócio: VeiculoI, Veiculo (abstrata), Automovel, Motocicleta, Van,
                        Locacao, Cliente, enums (Marca, Estado, Categoria, Modelo*), TipoVeiculo
src/locadora/dados      Repositorio: listas em memória (Singleton)
src/locadora/ui         Telas Swing (uma aba por funcionalidade) e utilitários
src/locadora/ui/tabela  Modelos de tabela (AbstractTableModel)
teste/                  Testes de console (modelo e telas, sem precisar de monitor)
docs/                   Diagrama de classes (PDF, PNG e fontes .dot)
```

## Requisitos x onde estão no código

| Requisito | Onde |
|---|---|
| Tela de clientes (incluir, atualizar, excluir, listar com AbstractTableModel) | `PainelClientes`, `ClienteTableModel` |
| Não excluir cliente com veículo locado (mensagem ao usuário) | `Repositorio.removerCliente` lança exceção, `PainelClientes.excluir` mostra a mensagem |
| Veiculo abstrata implementando `VeiculoI`; `getValorDiariaLocacao` abstrato | `Veiculo`, `VeiculoI` |
| Automovel, Motocicleta e Van com tabelas de diária | `getValorDiariaLocacao()` de cada subclasse |
| Enums Marca, Estado, Categoria e um enum de modelo por tipo | `locadora.modelo` |
| `locar` cria a `Locacao` e muda o estado; `devolver` zera a locação | `Veiculo.locar`, `Veiculo.devolver` |
| Valor para venda (15% ao ano, mínimo de 10%) | `Veiculo.getValorParaVenda` |
| Tela de inclusão com ComboBox e máscaras de valor e placa | `PainelVeiculos`, `CampoMonetario` |
| Tela de locação: busca de cliente, filtros, tabela, dias e data | `PainelLocacao`, `PainelFiltroVeiculos` |
| Tela de devolução com as 9 colunas pedidas | `PainelDevolucao`, `VeiculoLocadoTableModel` |
| Tela de venda com filtros e preço para venda | `PainelVenda`, `VeiculoVendaTableModel` |
| Polimorfismo | Telas e tabelas manipulam `Veiculo`; a diária vem da subclasse em tempo de execução |

## Decisões e interpretações do enunciado

- **Construtor de `Veiculo`** recebe todos os atributos, inclusive `locacao`. Ele valida que `locacao` só existe quando o estado é LOCADO. As telas passam `null`.
- **Sem getters e setters extras em `Veiculo`**, só os da interface. Para mostrar o modelo nas tabelas, `TipoVeiculo.nomeDoModelo()` usa `instanceof`, porque cada subclasse tem seu próprio enum de modelo.
- **`Locacao.getDias()`** foi acrescentado, pois a tela de devolução precisa da quantidade de dias.
- **Só veículos DISPONIVEL** aparecem para locar e vender, como o enunciado diz. Um veículo cadastrado como NOVO não aparece nessas telas. O ComboBox de estado começa em DISPONIVEL.
- **Vender** é bloqueado se o veículo estiver LOCADO ou já VENDIDO. **Locar** exige estado DISPONIVEL.
- **Um veículo por cliente:** se o cliente já tem veículo locado, a tela de locação avisa e não loca.
- **Placa** no formato `XXX-0000` (máscara) e **CPF** no formato `000.000.000-00`. Há checagem de CPF e placa duplicados, mas não dos dígitos verificadores do CPF.
- **Campo de valor** formata sozinho: digitar `1 2 3 4 5` resulta em `R$123,45`.
- **Tabelas** mostram o ano com 4 dígitos e os preços como `R$XXX,XX`.
- A tela de inclusão tem um campo **Ano**, que o enunciado não lista na tabela de componentes mas exige no atributo `ano`, e um ComboBox de **Tipo** para escolher entre automóvel, moto e van.

## Testes

`teste/locadora/teste/TesteModelo.java` confere diárias, valor de venda, ciclo locar/devolver/vender e filtros. `teste/locadora/ui/TesteUi.java` aciona os botões das telas sem abrir janelas. Para rodar, use `compilar.bat` ou `compilar.sh`, que já executa o `TesteModelo`.

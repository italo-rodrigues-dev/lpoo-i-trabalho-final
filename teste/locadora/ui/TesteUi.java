package locadora.ui;

import javax.swing.*;
import locadora.dados.Repositorio;
import locadora.modelo.*;

public class TesteUi {
    static int falhas = 0, total = 0;
    static void ok(String d, boolean c) { total++; if (!c) falhas++; System.out.println((c ? "[OK]    " : "[FALHA] ") + d); }

    public static void main(String[] a) throws Exception {
        System.setProperty("java.awt.headless", "true");
        UiUtil.modoTeste = true;
        Repositorio repo = Repositorio.getInstancia();

        // ---- formatação
        ok("moeda 1234.5 -> R$1.234,50", Formatador.moeda(1234.5).equals("R$1.234,50"));
        ok("moeda 70 -> R$70,00", Formatador.moeda(70).equals("R$70,00"));
        ok("ano 2020 -> 2020", Formatador.ano(2020).equals("2020"));

        // ---- campo monetário (digitando 1,2,3,4,5)
        CampoMonetario m = new CampoMonetario(10);
        ok("campo monetário inicia em R$0,00", m.getText().equals("R$0,00"));
        for (char c : "12345".toCharArray()) m.getDocument().insertString(m.getDocument().getLength(), "" + c, null);
        ok("digitar 12345 -> R$123,45 (" + m.getText() + ")", m.getText().equals("R$123,45") && Math.abs(m.getValor() - 123.45) < 0.001);
        m.getDocument().remove(m.getDocument().getLength() - 1, 1);
        ok("backspace -> R$12,34 (" + m.getText() + ")", m.getText().equals("R$12,34"));
        m.getDocument().insertString(0, "abc", null);
        ok("letras são ignoradas (" + m.getText() + ")", Math.abs(m.getValor() - 12.34) < 0.001);

        // ---- clientes
        PainelClientes pc = new PainelClientes();
        pc.getBtnIncluir().doClick();
        ok("incluir cliente vazio avisa: " + UiUtil.ultimaMensagem, UiUtil.ultimaMensagem.contains("Preencha"));
        pc.getTxtNome().setText("Ana"); pc.getTxtSobrenome().setText("Souza"); pc.getTxtRg().setText("123"); pc.getTxtEndereco().setText("Rua A");
        pc.getBtnIncluir().doClick();
        ok("CPF incompleto avisa: " + UiUtil.ultimaMensagem, UiUtil.ultimaMensagem.contains("CPF"));
        pc.getTxtCpf().setText("52998224725");
        System.out.println("   CPF após setText: '" + pc.getTxtCpf().getText() + "'");
        pc.getTxtCpf().setText("529.982.247-25");
        pc.getBtnIncluir().doClick();
        ok("cliente incluído (linhas=" + pc.getTabela().getRowCount() + ")", pc.getTabela().getRowCount() == 1 && repo.getClientes().size() == 1);
        ok("formulário limpo após incluir", pc.getTxtNome().getText().isEmpty() && !pc.getTxtCpf().getText().matches("\\d.*"));
        // atualizar
        pc.getTabela().setRowSelectionInterval(0, 0);
        ok("seleção carrega formulário", pc.getTxtNome().getText().equals("Ana") && pc.getTxtCpf().getText().equals("529.982.247-25"));
        pc.getTxtNome().setText("Ana Maria");
        pc.getBtnAtualizar().doClick();
        ok("cliente atualizado", repo.getClientes().get(0).getNome().equals("Ana Maria") && pc.getTabela().getValueAt(0, 0).equals("Ana Maria"));
        // CPF duplicado
        pc.getTxtNome().setText("Outro"); pc.getTxtSobrenome().setText("X"); pc.getTxtRg().setText("1"); pc.getTxtEndereco().setText("R");
        pc.getTxtCpf().setText("529.982.247-25");
        pc.getBtnIncluir().doClick();
        ok("CPF duplicado avisa: " + UiUtil.ultimaMensagem, UiUtil.ultimaMensagem.contains("CPF") && repo.getClientes().size() == 1);

        // ---- veículos
        PainelVeiculos pv = new PainelVeiculos();
        ok("modelo inicial = automóvel (" + pv.getCmbModelo().getItemCount() + ")", pv.getCmbModelo().getItemAt(0) instanceof ModeloAutomovel);
        pv.getCmbTipo().setSelectedItem(TipoVeiculo.VAN);
        ok("trocar tipo troca modelos", pv.getCmbModelo().getItemAt(0) instanceof ModeloVan && pv.getCmbModelo().getItemCount() == 4);
        pv.getCmbTipo().setSelectedItem(TipoVeiculo.MOTOCICLETA);
        ok("tipo moto -> modelos de moto", pv.getCmbModelo().getItemAt(0) instanceof ModeloMotocicleta);
        pv.getBtnIncluir().doClick();
        ok("incluir sem placa avisa: " + UiUtil.ultimaMensagem, UiUtil.ultimaMensagem.contains("placa"));
        pv.getTxtPlaca().setText("abc1234");
        System.out.println("   Placa após setText('abc1234'): '" + pv.getTxtPlaca().getText() + "'");
        pv.getTxtPlaca().setText("ABC-1234");
        pv.getTxtAno().setText("2021");
        pv.getBtnIncluir().doClick();
        ok("sem valor avisa: " + UiUtil.ultimaMensagem, UiUtil.ultimaMensagem.contains("valor"));
        pv.getTxtValor().setValor(14000);
        pv.getCmbCategoria().setSelectedItem(Categoria.POPULAR);
        pv.getCmbMarca().setSelectedItem(Marca.HONDA);
        pv.getBtnIncluir().doClick();
        ok("veículo incluído: " + UiUtil.ultimaMensagem, repo.getVeiculos().size() == 1 && repo.getVeiculos().get(0) instanceof Motocicleta);
        ok("tabela de estoque mostra 1 linha", pv.getTabela().getRowCount() == 1);
        ok("estado padrão DISPONIVEL", repo.getVeiculos().get(0).getEstado() == Estado.DISPONIVEL);
        pv.getTxtPlaca().setText("ABC-1234"); pv.getTxtAno().setText("2021"); pv.getTxtValor().setValor(1000);
        pv.getBtnIncluir().doClick();
        ok("placa duplicada avisa: " + UiUtil.ultimaMensagem, UiUtil.ultimaMensagem.contains("placa") && repo.getVeiculos().size() == 1);

        repo.carregarDadosExemplo();

        // ---- locação
        PainelLocacao pl = new PainelLocacao();
        pl.atualizar();
        ok("tabela de locação lista disponíveis (" + pl.getTabela().getRowCount() + ")", pl.getTabela().getRowCount() == repo.getVeiculos().size());
        pl.getTxtBusca().setText("souza");
        ok("busca de cliente por sobrenome (" + pl.getCmbClientes().getItemCount() + ")", pl.getCmbClientes().getItemCount() == 1);
        pl.getTxtBusca().setText("");
        ok("busca vazia lista todos", pl.getCmbClientes().getItemCount() == repo.getClientes().size());
        pl.getTxtBusca().setText("52998224725");
        ok("busca por CPF sem máscara", pl.getCmbClientes().getItemCount() == 1);
        pl.getFiltro().getComboTipo().setSelectedItem(TipoVeiculo.VAN);
        ok("filtro tipo Van = 3 linhas", pl.getTabela().getRowCount() == 3);
        pl.getFiltro().getComboCategoria().setSelectedItem(Categoria.LUXO);
        ok("Van + Luxo = 1 linha", pl.getTabela().getRowCount() == 1);
        ok("coluna preço da diária formatada", pl.getTabela().getValueAt(0, 4).equals("R$600,00"));
        ok("coluna ano 4 dígitos", pl.getTabela().getValueAt(0, 3).equals("2022"));
        pl.getBtnLocar().doClick();
        ok("locar sem selecionar veículo avisa: " + UiUtil.ultimaMensagem, UiUtil.ultimaMensagem.contains("veículo"));
        pl.getTabela().setRowSelectionInterval(0, 0);
        pl.getBtnLocar().doClick();
        ok("locar sem dias avisa: " + UiUtil.ultimaMensagem, UiUtil.ultimaMensagem.contains("dias"));
        pl.getTxtDias().setText("3");
        pl.getTxtData().setText("31/02/2026");
        pl.getBtnLocar().doClick();
        ok("data inexistente avisa: " + UiUtil.ultimaMensagem, UiUtil.ultimaMensagem.contains("Data"));
        pl.getTxtData().setText("17/11/2026");
        pl.getBtnLocar().doClick();
        ok("locação feita: " + UiUtil.ultimaMensagem.replace("\n", " | "), UiUtil.ultimaMensagem.contains("R$1.800,00"));
        ok("veículo locado saiu da tabela", pl.getTabela().getRowCount() == 0);
        Veiculo locado = repo.listarVeiculos(Estado.LOCADO, null, null, null).get(0);
        ok("estado LOCADO e locação preenchida", locado.getLocacao().getDias() == 3 && locado.getLocacao().getValor() == 1800);
        // segunda locação do mesmo cliente
        pl.getFiltro().getComboTipo().setSelectedIndex(0); pl.getFiltro().getComboCategoria().setSelectedIndex(0);
        pl.getTabela().setRowSelectionInterval(0, 0);
        pl.getTxtDias().setText("2");
        pl.getBtnLocar().doClick();
        ok("cliente só loca um veículo por vez: " + UiUtil.ultimaMensagem, UiUtil.ultimaMensagem.contains("já possui"));

        // exclusão bloqueada
        pc.atualizar();
        pc.getTabela().setRowSelectionInterval(0, 0);
        pc.getBtnExcluir().doClick();
        ok("exclusão bloqueada: " + UiUtil.ultimaMensagem, UiUtil.ultimaMensagem.contains("não pode ser excluído") && repo.getClientes().size() == 4);

        // ---- devolução
        PainelDevolucao pd = new PainelDevolucao();
        ok("tabela de devolução com 1 linha", pd.getTabela().getRowCount() == 1);
        ok("9 colunas", pd.getTabela().getColumnCount() == 9);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 9; i++) sb.append(pd.getTabela().getValueAt(0, i)).append(" | ");
        System.out.println("   linha: " + sb);
        ok("valor locação e dias", pd.getTabela().getValueAt(0, 8).equals("R$1.800,00") && pd.getTabela().getValueAt(0, 7).equals(3));
        ok("data formatada", pd.getTabela().getValueAt(0, 5).equals("17/11/2026"));
        pd.getBtnDevolver().doClick();
        ok("devolver sem seleção avisa", UiUtil.ultimaMensagem.contains("Selecione"));
        pd.getTabela().setRowSelectionInterval(0, 0);
        pd.getBtnDevolver().doClick();
        ok("devolvido: tabela vazia, estado DISPONIVEL, locação null", pd.getTabela().getRowCount() == 0 && locado.getEstado() == Estado.DISPONIVEL && locado.getLocacao() == null);
        pc.getTabela().setRowSelectionInterval(0, 0);
        pc.getBtnExcluir().doClick();
        ok("após devolução o cliente pode ser excluído", repo.getClientes().size() == 3);

        // ---- venda
        PainelVenda pvd = new PainelVenda();
        int antes = pvd.getTabela().getRowCount();
        pvd.getFiltro().getComboTipo().setSelectedItem(TipoVeiculo.AUTOMOVEL);
        pvd.getFiltro().getComboMarca().setSelectedItem(Marca.GM);
        ok("filtro venda GM automóvel = 1", pvd.getTabela().getRowCount() == 1);
        System.out.println("   preço venda exibido: " + pvd.getTabela().getValueAt(0, 4));
        pvd.getTabela().setRowSelectionInterval(0, 0);
        pvd.getBtnVender().doClick();
        ok("vendido sai da tabela", pvd.getTabela().getRowCount() == 0);
        pvd.getFiltro().getComboTipo().setSelectedIndex(0); pvd.getFiltro().getComboMarca().setSelectedIndex(0);
        ok("tabela geral perdeu 1 veículo", pvd.getTabela().getRowCount() == antes - 1);
        ok("veículo vendido não aparece na locação", new PainelLocacao().getTabela().getRowCount() == antes - 1);

        System.out.println("\n" + (total - falhas) + " de " + total + " verificações de UI passaram.");
        System.exit(falhas > 0 ? 1 : 0);
    }
}

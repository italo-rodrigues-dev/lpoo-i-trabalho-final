package locadora.ui;

import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import locadora.modelo.Categoria;
import locadora.modelo.Marca;
import locadora.modelo.TipoVeiculo;

/** Filtros de veículos por tipo, marca e categoria (usado nas telas de locação e de venda). */
public class PainelFiltroVeiculos extends JPanel {

    private final JComboBox<Object> cmbTipo = UiUtil.comboComTodos("Todos", TipoVeiculo.values());
    private final JComboBox<Object> cmbMarca = UiUtil.comboComTodos("Todas", Marca.values());
    private final JComboBox<Object> cmbCategoria = UiUtil.comboComTodos("Todas", Categoria.values());

    public PainelFiltroVeiculos(final Runnable aoMudar) {
        setLayout(new FlowLayout(FlowLayout.LEFT));
        setBorder(BorderFactory.createTitledBorder("Filtrar veículos"));
        add(new JLabel("Tipo:"));
        add(cmbTipo);
        add(new JLabel("Marca:"));
        add(cmbMarca);
        add(new JLabel("Categoria:"));
        add(cmbCategoria);
        ActionListener ouvinte = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aoMudar.run();
            }
        };
        cmbTipo.addActionListener(ouvinte);
        cmbMarca.addActionListener(ouvinte);
        cmbCategoria.addActionListener(ouvinte);
    }

    /** null = todos */
    public TipoVeiculo getTipo() { return (TipoVeiculo) UiUtil.selecionado(cmbTipo); }

    public Marca getMarca() { return (Marca) UiUtil.selecionado(cmbMarca); }

    public Categoria getCategoria() { return (Categoria) UiUtil.selecionado(cmbCategoria); }

    // usados pelos testes
    public JComboBox<Object> getComboTipo() { return cmbTipo; }
    public JComboBox<Object> getComboMarca() { return cmbMarca; }
    public JComboBox<Object> getComboCategoria() { return cmbCategoria; }
}

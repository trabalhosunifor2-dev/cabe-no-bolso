package view;

import controller.PlanejamentoController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.DadosInvalidosException;
import model.Despesa;
import model.DespesaFixa;
import model.DespesaPorPessoa;
import model.Moeda;
import model.Participante;

public class PainelDespesas extends JPanel {

    private TelaPrincipal tela;
    private PlanejamentoController controller;

    private JTextField txtDescricao = new JTextField(22);
    private JTextField txtValor = new JTextField(8);
    private JComboBox<String> cbTipo = new JComboBox<>(new String[] { DespesaFixa.TIPO, DespesaPorPessoa.TIPO });
    private JLabel lblExplicacao = new JLabel();

    // uma caixa para cada participante cadastrado
    private List<JCheckBox> caixas = new ArrayList<>();
    private List<Integer> codigosDasCaixas = new ArrayList<>();
    private JPanel painelCaixas = new JPanel(new GridLayout(0, 5));

    private JButton btnIncluir = new JButton("Incluir");
    private JButton btnSalvarEdicao = new JButton("Salvar edição");
    private JButton btnExcluir = new JButton("Excluir");
    private JButton btnLimpar = new JButton("Limpar");

    private DefaultTableModel modelo;
    private JTable tabela;

    private int posicaoSelecionada = -1; // -1 = nenhuma despesa selecionada
    private boolean atualizandoTabela = false;

    public PainelDespesas(TelaPrincipal tela, PlanejamentoController controller) {
        this.tela = tela;
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel linha1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linha1.add(new JLabel("Descrição:"));
        linha1.add(txtDescricao);
        linha1.add(new JLabel("Valor (R$):"));
        linha1.add(txtValor);

        JPanel linhaTipo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaTipo.add(new JLabel("Tipo:"));
        linhaTipo.add(cbTipo);
        linhaTipo.add(lblExplicacao);

        JScrollPane rolagemCaixas = new JScrollPane(painelCaixas);
        rolagemCaixas.setPreferredSize(new Dimension(620, 60));
        JButton btnTodos = new JButton("Todos");
        btnTodos.addActionListener(e -> marcarTodos(true));
        JButton btnNenhum = new JButton("Nenhum");
        btnNenhum.addActionListener(e -> marcarTodos(false));
        JPanel linha2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linha2.add(new JLabel("Participantes:"));
        linha2.add(rolagemCaixas);
        linha2.add(btnTodos);
        linha2.add(btnNenhum);

        JPanel linha3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linha3.add(btnIncluir);
        linha3.add(btnSalvarEdicao);
        linha3.add(btnExcluir);
        linha3.add(btnLimpar);

        JPanel formulario = new JPanel();
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.setBorder(BorderFactory.createTitledBorder("Despesa"));
        formulario.add(linha1);
        formulario.add(linhaTipo);
        formulario.add(linha2);
        formulario.add(linha3);

        modelo = new DefaultTableModel(new String[] { "Descrição", "Tipo", "Valor", "Participantes", "Custo total" }, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        tabela = new JTable(modelo);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setDefaultRenderer(Object.class, new RenderizadorTabela());
        tabela.setRowHeight(22);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(180);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(260);

        add(formulario, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        cbTipo.addActionListener(e -> explicarTipo());
        btnIncluir.addActionListener(e -> incluir());
        btnSalvarEdicao.addActionListener(e -> salvarEdicao());
        btnExcluir.addActionListener(e -> excluir());
        btnLimpar.addActionListener(e -> limpar());
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !atualizandoTabela) {
                selecionou();
            }
        });

        explicarTipo();
        limpar();
    }

    private void explicarTipo() {
        if (DespesaFixa.TIPO.equals(cbTipo.getSelectedItem())) {
            lblExplicacao.setText("O valor é dividido entre os participantes marcados.");
        } else {
            lblExplicacao.setText("Cada participante marcado paga o valor informado.");
        }
    }

    public void atualizar() {
        criarCaixas();

        atualizandoTabela = true;
        modelo.setRowCount(0);
        for (Despesa despesa : controller.getPlanejamento().getDespesas()) {
            modelo.addRow(new Object[] {
                    despesa.getDescricao(),
                    despesa.getTipo(),
                    despesa.getValor(),
                    nomes(despesa.getParticipantes()),
                    despesa.getCustoTotal() });
        }
        if (posicaoSelecionada >= 0 && posicaoSelecionada < modelo.getRowCount()) {
            tabela.setRowSelectionInterval(posicaoSelecionada, posicaoSelecionada);
        }
        atualizandoTabela = false;
    }

    // Refaz as caixas quando os participantes mudam, sem desmarcar quem já estava marcado.
    private void criarCaixas() {
        List<Integer> marcados = codigosMarcados();
        caixas.clear();
        codigosDasCaixas.clear();
        painelCaixas.removeAll();
        for (Participante participante : controller.getPlanejamento().getParticipantes()) {
            JCheckBox caixa = new JCheckBox(participante.toString());
            caixa.setSelected(marcados.contains(participante.getId()));
            caixas.add(caixa);
            codigosDasCaixas.add(participante.getId());
            painelCaixas.add(caixa);
        }
        if (caixas.isEmpty()) {
            painelCaixas.add(new JLabel("Cadastre os participantes primeiro."));
        }
        painelCaixas.revalidate();
        painelCaixas.repaint();
    }

    private List<Integer> codigosMarcados() {
        List<Integer> codigos = new ArrayList<>();
        for (int i = 0; i < caixas.size(); i++) {
            if (caixas.get(i).isSelected()) {
                codigos.add(codigosDasCaixas.get(i));
            }
        }
        return codigos;
    }

    private void marcarTodos(boolean marcar) {
        for (JCheckBox caixa : caixas) {
            caixa.setSelected(marcar);
        }
    }

    // "Ana, Bruno e Carla"
    private String nomes(List<Participante> participantes) {
        String texto = "";
        for (int i = 0; i < participantes.size(); i++) {
            if (i > 0 && i == participantes.size() - 1) {
                texto += " e ";
            } else if (i > 0) {
                texto += ", ";
            }
            texto += participantes.get(i).getNome();
        }
        return texto;
    }

    public void limpar() {
        posicaoSelecionada = -1;
        atualizandoTabela = true;
        tabela.clearSelection();
        atualizandoTabela = false;
        txtDescricao.setText("");
        txtValor.setText("");
        cbTipo.setSelectedIndex(0);
        marcarTodos(false);
        btnIncluir.setEnabled(true);
        btnSalvarEdicao.setEnabled(false);
        btnExcluir.setEnabled(false);
    }

    private void selecionou() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return;
        }
        Despesa despesa = controller.getPlanejamento().getDespesas().get(linha);
        posicaoSelecionada = linha;
        txtDescricao.setText(despesa.getDescricao());
        txtValor.setText(Moeda.formatarSemSimbolo(despesa.getValor()));
        cbTipo.setSelectedItem(despesa.getTipo());
        for (int i = 0; i < caixas.size(); i++) {
            Participante participante = controller.getPlanejamento().buscarParticipante(codigosDasCaixas.get(i));
            caixas.get(i).setSelected(despesa.temParticipante(participante));
        }
        btnIncluir.setEnabled(false);
        btnSalvarEdicao.setEnabled(true);
        btnExcluir.setEnabled(true);
    }

    private void incluir() {
        try {
            controller.incluirDespesa(txtDescricao.getText(), txtValor.getText(), (String) cbTipo.getSelectedItem(),
                    codigosMarcados());
            limpar();
            tela.atualizarTelas();
        } catch (DadosInvalidosException e) {
            tela.mostrarErro(e.getMessage());
        }
    }

    private void salvarEdicao() {
        try {
            controller.editarDespesa(posicaoSelecionada, txtDescricao.getText(), txtValor.getText(),
                    (String) cbTipo.getSelectedItem(), codigosMarcados());
            tela.atualizarTelas();
        } catch (DadosInvalidosException e) {
            tela.mostrarErro(e.getMessage());
        }
    }

    private void excluir() {
        int resposta = JOptionPane.showConfirmDialog(tela, "Excluir a despesa " + txtDescricao.getText() + "?",
                "Excluir", JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.excluirDespesa(posicaoSelecionada);
            limpar();
            tela.atualizarTelas();
        } catch (DadosInvalidosException e) {
            tela.mostrarErro(e.getMessage());
        }
    }
}

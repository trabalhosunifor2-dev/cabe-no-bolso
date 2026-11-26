package view;

import controller.PlanejamentoController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.DadosInvalidosException;
import model.Moeda;
import model.Participante;
import model.Planejamento;

public class PainelParticipantes extends JPanel {

    private TelaPrincipal tela;
    private PlanejamentoController controller;

    private JTextField txtCodigo = new JTextField(5);
    private JTextField txtNome = new JTextField(20);
    private JTextField txtOrcamento = new JTextField(8);
    private JButton btnCadastrar = new JButton("Cadastrar");
    private JButton btnAlterar = new JButton("Alterar");
    private JButton btnRemover = new JButton("Remover");
    private JButton btnLimpar = new JButton("Limpar");

    private DefaultTableModel modelo;
    private JTable tabela;

    private int codigoSelecionado = -1; // -1 = nenhum participante selecionado
    private boolean atualizandoTabela = false;

    public PainelParticipantes(TelaPrincipal tela, PlanejamentoController controller) {
        this.tela = tela;
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel campos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        campos.add(new JLabel("Código:"));
        campos.add(txtCodigo);
        campos.add(new JLabel("Nome:"));
        campos.add(txtNome);
        campos.add(new JLabel("Orçamento (R$):"));
        campos.add(txtOrcamento);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btnCadastrar);
        botoes.add(btnAlterar);
        botoes.add(btnRemover);
        botoes.add(btnLimpar);

        JPanel formulario = new JPanel(new GridLayout(2, 1));
        formulario.setBorder(BorderFactory.createTitledBorder("Participante"));
        formulario.add(campos);
        formulario.add(botoes);

        modelo = new DefaultTableModel(new String[] { "Código", "Nome", "Orçamento", "Total", "Situação" }, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        tabela = new JTable(modelo);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setDefaultRenderer(Object.class, new RenderizadorTabela());
        tabela.setRowHeight(22);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(200);
        tabela.getColumnModel().getColumn(4).setPreferredWidth(180);

        add(formulario, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        btnCadastrar.addActionListener(e -> cadastrar());
        btnAlterar.addActionListener(e -> alterar());
        btnRemover.addActionListener(e -> remover());
        btnLimpar.addActionListener(e -> limpar());
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !atualizandoTabela) {
                selecionou();
            }
        });

        limpar();
    }

    // Preenche a tabela de novo com os dados do planejamento.
    public void atualizar() {
        atualizandoTabela = true;
        modelo.setRowCount(0);
        Planejamento planejamento = controller.getPlanejamento();
        int linhaSelecionada = -1;
        for (Participante participante : planejamento.getParticipantes()) {
            modelo.addRow(new Object[] {
                    participante.getId(),
                    participante.getNome(),
                    participante.getOrcamento(),
                    planejamento.calcularTotal(participante),
                    planejamento.getSituacao(participante) });
            if (participante.getId() == codigoSelecionado) {
                linhaSelecionada = modelo.getRowCount() - 1;
            }
        }
        if (linhaSelecionada >= 0) {
            tabela.setRowSelectionInterval(linhaSelecionada, linhaSelecionada);
        }
        atualizandoTabela = false;
    }

    public void limpar() {
        codigoSelecionado = -1;
        atualizandoTabela = true;
        tabela.clearSelection();
        atualizandoTabela = false;
        txtCodigo.setText("");
        txtNome.setText("");
        txtOrcamento.setText("");
        txtCodigo.setEditable(true);
        btnCadastrar.setEnabled(true);
        btnAlterar.setEnabled(false);
        btnRemover.setEnabled(false);
    }

    // Clicou numa linha: os dados vão para o formulário para alterar ou remover.
    private void selecionou() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return;
        }
        int codigo = (Integer) modelo.getValueAt(linha, 0);
        Participante participante = controller.getPlanejamento().buscarParticipante(codigo);
        codigoSelecionado = codigo;
        txtCodigo.setText(String.valueOf(codigo));
        txtNome.setText(participante.getNome());
        txtOrcamento.setText(Moeda.formatarSemSimbolo(participante.getOrcamento()));
        txtCodigo.setEditable(false); // o código não pode ser alterado
        btnCadastrar.setEnabled(false);
        btnAlterar.setEnabled(true);
        btnRemover.setEnabled(true);
    }

    private void cadastrar() {
        try {
            controller.cadastrarParticipante(txtCodigo.getText(), txtNome.getText(), txtOrcamento.getText());
            limpar();
            tela.atualizarTelas();
        } catch (DadosInvalidosException e) {
            tela.mostrarErro(e.getMessage());
        }
    }

    private void alterar() {
        try {
            controller.alterarParticipante(codigoSelecionado, txtNome.getText(), txtOrcamento.getText());
            tela.atualizarTelas();
        } catch (DadosInvalidosException e) {
            tela.mostrarErro(e.getMessage());
        }
    }

    private void remover() {
        int resposta = JOptionPane.showConfirmDialog(tela, "Remover " + txtNome.getText() + "?", "Remover",
                JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.removerParticipante(codigoSelecionado);
            limpar();
            tela.atualizarTelas();
        } catch (DadosInvalidosException e) {
            tela.mostrarErro(e.getMessage());
        }
    }
}

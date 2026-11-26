package view;

import controller.PlanejamentoController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.Despesa;
import model.Moeda;
import model.Participante;
import model.Planejamento;

/*
 * Resumo do planejamento em duas tabelas:
 *  - em cima, o total de cada participante e a situação em relação ao orçamento;
 *  - embaixo, quanto cada um paga em cada despesa. As despesas ficam nas linhas (e não nas
 *    colunas) porque os nomes delas são compridos e ficavam cortados no cabeçalho.
 */
public class PainelResumo extends JPanel {

    private PlanejamentoController controller;

    private JLabel lblCustoTotal = new JLabel();
    private JLabel lblAviso = new JLabel();
    private DefaultTableModel modeloSituacao;
    private JTable tabelaSituacao;
    private DefaultTableModel modeloDivisao;
    private JTable tabelaDivisao;

    public PainelResumo(PlanejamentoController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        lblCustoTotal.setFont(lblCustoTotal.getFont().deriveFont(Font.BOLD, 15f));
        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 4));
        textos.add(lblCustoTotal);
        textos.add(lblAviso);

        modeloSituacao = new DefaultTableModel(new String[] { "Código", "Participante", "Total", "Orçamento",
                "Situação" }, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        tabelaSituacao = new JTable(modeloSituacao);
        tabelaSituacao.setDefaultRenderer(Object.class, new RenderizadorTabela());
        tabelaSituacao.setRowHeight(22);
        tabelaSituacao.getColumnModel().getColumn(1).setPreferredWidth(200);
        tabelaSituacao.getColumnModel().getColumn(4).setPreferredWidth(200);

        modeloDivisao = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        tabelaDivisao = new JTable(modeloDivisao);
        tabelaDivisao.setDefaultRenderer(Object.class, new RenderizadorTabela());
        tabelaDivisao.setRowHeight(22);

        JScrollPane rolagemSituacao = new JScrollPane(tabelaSituacao);
        rolagemSituacao.setBorder(BorderFactory.createTitledBorder("Total de cada participante"));
        JScrollPane rolagemDivisao = new JScrollPane(tabelaDivisao);
        rolagemDivisao.setBorder(BorderFactory.createTitledBorder("Quanto cada um paga em cada despesa (R$)"));
        JPanel tabelas = new JPanel(new GridLayout(2, 1, 0, 10));
        tabelas.add(rolagemSituacao);
        tabelas.add(rolagemDivisao);

        add(textos, BorderLayout.NORTH);
        add(tabelas, BorderLayout.CENTER);
    }

    public void atualizar() {
        Planejamento planejamento = controller.getPlanejamento();
        List<Participante> participantes = planejamento.getParticipantes();
        List<Despesa> despesas = planejamento.getDespesas();

        lblCustoTotal.setText(planejamento.getNome() + ": custo total " + Moeda.formatar(planejamento.calcularTotal()));

        List<Participante> acima = planejamento.getAcimaDoOrcamento();
        if (participantes.isEmpty()) {
            lblAviso.setText("Cadastre participantes e despesas para ver o resumo.");
            lblAviso.setForeground(Color.DARK_GRAY);
        } else if (acima.isEmpty()) {
            lblAviso.setText("Todos estão dentro do orçamento.");
            lblAviso.setForeground(new Color(20, 120, 60));
        } else {
            String nomes = "";
            for (Participante participante : acima) {
                nomes += (nomes.isEmpty() ? "" : ", ") + participante.getNome();
            }
            lblAviso.setText("Acima do orçamento: " + nomes + ". O planejamento pode ser salvo assim, para revisão.");
            lblAviso.setForeground(new Color(180, 30, 30));
        }

        modeloSituacao.setRowCount(0);
        for (Participante participante : participantes) {
            modeloSituacao.addRow(new Object[] {
                    participante.getId(),
                    participante.getNome(),
                    planejamento.calcularTotal(participante),
                    participante.getOrcamento(),
                    planejamento.getSituacao(participante) });
        }

        // colunas: Despesa, Tipo, Custo e uma coluna para cada participante
        List<String> colunas = new ArrayList<>();
        colunas.add("Despesa");
        colunas.add("Tipo");
        colunas.add("Custo");
        for (Participante participante : participantes) {
            colunas.add(participante.getNome());
        }
        modeloDivisao.setColumnIdentifiers(colunas.toArray());
        modeloDivisao.setRowCount(0);

        for (Despesa despesa : despesas) {
            List<Object> linha = new ArrayList<>();
            linha.add(despesa.getDescricao());
            linha.add(despesa.getTipo());
            linha.add(despesa.getCustoTotal());
            for (Participante participante : participantes) {
                linha.add(despesa.getValorDe(participante)); // 0,00 se não participa
            }
            modeloDivisao.addRow(linha.toArray());
        }

        // última linha: o total de cada um, que tem que bater com a tabela de cima
        if (!despesas.isEmpty()) {
            List<Object> linha = new ArrayList<>();
            linha.add("Total");
            linha.add("");
            linha.add(planejamento.calcularTotal());
            for (Participante participante : participantes) {
                linha.add(planejamento.calcularTotal(participante));
            }
            modeloDivisao.addRow(linha.toArray());
        }
        tabelaDivisao.getColumnModel().getColumn(0).setPreferredWidth(200);
    }
}

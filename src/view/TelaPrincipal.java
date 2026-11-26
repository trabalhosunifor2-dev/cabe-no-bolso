package view;

import controller.PlanejamentoController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.DadosInvalidosException;
import model.Moeda;
import model.Participante;
import persistencia.ErroArquivoException;

public class TelaPrincipal extends JFrame {

    private PlanejamentoController controller;

    private JLabel lblPlanejamento = new JLabel();
    private PainelParticipantes painelParticipantes;
    private PainelDespesas painelDespesas;
    private PainelResumo painelResumo;
    private JFileChooser escolherArquivo = new JFileChooser(new File("."));

    public TelaPrincipal(PlanejamentoController controller) {
        this.controller = controller;

        painelParticipantes = new PainelParticipantes(this, controller);
        painelDespesas = new PainelDespesas(this, controller);
        painelResumo = new PainelResumo(controller);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Participantes", painelParticipantes);
        abas.addTab("Despesas", painelDespesas);
        abas.addTab("Resumo", painelResumo);

        lblPlanejamento.setFont(lblPlanejamento.getFont().deriveFont(Font.BOLD, 16f));
        JButton btnRenomear = new JButton("Alterar nome");
        btnRenomear.addActionListener(e -> renomear());
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        topo.add(lblPlanejamento);
        topo.add(btnRenomear);

        escolherArquivo.setFileFilter(new FileNameExtensionFilter("Planejamento (*.dat)", "dat"));

        setJMenuBar(criarMenu());
        add(topo, BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER);

        setSize(960, 620);
        setLocationRelativeTo(null);
        // o X da janela também pergunta se quer salvar
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                sair();
            }
        });

        atualizarTelas();
    }

    private JMenuBar criarMenu() {
        JMenuItem itemNovo = new JMenuItem("Novo planejamento");
        itemNovo.addActionListener(e -> novo());
        JMenuItem itemAbrir = new JMenuItem("Abrir...");
        itemAbrir.addActionListener(e -> abrir());
        JMenuItem itemSalvar = new JMenuItem("Salvar");
        itemSalvar.addActionListener(e -> salvar());
        JMenuItem itemSalvarComo = new JMenuItem("Salvar como...");
        itemSalvarComo.addActionListener(e -> salvarComo());
        JMenuItem itemSair = new JMenuItem("Sair");
        itemSair.addActionListener(e -> sair());

        JMenu menuArquivo = new JMenu("Arquivo");
        menuArquivo.add(itemNovo);
        menuArquivo.add(itemAbrir);
        menuArquivo.addSeparator();
        menuArquivo.add(itemSalvar);
        menuArquivo.add(itemSalvarComo);
        menuArquivo.addSeparator();
        menuArquivo.add(itemSair);

        JMenuBar barra = new JMenuBar();
        barra.add(menuArquivo);
        return barra;
    }

    // Chamado depois de qualquer alteração, para as três abas mostrarem os valores novos.
    public void atualizarTelas() {
        painelParticipantes.atualizar();
        painelDespesas.atualizar();
        painelResumo.atualizar();
        atualizarTitulo();
    }

    private void atualizarTitulo() {
        String nome = controller.getPlanejamento().getNome();
        String arquivo = controller.getArquivoAtual() == null ? "não salvo" : controller.getArquivoAtual().getName();
        String asterisco = controller.isAlterado() ? " *" : "";
        lblPlanejamento.setText("Planejamento: " + nome + asterisco);
        setTitle("Cabe no Bolso - " + nome + " (" + arquivo + ")" + asterisco);
    }

    public void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    private void renomear() {
        String nome = JOptionPane.showInputDialog(this, "Nome do planejamento:", controller.getPlanejamento().getNome());
        if (nome == null) {
            return; // cancelou
        }
        try {
            controller.renomearPlanejamento(nome);
            atualizarTelas();
        } catch (DadosInvalidosException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void novo() {
        if (podeDescartar()) {
            controller.novoPlanejamento();
            limparFormularios();
        }
    }

    private void abrir() {
        if (!podeDescartar()) {
            return;
        }
        if (escolherArquivo.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            abrir(escolherArquivo.getSelectedFile());
        }
    }

    public void abrir(File arquivo) {
        try {
            controller.abrir(arquivo);
            limparFormularios();
        } catch (ErroArquivoException e) {
            mostrarErro(e.getMessage() + "\nO planejamento que estava aberto foi mantido.");
        }
    }

    private void limparFormularios() {
        painelParticipantes.limpar();
        painelDespesas.limpar();
        atualizarTelas();
    }

    private void salvar() {
        if (controller.getArquivoAtual() == null) {
            salvarComo();
        } else {
            gravar(controller.getArquivoAtual());
        }
    }

    private void salvarComo() {
        if (escolherArquivo.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File arquivo = escolherArquivo.getSelectedFile();
        if (!arquivo.getName().endsWith(".dat")) {
            arquivo = new File(arquivo.getParentFile(), arquivo.getName() + ".dat");
        }
        if (arquivo.exists()) {
            int resposta = JOptionPane.showConfirmDialog(this, "O arquivo " + arquivo.getName()
                    + " já existe. Substituir?", "Salvar como", JOptionPane.YES_NO_OPTION);
            if (resposta != JOptionPane.YES_OPTION) {
                return;
            }
        }
        gravar(arquivo);
    }

    private void gravar(File arquivo) {
        try {
            controller.salvar(arquivo);
        } catch (ErroArquivoException e) {
            mostrarErro(e.getMessage());
            return;
        }
        atualizarTitulo();

        // Estar acima do orçamento não impede de salvar: fica registrado para revisão.
        List<Participante> acima = controller.getPlanejamento().getAcimaDoOrcamento();
        if (!acima.isEmpty()) {
            String nomes = "";
            for (Participante participante : acima) {
                nomes += "\n - " + participante.getNome() + ": excede em "
                        + Moeda.formatar(controller.getPlanejamento().calcularExcesso(participante));
            }
            JOptionPane.showMessageDialog(this, "Planejamento salvo para revisão. Acima do orçamento:" + nomes,
                    "Salvo", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Pergunta se quer salvar antes de perder as alterações. Devolve false se a pessoa cancelar.
    private boolean podeDescartar() {
        if (!controller.isAlterado()) {
            return true;
        }
        int resposta = JOptionPane.showConfirmDialog(this, "Existem alterações não salvas. Deseja salvar?",
                "Cabe no Bolso", JOptionPane.YES_NO_CANCEL_OPTION);
        if (resposta == JOptionPane.YES_OPTION) {
            salvar();
            return !controller.isAlterado();
        }
        return resposta == JOptionPane.NO_OPTION;
    }

    private void sair() {
        if (podeDescartar()) {
            System.exit(0);
        }
    }
}

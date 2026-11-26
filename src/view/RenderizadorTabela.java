package view;

import java.awt.Color;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import model.Moeda;

// Usado em todas as tabelas: valores (Double) aparecem como "75,00", alinhados à direita,
// e a situação fica vermelha quando excede o orçamento e verde quando está dentro.
public class RenderizadorTabela extends DefaultTableCellRenderer {

    private static final Color VERMELHO = new Color(180, 30, 30);
    private static final Color VERDE = new Color(20, 120, 60);

    @Override
    public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionado,
            boolean foco, int linha, int coluna) {
        Object texto = valor;
        if (valor instanceof Double) {
            texto = Moeda.formatarSemSimbolo((Double) valor);
        }
        super.getTableCellRendererComponent(tabela, texto, selecionado, foco, linha, coluna);

        setHorizontalAlignment(valor instanceof Double ? RIGHT : LEFT);
        setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 8)); // espaço entre as colunas

        if (!selecionado) {
            setForeground(tabela.getForeground());
            if (valor instanceof String && ((String) valor).startsWith("Excede")) {
                setForeground(VERMELHO);
            } else if (valor instanceof String && ((String) valor).startsWith("Dentro")) {
                setForeground(VERDE);
            }
        }
        return this;
    }
}

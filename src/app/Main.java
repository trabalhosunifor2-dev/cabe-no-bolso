package app;

import controller.PlanejamentoController;
import java.io.File;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import persistencia.Arquivo;
import view.TelaPrincipal;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // fica com a aparência padrão do Swing
            }
            PlanejamentoController controller = new PlanejamentoController(new Arquivo());
            TelaPrincipal tela = new TelaPrincipal(controller);
            tela.setVisible(true);

            // dá para passar um arquivo .dat para já abrir: java -cp out app.Main dados/passeio-da-turma.dat
            if (args.length > 0) {
                tela.abrir(new File(args[0]));
            }
        });
    }
}

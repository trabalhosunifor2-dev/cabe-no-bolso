package persistencia;

import java.io.File;
import model.Planejamento;

// Operações de salvar e carregar. O controller usa só esta interface, não a classe Arquivo.
public interface Persistencia {

    void salvar(Planejamento planejamento, File arquivo) throws ErroArquivoException;

    Planejamento carregar(File arquivo) throws ErroArquivoException;
}

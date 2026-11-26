package persistencia;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import model.Planejamento;

/*
 * Salva e carrega o planejamento por serialização.
 *
 * Grava só o objeto Planejamento, com um writeObject. O Java grava junto tudo que está dentro
 * dele (participantes e despesas) e, quando o mesmo objeto aparece mais de uma vez (a Ana na
 * lista de participantes e a Ana dentro das despesas), grava uma vez só. Ao carregar, os
 * vínculos voltam iguais e nada fica duplicado.
 */
public class Arquivo implements Persistencia {

    @Override
    public void salvar(Planejamento planejamento, File arquivo) throws ErroArquivoException {
        // try-with-resources: o arquivo é fechado mesmo se der erro no meio
        try (ObjectOutputStream saida = new ObjectOutputStream(new FileOutputStream(arquivo))) {
            saida.writeObject(planejamento);
        } catch (IOException e) {
            throw new ErroArquivoException("Não foi possível salvar o arquivo " + arquivo.getName() + ".", e);
        }
    }

    @Override
    public Planejamento carregar(File arquivo) throws ErroArquivoException {
        if (!arquivo.exists()) {
            throw new ErroArquivoException("O arquivo " + arquivo.getName() + " não foi encontrado.");
        }
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(arquivo))) {
            Object lido = entrada.readObject();
            if (!(lido instanceof Planejamento)) {
                throw new ErroArquivoException("O arquivo " + arquivo.getName()
                        + " não é um planejamento salvo por este programa.");
            }
            return (Planejamento) lido;
        } catch (IOException | ClassNotFoundException e) {
            // arquivo vazio, cortado, de outro programa ou de uma versão antiga das classes
            throw new ErroArquivoException("O arquivo " + arquivo.getName()
                    + " está vazio, corrompido ou não é um planejamento salvo por este programa.", e);
        }
    }
}

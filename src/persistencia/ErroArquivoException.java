package persistencia;

// Problema ao salvar ou abrir um arquivo. A mensagem aparece para o usuário.
public class ErroArquivoException extends Exception {

    public ErroArquivoException(String mensagem) {
        super(mensagem);
    }

    public ErroArquivoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}

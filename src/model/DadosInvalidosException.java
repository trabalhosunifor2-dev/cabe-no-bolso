package model;

// Usada quando um dado digitado é inválido ou quando uma regra do planejamento não é respeitada.
// A mensagem aparece para o usuário, então deve explicar o que está errado.
public class DadosInvalidosException extends Exception {

    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }
}

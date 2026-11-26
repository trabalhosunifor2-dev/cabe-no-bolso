package model;

import java.io.Serializable;

public class Participante implements Serializable {

    private static final long serialVersionUID = 1L;

    // O id é o código do participante. Não tem setId: o código não pode mudar depois do
    // cadastro, porque é ele que identifica o participante (e decide quem recebe os centavos).
    private int id;
    private String nome;
    private double orcamento;

    public Participante(int id, String nome, double orcamento) throws DadosInvalidosException {
        if (id <= 0) {
            throw new DadosInvalidosException("O código deve ser um número inteiro maior que zero.");
        }
        validarNome(nome);
        validarOrcamento(orcamento);
        this.id = id;
        this.nome = nome.trim();
        this.orcamento = orcamento;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public double getOrcamento() {
        return orcamento;
    }

    public void setNome(String nome) throws DadosInvalidosException {
        validarNome(nome);
        this.nome = nome.trim();
    }

    public void setOrcamento(double orcamento) throws DadosInvalidosException {
        validarOrcamento(orcamento);
        this.orcamento = orcamento;
    }

    // Públicos para o Planejamento conferir nome e orçamento juntos antes de alterar qualquer um.
    public static void validarNome(String nome) throws DadosInvalidosException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new DadosInvalidosException("Informe o nome do participante.");
        }
    }

    public static void validarOrcamento(double orcamento) throws DadosInvalidosException {
        if (orcamento < 0) {
            throw new DadosInvalidosException("O orçamento não pode ser negativo.");
        }
    }

    // Dois objetos com o mesmo código representam o mesmo participante.
    @Override
    public boolean equals(Object outro) {
        if (!(outro instanceof Participante)) {
            return false;
        }
        return id == ((Participante) outro).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return id + " - " + nome;
    }
}

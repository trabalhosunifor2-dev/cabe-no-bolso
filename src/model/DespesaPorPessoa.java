package model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Cada participante escolhido paga o valor informado (ex.: ingresso, almoço).
public class DespesaPorPessoa extends Despesa {

    private static final long serialVersionUID = 1L;

    public static final String TIPO = "Por pessoa";

    public DespesaPorPessoa(String descricao, double valor, List<Participante> participantes)
            throws DadosInvalidosException {
        super(descricao, valor, participantes);
    }

    @Override
    public Map<Participante, Double> calcularDivisao() {
        Map<Participante, Double> divisao = new LinkedHashMap<>();
        for (Participante participante : getParticipantes()) {
            divisao.put(participante, getValor());
        }
        return divisao;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }
}

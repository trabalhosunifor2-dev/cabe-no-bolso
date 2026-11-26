package model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// O valor informado é dividido entre os participantes escolhidos.
public class DespesaFixa extends Despesa {

    private static final long serialVersionUID = 1L;

    public static final String TIPO = "Fixa";

    public DespesaFixa(String descricao, double valor, List<Participante> participantes)
            throws DadosInvalidosException {
        super(descricao, valor, participantes);
    }

    @Override
    public Map<Participante, Double> calcularDivisao() {
        List<Participante> lista = getParticipantes(); // já vem em ordem de código
        long totalCentavos = Moeda.centavos(getValor());
        long parte = totalCentavos / lista.size();
        long sobra = totalCentavos % lista.size();

        // Ex.: R$ 100,00 para 3 = 3333 centavos para cada e sobra 1 centavo.
        // Os centavos que sobram vão um para cada, começando pelo menor código.
        Map<Participante, Double> divisao = new LinkedHashMap<>();
        for (Participante participante : lista) {
            long centavos = parte;
            if (sobra > 0) {
                centavos++;
                sobra--;
            }
            divisao.put(participante, Moeda.reais(centavos));
        }
        return divisao;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }
}

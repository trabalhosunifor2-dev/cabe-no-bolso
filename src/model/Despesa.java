package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public abstract class Despesa implements Serializable {

    private static final long serialVersionUID = 1L;

    private String descricao;
    private double valor;
    private List<Participante> participantes;

    // Sem setters: para editar, o Planejamento troca a despesa por uma nova. Assim os dados são
    // sempre validados pelo construtor e dá para mudar até o tipo (fixa ou por pessoa).
    public Despesa(String descricao, double valor, List<Participante> participantes) throws DadosInvalidosException {
        if (descricao == null || descricao.trim().isEmpty()) {
            throw new DadosInvalidosException("Informe a descrição da despesa.");
        }
        if (valor <= 0) {
            throw new DadosInvalidosException("O valor da despesa deve ser maior que zero.");
        }
        if (participantes == null || participantes.isEmpty()) {
            throw new DadosInvalidosException("Escolha pelo menos um participante para a despesa.");
        }
        Set<Integer> codigos = new HashSet<>();
        for (Participante participante : participantes) {
            if (!codigos.add(participante.getId())) {
                throw new DadosInvalidosException(participante.getNome() + " foi escolhido(a) mais de uma vez.");
            }
        }
        this.descricao = descricao.trim();
        this.valor = valor;
        // Guarda uma cópia (quem passou a lista não consegue mudar a despesa por fora) e já
        // ordena pelo código, que é a ordem usada para distribuir os centavos.
        this.participantes = new ArrayList<>(participantes);
        this.participantes.sort(Comparator.comparingInt(Participante::getId));
    }

    public String getDescricao() {
        return descricao;
    }

    public double getValor() {
        return valor;
    }

    public List<Participante> getParticipantes() {
        return Collections.unmodifiableList(participantes);
    }

    public boolean temParticipante(Participante participante) {
        return participantes.contains(participante);
    }

    // Quanto o participante paga nesta despesa (zero se ele não participa).
    public double getValorDe(Participante participante) {
        Double parte = calcularDivisao().get(participante);
        if (parte == null) {
            return 0;
        }
        return parte;
    }

    // Soma do que todos pagam. Na fixa é o próprio valor; na por pessoa é o valor vezes o número de pessoas.
    public double getCustoTotal() {
        long total = 0;
        for (double parte : calcularDivisao().values()) {
            total += Moeda.centavos(parte);
        }
        return Moeda.reais(total);
    }

    // "Fixa" ou "Por pessoa", para mostrar na tela.
    public abstract String getTipo();

    // MÉTODO ABSTRATO: obriga as classes filhas a definirem como a conta é dividida.
    // Devolve quanto cada participante paga, em ordem de código.
    public abstract Map<Participante, Double> calcularDivisao();
}

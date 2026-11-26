package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/*
 * A atividade que está sendo planejada, com seus participantes e despesas.
 * As regras que envolvem mais de uma classe ficam aqui (código repetido, participante que não
 * está cadastrado, remover alguém que está numa despesa...).
 *
 * Os totais não ficam guardados em atributos: são calculados na hora, a partir das despesas.
 * Por isso continuam certos depois de editar ou excluir qualquer coisa.
 */
public class Planejamento implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nome;
    // ArrayList nas duas: são poucos itens, e a lista mantém a ordem que aparece nas telas.
    // Os participantes ficam ordenados pelo código; as despesas, na ordem em que foram incluídas.
    private List<Participante> participantes = new ArrayList<>();
    private List<Despesa> despesas = new ArrayList<>();

    public Planejamento() {
        this.nome = "Novo planejamento";
    }

    public Planejamento(String nome) throws DadosInvalidosException {
        setNome(nome);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) throws DadosInvalidosException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new DadosInvalidosException("Informe o nome do planejamento.");
        }
        this.nome = nome.trim();
    }

    // ===== Participantes =====

    public void adicionarParticipante(Participante participante) throws DadosInvalidosException {
        Participante existente = buscarParticipante(participante.getId());
        if (existente != null) {
            throw new DadosInvalidosException("Já existe um participante com o código " + participante.getId()
                    + " (" + existente.getNome() + ").");
        }
        participantes.add(participante);
        participantes.sort(Comparator.comparingInt(Participante::getId));
    }

    // Devolve null se não achar.
    public Participante buscarParticipante(int id) {
        for (Participante participante : participantes) {
            if (participante.getId() == id) {
                return participante;
            }
        }
        return null;
    }

    public void alterarParticipante(int id, String nome, double orcamento) throws DadosInvalidosException {
        Participante participante = buscarParticipante(id);
        if (participante == null) {
            throw new DadosInvalidosException("Não existe participante com o código " + id + ".");
        }
        // Confere os dois antes de mudar qualquer um, para não ficar alterado pela metade.
        Participante.validarNome(nome);
        Participante.validarOrcamento(orcamento);
        participante.setNome(nome);
        participante.setOrcamento(orcamento);
    }

    public void removerParticipante(int id) throws DadosInvalidosException {
        Participante participante = buscarParticipante(id);
        if (participante == null) {
            throw new DadosInvalidosException("Não existe participante com o código " + id + ".");
        }
        for (Despesa despesa : despesas) {
            if (despesa.temParticipante(participante)) {
                throw new DadosInvalidosException(participante.getNome() + " está na despesa \""
                        + despesa.getDescricao() + "\" e não pode ser removido(a). "
                        + "Tire o participante das despesas primeiro.");
            }
        }
        participantes.remove(participante);
    }

    public List<Participante> getParticipantes() {
        return Collections.unmodifiableList(participantes);
    }

    // ===== Despesas =====

    public void incluirDespesa(Despesa despesa) throws DadosInvalidosException {
        conferirParticipantes(despesa);
        despesas.add(despesa);
    }

    // A despesa nova fica na mesma posição da antiga.
    public void editarDespesa(int posicao, Despesa nova) throws DadosInvalidosException {
        conferirPosicao(posicao);
        conferirParticipantes(nova);
        despesas.set(posicao, nova);
    }

    public void excluirDespesa(int posicao) throws DadosInvalidosException {
        conferirPosicao(posicao);
        despesas.remove(posicao);
    }

    public List<Despesa> getDespesas() {
        return Collections.unmodifiableList(despesas);
    }

    // Todo participante da despesa tem que ser o mesmo objeto que está cadastrado aqui
    // (por isso o != em vez de equals). Assim, se o nome ou o orçamento mudar, a despesa vê.
    private void conferirParticipantes(Despesa despesa) throws DadosInvalidosException {
        for (Participante participante : despesa.getParticipantes()) {
            if (buscarParticipante(participante.getId()) != participante) {
                throw new DadosInvalidosException(participante.getNome()
                        + " não está cadastrado(a) neste planejamento.");
            }
        }
    }

    private void conferirPosicao(int posicao) throws DadosInvalidosException {
        if (posicao < 0 || posicao >= despesas.size()) {
            throw new DadosInvalidosException("Escolha uma despesa da lista.");
        }
    }

    // ===== Cálculos =====

    // Custo total do planejamento (soma de todas as despesas).
    public double calcularTotal() {
        long total = 0;
        for (Despesa despesa : despesas) {
            total += Moeda.centavos(despesa.getCustoTotal());
        }
        return Moeda.reais(total);
    }

    // Total individual: o que o participante paga somando todas as despesas.
    public double calcularTotal(Participante participante) {
        long total = 0;
        for (Despesa despesa : despesas) {
            total += Moeda.centavos(despesa.getValorDe(participante));
        }
        return Moeda.reais(total);
    }

    // true = dentro do orçamento. Total igual ao orçamento também está dentro.
    public boolean verificarOrcamento(Participante participante) {
        return Moeda.centavos(calcularTotal(participante)) <= Moeda.centavos(participante.getOrcamento());
    }

    // Quanto passou do orçamento (zero se está dentro).
    public double calcularExcesso(Participante participante) {
        long diferenca = Moeda.centavos(calcularTotal(participante)) - Moeda.centavos(participante.getOrcamento());
        if (diferenca <= 0) {
            return 0;
        }
        return Moeda.reais(diferenca);
    }

    public String getSituacao(Participante participante) {
        if (verificarOrcamento(participante)) {
            return "Dentro do orçamento";
        }
        return "Excede em " + Moeda.formatar(calcularExcesso(participante));
    }

    public List<Participante> getAcimaDoOrcamento() {
        List<Participante> acima = new ArrayList<>();
        for (Participante participante : participantes) {
            if (!verificarOrcamento(participante)) {
                acima.add(participante);
            }
        }
        return acima;
    }
}

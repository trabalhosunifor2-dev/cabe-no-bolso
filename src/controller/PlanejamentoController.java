package controller;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import model.DadosInvalidosException;
import model.Despesa;
import model.DespesaFixa;
import model.DespesaPorPessoa;
import model.Moeda;
import model.Participante;
import model.Planejamento;
import persistencia.ErroArquivoException;
import persistencia.Persistencia;

/*
 * Recebe as ações das telas e passa para o modelo. Converte o texto digitado (código, valores)
 * para os tipos do modelo; quem confere as regras e faz as contas é o modelo. Quando algo está
 * errado, a exceção volta para a tela, que mostra a mensagem.
 */
public class PlanejamentoController {

    private Persistencia persistencia;
    private Planejamento planejamento;
    private File arquivoAtual;
    private boolean alterado;

    // Recebe a interface: o controller não sabe que por trás está a classe Arquivo.
    public PlanejamentoController(Persistencia persistencia) {
        this.persistencia = persistencia;
        this.planejamento = new Planejamento();
    }

    public Planejamento getPlanejamento() {
        return planejamento;
    }

    public File getArquivoAtual() {
        return arquivoAtual;
    }

    public boolean isAlterado() {
        return alterado;
    }

    public void renomearPlanejamento(String nome) throws DadosInvalidosException {
        planejamento.setNome(nome);
        alterado = true;
    }

    // ===== Participantes =====

    public void cadastrarParticipante(String codigo, String nome, String orcamento) throws DadosInvalidosException {
        int id = converterCodigo(codigo);
        double valor = Moeda.converter(orcamento, "orçamento");
        planejamento.adicionarParticipante(new Participante(id, nome, valor));
        alterado = true;
    }

    public void alterarParticipante(int id, String nome, String orcamento) throws DadosInvalidosException {
        planejamento.alterarParticipante(id, nome, Moeda.converter(orcamento, "orçamento"));
        alterado = true;
    }

    public void removerParticipante(int id) throws DadosInvalidosException {
        planejamento.removerParticipante(id);
        alterado = true;
    }

    // ===== Despesas =====

    public void incluirDespesa(String descricao, String valor, String tipo, List<Integer> codigos)
            throws DadosInvalidosException {
        planejamento.incluirDespesa(criarDespesa(descricao, valor, tipo, codigos));
        alterado = true;
    }

    public void editarDespesa(int posicao, String descricao, String valor, String tipo, List<Integer> codigos)
            throws DadosInvalidosException {
        planejamento.editarDespesa(posicao, criarDespesa(descricao, valor, tipo, codigos));
        alterado = true;
    }

    public void excluirDespesa(int posicao) throws DadosInvalidosException {
        planejamento.excluirDespesa(posicao);
        alterado = true;
    }

    private Despesa criarDespesa(String descricao, String valorTexto, String tipo, List<Integer> codigos)
            throws DadosInvalidosException {
        double valor = Moeda.converter(valorTexto, "valor da despesa");
        List<Participante> escolhidos = new ArrayList<>();
        for (int codigo : codigos) {
            Participante participante = planejamento.buscarParticipante(codigo);
            if (participante == null) {
                throw new DadosInvalidosException("Não existe participante com o código " + codigo + ".");
            }
            escolhidos.add(participante);
        }
        if (DespesaPorPessoa.TIPO.equals(tipo)) {
            return new DespesaPorPessoa(descricao, valor, escolhidos);
        }
        return new DespesaFixa(descricao, valor, escolhidos);
    }

    // ===== Arquivo =====

    public void novoPlanejamento() {
        planejamento = new Planejamento();
        arquivoAtual = null;
        alterado = false;
    }

    public void abrir(File arquivo) throws ErroArquivoException {
        // Se carregar der erro, a exceção sai antes da troca e o planejamento atual continua.
        Planejamento carregado = persistencia.carregar(arquivo);
        planejamento = carregado;
        arquivoAtual = arquivo;
        alterado = false;
    }

    public void salvar(File arquivo) throws ErroArquivoException {
        persistencia.salvar(planejamento, arquivo);
        arquivoAtual = arquivo;
        alterado = false;
    }

    private int converterCodigo(String texto) throws DadosInvalidosException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new DadosInvalidosException("Informe o código do participante.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new DadosInvalidosException("O código precisa ser um número inteiro, por exemplo 1.");
        }
    }
}

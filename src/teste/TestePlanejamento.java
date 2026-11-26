package teste;

import controller.PlanejamentoController;
import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import model.DadosInvalidosException;
import model.Despesa;
import model.DespesaFixa;
import model.DespesaPorPessoa;
import model.Moeda;
import model.Participante;
import model.Planejamento;
import persistencia.Arquivo;
import persistencia.ErroArquivoException;

// Testes do planejamento completo (regras, validações e arquivo), passando pelo controller
// como a tela faz. O TesteRateio cuida só da divisão das despesas.
public class TestePlanejamento {

    private static int falhas = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("== Caso de referência pelo controller ==");
        PlanejamentoController controller = casoDeReferencia();
        Planejamento planejamento = controller.getPlanejamento();
        conferirTotais(planejamento, "Ana 75,00 | Bruno 60,00 | Carla 75,00");
        conferir("Custo total", "210,00", valor(planejamento.calcularTotal()));
        conferir("Situação da Ana", "Excede em R$ 5,00", planejamento.getSituacao(ana(planejamento)));
        conferir("Situação do Bruno (igual ao orçamento)", "Dentro do orçamento",
                planejamento.getSituacao(planejamento.buscarParticipante(2)));
        conferir("Situação da Carla", "Excede em R$ 5,00",
                planejamento.getSituacao(planejamento.buscarParticipante(3)));

        System.out.println();
        System.out.println("== Entradas inválidas (tem que recusar e não mudar nada) ==");
        String antes = fotografia(planejamento);
        List<Integer> todos = Arrays.asList(1, 2, 3);
        List<Integer> ninguem = new ArrayList<>();
        recusar("Despesa sem participantes", () -> controller.incluirDespesa("Lanche", "15", "Fixa", ninguem));
        recusar("Despesa com valor negativo", () -> controller.incluirDespesa("Lanche", "-10", "Fixa", todos));
        recusar("Despesa com valor zero", () -> controller.incluirDespesa("Lanche", "0", "Fixa", todos));
        recusar("Despesa com valor vazio", () -> controller.incluirDespesa("Lanche", "", "Fixa", todos));
        recusar("Despesa sem descrição", () -> controller.incluirDespesa("", "15", "Fixa", todos));
        recusar("Despesa com valor em texto", () -> controller.incluirDespesa("Lanche", "quinze", "Fixa", todos));
        recusar("Valor com três casas decimais", () -> controller.incluirDespesa("Lanche", "1,555", "Fixa", todos));
        recusar("Participante que não existe", () -> controller.incluirDespesa("Lanche", "15", "Fixa",
                Arrays.asList(1, 9)));
        recusar("Participante repetido", () -> controller.incluirDespesa("Lanche", "15", "Fixa",
                Arrays.asList(1, 1)));
        recusar("Código repetido", () -> controller.cadastrarParticipante("1", "Davi", "50"));
        recusar("Código vazio", () -> controller.cadastrarParticipante("", "Davi", "50"));
        recusar("Código em texto", () -> controller.cadastrarParticipante("um", "Davi", "50"));
        recusar("Código zero", () -> controller.cadastrarParticipante("0", "Davi", "50"));
        recusar("Nome vazio", () -> controller.cadastrarParticipante("4", " ", "50"));
        recusar("Orçamento negativo", () -> controller.cadastrarParticipante("4", "Davi", "-1"));
        recusar("Alterar Ana com orçamento inválido", () -> controller.alterarParticipante(1, "Ana Maria", "abc"));
        recusar("Editar despesa com valor negativo", () -> controller.editarDespesa(0, "Transporte", "-90",
                "Fixa", todos));
        recusar("Remover Bruno, que está em despesas", () -> controller.removerParticipante(2));
        conferir("Dados continuam iguais", antes, fotografia(planejamento));

        System.out.println();
        System.out.println("== Alterações ==");
        controller.alterarParticipante(1, "Ana", "80,00");
        conferir("Ana com orçamento de R$ 80,00", "Dentro do orçamento", planejamento.getSituacao(ana(planejamento)));
        controller.alterarParticipante(1, "Ana", "70,00");
        controller.editarDespesa(3, "Sobremesa", "10,00", DespesaFixa.TIPO, todos); // por pessoa -> fixa
        conferir("Sobremesa passou a ser fixa", "Fixa", planejamento.getDespesas().get(3).getTipo());
        conferir("Custo total depois da edição", "190,00", valor(planejamento.calcularTotal()));
        controller.excluirDespesa(2); // atividade recreativa
        controller.editarDespesa(2, "Sobremesa", "10,00", DespesaPorPessoa.TIPO, todos); // volta ao original
        conferirTotais(planejamento, "Ana 60,00 | Bruno 60,00 | Carla 60,00");
        conferir("Custo total sem a atividade", "180,00", valor(planejamento.calcularTotal()));
        controller.alterarParticipante(1, "Ana Paula", "70,00");
        conferir("Nome novo aparece dentro da despesa", "Ana Paula",
                planejamento.getDespesas().get(0).getParticipantes().get(0).getNome());
        controller.cadastrarParticipante("4", "Davi", "50");
        controller.removerParticipante(4);
        conferir("Remover quem não está em despesas", "3 participantes", planejamento.getParticipantes().size()
                + " participantes");

        System.out.println();
        System.out.println("== Salvar e abrir de novo ==");
        File arquivo = File.createTempFile("planejamento-teste", ".dat");
        arquivo.deleteOnExit();
        PlanejamentoController original = casoDeReferencia();
        original.salvar(arquivo);
        PlanejamentoController reaberto = new PlanejamentoController(new Arquivo()); // "reiniciou o programa"
        reaberto.abrir(arquivo);
        Planejamento carregado = reaberto.getPlanejamento();
        conferir("Dados iguais aos salvos", fotografia(original.getPlanejamento()), fotografia(carregado));
        conferirTotais(carregado, "Ana 75,00 | Bruno 60,00 | Carla 75,00");
        boolean mesmoObjeto = ana(carregado) == carregado.getDespesas().get(0).getParticipantes().get(0);
        conferir("Ana da despesa é o mesmo objeto da lista", "true", String.valueOf(mesmoObjeto));
        reaberto.salvar(arquivo);
        reaberto.abrir(arquivo);
        conferir("Salvar e abrir de novo não duplica", "3 participantes e 4 despesas",
                reaberto.getPlanejamento().getParticipantes().size() + " participantes e "
                        + reaberto.getPlanejamento().getDespesas().size() + " despesas");

        System.out.println();
        System.out.println("== Problema no arquivo (tem que avisar e manter o planejamento aberto) ==");
        antes = fotografia(controller.getPlanejamento());
        File naoExiste = new File(arquivo.getParentFile(), "nao-existe-" + System.nanoTime() + ".dat");
        recusar("Arquivo que não existe", () -> controller.abrir(naoExiste));
        File texto = File.createTempFile("texto", ".dat");
        texto.deleteOnExit();
        Files.write(texto.toPath(), "isto não é um planejamento".getBytes("UTF-8"));
        recusar("Arquivo de texto", () -> controller.abrir(texto));
        File vazio = File.createTempFile("vazio", ".dat");
        vazio.deleteOnExit();
        recusar("Arquivo vazio", () -> controller.abrir(vazio));
        File outroObjeto = File.createTempFile("outro", ".dat");
        outroObjeto.deleteOnExit();
        try (ObjectOutputStream saida = new ObjectOutputStream(new FileOutputStream(outroObjeto))) {
            saida.writeObject("uma String");
        }
        recusar("Arquivo com outro objeto", () -> controller.abrir(outroObjeto));
        try (RandomAccessFile cortar = new RandomAccessFile(arquivo, "rw")) {
            cortar.setLength(cortar.length() / 2);
        }
        recusar("Arquivo cortado pela metade", () -> controller.abrir(arquivo));
        conferir("Planejamento aberto continua igual", antes, fotografia(controller.getPlanejamento()));
        controller.novoPlanejamento();
        conferir("Novo planejamento começa vazio", "0 participantes",
                controller.getPlanejamento().getParticipantes().size() + " participantes");

        System.out.println();
        System.out.println("== Cenário da equipe: viagem à praia ==");
        Planejamento praia = cenarioDaEquipe().getPlanejamento();
        conferir("Guarda-sol (R$ 37,40 para os códigos 2, 3 e 4)", "12,47 | 12,47 | 12,46",
                divisao(praia, 3));
        conferirTotais(praia, "João 143,75 | Maria 156,22 | Pedro 116,22 | Lucas 116,21");
        conferir("Custo total", "532,40", valor(praia.calcularTotal()));
        conferir("Situação da Maria", "Excede em R$ 36,22", praia.getSituacao(praia.buscarParticipante(2)));
        conferir("Situação do Pedro", "Excede em R$ 26,22", praia.getSituacao(praia.buscarParticipante(3)));
        conferir("Situação do Lucas", "Dentro do orçamento", praia.getSituacao(praia.buscarParticipante(4)));

        System.out.println();
        if (falhas == 0) {
            System.out.println("Todos os testes passaram.");
        } else {
            System.out.println(falhas + " teste(s) falharam.");
            System.exit(1);
        }
    }

    // Caso da seção 4 da proposta, cadastrado pelo controller como na tela.
    public static PlanejamentoController casoDeReferencia() throws Exception {
        PlanejamentoController controller = new PlanejamentoController(new Arquivo());
        controller.renomearPlanejamento("Passeio da turma");
        controller.cadastrarParticipante("1", "Ana", "70,00");
        controller.cadastrarParticipante("2", "Bruno", "60,00");
        controller.cadastrarParticipante("3", "Carla", "70,00");
        controller.incluirDespesa("Transporte", "90,00", DespesaFixa.TIPO, Arrays.asList(1, 2, 3));
        controller.incluirDespesa("Almoço", "20,00", DespesaPorPessoa.TIPO, Arrays.asList(1, 2, 3));
        controller.incluirDespesa("Atividade recreativa", "30,00", DespesaFixa.TIPO, Arrays.asList(1, 3));
        controller.incluirDespesa("Sobremesa", "10,00", DespesaPorPessoa.TIPO, Arrays.asList(1, 2, 3));
        return controller;
    }

    // Nosso cenário (contas feitas à mão em docs/testes.md).
    public static PlanejamentoController cenarioDaEquipe() throws Exception {
        PlanejamentoController controller = new PlanejamentoController(new Arquivo());
        controller.renomearPlanejamento("Viagem à praia");
        controller.cadastrarParticipante("1", "João", "150,00");
        controller.cadastrarParticipante("2", "Maria", "120,00");
        controller.cadastrarParticipante("3", "Pedro", "90,00");
        controller.cadastrarParticipante("4", "Lucas", "120,00");
        controller.incluirDespesa("Van", "250,00", DespesaFixa.TIPO, Arrays.asList(1, 2, 3, 4));
        controller.incluirDespesa("Almoço", "35,00", DespesaPorPessoa.TIPO, Arrays.asList(1, 2, 3, 4));
        controller.incluirDespesa("Passeio de barco", "40,00", DespesaPorPessoa.TIPO, Arrays.asList(1, 2));
        controller.incluirDespesa("Guarda-sol e cadeiras", "37,40", DespesaFixa.TIPO, Arrays.asList(2, 3, 4));
        controller.incluirDespesa("Protetor solar", "25,00", DespesaFixa.TIPO, Arrays.asList(1, 2, 3, 4));
        return controller;
    }

    private interface Acao {
        void executar() throws Exception;
    }

    // A ação tem que dar erro (com mensagem) para o teste passar.
    private static void recusar(String nome, Acao acao) {
        try {
            acao.executar();
            falhas = falhas + 1;
            System.out.println("FALHOU | " + nome + " | foi aceito, mas devia ser recusado");
        } catch (DadosInvalidosException | ErroArquivoException e) {
            System.out.println("OK | " + nome + " | recusado: " + e.getMessage());
        } catch (Exception e) {
            // qualquer outro erro (NullPointerException etc.) é bug, não recusa
            falhas = falhas + 1;
            System.out.println("FALHOU | " + nome + " | erro inesperado: " + e);
        }
    }

    private static void conferir(String nome, String esperado, String obtido) {
        if (esperado.equals(obtido)) {
            // textos grandes (fotografia) não são impressos inteiros
            System.out.println("OK | " + nome + (obtido.length() > 60 ? "" : " | " + obtido));
        } else {
            falhas = falhas + 1;
            System.out.println("FALHOU | " + nome + " | esperado " + esperado + " | obtido " + obtido);
        }
    }

    private static void conferirTotais(Planejamento planejamento, String esperado) {
        String obtido = "";
        for (Participante participante : planejamento.getParticipantes()) {
            obtido += (obtido.isEmpty() ? "" : " | ") + participante.getNome() + " "
                    + valor(planejamento.calcularTotal(participante));
        }
        conferir("Totais", esperado, obtido);
    }

    private static String divisao(Planejamento planejamento, int posicao) {
        String texto = "";
        for (double parte : planejamento.getDespesas().get(posicao).calcularDivisao().values()) {
            texto += (texto.isEmpty() ? "" : " | ") + valor(parte);
        }
        return texto;
    }

    private static Participante ana(Planejamento planejamento) {
        return planejamento.buscarParticipante(1);
    }

    private static String valor(double valor) {
        return Moeda.formatarSemSimbolo(valor);
    }

    // Tudo o que o planejamento tem num texto só, para comparar antes e depois.
    private static String fotografia(Planejamento planejamento) {
        String texto = planejamento.getNome();
        for (Participante participante : planejamento.getParticipantes()) {
            texto += " / " + participante + " " + valor(participante.getOrcamento()) + " "
                    + valor(planejamento.calcularTotal(participante));
        }
        for (Despesa despesa : planejamento.getDespesas()) {
            texto += " / " + despesa.getDescricao() + " " + despesa.getTipo() + " " + valor(despesa.getValor())
                    + " " + despesa.getParticipantes();
        }
        return texto;
    }
}

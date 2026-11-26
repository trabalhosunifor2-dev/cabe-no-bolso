package teste;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import model.Despesa;
import model.DespesaFixa;
import model.DespesaPorPessoa;
import model.Participante;

public class TesteRateio {

    private static int falhas = 0;

    public static void main(String[] args) throws Exception {
        Participante ana = new Participante(1, "Ana", 70.00);
        Participante bruno = new Participante(2, "Bruno", 60.00);
        Participante carla = new Participante(3, "Carla", 70.00);
        List<Participante> todos = Arrays.asList(ana, bruno, carla);

        List<Despesa> despesas = new ArrayList<>();
        despesas.add(new DespesaFixa("Transporte", 90.00, todos));
        despesas.add(new DespesaPorPessoa("Almoço", 20.00, todos));
        despesas.add(new DespesaFixa("Atividade recreativa", 30.00, Arrays.asList(ana, carla)));
        despesas.add(new DespesaPorPessoa("Sobremesa", 10.00, todos));

        System.out.println("== Caso de referência ==");
        for (Despesa despesa : despesas) {
            imprimirDivisao(despesa, todos);
        }
        conferir("Total da Ana", 7500, totalDoParticipante(despesas, ana));
        conferir("Total do Bruno", 6000, totalDoParticipante(despesas, bruno));
        conferir("Total da Carla", 7500, totalDoParticipante(despesas, carla));
        conferir("Custo total", 21000, custoTotal(despesas));
        for (Participante participante : todos) {
            imprimirSituacao(despesas, participante);
        }

        System.out.println();
        System.out.println("== Centavos no rateio (R$ 100,00 para os códigos 1, 2 e 3) ==");
        // A lista vai fora de ordem de propósito: quem recebe o centavo é o menor id
        Despesa cem = new DespesaFixa("Despesa de teste", 100.00, Arrays.asList(carla, ana, bruno));
        Map<Participante, Double> divisao = cem.calcularDivisao();
        conferir("Código 1", 3334, centavos(divisao.get(ana)));
        conferir("Código 2", 3333, centavos(divisao.get(bruno)));
        conferir("Código 3", 3333, centavos(divisao.get(carla)));
        conferir("Soma", 10000, custoTotal(Arrays.asList(cem)));
        
        System.out.println();
        System.out.println("== Centavos no rateio (R$ 7,00 para os códigos 1, 2 e 3) ==");
        Despesa sete = new DespesaFixa("Despesa de R$ 7,00", 7.00, Arrays.asList(ana, bruno, carla));
        Map<Participante, Double> divisaoSete = sete.calcularDivisao();
        conferir("Código 1", 234, centavos(divisaoSete.get(ana)));
        conferir("Código 2", 233, centavos(divisaoSete.get(bruno)));
        conferir("Código 3", 233, centavos(divisaoSete.get(carla)));
        conferir("Soma", 700, custoTotal(Arrays.asList(sete)));
        
        System.out.println();
        System.out.println("== Despesa por pessoa (R$ 15,00 para os códigos 1 e 2) ==");
        Despesa porPessoa = new DespesaPorPessoa("Ingresso", 15.00, Arrays.asList(ana, bruno));
        Map<Participante, Double> divisaoPorPessoa = porPessoa.calcularDivisao();
        conferir("Código 1", 1500, centavos(divisaoPorPessoa.get(ana)));
        conferir("Código 2", 1500, centavos(divisaoPorPessoa.get(bruno)));
        conferir("Código 3 não participa", 0, centavos(divisaoPorPessoa.getOrDefault(carla, 0.0)));
        conferir("Soma", 3000, custoTotal(Arrays.asList(porPessoa)));

        System.out.println();
        System.out.println("== Orçamento da Ana alterado para R$ 80,00 ==");
        ana.setOrcamento(80.00);
        conferir("Total da Ana continua", 7500, totalDoParticipante(despesas, ana));
        imprimirSituacao(despesas, ana);
        ana.setOrcamento(70.00);

        System.out.println();
        System.out.println("== Atividade recreativa excluída ==");
        despesas.remove(2);
        conferir("Total da Ana", 6000, totalDoParticipante(despesas, ana));
        conferir("Total do Bruno", 6000, totalDoParticipante(despesas, bruno));
        conferir("Total da Carla", 6000, totalDoParticipante(despesas, carla));
        conferir("Custo total", 18000, custoTotal(despesas));

        System.out.println();
        if (falhas == 0) {
            System.out.println("Todos os testes passaram.");
        } else {
            System.out.println(falhas + " teste(s) falharam.");
        }
    }

    // Soma o que o participante paga em todas as despesas, em centavos
    private static long totalDoParticipante(List<Despesa> despesas, Participante participante) {
        long total = 0;
        for (Despesa despesa : despesas) {
            Map<Participante, Double> divisao = despesa.calcularDivisao();
            if (divisao.containsKey(participante)) {
                total = total + centavos(divisao.get(participante));
            }
        }
        return total;
    }

    // Soma tudo o que todos pagam em todas as despesas, em centavos
    private static long custoTotal(List<Despesa> despesas) {
        long total = 0;
        for (Despesa despesa : despesas) {
            for (double parte : despesa.calcularDivisao().values()) {
                total = total + centavos(parte);
            }
        }
        return total;
    }

    private static void imprimirDivisao(Despesa despesa, List<Participante> todos) {
        Map<Participante, Double> divisao = despesa.calcularDivisao();
        String linha = despesa.getDescricao() + ":";
        for (Participante participante : todos) {
            long parte = 0;
            if (divisao.containsKey(participante)) {
                parte = centavos(divisao.get(participante));
            }
            linha = linha + " " + participante.getNome() + " " + reais(parte) + " |";
        }
        System.out.println(linha);
    }

    private static void imprimirSituacao(List<Despesa> despesas, Participante participante) {
        long total = totalDoParticipante(despesas, participante);
        long orcamento = centavos(participante.getOrcamento());
        String situacao;
        if (total <= orcamento) {
            situacao = "dentro do orçamento";
        } else {
            situacao = "excede em R$ " + reais(total - orcamento);
        }
        System.out.println(participante.getNome() + ": total R$ " + reais(total)
                + ", orçamento R$ " + reais(orcamento) + ", " + situacao);
    }

    private static void conferir(String nome, long esperado, long obtido) {
        String resultado = "OK";
        if (esperado != obtido) {
            resultado = "FALHOU";
            falhas = falhas + 1;
        }
        System.out.println(resultado + " | " + nome + " | esperado R$ " + reais(esperado)
                + " | obtido R$ " + reais(obtido));
    }

    private static long centavos(double valor) {
        return Math.round(valor * 100);
    }

    private static String reais(long centavos) {
        return String.format("%d,%02d", centavos / 100, centavos % 100);
    }
}

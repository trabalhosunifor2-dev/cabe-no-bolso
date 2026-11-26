# Diagrama de classes

Versão atualizada do diagrama que fizemos no draw.io no começo do trabalho. Está em Mermaid, então o
GitHub mostra o desenho direto nesta página. As mesmas figuras estão em
[diagrama-classes.png](diagrama-classes.png) e [diagrama-telas.png](diagrama-telas.png), para o
relatório.

Visibilidade: `+` público, `-` privado. Métodos com `*` são abstratos e os com `$` são estáticos.
Getters simples e construtores foram omitidos para o diagrama caber.

## Modelo, persistência e controller

```mermaid
classDiagram
    direction LR

    class Planejamento {
        -String nome
        -List~Participante~ participantes
        -List~Despesa~ despesas
        +adicionarParticipante(Participante participante) void
        +buscarParticipante(int id) Participante
        +alterarParticipante(int id, String nome, double orcamento) void
        +removerParticipante(int id) void
        +incluirDespesa(Despesa despesa) void
        +editarDespesa(int posicao, Despesa nova) void
        +excluirDespesa(int posicao) void
        +calcularTotal() double
        +calcularTotal(Participante participante) double
        +verificarOrcamento(Participante participante) boolean
        +calcularExcesso(Participante participante) double
        +getSituacao(Participante participante) String
        +getAcimaDoOrcamento() List~Participante~
        -conferirParticipantes(Despesa despesa) void
    }

    class Participante {
        -int id
        -String nome
        -double orcamento
        +setNome(String nome) void
        +setOrcamento(double orcamento) void
        +validarNome(String nome)$ void
        +validarOrcamento(double orcamento)$ void
        +equals(Object outro) boolean
        +hashCode() int
    }

    class Despesa {
        <<abstract>>
        -String descricao
        -double valor
        -List~Participante~ participantes
        +temParticipante(Participante participante) boolean
        +getValorDe(Participante participante) double
        +getCustoTotal() double
        +getTipo()* String
        +calcularDivisao()* Map~Participante, Double~
    }

    class DespesaFixa {
        +calcularDivisao() Map~Participante, Double~
        +getTipo() String
    }

    class DespesaPorPessoa {
        +calcularDivisao() Map~Participante, Double~
        +getTipo() String
    }

    class Moeda {
        +centavos(double valor)$ long
        +reais(long centavos)$ double
        +formatar(double valor)$ String
        +converter(String texto, String campo)$ double
    }

    class DadosInvalidosException

    class Persistencia {
        <<interface>>
        +salvar(Planejamento planejamento, File arquivo) void
        +carregar(File arquivo) Planejamento
    }

    class Arquivo {
        +salvar(Planejamento planejamento, File arquivo) void
        +carregar(File arquivo) Planejamento
    }

    class ErroArquivoException

    class PlanejamentoController {
        -Persistencia persistencia
        -Planejamento planejamento
        -File arquivoAtual
        -boolean alterado
        +cadastrarParticipante(String codigo, String nome, String orcamento) void
        +alterarParticipante(int id, String nome, String orcamento) void
        +removerParticipante(int id) void
        +incluirDespesa(String descricao, String valor, String tipo, List~Integer~ codigos) void
        +editarDespesa(int posicao, String descricao, String valor, String tipo, List~Integer~ codigos) void
        +excluirDespesa(int posicao) void
        +renomearPlanejamento(String nome) void
        +novoPlanejamento() void
        +abrir(File arquivo) void
        +salvar(File arquivo) void
        -criarDespesa(String descricao, String valor, String tipo, List~Integer~ codigos) Despesa
    }

    Planejamento "1" *-- "0..*" Participante : participantes
    Planejamento "1" *-- "0..*" Despesa : despesas
    Despesa "0..*" o-- "1..*" Participante : participantes
    Despesa <|-- DespesaFixa
    Despesa <|-- DespesaPorPessoa
    Persistencia <|.. Arquivo
    PlanejamentoController --> "1" Persistencia
    PlanejamentoController --> "1" Planejamento
    Planejamento ..> Moeda
    Despesa ..> Moeda
    Planejamento ..> DadosInvalidosException
    Arquivo ..> ErroArquivoException
```

## Telas

O `RenderizadorTabela` é usado pelas tabelas dos três painéis (as setas foram tiradas para o desenho
ficar legível).

```mermaid
classDiagram
    direction TB

    class JFrame
    class JPanel
    class DefaultTableCellRenderer

    class TelaPrincipal {
        -PlanejamentoController controller
        +atualizarTelas() void
        +mostrarErro(String mensagem) void
        +abrir(File arquivo) void
        -salvar() void
        -salvarComo() void
        -podeDescartar() boolean
    }

    class PainelParticipantes {
        +atualizar() void
        +limpar() void
        -cadastrar() void
        -alterar() void
        -remover() void
    }

    class PainelDespesas {
        +atualizar() void
        +limpar() void
        -incluir() void
        -salvarEdicao() void
        -excluir() void
    }

    class PainelResumo {
        +atualizar() void
    }

    class RenderizadorTabela {
        +getTableCellRendererComponent(...) Component
    }

    class PlanejamentoController

    JFrame <|-- TelaPrincipal
    JPanel <|-- PainelParticipantes
    JPanel <|-- PainelDespesas
    JPanel <|-- PainelResumo
    DefaultTableCellRenderer <|-- RenderizadorTabela
    TelaPrincipal *-- PainelParticipantes
    TelaPrincipal *-- PainelDespesas
    TelaPrincipal *-- PainelResumo
    TelaPrincipal --> PlanejamentoController
    PainelParticipantes --> PlanejamentoController
    PainelDespesas --> PlanejamentoController
    PainelResumo --> PlanejamentoController
```

## Relações

Planejamento e Participante, Planejamento e Despesa (composição, 1 para 0..*): os participantes e as
despesas pertencem a um planejamento e só existem dentro dele. Novo planejamento começa com as duas
listas vazias, e abrir um arquivo troca tudo junto.

Despesa e Participante (agregação, cada despesa tem 1 ou mais participantes): a despesa não cria os
participantes, só aponta para os que já estão cadastrados no planejamento. Um participante pode estar
em várias despesas, ou em nenhuma. Por ser agregação, apagar uma despesa não apaga ninguém, e um
participante que está em alguma despesa não pode ser removido.

Despesa, DespesaFixa e DespesaPorPessoa (herança): a classe mãe guarda o que é comum (descrição, valor,
participantes e as validações) e é abstrata, porque não existe despesa "sem tipo". Cada filha
implementa `calcularDivisao()` do seu jeito. O `Planejamento` só chama `getValorDe()` e
`calcularDivisao()` sem saber qual é a filha, que é o polimorfismo do trabalho. Um tipo novo de
despesa seria só mais uma subclasse.

Persistencia e Arquivo (interface e implementação): o controller guarda uma `Persistencia` e recebe
um `new Arquivo()` no construtor, no `Main`. Trocar arquivo por banco de dados seria escrever outra
classe que implementa a interface, sem mexer no controller.

PlanejamentoController (associação com Planejamento e Persistencia): é o C do MVC. As telas chamam os
métodos dele passando o texto dos campos, ele converte para número e chama o modelo. As exceções do
modelo voltam até a tela, que mostra a mensagem.

TelaPrincipal e painéis (composição): cada aba é um `JPanel` separado, criado pela janela principal.
Depois de qualquer alteração o painel chama `tela.atualizarTelas()` e as três abas se redesenham com
os valores do modelo.

## Operações principais

`calcularDivisao()` devolve um `Map<Participante, Double>` com quanto cada participante paga naquela
despesa. Na fixa, divide em centavos e distribui a sobra pelos menores códigos. Na por pessoa, cada um
paga o valor informado.

`calcularTotal(Participante)` soma, em centavos, a parte do participante em todas as despesas.
`calcularTotal()` soma o custo de todas as despesas.

`verificarOrcamento(Participante)` compara o total com o orçamento, também em centavos, e
`getSituacao()` monta o texto "Dentro do orçamento" ou "Excede em R$ x" que aparece nas tabelas.

`removerParticipante(int)` procura o participante em todas as despesas antes de remover.

## O que mudou em relação ao primeiro diagrama

As operações de cadastro (`cadastrarUsuario`, `consultarUsuario`, `atualizarUsuario`) saíram de
Participante. Um participante não cadastra a si mesmo: quem tem a lista é o Planejamento, então elas
viraram `adicionarParticipante`, `buscarParticipante`, `alterarParticipante` e `removerParticipante`.

`calcularDespesa()` na classe mãe e `calcularValor(): double` nas filhas viraram um único método
abstrato, `calcularDivisao()`, que devolve o valor de cada participante. Um `double` só não dava
para representar a despesa fixa, em que cada um pode pagar um centavo diferente.

O `setId` saiu de Participante (o código é o que identifica o participante nas despesas e no arquivo)
e os setters de Despesa saíram também: para editar uma despesa, o planejamento troca pela despesa nova.

Entraram a interface `Persistencia` (a classe `Arquivo` agora implementa ela), o controller, as telas,
as duas exceções e a classe `Moeda`.

Corrigimos os nomes `DepesaFixa`, `List<Particpante>` e `adicionarParticiapante`, colocamos os
parâmetros e retornos que faltavam nas operações (`incluirDespesa()`, `calcularTotal()`,
`verificarOrcamento()` estavam sem nada) e as multiplicidades e o tipo de cada relação. `carregar()`
passou a receber o arquivo, como o `salvar`.

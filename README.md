# Cabe no Bolso

Planejador de despesas compartilhadas, trabalho final de Programação Orientada a Objetos.
O programa cadastra os participantes de um passeio e as despesas, divide os valores e mostra o total
de cada pessoa e quem passou do orçamento. A interface é em Java Swing e os dados são salvos em arquivo
por serialização.

O relatório técnico está em [docs/relatorio-tecnico.pdf](docs/relatorio-tecnico.pdf).

## Requisitos

JDK 17 ou mais novo (usamos o 17). Não tem nenhuma biblioteca externa, nem nos testes.

## Pastas

```
src/
  app/            Main, que abre a janela
  model/          Participante, Despesa, DespesaFixa, DespesaPorPessoa, Planejamento,
                  Moeda e DadosInvalidosException
  controller/     PlanejamentoController
  view/           TelaPrincipal e um painel para cada aba
  persistencia/   interface Persistencia, classe Arquivo e ErroArquivoException
  teste/          TesteRateio e TestePlanejamento
dados/            arquivos de exemplo para abrir no programa
docs/             relatório técnico (PDF), diagrama de classes, testes e capturas de tela
```

## Compilar e executar

No Windows, pelo Prompt de Comando, dentro da pasta do projeto:

```
javac -encoding UTF-8 -d out src\app\*.java src\model\*.java src\controller\*.java src\view\*.java src\persistencia\*.java src\teste\*.java
java -cp out app.Main
```

No Linux ou no macOS:

```
javac -encoding UTF-8 -d out src/app/*.java src/model/*.java src/controller/*.java src/view/*.java src/persistencia/*.java src/teste/*.java
java -cp out app.Main
```

O `-encoding UTF-8` é importante no Windows, senão os acentos das mensagens saem errados.

Para abrir o programa já com um dos exemplos, passe o arquivo depois do nome da classe:

```
java -cp out app.Main dados/passeio-da-turma.dat
```

Também dá para usar uma IDE (NetBeans, IntelliJ, Eclipse ou VS Code): a pasta `src` é a pasta de
código-fonte e a classe principal é `app.Main`.

## Como usar

1. Na aba Participantes, cadastre o código, o nome e o orçamento de cada pessoa.
2. Na aba Despesas, informe a descrição, o valor e o tipo, e marque quem participa. Na despesa fixa o
   valor é dividido entre os marcados. Na despesa por pessoa, cada marcado paga o valor informado.
3. A aba Resumo mostra o total de cada participante, a situação em relação ao orçamento, quanto cada
   um paga em cada despesa e o custo total.

Para alterar ou excluir, clique na linha da tabela: os dados voltam para o formulário. O menu Arquivo
tem Novo planejamento, Abrir, Salvar e Salvar como (arquivos `.dat`). Se alguém estiver acima do
orçamento, o planejamento pode ser salvo assim mesmo, para revisão, e o programa avisa quem passou.

Na pasta `dados` tem dois exemplos: `passeio-da-turma.dat` é o caso de referência da seção 4 da
proposta e `viagem-praia.dat` é o cenário da nossa equipe.

## Testes

Depois de compilar (o comando acima já compila os testes junto):

```
java -cp out teste.TesteRateio
java -cp out teste.TestePlanejamento
```

O `TesteRateio` confere a divisão das despesas usando só as classes do modelo: o caso de referência,
os centavos, a despesa por pessoa, a alteração de orçamento e a exclusão de despesa.

O `TestePlanejamento` faz o caminho da tela, chamando o controller com os textos que seriam digitados.
Ele testa as entradas inválidas (e confere que nada mudou depois delas), alterações, salvar e abrir de
novo, arquivos com problema e o cenário da equipe.

Cada linha da saída começa com OK ou FALHOU. A tabela com entrada, resultado esperado e resultado
obtido de cada teste, os testes feitos na mão pela tela e as capturas estão em
[docs/testes.md](docs/testes.md).

## Decisões de implementação

Os métodos recebem e devolvem os valores em `double`, mas todas as somas e divisões são feitas em
centavos, como `long` (a classe `Moeda` converte). Somando `double` direto aparecem erros como
0.1 + 0.2 = 0.30000000000000004, e a divisão de R$ 100,00 em três não fechava em R$ 100,00.

Na despesa fixa, cada participante paga a divisão inteira dos centavos e o que sobra vai um centavo
para cada um, começando pelo menor código. Por isso a despesa guarda os participantes ordenados pelo
código, independente da ordem em que foram marcados.

Total igual ao orçamento conta como dentro do orçamento.

O planejamento guarda os participantes numa `ArrayList` ordenada pelo código e as despesas numa
`ArrayList` na ordem em que foram incluídas, que é a ordem das tabelas. Os totais não ficam guardados:
são calculados a partir das despesas cada vez que a tela pede, então continuam certos depois de alterar
ou excluir qualquer coisa.

As despesas apontam para os mesmos objetos `Participante` que estão cadastrados no planejamento. Assim,
mudar o nome ou o orçamento de alguém aparece em todas as despesas. Um participante que está em alguma
despesa não pode ser removido; o programa diz em qual despesa ele está.

As validações ficam no modelo (os construtores e os métodos de alteração lançam
`DadosInvalidosException` com a mensagem). O controller só converte o texto digitado em número e
repassa. A tela mostra a mensagem da exceção.

O controller recebe a interface `Persistencia` no construtor e não sabe que quem salva é a classe
`Arquivo`. O arquivo guarda um único objeto, o `Planejamento`, e a serialização grava junto os
participantes e as despesas. Se a abertura de um arquivo falhar, o planejamento que estava aberto
continua na tela.

## Limitações

O objetivo extra (simulador de alternativas, seção 7) não foi feito.

O código do participante não pode ser alterado depois do cadastro. Para trocar, é preciso remover e
cadastrar de novo.

As despesas não têm código: são identificadas pela posição na lista.

Se as classes do modelo mudarem de um jeito incompatível, arquivos salvos antes deixam de abrir. O
programa mostra a mensagem de arquivo inválido e continua funcionando.

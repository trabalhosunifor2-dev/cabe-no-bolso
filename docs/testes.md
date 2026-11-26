# Testes

Os testes automáticos estão em `src/teste`. Para rodar, compile como no README e execute:

```
java -cp out teste.TesteRateio
java -cp out teste.TestePlanejamento
```

A saída completa da última execução está em [saida-testes.txt](saida-testes.txt): 69 verificações,
nenhuma falha. Cada linha mostra OK ou FALHOU, o nome do teste e o valor obtido. Nas entradas
inválidas, a linha mostra a mensagem que o programa deu.

O `TesteRateio` usa só as classes do modelo (participantes, despesas e `calcularDivisao()`). O
`TestePlanejamento` passa pelo `PlanejamentoController`, com os mesmos textos que seriam digitados na
tela, então testa também a conversão dos campos, as validações e o arquivo.

## Caso de referência (seção 4)

Participantes: 1 Ana (R$ 70,00), 2 Bruno (R$ 60,00), 3 Carla (R$ 70,00). Despesas: Transporte fixa
R$ 90,00 para os três, Almoço por pessoa R$ 20,00 para os três, Atividade recreativa fixa R$ 30,00
para Ana e Carla, Sobremesa por pessoa R$ 10,00 para os três.

| Pessoa | Transporte | Almoço | Atividade | Sobremesa | Total esperado | Total obtido | Situação obtida |
|---|---|---|---|---|---|---|---|
| Ana | 30,00 | 20,00 | 15,00 | 10,00 | 75,00 | 75,00 | Excede em R$ 5,00 |
| Bruno | 30,00 | 20,00 | 0,00 | 10,00 | 60,00 | 60,00 | Dentro do orçamento |
| Carla | 30,00 | 20,00 | 15,00 | 10,00 | 75,00 | 75,00 | Excede em R$ 5,00 |

Custo total esperado R$ 210,00, obtido R$ 210,00. Os valores de cada despesa da tabela acima são os
que o programa calculou e são iguais aos da proposta. Não houve divergência.

O Bruno tem total igual ao orçamento e aparece como dentro do orçamento, que é a regra pedida.

Evidência: linhas "Caso de referência" das duas saídas, a captura do resumo abaixo e o arquivo
`dados/passeio-da-turma.dat`, que abre com esses dados.

![Resumo do caso de referência](capturas/03-resumo.png)

## Testes adicionais

| Cenário | Entrada | Esperado | Obtido | Evidência |
|---|---|---|---|---|
| Centavos no rateio | Despesa fixa de R$ 100,00 para os códigos 1, 2 e 3, marcados fora de ordem (Carla, Ana, Bruno) | 33,34, 33,33 e 33,33, soma 100,00 | 33,34, 33,33 e 33,33, soma 100,00 | TesteRateio, "Centavos no rateio (R$ 100,00...)" |
| Centavos no rateio | Despesa fixa de R$ 7,00 para os códigos 1, 2 e 3 | 2,34, 2,33 e 2,33, soma 7,00 | 2,34, 2,33 e 2,33, soma 7,00 | TesteRateio, "Centavos no rateio (R$ 7,00...)" |
| Participação seletiva | Despesa por pessoa de R$ 15,00 só para os códigos 1 e 2 | 15,00, 15,00 e 0,00 para o código 3 | 15,00, 15,00 e 0,00 | TesteRateio, "Despesa por pessoa" |
| Entrada inválida | Despesa sem nenhum participante marcado | Recusar com mensagem | "Escolha pelo menos um participante para a despesa." | TestePlanejamento e captura 05 |
| Entrada inválida | Despesa com valor -10 e com valor 0 | Recusar com mensagem | "O valor da despesa deve ser maior que zero." | TestePlanejamento |
| Entrada inválida | Valor vazio, descrição vazia | Recusar com mensagem | "Informe o valor da despesa." e "Informe a descrição da despesa." | TestePlanejamento |
| Entrada inválida | Valor "quinze" e valor "1,555" | Recusar com mensagem | "...precisa ser um número, por exemplo 70,00." e "...no máximo duas casas decimais." | TestePlanejamento |
| Entrada inválida | Participante com código repetido, vazio, "um" ou 0; nome em branco; orçamento -1 | Recusar com mensagem | Uma mensagem para cada caso (ver saída) | TestePlanejamento |
| Vínculo inválido | Despesa com o código 9, que não existe, e com a Ana marcada duas vezes | Recusar com mensagem | "Não existe participante com o código 9." e "Ana foi escolhido(a) mais de uma vez." | TestePlanejamento |
| Vínculo inválido | Remover o Bruno, que está em despesas | Recusar com mensagem | "Bruno está na despesa "Transporte" e não pode ser removido(a)..." | TestePlanejamento e captura 06 |
| Dados sem alteração | Todos os casos inválidos acima, em sequência | Participantes e despesas iguais aos de antes | Iguais | TestePlanejamento, "Dados continuam iguais" |
| Alteração de orçamento | No caso principal, orçamento da Ana de 70,00 para 80,00 | Total continua 75,00, agora dentro do orçamento | 75,00, "Dentro do orçamento" | TesteRateio e TestePlanejamento |
| Exclusão de despesa | No caso principal, excluir a Atividade recreativa | 60,00 por pessoa e 180,00 no total | 60,00 por pessoa e 180,00 | TesteRateio e TestePlanejamento |
| Edição de despesa | Sobremesa de por pessoa para fixa | Custo total cai para 190,00 | 190,00 | TestePlanejamento |
| Alteração de nome | Ana passa a se chamar Ana Paula | O nome novo aparece dentro das despesas | "Ana Paula" | TestePlanejamento |
| Salvar e reiniciar | Salvar o caso principal, criar um controller novo (como se o programa tivesse sido fechado) e abrir o arquivo | Mesmos participantes, despesas, vínculos e totais | Iguais; a Ana da despesa é o mesmo objeto da lista de participantes | TestePlanejamento, "Salvar e abrir de novo" |
| Salvar e reiniciar | Salvar e abrir de novo o planejamento reaberto | Nada duplicado | 3 participantes e 4 despesas | TestePlanejamento |
| Problema no arquivo | Abrir um arquivo que não existe | Mensagem, planejamento aberto continua | "O arquivo ... não foi encontrado." | TestePlanejamento |
| Problema no arquivo | Abrir um arquivo de texto, um vazio, um com outro objeto e um cortado pela metade | Mensagem, planejamento aberto continua | Mensagem de arquivo inválido nos quatro; planejamento igual ao de antes | TestePlanejamento e captura 07 |
| Planejamento vazio | Arquivo > Novo planejamento | Começa sem participantes e sem despesas | 0 participantes | TestePlanejamento |

![Despesa sem participantes](capturas/05-erro-despesa-sem-participantes.png)

![Remover participante que está numa despesa](capturas/06-erro-remover-participante.png)

![Abrir um arquivo inválido](capturas/07-erro-arquivo-invalido.png)

## Cenário da equipe: viagem à praia

Escolhemos uma viagem de um dia com quatro pessoas. O cenário testa coisas que o caso de referência
não testa: uma divisão que não dá centavos exatos entre três pessoas que não são as primeiras da
lista, uma despesa por pessoa só para parte do grupo e uma pessoa que fica pouco abaixo do orçamento.

| Código | Participante | Orçamento |
|---|---|---|
| 1 | João | 150,00 |
| 2 | Maria | 120,00 |
| 3 | Pedro | 90,00 |
| 4 | Lucas | 120,00 |

| Despesa | Tipo | Valor | Participantes |
|---|---|---|---|
| Van | Fixa | 250,00 | todos |
| Almoço | Por pessoa | 35,00 | todos |
| Passeio de barco | Por pessoa | 40,00 | João e Maria |
| Guarda-sol e cadeiras | Fixa | 37,40 | Maria, Pedro e Lucas |
| Protetor solar | Fixa | 25,00 | todos |

Conta feita à mão antes de rodar: a van dá 62,50 para cada um e o protetor 6,25. O guarda-sol é
3740 centavos para 3 pessoas: 1246 para cada e sobram 2 centavos, que vão para os dois menores códigos
(Maria e Pedro). Fica 12,47, 12,47 e 12,46.

| Pessoa | Van | Almoço | Barco | Guarda-sol | Protetor | Total esperado | Total obtido | Situação obtida |
|---|---|---|---|---|---|---|---|---|
| João | 62,50 | 35,00 | 40,00 | 0,00 | 6,25 | 143,75 | 143,75 | Dentro do orçamento |
| Maria | 62,50 | 35,00 | 40,00 | 12,47 | 6,25 | 156,22 | 156,22 | Excede em R$ 36,22 |
| Pedro | 62,50 | 35,00 | 0,00 | 12,47 | 6,25 | 116,22 | 116,22 | Excede em R$ 26,22 |
| Lucas | 62,50 | 35,00 | 0,00 | 12,46 | 6,25 | 116,21 | 116,21 | Dentro do orçamento |

Custo total esperado 250,00 + 140,00 + 80,00 + 37,40 + 25,00 = R$ 532,40; obtido R$ 532,40. A soma
dos quatro totais também dá 532,40, então nenhum centavo se perdeu.

O que aprendemos com esse cenário: o passeio de barco é o que deixa a Maria acima do orçamento; sem
ele ela ficaria em 116,22. O Pedro passa do limite mesmo sem o barco, porque o orçamento dele é o menor
e a van sozinha já leva 62,50. Isso é o tipo de informação que o grupo usaria para decidir o que cortar.

Evidência: TestePlanejamento, "Cenário da equipe", a captura abaixo e o arquivo `dados/viagem-praia.dat`.

![Resumo da viagem à praia](capturas/04-resumo-viagem-praia.png)

## Como conferir pela tela

1. Abrir o programa sem arquivo (`java -cp out app.Main`).
2. Na aba Participantes, cadastrar Ana, Bruno e Carla com os códigos e orçamentos do caso principal.
3. Na aba Despesas, cadastrar as quatro despesas marcando os participantes de cada uma.
4. Na aba Resumo, conferir os valores com a tabela da seção 4.
5. Salvar (Arquivo > Salvar como), fechar o programa, abrir de novo e usar Arquivo > Abrir: tudo tem
   que voltar igual, sem nada duplicado.
6. Tentar incluir uma despesa sem marcar ninguém, com valor -10 e com o valor vazio: tem que aparecer
   a mensagem e a tabela não pode mudar.
7. Selecionar a Ana, mudar o orçamento para 80,00 e clicar em Alterar: a situação dela muda para
   dentro do orçamento.
8. Selecionar a Atividade recreativa e clicar em Excluir: os três ficam com 60,00.
9. Usar Arquivo > Abrir com um arquivo que não é do programa (o README, por exemplo): tem que aparecer
   a mensagem e o planejamento que estava aberto continua.

## Problemas encontrados e corrigidos

Centavo para a pessoa errada. Na despesa fixa, a sobra de centavos vai para os primeiros da lista. Se
a lista ficasse na ordem em que os participantes foram marcados (Carla, Ana e Bruno), o centavo extra
de R$ 100,00 iria para a Carla, e não para o código 1. O construtor de `Despesa` ordena os
participantes pelo código. É o teste com `Arrays.asList(carla, ana, bruno)` no `TesteRateio`.

Despesa com valor negativo. Na primeira versão a `Despesa` tinha setters públicos sem validação e o
construtor aceitava qualquer valor, então dava para criar uma despesa com valor negativo ou sem
participantes. As validações foram para o construtor, que lança `DadosInvalidosException`, e os
setters saíram. Para editar, o planejamento troca a despesa por uma nova, que passa pelas mesmas
validações. São os testes de entrada inválida.

Lista compartilhada. Na primeira versão a despesa guardava a mesma lista que recebia, e o
`getParticipantes()` devolvia essa lista. Quem tivesse a lista podia mudar a despesa sem passar pelo
planejamento. Agora o construtor faz uma cópia e `getParticipantes()` devolve uma lista que não pode
ser alterada.

Nomes cortados no resumo. Com uma coluna para cada despesa, os nomes compridos ficavam cortados no
cabeçalho ("Passeio de ...", "Guarda-so..."). O resumo passou a ter as despesas nas linhas e os
participantes nas colunas.

## Regras que os testes conferem

Um participante que está em alguma despesa não pode ser removido, senão a despesa ficaria apontando
para alguém que não está mais no planejamento. `removerParticipante` procura o participante nas
despesas antes (captura 06).

Ao abrir um arquivo, o controller carrega primeiro e só troca o planejamento se deu certo. Um arquivo
inválido não apaga o que estava aberto (teste "Planejamento aberto continua igual").

As despesas guardam os mesmos objetos `Participante` do planejamento, e isso continua valendo depois de
salvar e abrir (teste "Ana da despesa é o mesmo objeto da lista"). Por isso mudar o nome ou o orçamento
de alguém vale para todas as despesas, e salvar e abrir de novo não duplica ninguém.

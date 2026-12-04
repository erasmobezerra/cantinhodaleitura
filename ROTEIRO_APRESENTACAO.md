# 🎤 Roteiro de Apresentação — Cantinho da Leitura

**Duração total:** 10 minutos  
**Participantes:** 3 integrantes (Andrew Minto Neves, Erasmo Ribeiro Bezerra e Gabriel de Jesus Santana Serri — *os papéis podem ser redistribuídos livremente*)  
**Objetivo da fala:** Apresentar as **4 entregas** divididas nas **2 versões** do sistema de forma fluida, clara e acessível tanto para quem não programa quanto para o professor avaliador.

---

## ⏱️ Visão Geral e Divisão do Tempo

| Integrante | Janela | Duração | Tema Principal | Entregas Cobertas |
| :--- | :--- | :--- | :--- | :--- |
| **Integrante 1** (ex.: Andrew) | 00:00 – 03:00 | 3 min | O problema da biblioteca, arquitetura simples e **Versão 1** com listas lineares | **Entregas 1 e 2** |
| **Integrante 2** (ex.: Erasmo) | 03:00 – 06:30 | 3 min 30 s | A virada para a **Versão 2**: mapas (`LinkedHashMap`), pilha (`ArrayDeque`), novas buscas e mini-demo | **Entrega 3** |
| **Integrante 3** (ex.: Gabriel) | 06:30 – 10:00 | 3 min 30 s | Comparação de desempenho na prática, alternativas avaliadas, testes e conclusão | **Entrega 4** |

---

## 🗣️ Integrante 1 — Abertura e Versão 1 (00:00 – 03:00 | 3 min)

### Bloco 1.1 — Boas-vindas e o problema real (00:00 – 01:00)
> `[Slide sugerido: Capa com título "Cantinho da Leitura" + foto/ícone de biblioteca e os 3 blocos principais: Livros, Usuários e Empréstimos]`

**Fala sugerida:**
> "Bom dia/boa noite a todos! Nós somos o grupo do **Cantinho da Leitura**, formado pelo Andrew, pelo Erasmo e pelo Gabriel.  
> O nosso desafio na disciplina foi pegar um problema bem próximo do dia a dia: **como organizar uma biblioteca de verdade** — controlar quais livros existem, quem são os leitores cadastrados, quem está com qual livro e o histórico do que já foi emprestado e devolvido.  
> Para resolver isso sem complicação, o projeto foi construído em **duas versões** e **quatro entregas**: na primeira versão, desenhamos a base e colocamos o sistema funcionando com listas simples; na segunda versão, evoluímos as engrenagens internas para o sistema continuar rápido mesmo quando o acervo cresce muito, além de medir tudo em laboratório."

### Bloco 1.2 — Entrega 1: Definição do problema e organização em camadas (01:00 – 02:00)
> `[Slide sugerido: Diagrama simples com 3 personagens (Livro, Usuário, Empréstimo) e as 4 caixinhas da arquitetura: Tela/Console -> Regras -> Modelos -> Dados iniciais]`

**Fala sugerida:**
> "Na **Entrega 1**, nós definimos as regras e as peças principais do sistema. Pensem em três fichas de papel que toda biblioteca tem:
> 1. A ficha do **Livro**, com ISBN (que é como o RG do livro), título, autor e um aviso se ele está disponível ou emprestado.
> 2. A ficha do **Usuário**, com nome, CPF e qual livro ele está levando no momento.
> 3. A ficha do **Empréstimo**, que junta um leitor a um livro, anota a data de retirada, a previsão de entrega em 7 dias e se o empréstimo ainda está aberto ou já foi devolvido.
>
> Também separamos o código em partes bem organizadas: uma camada só cuida de conversar com quem usa o sistema no console, outra guarda as regras do negócio — por exemplo, não deixar cadastrar dois livros com o mesmo código nem deixar um usuário com pendência pegar outro livro — e outra guarda os dados."

### Bloco 1.3 — Entrega 2: Estruturas lineares na Versão 1 (02:00 – 03:00)
> `[Slide sugerido: Ilustração de uma fila/prateleira única (ArrayList) sendo percorrida item por item]`

**Fala sugerida:**
> "Na **Entrega 2**, colocamos tudo para funcionar na **Versão 1** usando estruturas lineares — as listas tradicionais (`ArrayList`).  
> Funciona assim: imagine que todos os livros estão numa única prateleira comprida, um do lado do outro. Quando o sistema já começa carregado com **300 livros e 50 usuários**, se você procura um título ou quer checar se um CPF já existe, o computador olha ficha por ficha, do começo até achar.  
> Para poucos cadastros isso é imperceptível. Mas e se a biblioteca crescer para 10 mil ou 100 mil livros? Olhar prateleira por prateleira começa a pesar. E foi exatamente para resolver esse gargalo que nasceu a **Versão 2**."

> `[Passagem de bastão]` *"Passo agora a palavra para o [Integrante 2], que vai mostrar como reorganizamos a biblioteca na Versão 2 e como isso melhorou a experiência de uso."*

---

## 🗣️ Integrante 2 — Versão 2 e Entrega 3 (03:00 – 06:30 | 3 min 30 s)

### Bloco 2.1 — O salto da Versão 2: `LinkedHashMap` (03:00 – 04:15)
> `[Slide sugerido: Comparação visual — Prateleira sequencial (v1) vs. Catálogo com etiquetas diretas (LinkedHashMap na v2)]`

**Fala sugerida:**
> "Obrigado, [Integrante 1]! Na **Entrega 3**, entramos na **Versão 2** do Cantinho da Leitura trazendo estruturas não lineares para resolver dois problemas bem claros.  
> O primeiro foi a velocidade das buscas. Substituímos as listas por **Mapas** — mais especificamente o **`LinkedHashMap`**.  
> Sem entrar em código difícil: pensem no `LinkedHashMap` como um **armário com gavetas etiquetadas por um código mágico**. Em vez de abrir gaveta por gaveta para achar um livro pelo ISBN ou um leitor pelo CPF, o sistema calcula na hora em qual gaveta aquela ficha está e vai direto nela — e o melhor: ele ainda lembra a ordem exata em que cada livro ou usuário foi cadastrado na hora de listar tudo na tela.  
> Também criamos índices auxiliares para **título** e **autor(a)**. Como vários livros podem ter o mesmo título ou o mesmo autor, cada etiqueta guarda uma listinha dos livros correspondentes. E pensamos também no usuário real: se a pessoa digitar um espaço a mais, letras maiúsculas diferentes, CPF com ponto e traço, ou até só um pedacinho do título, o sistema normaliza o texto e ainda consegue encontrar o livro!"

### Bloco 2.2 — Histórico com `ArrayDeque` e novo fluxo de empréstimo (04:15 – 05:30)
> `[Slide sugerido: Desenho de uma pilha de fichas de empréstimo no balcão (topo = mais recente) + Passo a passo do novo empréstimo]`

**Fala sugerida:**
> "O segundo problema era o **histórico de empréstimos**. Quem trabalha no balcão quer ver primeiro o que acabou de acontecer — do empréstimo mais recente para o mais antigo.  
> Para isso, usamos uma estrutura de **Pilha (`Deque` / `ArrayDeque`)**. Imaginem uma pilha de comprovantes no balcão: cada empréstimo novo é colocado direto no topo. Quando listamos o histórico, nós apenas passamos os olhos de cima para baixo, **sem retirar nenhuma ficha da pilha** — ou seja, nada se apaga depois da devolução.  
> Aproveitamos também para deixar o atendimento mais natural: antes, o empréstimo pedia o nome completo do leitor logo de cara. Agora, na **Versão 2**, o atendente primeiro **busca o livro** (por ISBN, título ou autor), vê na tela se há mais de uma edição e se está disponível, e só então informa o **CPF do usuário** — o mesmo padrão de CPF usado na devolução."

### Bloco 2.3 — Mini-demonstração ao vivo no console (05:30 – 06:30 | ~45–60 s)
> `[Ação sugerida: Mostrar o terminal já aberto com java -cp out app.Main rodando — ou slides com prints prontos de backup caso falte tempo]`

**Roteiro rápido da demo (com dados reais já carregados no sistema):**
1. **Buscar por autor(a):** Menu `3` (Consultar livro) → `3` (Por Autor) → digitar `Jenny Han` → mostrar que retorna os **6 livros** da autora instantaneamente.
2. **Novo fluxo de empréstimo:** Voltar ao menu (`1`) → Menu `1` (Emprestar livro) → `2` (Por Título) → digitar `Recursão` → mostrar as **2 edições** numeradas → escolher `1` → digitar o CPF `12345678901` (Alice Ribeiro) → mostrar confirmação.
3. **Histórico em pilha:** Voltar ao menu (`1`) → Menu `9` (Listar empréstimos) → mostrar que o empréstimo aparece no topo como **Ativo**. *(Opcional se sobrar 10s: devolver em `2` com CPF `12345678901` e ISBN `9788551005378`.)*

> `[Passagem de bastão]` *"Agora que vimos a Versão 2 funcionando na prática, o [Integrante 3] vai mostrar os números que comprovam o ganho de velocidade e o que avaliamos na Entrega 4."*

---

## 🗣️ Integrante 3 — Versão 2, Entrega 4 e Conclusão (06:30 – 10:00 | 3 min 30 s)

### Bloco 3.1 — Entrega 4: Medindo o desempenho na prática (06:30 – 08:15)
> `[Slide sugerido: Tabela/gráfico simples comparando 100.000 registros — Versão 1 (ArrayList) vs. Versão 2 (LinkedHashMap e ArrayDeque)]`

**Fala sugerida:**
> "Obrigado, [Integrante 2]! Na **Entrega 4**, a pergunta que precisávamos responder com dados reais era: *essa troca de estruturas realmente faz diferença?*  
> Para testar isso de verdade, criamos um programa de medição dentro do próprio projeto (`BenchmarkDesempenho`) e colocamos o sistema à prova com bases crescentes: de **1.000 até 100.000 registros**, fazendo **1.000 buscas seguidas** em cada cenário.  
> Olhem a diferença nos números que medimos no computador:
> - **Buscando livro por ISBN em 100.000 livros:** a lista da Versão 1 levou **1.578 milissegundos** — mais de um segundo e meio. Com o `LinkedHashMap` da Versão 2, caiu para **0,44 milissegundo**! Isso é cerca de **3.588 vezes mais rápido**.
> - **Buscando livro por título em 100.000 livros:** caiu de **2.134 milissegundos** (mais de 2 segundos) para **0,20 milissegundo** — mais de **10.600 vezes mais rápido**.
> - **Buscando usuário por CPF em 100.000 cadastros:** caiu de **461 milissegundos** para **0,17 milissegundo** — cerca de **2.700 vezes mais rápido**.
> - **Inserindo 50.000 empréstimos no topo do histórico:** colocando no início de uma lista comum, o sistema precisava empurrar todos os itens anteriores para o lado e levou **179 milissegundos**. Com a pilha `ArrayDeque`, caiu para **7 milissegundos** — **25 vezes mais rápido**."

### Bloco 3.2 — Por que essas estruturas e não outras? + Testes (08:15 – 09:20)
> `[Slide sugerido: Quadro comparativo resumido ("Por que escolhemos") + Selo "41/41 testes manuais aprovados"]`

**Fala sugerida:**
> "Também comparamos outras alternativas no nosso relatório:
> - Entre o `HashMap` comum, o `TreeMap` (que ordena em árvore) e o **`LinkedHashMap`**: o `TreeMap` também foi muito rápido (~1 ms em 100 mil itens), mas o `LinkedHashMap` foi ainda mais rápido nas buscas e manteve a **ordem original de cadastro** sem esforço extra.
> - Para o histórico, preferimos o **`ArrayDeque`** em vez da classe antiga `Stack` ou de `LinkedList`, porque ele gasta menos memória e é a recomendação oficial do Java moderno para pilhas.
> - E para garantir que nada quebrou nessa evolução, atualizamos toda a nossa suíte própria de validação (`ManualTestRunner`): **41 verificações automáticas** cobrindo duplicidade de ISBN e CPF, títulos repetidos, busca por autor, empréstimos, devoluções e ordem do histórico — todas passando com **0 falhas**."

### Bloco 3.3 — Conclusão e encerramento (09:20 – 10:00)
> `[Slide sugerido: Slide final com as 3 lições aprendidas + link do repositório e agradecimento]`

**Fala sugerida:**
> "Para fechar: o **Cantinho da Leitura** mostrou na prática que a estrutura de dados certa transforma um sistema. Mantivemos o código limpo, separado em camadas fáceis de entender para quem está estudando programação, e conseguimos multiplicar a velocidade das operações em milhares de vezes apenas escolhendo `LinkedHashMap` e `ArrayDeque` com justificativa clara para cada problema.  
> Todo o código, os testes, o benchmark e o relatório completo estão documentados no repositório. Muito obrigado pela atenção, e ficamos à disposição para perguntas!"

---

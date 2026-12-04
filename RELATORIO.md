# 📊 Relatório Final — Cantinho da Leitura (Entregas 3 e 4)

**Disciplina:** Abstração em Estrutura de Dados  
**Instituição:** Centro Universitário Salesiano – UNISALES (Vitória/ES)  
**Professor Orientador:** Lucas Daniel Barboza  
**Equipe:** Andrew Minto Neves · Erasmo Ribeiro Bezerra · Gabriel de Jesus Santana Serri  

---

## 1. Contextualização e Objetivo

O projeto **Cantinho da Leitura** é uma aplicação de console em Java para o gerenciamento do acervo, dos usuários e dos empréstimos de uma biblioteca. Na primeira versão (entregas 1 e 2), as coleções em memória eram mantidas exclusivamente por listas lineares (`ArrayList`), o que tornava as operações de consulta e verificação de duplicidade dependentes de varreduras sequenciais.

Na nova versão (entregas 3 e 4), o sistema evoluiu para incorporar **estruturas de dados não lineares (dispersão)** e uma **estrutura de pilha (`Deque`)**, preservando a simplicidade arquitetural (`model`, `service`, `ui`, `data`, `test`) para fins didáticos, com validação funcional e análise experimental de desempenho.

---

## 2. Estruturas de Dados Adotadas e Justificativa

### 2.1 Tabela de Dispersão com Ordem de Inserção (`Map` / `LinkedHashMap`)

Em [LivroService.java](src/service/LivroService.java) e [UsuarioService.java](src/service/UsuarioService.java), o armazenamento linear em `ArrayList` foi substituído pela interface `Map` com implementação `LinkedHashMap`:

- **`LinkedHashMap<String, LivroModel>` (`livrosPorIsbn`)**:
  - **Por quê:** Cada livro possui um ISBN único. A tabela hash interna permite verificar duplicidades no cadastro e consultar por ISBN em tempo médio constante **O(1)**, enquanto a lista duplamente ligada interna preserva a ordem de cadastro ao listar o acervo (`Map.values()`).
- **`LinkedHashMap<String, List<LivroModel>>` (`livrosPorTitulo` e `livrosPorAutor`)**:
  - **Por quê:** Títulos e autores podem corresponder a vários livros (edições distintas ou obras diferentes do mesmo autor). Mapear a chave normalizada para uma `List<LivroModel>` entrega retorno imediato **O(1) médio** para buscas exatas, mantendo um **fallback de busca parcial O(n)** sobre `livrosPorIsbn.values()` quando o usuário digita apenas um trecho do título ou sobrenome do(a) autor(a).
- **`LinkedHashMap<String, UsuarioModel>` (`usuariosPorCpf` e `usuariosPorNome`)**:
  - **Por quê:** Garante unicidade de CPF (apenas dígitos) e de nome (case-insensitive) no cadastro e viabiliza buscas instantâneas em **O(1) médio**, tanto na consulta direta quanto no fluxo de empréstimo e devolução por CPF.

> **Normalização consistente:** Todas as chaves passam por métodos auxiliares simples (`normalizarIsbn`, `normalizarTexto`, `normalizarCpf`, `normalizarNome`) para ignorar diferenças de maiúsculas/minúsculas, espaços extras e pontuação de CPF/ISBN.

### 2.2 Pilha (`Deque` / `ArrayDeque`)

Em [BibliotecaService.java](src/service/BibliotecaService.java), o histórico de empréstimos passou a utilizar `Deque<EmprestimoModel>` com implementação `ArrayDeque`:

- **`ArrayDeque<EmprestimoModel>` (`historicoEmprestimos`)**:
  - **Por quê:** A visualização do histórico precisa exibir primeiro os registros mais recentes (ordem cronológica decrescente). Com `push()`, cada novo empréstimo é inserido no topo em **O(1)** amortizado (sem deslocar elementos como ocorreria em `ArrayList.add(0, item)`).
  - **Preservação do histórico:** A listagem percorre a `ArrayDeque` retornando `new ArrayList<>(historicoEmprestimos)`, sem chamar `pop()`, mantendo todos os empréstimos ativos e concluídos intactos.

---

## 3. Análise de Complexidade Computacional

Considerando **n** como o total de registros (livros, usuários ou empréstimos) e **k** como a quantidade de livros retornados por um mesmo título/autor:

| Operação | Versão 1 (`ArrayList`) | Versão 2 (`LinkedHashMap` / `ArrayDeque`) | Pior Caso (v2) | Espaço Auxiliar |
| :--- | :--- | :--- | :--- | :--- |
| Cadastrar livro (com checagem de ISBN) | O(n) | **O(1) médio** | O(n) (colisões extremas / resize) | O(n) |
| Buscar livro por ISBN | O(n) | **O(1) médio** | O(n) | O(n) |
| Buscar livro por título exato | O(n) | **O(1) médio + O(k)** | O(n) | O(n) |
| Buscar livro por título/autor parcial (fallback) | O(n) | **O(n)** | O(n) | O(k) |
| Buscar livro por autor exato | O(n) | **O(1) médio + O(k)** | O(n) | O(n) |
| Cadastrar usuário (CPF e nome únicos) | O(n) | **O(1) médio** | O(n) | O(n) |
| Buscar usuário por CPF ou nome | O(n) | **O(1) médio** | O(n) | O(n) |
| Registrar empréstimo no topo do histórico | O(1) no fim / O(n) no início | **O(1) amortizado** (`push`) | O(n) (realocação rara do buffer) | O(n) |
| Listar acervo / usuários / empréstimos | O(n) | **O(n)** | O(n) | O(n) (cópia defensiva) |
| Buscar empréstimo ativo na devolução | O(n) | **O(n)** | O(n) | O(1) |

**Observação sobre devoluções:** A busca do empréstimo ativo em `BibliotecaService.devolverLivro()` permanece **O(n)** sobre `historicoEmprestimos`, o que é adequado ao escopo atual de uma biblioteca acadêmica. Caso o histórico cresça para centenas de milhares de registros, um índice `Map<String, EmprestimoModel>` por ISBN para empréstimos ativos reduziria também essa etapa para O(1) médio.

---

## 4. Comparação entre Alternativas de Implementação

### 4.1 `ArrayList` vs. `HashMap` vs. `LinkedHashMap` vs. `TreeMap`

| Critério | `ArrayList` | `HashMap` | `LinkedHashMap` (Escolhida) | `TreeMap` (Árvore Rubro-Negra) |
| :--- | :--- | :--- | :--- | :--- |
| Busca por chave | O(n) | O(1) médio | **O(1) médio** | O(log n) |
| Inserção | O(1) amortizado | O(1) médio | **O(1) médio** | O(log n) |
| Ordem na iteração | Ordem de inserção | Sem garantia de ordem | **Ordem de inserção** | Ordem alfabética/natural das chaves |
| Uso de memória | Menor (array contíguo) | Médio (buckets + nós) | Médio-alto (buckets + ponteiros duplos) | Alto (nós de árvore com referências) |
| Adequação ao projeto | Baixa para buscas por chave | Boa, mas embaralha listagens | **Ideal:** une busca O(1) com listagem ordenada de cadastro | Útil apenas se precisássemos listar sempre em ordem alfabética |

### 4.2 `ArrayList.add(0)` vs. `Stack` vs. `LinkedList` vs. `ArrayDeque`

| Estrutura | Inserção no topo | Consumo de memória | Observação técnica |
| :--- | :--- | :--- | :--- |
| `ArrayList.add(0, elem)` | O(n) (O(n²) para N itens) | Contíguo | Desloca todo o vetor a cada novo empréstimo no topo. |
| `java.util.Stack` | O(1) amortizado | Contíguo | Classe legada de Java 1.0 baseada em `Vector`; métodos sincronizados desnecessários em app single-thread. |
| `LinkedList` (como `Deque`) | O(1) | Alto (1 objeto nó por elemento) | Maior pressão no Garbage Collector e pior localidade de cache. |
| **`ArrayDeque` (Escolhida)** | **O(1) amortizado** | **Contíguo (array circular)** | Recomendada pela própria documentação oficial do Java como pilha/fila mais eficiente em memória e velocidade. |

---

## 5. Avaliação Experimental de Desempenho

Os experimentos foram executados com a classe [BenchmarkDesempenho.java](src/test/BenchmarkDesempenho.java), sem dependências externas, utilizando `System.nanoTime()` após aquecimento prévio da JVM.

- **Ambiente de execução:** Java `25.0.4.1` | Sistema Operacional: `Windows 11`
- **Metodologia de busca:** `1.000` consultas por rodada (combinando chaves do início, meio, fim e chaves inexistentes) para conjuntos de `1.000`, `10.000`, `50.000` e `100.000` registros.

### 5.1 Busca de Livro por ISBN (1.000 consultas)

| N (livros) | `ArrayList` — O(n) | `LinkedHashMap` — O(1) | `TreeMap` — O(log n) | Ganho (`ArrayList` / `LinkedHashMap`) |
| ---: | ---: | ---: | ---: | ---: |
| 1.000 | 9,09 ms (9,09 µs/op) | **0,10 ms (0,10 µs/op)** | 0,15 ms (0,15 µs/op) | ~90,9x |
| 10.000 | 41,61 ms (41,61 µs/op) | **0,17 ms (0,17 µs/op)** | 0,50 ms (0,50 µs/op) | ~244,8x |
| 50.000 | 335,13 ms (335,13 µs/op) | **0,34 ms (0,34 µs/op)** | 0,85 ms (0,85 µs/op) | ~985,7x |
| 100.000 | 1578,82 ms (1578,82 µs/op) | **0,44 ms (0,44 µs/op)** | 1,29 ms (1,29 µs/op) | **~3.588,2x** |

### 5.2 Busca de Usuário por CPF (1.000 consultas)

| N (usuários) | `ArrayList` — O(n) | `LinkedHashMap` — O(1) | `TreeMap` — O(log n) | Ganho (`ArrayList` / `LinkedHashMap`) |
| ---: | ---: | ---: | ---: | ---: |
| 1.000 | 10,16 ms (10,16 µs/op) | **0,08 ms (0,08 µs/op)** | 0,14 ms (0,14 µs/op) | ~127,0x |
| 10.000 | 26,84 ms (26,84 µs/op) | **0,19 ms (0,19 µs/op)** | 0,29 ms (0,29 µs/op) | ~141,3x |
| 50.000 | 212,04 ms (212,04 µs/op) | **0,20 ms (0,20 µs/op)** | 0,68 ms (0,68 µs/op) | ~1.060,2x |
| 100.000 | 461,70 ms (461,70 µs/op) | **0,17 ms (0,17 µs/op)** | 0,90 ms (0,90 µs/op) | **~2.715,9x** |

### 5.3 Busca Exata de Livro por Título (1.000 consultas, com títulos repetidos)

| N (livros) | `ArrayList` — O(n) | `LinkedHashMap` — O(1) | `TreeMap` — O(log n) | Ganho (`ArrayList` / `LinkedHashMap`) |
| ---: | ---: | ---: | ---: | ---: |
| 1.000 | 20,94 ms (20,94 µs/op) | **0,10 ms (0,10 µs/op)** | 0,18 ms (0,18 µs/op) | ~209,4x |
| 10.000 | 107,29 ms (107,29 µs/op) | **0,18 ms (0,18 µs/op)** | 0,37 ms (0,37 µs/op) | ~596,1x |
| 50.000 | 948,74 ms (948,74 µs/op) | **0,18 ms (0,18 µs/op)** | 0,98 ms (0,98 µs/op) | ~5.270,8x |
| 100.000 | 2134,51 ms (2134,51 µs/op) | **0,20 ms (0,20 µs/op)** | 1,02 ms (1,02 µs/op) | **~10.672,6x** |

### 5.4 Inserção de N Empréstimos no Topo do Histórico (ordem mais recente primeiro)

| N (empréstimos) | `ArrayList.add(0, e)` — O(n²) | `ArrayDeque.push(e)` — O(n) | Ganho (`ArrayList` / `ArrayDeque`) |
| ---: | ---: | ---: | ---: |
| 1.000 | 0,67 ms (0,67 µs/op) | **0,43 ms (0,43 µs/op)** | ~1,6x |
| 5.000 | 3,60 ms (0,72 µs/op) | **1,61 ms (0,32 µs/op)** | ~2,2x |
| 10.000 | 16,91 ms (1,69 µs/op) | **2,02 ms (0,20 µs/op)** | ~8,4x |
| 50.000 | 179,67 ms (3,59 µs/op) | **7,09 ms (0,14 µs/op)** | **~25,3x** |

### 5.5 Interpretação dos Resultados

1. **Crescimento linear vs. constante:** Enquanto o `ArrayList` cresceu proporcionalmente ao tamanho da base (saltando de ~9 ms para ~1.579 ms na busca por ISBN e de ~21 ms para ~2.135 ms na busca por título ao passar de 1.000 para 100.000 livros), o `LinkedHashMap` manteve o tempo total abaixo de **0,5 ms** para 1.000 buscas mesmo com 100.000 elementos.
2. **Comparação com `TreeMap`:** O `TreeMap` também apresentou excelente desempenho por ter complexidade O(log n), ficando em torno de 0,90 ms a 1,29 ms para 100.000 elementos. Ainda assim, o `LinkedHashMap` foi de **2,9x a 5,3x mais rápido** nas buscas com 100.000 itens e atendeu diretamente ao requisito de preservar a ordem de cadastro.
3. **Impacto da inserção no topo com `ArrayDeque`:** Em 50.000 inserções no início, `ArrayList.add(0, ...)` já exigiu `179,67 ms` devido ao deslocamento repetido do array interno (`O(n²)` acumulado), enquanto `ArrayDeque.push(...)` concluiu tudo em **`7,09 ms`** mantendo custo médio constante por inserção.

---

## 6. Validação Funcional

Todos os fluxos de negócio foram validados pela suíte manual [ManualTestRunner.java](src/test/ManualTestRunner.java), cobrindo:

- [LivroServiceTest.java](src/test/LivroServiceTest.java): rejeição de ISBN duplicado com normalização, busca por ISBN em O(1), títulos repetidos, buscas exatas e parciais por título e autor, e preservação da ordem de cadastro.
- [UsuarioServiceTest.java](src/test/UsuarioServiceTest.java): rejeição de CPF (com e sem máscara) e nome duplicados, busca por CPF normalizado, busca por nome e preservação da ordem de cadastro.
- [BibliotecaServiceTest.java](src/test/BibliotecaServiceTest.java): empréstimo e devolução por CPF, bloqueio de empréstimo duplicado e livro indisponível, ordenação do histórico do mais recente ao mais antigo via `ArrayDeque` e manutenção dos registros após múltiplas listagens (sem `pop()`).

**Resultado obtido após a última alteração de código:** `41 executados | 41 passaram | 0 falharam`.

---

## 7. Conclusão

A evolução do **Cantinho da Leitura** atingiu os objetivos das entregas 3 e 4 mantendo o código acessível a estudantes: a substituição das buscas lineares por `LinkedHashMap` eliminou o gargalo de crescimento O(n) nas consultas e validações de unicidade, e o uso de `ArrayDeque` resolveu de forma natural e eficiente a exibição cronológica decrescente do histórico de empréstimos.

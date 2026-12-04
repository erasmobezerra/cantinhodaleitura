package test;

import model.EmprestimoModel;
import model.LivroModel;
import model.UsuarioModel;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Classe simples e independente para comparar o desempenho entre as estruturas lineares
 * da versão inicial (ArrayList) e as estruturas adotadas/avaliadas na nova versão
 * (LinkedHashMap, TreeMap e ArrayDeque).
 *
 * Execute com: java -cp out test.BenchmarkDesempenho
 */
public class BenchmarkDesempenho {

    private static final int[] TAMANHOS_BUSCA = {1_000, 10_000, 50_000, 100_000};
    private static final int[] TAMANHOS_PILHA = {1_000, 5_000, 10_000, 50_000};
    private static final int QUANTIDADE_BUSCAS = 1_000;

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        System.out.println("==========================================================================");
        System.out.println("          BENCHMARK DE DESEMPENHO - CANTINHO DA LEITURA (JAVA)            ");
        System.out.println("==========================================================================");
        System.out.println("Java: " + System.getProperty("java.version")
                + " | SO: " + System.getProperty("os.name"));
        System.out.println("Consultas por rodada de busca: " + QUANTIDADE_BUSCAS + " operacoes");
        System.out.println();

        aquecerJvm();

        executarBenchmarkBuscaIsbn();
        executarBenchmarkBuscaCpf();
        executarBenchmarkBuscaTitulo();
        executarBenchmarkInsercaoTopoHistorico();

        System.out.println("Benchmark concluido.");
    }

    /**
     * Executa poucas iteracoes iniciais para aquecer o compilador JIT da JVM
     * antes das medicoes oficiais.
     */
    private static void aquecerJvm() {
        List<LivroModel> lista = gerarLivros(1_000);
        Map<String, LivroModel> linkedMap = new LinkedHashMap<>();
        Map<String, LivroModel> treeMap = new TreeMap<>();
        for (LivroModel livro : lista) {
            linkedMap.put(livro.getIsbn(), livro);
            treeMap.put(livro.getIsbn(), livro);
        }
        String[] chaves = gerarChavesConsulta(1_000, "9780000", QUANTIDADE_BUSCAS);
        for (String chave : chaves) {
            buscarLivroListaPorIsbn(lista, chave);
            linkedMap.get(chave);
            treeMap.get(chave);
        }

        UsuarioModel usuario = new UsuarioModel("Aquecimento", "12345678900");
        LivroModel livro = lista.get(0);
        List<EmprestimoModel> listaTopo = new ArrayList<>();
        Deque<EmprestimoModel> pilha = new ArrayDeque<>();
        for (int i = 0; i < 1_000; i++) {
            listaTopo.add(0, new EmprestimoModel(usuario, livro));
            pilha.push(new EmprestimoModel(usuario, livro));
        }
    }

    private static void executarBenchmarkBuscaIsbn() {
        System.out.println("1) Busca de Livro por ISBN (" + QUANTIDADE_BUSCAS + " consultas)");
        System.out.printf("%-10s | %-20s | %-20s | %-20s%n",
                "N", "ArrayList O(n)", "LinkedHashMap O(1)", "TreeMap O(log n)");
        System.out.println("-----------+----------------------+----------------------+----------------------");

        for (int n : TAMANHOS_BUSCA) {
            List<LivroModel> lista = gerarLivros(n);
            Map<String, LivroModel> linkedMap = new LinkedHashMap<>();
            Map<String, LivroModel> treeMap = new TreeMap<>();
            for (LivroModel livro : lista) {
                linkedMap.put(livro.getIsbn(), livro);
                treeMap.put(livro.getIsbn(), livro);
            }

            String[] chaves = gerarChavesConsulta(n, "9780000", QUANTIDADE_BUSCAS);
            int encontrados = 0;

            long t0 = System.nanoTime();
            for (String chave : chaves) {
                if (buscarLivroListaPorIsbn(lista, chave) != null) {
                    encontrados++;
                }
            }
            long nsLista = System.nanoTime() - t0;

            t0 = System.nanoTime();
            for (String chave : chaves) {
                if (linkedMap.get(chave) != null) {
                    encontrados++;
                }
            }
            long nsLinked = System.nanoTime() - t0;

            t0 = System.nanoTime();
            for (String chave : chaves) {
                if (treeMap.get(chave) != null) {
                    encontrados++;
                }
            }
            long nsTree = System.nanoTime() - t0;

            if (encontrados < 0) {
                System.out.print("");
            }

            System.out.printf("%-10d | %-20s | %-20s | %-20s%n",
                    n,
                    formatarTempo(nsLista, QUANTIDADE_BUSCAS),
                    formatarTempo(nsLinked, QUANTIDADE_BUSCAS),
                    formatarTempo(nsTree, QUANTIDADE_BUSCAS));
        }
        System.out.println();
    }

    private static void executarBenchmarkBuscaCpf() {
        System.out.println("2) Busca de Usuario por CPF (" + QUANTIDADE_BUSCAS + " consultas)");
        System.out.printf("%-10s | %-20s | %-20s | %-20s%n",
                "N", "ArrayList O(n)", "LinkedHashMap O(1)", "TreeMap O(log n)");
        System.out.println("-----------+----------------------+----------------------+----------------------");

        for (int n : TAMANHOS_BUSCA) {
            List<UsuarioModel> lista = gerarUsuarios(n);
            Map<String, UsuarioModel> linkedMap = new LinkedHashMap<>();
            Map<String, UsuarioModel> treeMap = new TreeMap<>();
            for (UsuarioModel usuario : lista) {
                linkedMap.put(usuario.getCpf(), usuario);
                treeMap.put(usuario.getCpf(), usuario);
            }

            String[] chaves = gerarChavesConsulta(n, "1000000", QUANTIDADE_BUSCAS);
            int encontrados = 0;

            long t0 = System.nanoTime();
            for (String chave : chaves) {
                if (buscarUsuarioListaPorCpf(lista, chave) != null) {
                    encontrados++;
                }
            }
            long nsLista = System.nanoTime() - t0;

            t0 = System.nanoTime();
            for (String chave : chaves) {
                if (linkedMap.get(chave) != null) {
                    encontrados++;
                }
            }
            long nsLinked = System.nanoTime() - t0;

            t0 = System.nanoTime();
            for (String chave : chaves) {
                if (treeMap.get(chave) != null) {
                    encontrados++;
                }
            }
            long nsTree = System.nanoTime() - t0;

            if (encontrados < 0) {
                System.out.print("");
            }

            System.out.printf("%-10d | %-20s | %-20s | %-20s%n",
                    n,
                    formatarTempo(nsLista, QUANTIDADE_BUSCAS),
                    formatarTempo(nsLinked, QUANTIDADE_BUSCAS),
                    formatarTempo(nsTree, QUANTIDADE_BUSCAS));
        }
        System.out.println();
    }

    private static void executarBenchmarkBuscaTitulo() {
        System.out.println("3) Busca Exata de Livro por Titulo (" + QUANTIDADE_BUSCAS + " consultas)");
        System.out.printf("%-10s | %-20s | %-20s | %-20s%n",
                "N", "ArrayList O(n)", "LinkedHashMap O(1)", "TreeMap O(log n)");
        System.out.println("-----------+----------------------+----------------------+----------------------");

        for (int n : TAMANHOS_BUSCA) {
            List<LivroModel> lista = gerarLivros(n);
            Map<String, List<LivroModel>> linkedMap = new LinkedHashMap<>();
            Map<String, List<LivroModel>> treeMap = new TreeMap<>();

            for (LivroModel livro : lista) {
                String chaveTitulo = livro.getTitulo().toLowerCase();
                linkedMap.computeIfAbsent(chaveTitulo, k -> new ArrayList<>()).add(livro);
                treeMap.computeIfAbsent(chaveTitulo, k -> new ArrayList<>()).add(livro);
            }

            // Cada titulo aparece em 2 edicoes (n / 2 titulos distintos) para simular titulos repetidos
            int distintos = Math.max(1, n / 2);
            String[] chaves = gerarChavesTituloConsulta(distintos, QUANTIDADE_BUSCAS);
            int totalEncontrados = 0;

            long t0 = System.nanoTime();
            for (String chave : chaves) {
                totalEncontrados += buscarLivrosListaPorTitulo(lista, chave).size();
            }
            long nsLista = System.nanoTime() - t0;

            t0 = System.nanoTime();
            for (String chave : chaves) {
                List<LivroModel> res = linkedMap.get(chave);
                if (res != null) {
                    totalEncontrados += res.size();
                }
            }
            long nsLinked = System.nanoTime() - t0;

            t0 = System.nanoTime();
            for (String chave : chaves) {
                List<LivroModel> res = treeMap.get(chave);
                if (res != null) {
                    totalEncontrados += res.size();
                }
            }
            long nsTree = System.nanoTime() - t0;

            if (totalEncontrados < 0) {
                System.out.print("");
            }

            System.out.printf("%-10d | %-20s | %-20s | %-20s%n",
                    n,
                    formatarTempo(nsLista, QUANTIDADE_BUSCAS),
                    formatarTempo(nsLinked, QUANTIDADE_BUSCAS),
                    formatarTempo(nsTree, QUANTIDADE_BUSCAS));
        }
        System.out.println();
    }

    private static void executarBenchmarkInsercaoTopoHistorico() {
        System.out.println("4) Insercao de N Emprestimos no Topo do Historico (mais recente primeiro)");
        System.out.printf("%-10s | %-22s | %-22s%n",
                "N", "ArrayList.add(0) O(n^2)", "ArrayDeque.push() O(n)");
        System.out.println("-----------+------------------------+------------------------");

        UsuarioModel usuario = new UsuarioModel("Leitor Teste", "12345678900");
        LivroModel livro = new LivroModel("9780000000001", "Livro Teste", "Autor Teste");

        for (int n : TAMANHOS_PILHA) {
            List<EmprestimoModel> listaTopo = new ArrayList<>();
            long t0 = System.nanoTime();
            for (int i = 0; i < n; i++) {
                listaTopo.add(0, new EmprestimoModel(usuario, livro));
            }
            long nsLista = System.nanoTime() - t0;

            Deque<EmprestimoModel> pilha = new ArrayDeque<>();
            t0 = System.nanoTime();
            for (int i = 0; i < n; i++) {
                pilha.push(new EmprestimoModel(usuario, livro));
            }
            long nsDeque = System.nanoTime() - t0;

            if (listaTopo.size() != pilha.size()) {
                System.out.print("");
            }

            System.out.printf("%-10d | %-22s | %-22s%n",
                    n,
                    formatarTempo(nsLista, n),
                    formatarTempo(nsDeque, n));
        }
        System.out.println();
    }

    private static List<LivroModel> gerarLivros(int n) {
        List<LivroModel> livros = new ArrayList<>(n);
        int distintos = Math.max(1, n / 2);
        for (int i = 0; i < n; i++) {
            String isbn = "9780000" + i;
            String titulo = "Titulo " + (i % distintos);
            String autor = "Autor " + (i % 500);
            livros.add(new LivroModel(isbn, titulo, autor));
        }
        return livros;
    }

    private static List<UsuarioModel> gerarUsuarios(int n) {
        List<UsuarioModel> usuarios = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            usuarios.add(new UsuarioModel("Usuario " + i, "1000000" + i));
        }
        return usuarios;
    }

    private static String[] gerarChavesConsulta(int n, String prefixo, int quantidade) {
        String[] chaves = new String[quantidade];
        for (int i = 0; i < quantidade; i++) {
            if (i % 10 == 0) {
                chaves[i] = prefixo + (n + i); // Chave inexistente (pior caso para ArrayList)
            } else {
                int idx = (int) (((long) i * (n - 1)) / quantidade);
                chaves[i] = prefixo + idx;
            }
        }
        return chaves;
    }

    private static String[] gerarChavesTituloConsulta(int distintos, int quantidade) {
        String[] chaves = new String[quantidade];
        for (int i = 0; i < quantidade; i++) {
            if (i % 10 == 0) {
                chaves[i] = "titulo inexistente " + i;
            } else {
                int idx = (int) (((long) i * (distintos - 1)) / quantidade);
                chaves[i] = "titulo " + idx;
            }
        }
        return chaves;
    }

    private static LivroModel buscarLivroListaPorIsbn(List<LivroModel> livros, String isbn) {
        for (LivroModel l : livros) {
            if (l.getIsbn().equalsIgnoreCase(isbn)) {
                return l;
            }
        }
        return null;
    }

    private static UsuarioModel buscarUsuarioListaPorCpf(List<UsuarioModel> usuarios, String cpf) {
        for (UsuarioModel u : usuarios) {
            if (u.getCpf().equals(cpf)) {
                return u;
            }
        }
        return null;
    }

    private static List<LivroModel> buscarLivrosListaPorTitulo(List<LivroModel> livros, String titulo) {
        List<LivroModel> encontrados = new ArrayList<>();
        for (LivroModel l : livros) {
            if (l.getTitulo().equalsIgnoreCase(titulo)) {
                encontrados.add(l);
            }
        }
        return encontrados;
    }

    private static String formatarTempo(long nanos, int operacoes) {
        double ms = nanos / 1_000_000.0;
        double usPorOp = (nanos / 1_000.0) / operacoes;
        return String.format("%.2f ms (%.2f us)", ms, usPorOp);
    }
}

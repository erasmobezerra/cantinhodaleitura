package ui;

import model.LivroModel;
import service.LivroService;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Classe de Interface com o Usuário (UI) responsável por gerenciar a interação via console
 * relacionada ao cadastro, consulta e listagem de livros da biblioteca.
 */
public class LivroUI {

    private final LivroService livroService;
    private final Scanner scanner;

    /**
     * Construtor que recebe o serviço de livros e o Scanner compartilhado.
     */
    public LivroUI(LivroService livroService, Scanner scanner) {
        this.livroService = livroService;
        this.scanner = scanner;
    }

    /**
     * Interface interativa para cadastrar um novo livro.
     */
    public void cadastrarLivro() {
        System.out.print("\nDigite o título do livro: ");
        String titulo = scanner.nextLine();

        System.out.print("Digite o autor do livro: ");
        String autor = scanner.nextLine();

        System.out.print("Digite o ISBN do livro: ");
        String isbn = scanner.nextLine();

        LivroModel livro = new LivroModel(isbn, titulo, autor);
        boolean sucesso = livroService.adicionarLivro(livro);

        if (sucesso) {
            System.out.println("Livro cadastrado com sucesso!");
        } else {
            System.out.println("Não foi possível cadastrar. Verifique se o ISBN é válido ou já existe.");
        }
    }

    /**
     * Interface interativa para consultar livros por ISBN, título ou autor(a).
     */
    public void consultarLivro() {
        List<LivroModel> encontrados = buscarLivrosInterativo();

        if (encontrados.isEmpty()) {
            System.out.println("Nenhum livro encontrado.");
            return;
        }

        System.out.println("\nLivros encontrados (" + encontrados.size() + "):");
        for (LivroModel livro : encontrados) {
            System.out.println("Título: " + livro.getTitulo()
                    + " | Autor: " + livro.getAutor()
                    + " | ISBN: " + livro.getIsbn()
                    + " | Disponível: " + (livro.isDisponivel() ? "Sim" : "Não"));
        }
    }

    /**
     * Exibe as opções de busca de livro (ISBN, Título ou Autor) e retorna os livros encontrados.
     * Reutilizado tanto na consulta de livros quanto no fluxo de empréstimo.
     */
    public List<LivroModel> buscarLivrosInterativo() {
        System.out.println("\nComo deseja buscar o livro?");
        System.out.println("1. Por ISBN");
        System.out.println("2. Por Título");
        System.out.println("3. Por Autor(a)");
        System.out.print("Escolha uma opção: ");

        int opcao = lerInteiro();
        switch (opcao) {
            case 1 -> {
                System.out.print("Digite o ISBN do livro: ");
                String isbn = scanner.nextLine();
                LivroModel livro = livroService.buscarLivroPorIsbn(isbn);
                List<LivroModel> resultado = new ArrayList<>();
                if (livro != null) {
                    resultado.add(livro);
                }
                return resultado;
            }
            case 2 -> {
                System.out.print("Digite o título do livro: ");
                String titulo = scanner.nextLine();
                return livroService.buscarLivrosPorTitulo(titulo);
            }
            case 3 -> {
                System.out.print("Digite o nome do(a) autor(a): ");
                String autor = scanner.nextLine();
                return livroService.buscarLivrosPorAutor(autor);
            }
            default -> {
                System.out.println("Opção inválida.");
                return new ArrayList<>();
            }
        }
    }

    /**
     * Exibe no console a lista completa de todos os livros cadastrados no sistema.
     */
    public void listarLivros() {
        List<LivroModel> livros = livroService.listarLivros();
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro cadastrado.");
            return;
        }

        System.out.println("\nLista de livros:");
        for (LivroModel l : livros) {
            System.out.println("Título: " + l.getTitulo()
                    + " | Autor: " + l.getAutor()
                    + " | ISBN: " + l.getIsbn()
                    + " | Disponível: " + (l.isDisponivel() ? "Sim" : "Não"));
        }
    }

    private int lerInteiro() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}

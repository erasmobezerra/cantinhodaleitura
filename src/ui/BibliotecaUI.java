package ui;

import model.EmprestimoModel;
import model.LivroModel;
import service.BibliotecaService;

import java.util.List;
import java.util.Scanner;

/**
 * Classe de Interface com o Usuário (UI) responsável por gerenciar a interação
 * via console
 * relacionada aos empréstimos e devoluções de livros da biblioteca.
 */
public class BibliotecaUI {

    private final BibliotecaService bibliotecaService;
    private final LivroUI livroUI;
    private final Scanner scanner;

    /**
     * Construtor que recebe o serviço da biblioteca, a UI de livros e o Scanner
     * compartilhado.
     */
    public BibliotecaUI(BibliotecaService bibliotecaService, LivroUI livroUI, Scanner scanner) {
        this.bibliotecaService = bibliotecaService;
        this.livroUI = livroUI;
        this.scanner = scanner;
    }

    /**
     * Fluxo de empréstimo: primeiro consulta e seleciona o livro (por ISBN, título
     * ou autor)
     * e, em seguida, solicita o CPF do usuário para concluir o empréstimo.
     */
    public void emprestarLivro() {
        System.out.println("\n--- Realizar Empréstimo ---");
        List<LivroModel> encontrados = livroUI.buscarLivrosInterativo();

        if (encontrados.isEmpty()) {
            System.out.println("Nenhum livro encontrado. Empréstimo não realizado.");
            return;
        }

        System.out.println("\nLivros encontrados:");
        for (int i = 0; i < encontrados.size(); i++) {
            LivroModel livro = encontrados.get(i);
            System.out.println((i + 1) + ". " + livro.getTitulo()
                    + " | Autor: " + livro.getAutor()
                    + " | ISBN: " + livro.getIsbn()
                    + " | Disponível: " + (livro.isDisponivel() ? "Sim" : "Não"));
        }

        LivroModel livroSelecionado;
        if (encontrados.size() == 1) {
            livroSelecionado = encontrados.get(0);
            System.out.println("Livro selecionado: " + livroSelecionado.getTitulo());
        } else {
            System.out.print("Digite o número do livro desejado (ou 0 para cancelar): ");
            int escolha = lerInteiro();
            if (escolha == 0) {
                System.out.println("Empréstimo cancelado.");
                return;
            }
            if (escolha < 1 || escolha > encontrados.size()) {
                System.out.println("Opção inválida. Empréstimo não realizado.");
                return;
            }
            livroSelecionado = encontrados.get(escolha - 1);
        }

        if (!livroSelecionado.isDisponivel()) {
            System.out.println("O livro selecionado já está emprestado.");
            return;
        }

        System.out.print("Digite o CPF do usuário: ");
        String cpfUsuario = scanner.nextLine();

        boolean sucesso = bibliotecaService.emprestarLivro(cpfUsuario, livroSelecionado.getIsbn());
        if (sucesso) {
            System.out.println("Empréstimo do livro \"" + livroSelecionado.getTitulo() + "\" realizado com sucesso!");
        } else {
            System.out
                    .println("Um usuário só pode ter um livro emprestado por vez. Verifique seus empréstimos ativos.");
        }
    }

    /**
     * Interface interativa para registrar a devolução de um livro pelo CPF do
     * usuário e ISBN do livro.
     */
    public void devolverLivro() {
        System.out.print("\nDigite o CPF do usuário: ");
        String cpfUsuario = scanner.nextLine();

        System.out.print("Digite o ISBN do livro: ");
        String isbnLivro = scanner.nextLine();

        boolean sucesso = bibliotecaService.devolverLivro(cpfUsuario, isbnLivro);
        System.out.println(sucesso ? "Devolução registrada com sucesso!" : "Não foi possível registrar a devolução.");
    }

    /**
     * Exibe no console o histórico completo de empréstimos registrados no sistema,
     * do mais recente para o mais antigo.
     */
    public void listarEmprestimos() {
        List<EmprestimoModel> emprestimos = bibliotecaService.listarEmprestimos();
        if (emprestimos.isEmpty()) {
            System.out.println("Nenhum empréstimo registrado.");
            return;
        }

        System.out.println("\nHistórico de empréstimos (do mais recente para o mais antigo):");
        for (EmprestimoModel e : emprestimos) {
            System.out.println("\n | Usuário: " + e.getUsuario().getNome()
                    + " (CPF: " + e.getUsuario().getCpf() + ")"
                    + "\n | Livro: " + e.getLivro().getTitulo()
                    + "\n | Empréstimo: " + e.getDataEmprestimo()
                    + "\n | Devolução prevista: " + e.getDataPrevistaDevolucao()
                    + "\n | Devolução real: "
                    + (e.getDataDevolucao() != null ? e.getDataDevolucao() : "Ainda não devolvido")
                    + "\n | Status: " + (e.isAtivo() ? "Ativo" : "Concluído"));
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

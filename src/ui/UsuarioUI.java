package ui;

import model.UsuarioModel;
import service.UsuarioService;

import java.util.List;
import java.util.Scanner;

/**
 * Classe de Interface com o Usuário (UI) responsável por gerenciar a interação via console
 * relacionada ao cadastro, consulta e listagem de usuários da biblioteca.
 */
public class UsuarioUI {

    private final UsuarioService usuarioService;
    private final Scanner scanner;

    /**
     * Construtor que recebe o serviço de usuários e o Scanner compartilhado.
     */
    public UsuarioUI(UsuarioService usuarioService, Scanner scanner) {
        this.usuarioService = usuarioService;
        this.scanner = scanner;
    }

    /**
     * Interface interativa para cadastrar um novo usuário, coletando nome e CPF.
     */
    public void cadastrarUsuario() {
        System.out.print("\nDigite o nome do usuário: ");
        String nome = scanner.nextLine();

        System.out.print("Digite o CPF do usuário: ");
        String cpf = scanner.nextLine();

        UsuarioModel usuario = new UsuarioModel(nome, cpf);
        boolean sucesso = usuarioService.adicionarUsuario(usuario);

        if (sucesso) {
            System.out.println("Usuário cadastrado com sucesso!");
        } else {
            System.out.println("Usuário já existe ou dados inválidos.");
        }
    }

    /**
     * Interface interativa para consultar os dados de um usuário a partir do CPF informado.
     */
    public void consultarUsuario() {
        System.out.print("Digite o CPF do usuário: ");
        String cpf = scanner.nextLine();

        UsuarioModel usuario = usuarioService.buscarUsuarioPorCpf(cpf);
        if (usuario != null) {
            System.out.println(usuario);
        } else {
            System.out.println("Usuário não encontrado.");
        }
    }

    /**
     * Exibe no console a lista completa de todos os usuários cadastrados no sistema.
     */
    public void listarUsuarios() {
        List<UsuarioModel> usuarios = usuarioService.listarUsuarios();
        if (usuarios.isEmpty()) {
            System.out.println("Nenhum usuário cadastrado.");
            return;
        }

        System.out.println("\nLista de usuários:");
        for (UsuarioModel u : usuarios) {
            System.out.println("Nome: " + u.getNome()
                    + " | CPF: " + u.getCpf()
                    + " | Livro emprestado: "
                    + (u.getLivroEmprestado() != null ? u.getLivroEmprestado().getTitulo() : "Nenhum"));
        }
    }
}

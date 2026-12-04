package service;

import model.EmprestimoModel;
import model.LivroModel;
import model.UsuarioModel;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Serviço responsável por gerenciar empréstimos, devoluções e o histórico da biblioteca.
 * Utiliza Deque (ArrayDeque) como pilha para registrar e listar o histórico
 * em ordem cronológica decrescente (do mais recente para o mais antigo).
 */
public class BibliotecaService {

    // Pilha que armazena o histórico de empréstimos com o mais recente no topo
    private final Deque<EmprestimoModel> historicoEmprestimos;
    private final LivroService livroService;
    private final UsuarioService usuarioService;

    /**
     * Construtor que recebe os serviços de livros e usuários por injeção de dependência.
     */
    public BibliotecaService(LivroService livroService, UsuarioService usuarioService) {
        this.historicoEmprestimos = new ArrayDeque<>();
        this.livroService = livroService;
        this.usuarioService = usuarioService;
    }

    /**
     * Realiza o empréstimo de um livro para um usuário identificado pelo CPF,
     * validando se o usuário existe, se não possui empréstimo ativo,
     * se o livro existe e se está disponível.
     */
    public boolean emprestarLivro(String cpfUsuario, String isbnLivro) {
        UsuarioModel usuario = usuarioService.buscarUsuarioPorCpf(cpfUsuario);
        if (usuario == null || usuario.getLivroEmprestado() != null) {
            return false;
        }

        LivroModel livro = livroService.buscarLivroPorIsbn(isbnLivro);
        if (livro == null || !livro.isDisponivel()) {
            return false;
        }

        EmprestimoModel emprestimo = new EmprestimoModel(usuario, livro);
        // Insere no topo da pilha em O(1) para manter os empréstimos mais recentes primeiro
        historicoEmprestimos.push(emprestimo);
        usuario.emprestarLivro(livro);
        return true;
    }

    /**
     * Realiza a devolução de um livro emprestado por um usuário identificado pelo CPF,
     * atualizando o histórico e liberando tanto o livro quanto o usuário.
     */
    public boolean devolverLivro(String cpfUsuario, String isbnLivro) {
        UsuarioModel usuario = usuarioService.buscarUsuarioPorCpf(cpfUsuario);
        if (usuario == null || usuario.getLivroEmprestado() == null) {
            return false;
        }

        LivroModel livro = livroService.buscarLivroPorIsbn(isbnLivro);
        if (livro == null) {
            return false;
        }

        EmprestimoModel emprestimoAtivo = buscarEmprestimoAtivo(usuario, livro);
        if (emprestimoAtivo == null) {
            return false;
        }

        emprestimoAtivo.registrarDevolucao();
        usuario.devolverLivro();
        return true;
    }

    /**
     * Retorna uma cópia da lista de empréstimos ordenados do mais recente para o mais antigo.
     * Percorre a ArrayDeque sem usar pop(), preservando todo o histórico registrado.
     */
    public List<EmprestimoModel> listarEmprestimos() {
        return new ArrayList<>(historicoEmprestimos);
    }

    /**
     * Busca o empréstimo ativo que vincula o usuário ao livro informado.
     */
    private EmprestimoModel buscarEmprestimoAtivo(UsuarioModel usuario, LivroModel livro) {
        for (EmprestimoModel emprestimo : historicoEmprestimos) {
            if (emprestimo.isAtivo() && emprestimo.getUsuario() == usuario && emprestimo.getLivro() == livro) {
                return emprestimo;
            }
        }
        return null;
    }
}

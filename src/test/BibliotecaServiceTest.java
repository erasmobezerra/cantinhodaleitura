package test;

import model.EmprestimoModel;
import model.LivroModel;
import model.UsuarioModel;
import service.BibliotecaService;
import service.LivroService;
import service.UsuarioService;

import java.util.List;

public class BibliotecaServiceTest {

    public static void executar() {
        System.out.println("\n=== BibliotecaServiceTest ===");

        LivroService livroService = new LivroService();
        UsuarioService usuarioService = new UsuarioService();
        BibliotecaService bibliotecaService = new BibliotecaService(livroService, usuarioService);

        UsuarioModel usuario1 = new UsuarioModel("Carlos", "11122233344");
        UsuarioModel usuario2 = new UsuarioModel("Maria", "55566677788");
        LivroModel livro1 = new LivroModel("1111111111111", "O Pequeno Príncipe", "Antoine de Saint-Exupéry");
        LivroModel livro2 = new LivroModel("2222222222222", "1984", "George Orwell");

        TestUtils.assertTrue(usuarioService.adicionarUsuario(usuario1),
                "Usuário 1 deve ser cadastrado antes do empréstimo.");
        TestUtils.assertTrue(usuarioService.adicionarUsuario(usuario2),
                "Usuário 2 deve ser cadastrado antes do empréstimo.");
        TestUtils.assertTrue(livroService.adicionarLivro(livro1),
                "Livro 1 deve ser cadastrado antes do empréstimo.");
        TestUtils.assertTrue(livroService.adicionarLivro(livro2),
                "Livro 2 deve ser cadastrado antes do empréstimo.");

        // Empréstimo deve funcionar usando CPF (inclusive com máscara) para livro disponível
        TestUtils.assertTrue(bibliotecaService.emprestarLivro("111.222.333-44", "1111111111111"),
                "Deveria permitir empréstimo de livro disponível via CPF.");

        TestUtils.assertEquals("O Pequeno Príncipe", usuario1.getLivroEmprestado().getTitulo(),
                "Usuário deve receber o livro como empréstimo ativo.");
        TestUtils.assertFalse(livro1.isDisponivel(),
                "Livro deve ficar indisponível após o empréstimo.");

        // Usuário já com empréstimo não pode pegar outro
        TestUtils.assertFalse(bibliotecaService.emprestarLivro("11122233344", "2222222222222"),
                "Usuário com empréstimo pendente não pode pegar outro livro.");

        // Outro usuário não pode pegar livro já emprestado
        TestUtils.assertFalse(bibliotecaService.emprestarLivro("55566677788", "1111111111111"),
                "Livro indisponível não pode ser emprestado.");

        // Usuário inexistente não pode emprestar
        TestUtils.assertFalse(bibliotecaService.emprestarLivro("00000000000", "2222222222222"),
                "Usuário inexistente não pode emprestar.");

        // Segundo empréstimo válido para testar ordem cronológica decrescente da pilha (Deque)
        TestUtils.assertTrue(bibliotecaService.emprestarLivro("55566677788", "2222222222222"),
                "Segundo usuário deveria conseguir emprestar o livro 2.");

        // Devolução do primeiro livro via CPF
        TestUtils.assertTrue(bibliotecaService.devolverLivro("111.222.333-44", "1111111111111"),
                "Deveria permitir devolução do livro emprestado via CPF.");
        TestUtils.assertTrue(livro1.isDisponivel(),
                "Livro deve voltar a ficar disponível após a devolução.");
        TestUtils.assertEquals(null, usuario1.getLivroEmprestado(),
                "Usuário não deve manter livro emprestado após a devolução.");

        // Não deve permitir devolução duplicada
        TestUtils.assertFalse(bibliotecaService.devolverLivro("11122233344", "1111111111111"),
                "Não deve permitir devolução duplicada do mesmo livro.");

        // Histórico deve listar do mais recente (1984) para o mais antigo (O Pequeno Príncipe)
        List<EmprestimoModel> historico = bibliotecaService.listarEmprestimos();
        TestUtils.assertEquals(2, historico.size(),
                "O histórico deve preservar os 2 empréstimos registrados.");
        TestUtils.assertEquals("1984", historico.get(0).getLivro().getTitulo(),
                "O empréstimo mais recente deveria aparecer primeiro na listagem.");
        TestUtils.assertEquals("O Pequeno Príncipe", historico.get(1).getLivro().getTitulo(),
                "O empréstimo mais antigo deveria aparecer por último na listagem.");
        TestUtils.assertFalse(historico.get(1).isAtivo(),
                "O empréstimo devolvido deve permanecer no histórico com status concluído.");

        // Chamar listarEmprestimos novamente não deve remover itens da ArrayDeque
        TestUtils.assertEquals(2, bibliotecaService.listarEmprestimos().size(),
                "A listagem não deve remover elementos do histórico (sem pop).");

        System.out.println("BibliotecaServiceTest concluído com sucesso.");
    }
}

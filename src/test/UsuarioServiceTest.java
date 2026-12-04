package test;

import model.UsuarioModel;
import service.UsuarioService;

import java.util.List;

public class UsuarioServiceTest {

    public static void executar() {
        System.out.println("\n=== UsuarioServiceTest ===");

        UsuarioService usuarioService = new UsuarioService();

        UsuarioModel usuario1 = new UsuarioModel("Ana Souza", "12345678900");
        UsuarioModel usuarioMesmoCpfComMascara = new UsuarioModel("Maria Silva", "123.456.789-00");
        UsuarioModel usuarioMesmoNome = new UsuarioModel("  ana souza ", "09876543211");
        UsuarioModel usuario2 = new UsuarioModel("Bruno Lima", "99988877766");

        // Deve cadastrar um usuário novo com sucesso
        TestUtils.assertTrue(usuarioService.adicionarUsuario(usuario1),
                "Deveria cadastrar um usuário novo.");

        // Não deve permitir cadastro com CPF duplicado (mesmo formatado com pontos/traço)
        TestUtils.assertFalse(usuarioService.adicionarUsuario(usuarioMesmoCpfComMascara),
                "Não deveria permitir CPF duplicado.");

        // Não deve permitir cadastro com nome duplicado (ignorando caixa e espaços extras)
        TestUtils.assertFalse(usuarioService.adicionarUsuario(usuarioMesmoNome),
                "Não deveria permitir nome duplicado.");

        // Deve cadastrar um segundo usuário distinto
        TestUtils.assertTrue(usuarioService.adicionarUsuario(usuario2),
                "Deveria cadastrar um segundo usuário válido.");

        // Busca por CPF deve aceitar entrada com ou sem máscara
        UsuarioModel usuarioPorCpf = usuarioService.buscarUsuarioPorCpf("123.456.789-00");
        TestUtils.assertEquals("Ana Souza", usuarioPorCpf.getNome(),
                "Busca por CPF deveria retornar o usuário correto.");

        // Busca por nome deve ignorar maiúsculas/minúsculas e espaços extras
        UsuarioModel usuarioPorNome = usuarioService.buscarUsuarioPorNome("  ANA SOUZA ");
        TestUtils.assertEquals("12345678900", usuarioPorNome.getCpf(),
                "Busca por nome deve ser case-insensitive.");

        // Lista de usuários deve preservar a ordem de inserção do LinkedHashMap
        List<UsuarioModel> todos = usuarioService.listarUsuarios();
        TestUtils.assertEquals(2, todos.size(),
                "A lista de usuários deveria manter 2 registros válidos.");
        TestUtils.assertEquals("Ana Souza", todos.get(0).getNome(),
                "Primeiro usuário listado deveria ser o primeiro cadastrado.");
        TestUtils.assertEquals("Bruno Lima", todos.get(1).getNome(),
                "Segundo usuário listado deveria ser o segundo cadastrado.");

        System.out.println("UsuarioServiceTest concluído com sucesso.");
    }
}

package test;

import model.LivroModel;
import service.LivroService;

import java.util.List;

public class LivroServiceTest {

    public static void executar() {
        System.out.println("\n=== LivroServiceTest ===");

        LivroService livroService = new LivroService();

        LivroModel livro1 = new LivroModel("9781234567890", "Clean Code", "Robert C. Martin");
        LivroModel livroDuplicado = new LivroModel("978-1234567890", "Outro título", "Outro autor");
        LivroModel livroMesmoTitulo = new LivroModel("9780000000001", "  clean code ", "Edição Comentada");
        LivroModel livroMesmoAutor = new LivroModel("9780000000002", "Clean Architecture", "  robert c. martin ");

        // Deve cadastrar um livro novo com sucesso
        TestUtils.assertTrue(livroService.adicionarLivro(livro1),
                "Deveria cadastrar um livro novo.");

        // Não deve permitir cadastro de ISBN duplicado (mesmo com hífens)
        TestUtils.assertFalse(livroService.adicionarLivro(livroDuplicado),
                "Não deveria permitir ISBN duplicado.");

        // Deve permitir cadastrar livros com títulos repetidos e mesmo autor
        TestUtils.assertTrue(livroService.adicionarLivro(livroMesmoTitulo),
                "Deveria permitir livro com mesmo título e ISBN diferente.");
        TestUtils.assertTrue(livroService.adicionarLivro(livroMesmoAutor),
                "Deveria permitir outro livro do mesmo autor.");

        // Busca por ISBN deve normalizar hífens e retornar o livro correto
        LivroModel livroPorIsbn = livroService.buscarLivroPorIsbn(" 978-1234567890 ");
        TestUtils.assertEquals("Clean Code", livroPorIsbn.getTitulo(),
                "Busca por ISBN deveria encontrar o livro correto.");

        // Busca exata por título deve retornar todos os livros com esse título (case-insensitive)
        List<LivroModel> porTituloExato = livroService.buscarLivrosPorTitulo("CLEAN CODE");
        TestUtils.assertEquals(2, porTituloExato.size(),
                "Busca por título exato deveria retornar os 2 livros cadastrados.");

        // Fallback de busca parcial por título
        List<LivroModel> porTituloParcial = livroService.buscarLivrosPorTitulo("Architecture");
        TestUtils.assertEquals(1, porTituloParcial.size(),
                "Busca parcial por título deveria encontrar 'Clean Architecture'.");

        // Busca exata por autor deve retornar todos os livros do(a) autor(a)
        List<LivroModel> porAutorExato = livroService.buscarLivrosPorAutor("ROBERT C. MARTIN");
        TestUtils.assertEquals(2, porAutorExato.size(),
                "Busca exata por autor deveria retornar 2 livros.");

        // Fallback de busca parcial por autor
        List<LivroModel> porAutorParcial = livroService.buscarLivrosPorAutor("Martin");
        TestUtils.assertEquals(2, porAutorParcial.size(),
                "Busca parcial por autor deveria retornar 2 livros.");

        // Lista de livros deve preservar a ordem de inserção do LinkedHashMap
        List<LivroModel> todos = livroService.listarLivros();
        TestUtils.assertEquals(3, todos.size(),
                "A lista de livros deveria conter 3 cadastros válidos.");
        TestUtils.assertEquals("9781234567890", todos.get(0).getIsbn(),
                "Primeiro livro listado deveria ser o primeiro cadastrado.");
        TestUtils.assertEquals("9780000000002", todos.get(2).getIsbn(),
                "Último livro listado deveria ser o último cadastrado.");

        System.out.println("LivroServiceTest concluído com sucesso.");
    }
}

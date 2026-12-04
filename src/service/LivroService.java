package service;

import model.LivroModel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Serviço responsável por gerenciar o cadastro, as buscas e a listagem de livros.
 * Utiliza LinkedHashMap para manter a ordem de inserção e garantir buscas exatas em O(1) médio.
 */
public class LivroService {

    // Mapa principal de livros indexado por ISBN normalizado (busca e duplicidade em O(1) médio)
    private final Map<String, LivroModel> livrosPorIsbn = new LinkedHashMap<>();

    // Índices auxiliares para buscas rápidas por título e por autor(a) (O(1) médio na chave exata)
    private final Map<String, List<LivroModel>> livrosPorTitulo = new LinkedHashMap<>();
    private final Map<String, List<LivroModel>> livrosPorAutor = new LinkedHashMap<>();

    /**
     * Normaliza o ISBN removendo espaços e hífens, convertendo para minúsculas.
     */
    private String normalizarIsbn(String isbn) {
        if (isbn == null) {
            return "";
        }
        return isbn.trim().replaceAll("[\\s-]+", "").toLowerCase();
    }

    /**
     * Normaliza textos de título e autor para padronizar as chaves dos mapas.
     */
    private String normalizarTexto(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.trim().replaceAll("\\s+", " ").toLowerCase();
    }

    /**
     * Adiciona um novo livro ao sistema após validar que o ISBN não está vazio
     * e que ainda não existe outro livro cadastrado com o mesmo ISBN.
     */
    public boolean adicionarLivro(LivroModel livroModel) {
        if (livroModel == null) {
            return false;
        }

        String isbnChave = normalizarIsbn(livroModel.getIsbn());
        if (isbnChave.isEmpty() || livrosPorIsbn.containsKey(isbnChave)) {
            return false;
        }

        livrosPorIsbn.put(isbnChave, livroModel);

        String tituloChave = normalizarTexto(livroModel.getTitulo());
        if (!tituloChave.isEmpty()) {
            livrosPorTitulo.computeIfAbsent(tituloChave, k -> new ArrayList<>()).add(livroModel);
        }

        String autorChave = normalizarTexto(livroModel.getAutor());
        if (!autorChave.isEmpty()) {
            livrosPorAutor.computeIfAbsent(autorChave, k -> new ArrayList<>()).add(livroModel);
        }

        return true;
    }

    /**
     * Busca um livro pelo seu código ISBN normalizado em O(1) médio.
     */
    public LivroModel buscarLivroPorIsbn(String isbn) {
        String isbnChave = normalizarIsbn(isbn);
        if (isbnChave.isEmpty()) {
            return null;
        }
        return livrosPorIsbn.get(isbnChave);
    }

    /**
     * Busca livros pelo título.
     * Tenta primeiro a busca exata no índice LinkedHashMap em O(1) médio.
     * Caso não encontre correspondência exata, aplica fallback de busca parcial em O(n).
     */
    public List<LivroModel> buscarLivrosPorTitulo(String titulo) {
        String tituloChave = normalizarTexto(titulo);
        if (tituloChave.isEmpty()) {
            return new ArrayList<>();
        }

        List<LivroModel> exatos = livrosPorTitulo.get(tituloChave);
        if (exatos != null && !exatos.isEmpty()) {
            return new ArrayList<>(exatos);
        }

        // Fallback parcial em O(n) quando o título exato não está no índice
        List<LivroModel> encontrados = new ArrayList<>();
        for (LivroModel livro : livrosPorIsbn.values()) {
            if (normalizarTexto(livro.getTitulo()).contains(tituloChave)) {
                encontrados.add(livro);
            }
        }
        return encontrados;
    }

    /**
     * Busca livros pelo nome do(a) autor(a).
     * Tenta primeiro a busca exata no índice LinkedHashMap em O(1) médio.
     * Caso não encontre correspondência exata, aplica fallback de busca parcial em O(n).
     */
    public List<LivroModel> buscarLivrosPorAutor(String autor) {
        String autorChave = normalizarTexto(autor);
        if (autorChave.isEmpty()) {
            return new ArrayList<>();
        }

        List<LivroModel> exatos = livrosPorAutor.get(autorChave);
        if (exatos != null && !exatos.isEmpty()) {
            return new ArrayList<>(exatos);
        }

        // Fallback parcial em O(n) quando o nome exato do(a) autor(a) não está no índice
        List<LivroModel> encontrados = new ArrayList<>();
        for (LivroModel livro : livrosPorIsbn.values()) {
            if (normalizarTexto(livro.getAutor()).contains(autorChave)) {
                encontrados.add(livro);
            }
        }
        return encontrados;
    }

    /**
     * Retorna uma cópia da lista com todos os livros cadastrados,
     * preservando a ordem de inserção garantida pelo LinkedHashMap.
     */
    public List<LivroModel> listarLivros() {
        return new ArrayList<>(livrosPorIsbn.values());
    }
}

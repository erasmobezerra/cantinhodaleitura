package service;

import model.UsuarioModel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Serviço responsável por gerenciar o cadastro, as buscas e a listagem de usuários.
 * Utiliza LinkedHashMap para manter a ordem de cadastro e realizar buscas em O(1) médio.
 */
public class UsuarioService {

    // Mapa principal de usuários indexado por CPF normalizado (apenas dígitos)
    private final Map<String, UsuarioModel> usuariosPorCpf = new LinkedHashMap<>();

    // Índice auxiliar por nome normalizado para validação de duplicidade e consulta em O(1) médio
    private final Map<String, UsuarioModel> usuariosPorNome = new LinkedHashMap<>();

    /**
     * Normaliza o CPF mantendo apenas os dígitos numéricos.
     */
    private String normalizarCpf(String cpf) {
        if (cpf == null) {
            return "";
        }
        return cpf.replaceAll("\\D", "");
    }

    /**
     * Normaliza o nome removendo espaços extras e convertendo para minúsculas.
     */
    private String normalizarNome(String nome) {
        if (nome == null) {
            return "";
        }
        return nome.trim().replaceAll("\\s+", " ").toLowerCase();
    }

    /**
     * Adiciona um novo usuário ao sistema após validar que os dados não são nulos ou vazios
     * e que não existe outro cadastro com o mesmo CPF ou nome.
     */
    public boolean adicionarUsuario(UsuarioModel usuarioModel) {
        if (usuarioModel == null) {
            return false;
        }

        String cpfChave = normalizarCpf(usuarioModel.getCpf());
        String nomeChave = normalizarNome(usuarioModel.getNome());
        if (cpfChave.isEmpty() || nomeChave.isEmpty()) {
            return false;
        }

        if (usuariosPorCpf.containsKey(cpfChave) || usuariosPorNome.containsKey(nomeChave)) {
            return false;
        }

        usuariosPorCpf.put(cpfChave, usuarioModel);
        usuariosPorNome.put(nomeChave, usuarioModel);
        return true;
    }

    /**
     * Busca um usuário pelo nome normalizado em O(1) médio.
     */
    public UsuarioModel buscarUsuarioPorNome(String nome) {
        String nomeChave = normalizarNome(nome);
        if (nomeChave.isEmpty()) {
            return null;
        }
        return usuariosPorNome.get(nomeChave);
    }

    /**
     * Busca um usuário pelo CPF normalizado em O(1) médio.
     */
    public UsuarioModel buscarUsuarioPorCpf(String cpf) {
        String cpfChave = normalizarCpf(cpf);
        if (cpfChave.isEmpty()) {
            return null;
        }
        return usuariosPorCpf.get(cpfChave);
    }

    /**
     * Retorna uma cópia da lista com todos os usuários cadastrados,
     * preservando a ordem de inserção garantida pelo LinkedHashMap.
     */
    public List<UsuarioModel> listarUsuarios() {
        return new ArrayList<>(usuariosPorCpf.values());
    }
}

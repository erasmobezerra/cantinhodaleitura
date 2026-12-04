package model;

public class UsuarioModel {

    private final String nome;
    private final String cpf;
    private LivroModel livroModelEmprestado;

    public UsuarioModel(String nome, String cpf) {
        this.nome = nome != null ? nome.trim() : "";
        this.cpf = cpf != null ? cpf.trim() : "";
        this.livroModelEmprestado = null;
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }

    public LivroModel getLivroEmprestado() {
        return livroModelEmprestado;
    }

    @Override
    public String toString() {
        return "\nUsuario {" +
                "\n  Nome: " + nome +
                "\n  CPF: " + cpf +
                "\n  Livro Emprestado: " + (livroModelEmprestado != null ? livroModelEmprestado.getTitulo() : "Nenhum") +
                "\n}";
    }

    public void emprestarLivro(LivroModel livroModel) {
        if (livroModel != null && livroModel.isDisponivel()) {
            this.livroModelEmprestado = livroModel;
            livroModel.setDisponivel(false);
        }
    }

    public void devolverLivro() {
        if (this.livroModelEmprestado != null) {
            this.livroModelEmprestado.setDisponivel(true);
            this.livroModelEmprestado = null;
        }
    }
}


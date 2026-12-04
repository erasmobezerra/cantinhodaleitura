package app;

import data.Dados;
import service.BibliotecaService;
import service.LivroService;
import service.UsuarioService;
import ui.BibliotecaUI;
import ui.LivroUI;
import ui.MenuUI;
import ui.UsuarioUI;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // Scanner único compartilhado por todas as telas de console
        Scanner scanner = new Scanner(System.in);

        // Inicializa as camadas de serviço responsáveis pelas regras de negócio
        LivroService livroService = new LivroService();
        UsuarioService usuarioService = new UsuarioService();
        BibliotecaService bibliotecaService = new BibliotecaService(livroService, usuarioService);

        // Inicializa as interfaces de console injetando os serviços e o Scanner
        LivroUI livroUI = new LivroUI(livroService, scanner);
        UsuarioUI usuarioUI = new UsuarioUI(usuarioService, scanner);
        BibliotecaUI bibliotecaUI = new BibliotecaUI(bibliotecaService, livroUI, scanner);

        // Popula o sistema com dados iniciais para demonstração
        Dados dados = new Dados();
        dados.popularBiblioteca(usuarioService, livroService);

        // Inicia o menu principal interativo
        MenuUI menu = new MenuUI(livroUI, usuarioUI, bibliotecaUI, scanner);
        menu.executar();
    }
}

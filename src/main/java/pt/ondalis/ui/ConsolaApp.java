package pt.ondalis.ui;

import pt.ondalis.seguranca.Perfil;
import pt.ondalis.seguranca.Sessao;
import pt.ondalis.servico.ServicoSeguranca;

import java.util.Scanner;

public class ConsolaApp {
    private final ServicoSeguranca seguranca;
    private final Sessao sessao;

    public ConsolaApp(ServicoSeguranca seguranca, Sessao sessao) {
        this.seguranca = seguranca;
        this.sessao = sessao;
    }

    public void executar() {
        try (Scanner scanner = new Scanner(System.in)) {
            if (seguranca.precisaCriarAdministrador()) {
                criarAdminInicial(scanner);
            }

            while (fazerLogin(scanner)) {
                abrirMenuPerfil(scanner);
                seguranca.logout();
                System.out.println("Sessão terminada.");
            }
        }
    }

    private void criarAdminInicial(Scanner scanner) {
        System.out.println("=== Criar administrador ===");
        System.out.print("Username: ");
        String user = scanner.nextLine().trim();
        System.out.print("Password: ");
        String pass = scanner.nextLine();
        seguranca.criarAdministradorInicial(user, pass);
        System.out.println("Administrador criado com sucesso.");
    }

    private boolean fazerLogin(Scanner scanner) {
        while (true) {
            System.out.println("\n=== Login Ondalis ===");
            System.out.print("Username (ou ENTER para sair): ");
            String user = scanner.nextLine().trim();
            if (user.isEmpty()) {
                return false;
            }
            System.out.print("Password: ");
            String pass = scanner.nextLine();

            if (seguranca.login(user, pass)) {
                System.out.println("Sessão iniciada: " + sessao.getAtual().getNome()
                        + " [" + sessao.getAtual().getPerfil() + "]");
                return true;
            }
            System.out.println("Credenciais inválidas.");
        }
    }

    private void abrirMenuPerfil(Scanner scanner) {
        Perfil perfil = sessao.getAtual().getPerfil();
        switch (perfil) {
            case ADMINISTRADOR -> new MenuAdmin(seguranca).abrir(scanner);
            case COMERCIAL -> new MenuComercial(seguranca).abrir(scanner);
            case BACKOFFICE -> new MenuBackOffice(seguranca).abrir(scanner);
            case FINANCEIRO -> new MenuFinanceiro(seguranca).abrir(scanner);
            case TECNICO -> new MenuTecnico(seguranca).abrir(scanner);
            case GESTOR -> new MenuGestor(seguranca).abrir(scanner);
        }
    }

}
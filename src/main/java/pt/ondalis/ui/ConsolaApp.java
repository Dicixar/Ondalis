package pt.ondalis.ui;

import java.util.Scanner;

import pt.ondalis.excecao.OndalisException;
import pt.ondalis.seguranca.Perfil;
import pt.ondalis.seguranca.Sessao;
import pt.ondalis.servico.ServicoCampanha;
import pt.ondalis.servico.ServicoClientes;
import pt.ondalis.servico.ServicoUtilizadores;

public class ConsolaApp {

    private final ServicoUtilizadores seguranca;
    private final ServicoCampanha servicoCampanhas;
    private final ServicoClientes servicoClientes;
    private final Sessao sessao;

    public ConsolaApp(ServicoUtilizadores seguranca, ServicoCampanha servicoCampanhas, ServicoClientes servicoClientes, Sessao sessao) {
        this.seguranca = seguranca;
        this.servicoCampanhas = servicoCampanhas;
        this.servicoClientes = servicoClientes;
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
        while (true) {
            try {
                System.out.print("Username: ");
                String user = scanner.nextLine().trim();
                System.out.print("Password: ");
                String pass = scanner.nextLine();
                seguranca.criarAdministradorInicial(user, pass);
                System.out.println("Administrador criado com sucesso.");
                return;
            } catch (OndalisException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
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
                System.out.println("Sessão iniciada: " + sessao.getAtual().getNome() + " [" + sessao.getAtual().getPerfil() + "]");
                return true;
            }
            System.out.println("Credenciais inválidas.");
        }
    }

    private void abrirMenuPerfil(Scanner scanner) {
        Perfil perfil = sessao.getAtual().getPerfil();
        switch (perfil) {
            case ADMINISTRADOR ->
                new MenuAdmin(seguranca, servicoCampanhas).abrir(scanner);
            case COMERCIAL ->
                new MenuComercial(servicoClientes).abrir(scanner);
            case BACKOFFICE ->
                new MenuBackOffice(seguranca).abrir(scanner);
            case FINANCEIRO ->
                new MenuFinanceiro(seguranca).abrir(scanner);
            case TECNICO ->
                new MenuTecnico(seguranca).abrir(scanner);
            case GESTOR ->
                new MenuGestor(seguranca).abrir(scanner);
        }
    }
}

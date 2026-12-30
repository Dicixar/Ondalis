package pt.ondalis.ui;

import pt.ondalis.excecao.OndalisException;
import pt.ondalis.seguranca.Perfil;
import pt.ondalis.seguranca.Utilizador;
import pt.ondalis.servico.ServicoSeguranca;

import java.util.Scanner;

public class MenuAdmin {
    private final ServicoSeguranca seguranca;

    public MenuAdmin(ServicoSeguranca seguranca) {
        this.seguranca = seguranca;
    }

    public void abrir(Scanner scanner) {
        while (true) {
            System.out.println("\n=== Menu Administrador ===");
            System.out.println("1) Criar utilizador");
            System.out.println("2) Listar utilizadores");
            System.out.println("0) Terminar sessão");
            System.out.print("Opção: ");

            String op = scanner.nextLine().trim();
            switch (op) {
                case "1" -> criarUtilizador(scanner);
                case "2" -> System.out.println();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    private void criarUtilizador(Scanner scanner) {
        try {
            System.out.print("Novo username: ");
            String user = scanner.nextLine().trim();
            System.out.print("Nova password: ");
            String pass = scanner.nextLine();
            System.out.print("Perfil (COMERCIAL, BACKOFFICE, FINANCEIRO, TECNICO, GESTOR, ADMINISTRADOR): ");
            Perfil perfil = Perfil.valueOf(scanner.nextLine().trim().toUpperCase());

            seguranca.criarUtilizador(user, pass, perfil);
            System.out.println("Utilizador criado.");
        } catch (IllegalArgumentException e) {
            System.out.println("Perfil inválido.");
        } catch (OndalisException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public void mostrarUtilizadores() {

        for (Utilizador u : seguranca.listarUtilizadores()) {
            System.out.println("- " + u.getNome() + " [" + u.getPerfil() + "]");
        }

    }

}
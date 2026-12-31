package pt.ondalis.ui;

import java.util.Scanner;

import pt.ondalis.servico.ServicoUtilizadores;

public class MenuComercial {

    private final ServicoUtilizadores seguranca;

    public MenuComercial(ServicoUtilizadores seguranca) {
        this.seguranca = seguranca;
    }

    public void abrir(Scanner scanner) {
        while (true) {
            System.out.println("\n=== Menu Comercial ===");
            System.out.println("1) Registar Clientes");
            System.out.println("2) Criar encomenda");
            System.out.println("3) Submeter encomenda");
            System.out.println("0) Terminar sessão");
            System.out.print("Opção: ");

            String op = scanner.nextLine().trim();
            switch (op) {
                //case "1" -> criarUtilizador(scanner);
                case "2" ->
                    System.out.println();
                case "3" ->
                    System.out.println();
                case "0" -> {
                    return;
                }
                default ->
                    System.out.println("Opção inválida.");
            }
        }
    }
}

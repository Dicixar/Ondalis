package pt.ondalis.ui;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import pt.ondalis.dominio.cliente.Cliente;
import pt.ondalis.excecao.OndalisException;
import pt.ondalis.servico.ServicoClientes;

public class MenuComercial {

    private final ServicoClientes servicoClientes;

    public MenuComercial(ServicoClientes servicoClientes) {
        this.servicoClientes = servicoClientes;
    }

    public void abrir(Scanner scanner) {
        while (true) {
            System.out.println("\n=== Menu Comercial ===");
            System.out.println("\n== Clientes ==");
            System.out.println("1) Registar cliente");
            System.out.println("2) Listar clientes");
            System.out.println("3) Pesquisar cliente por NIF");
            System.out.println("4) Pesquisar cliente por nome");
            System.out.println("\n== Encomendas ==");
            System.out.println("5) Criar Encomenda");
            System.out.println("6) Submeter Encomenda");
            System.out.println("\n0) Terminar sessão");
            System.out.print("Opção: ");

            String op = scanner.nextLine().trim();
            switch (op) {
                case "1" ->
                    registarCliente(scanner);
                case "2" ->
                    listarClientes();
                case "3" ->
                    pesquisarPorNif(scanner);
                case "4" ->
                    pesquisarPorNome(scanner);
                case "0" -> {
                    return;
                }
                default ->
                    System.out.println("Opção inválida.");
            }
        }
    }

    private void registarCliente(Scanner scanner) {
        try {
            System.out.print("NIF (9 dígitos): ");
            String nif = scanner.nextLine().trim();
            System.out.print("Nome: ");
            String nome = scanner.nextLine().trim();
            System.out.print("Tipo (PARTICULAR ou EMPRESARIAL): ");
            String tipo = scanner.nextLine().trim();

            servicoClientes.registarCliente(nif, nome, tipo);
            System.out.println("Cliente registado.");
        } catch (OndalisException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void listarClientes() {
        try {
            List<Cliente> clientes = servicoClientes.listarClientes();
            if (clientes.isEmpty()) {
                System.out.println("Sem clientes registados.");
                return;
            }
            for (Cliente c : clientes) {
                mostrarCliente(c);
            }
        } catch (OndalisException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void pesquisarPorNif(Scanner scanner) {
        try {
            System.out.print("NIF: ");
            String nif = scanner.nextLine().trim();
            Optional<Cliente> cliente = servicoClientes.pesquisarPorNif(nif);
            if (cliente.isPresent()) {
                mostrarCliente(cliente.get());
            } else {
                System.out.println("Cliente não encontrado.");
            }
        } catch (OndalisException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void pesquisarPorNome(Scanner scanner) {
        try {
            System.out.print("Nome: ");
            String nome = scanner.nextLine().trim();
            List<Cliente> encontrados = servicoClientes.pesquisarPorNome(nome);
            if (encontrados.isEmpty()) {
                System.out.println("Nenhum cliente encontrado.");
                return;
            }
            for (Cliente c : encontrados) {
                mostrarCliente(c);
            }
        } catch (OndalisException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void mostrarCliente(Cliente c) {
        System.out.println("- " + c.getNif() + " | " + c.getNome() + " | " + c.getTipo() + " | Dívida: " + c.getDividaInicial() + " €");
    }
}

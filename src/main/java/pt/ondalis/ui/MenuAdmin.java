package pt.ondalis.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import pt.ondalis.dominio.campanha.Campanha;
import pt.ondalis.dominio.campanha.TipoCampanha;
import pt.ondalis.excecao.OndalisException;
import pt.ondalis.seguranca.Perfil;
import pt.ondalis.seguranca.Utilizador;
import pt.ondalis.servico.ServicoCampanha;
import pt.ondalis.servico.ServicoUtilizadores;

public class MenuAdmin {

    private static final LocalDate DATA_PADRAO = LocalDate.of(2027, 3, 1);

    private final ServicoUtilizadores servicoUtilizadores;
    private final ServicoCampanha servicoCampanha;

    public MenuAdmin(ServicoUtilizadores servicoUtilizadores, ServicoCampanha servicoCampanha) {
        this.servicoUtilizadores = servicoUtilizadores;
        this.servicoCampanha = servicoCampanha;
    }

    public void abrir(Scanner scanner) {
        while (true) {
            System.out.println("\n=== Menu Admin ===");
            System.out.println("-- Utilizadores --");
            System.out.println("1) Criar utilizador");
            System.out.println("2) Listar utilizadores");
            System.out.println("3) Alterar perfil de utilizador");
            System.out.println("4) Eliminar utilizador");
            System.out.println("-- Campanhas --");
            System.out.println("5) Criar campanha");
            System.out.println("6) Listar todas as campanhas");
            System.out.println("7) Listar campanhas ativas");
            System.out.println("8) Terminar campanha");
            System.out.println("0) Terminar sessão");
            System.out.print("Opção: ");

            String op = scanner.nextLine().trim();
            switch (op) {
                case "1" -> criarUtilizador(scanner);
                case "2" -> listarUtilizadores();
                case "3" -> alterarPerfil(scanner);
                case "4" -> eliminarUtilizador(scanner);
                case "5" -> criarCampanha(scanner);
                case "6" -> listarCampanhas(servicoCampanha.listarCampanhas());
                case "7" -> listarCampanhasAtivas(scanner);
                case "8" -> terminarCampanha(scanner);
                case "0" -> {
                    return;
                }
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    private void criarUtilizador(Scanner scanner) {
        try {
            System.out.print("Username: ");
            String user = scanner.nextLine().trim();
            System.out.print("Password: ");
            String pass = scanner.nextLine();
            System.out.print("Perfil (COMERCIAL, BACKOFFICE, FINANCEIRO, TECNICO, GESTOR, ADMINISTRADOR): ");
            Perfil perfil = Perfil.valueOf(scanner.nextLine().trim().toUpperCase());

            servicoUtilizadores.criarUtilizador(user, pass, perfil);
            System.out.println("Utilizador criado.");
        } catch (IllegalArgumentException e) {
            System.out.println("Perfil inválido.");
        } catch (OndalisException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void listarUtilizadores() {
        try {
            for (Utilizador u : servicoUtilizadores.listarUtilizadores()) {
                System.out.println("- " + u.getNome() + " [" + u.getPerfil() + "]");
            }
        } catch (OndalisException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void alterarPerfil(Scanner scanner) {
        try {
            System.out.print("Username: ");
            String user = scanner.nextLine().trim();
            System.out.print("Novo perfil (COMERCIAL, BACKOFFICE, FINANCEIRO, TECNICO, GESTOR, ADMINISTRADOR): ");
            Perfil novoPerfil = Perfil.valueOf(scanner.nextLine().trim().toUpperCase());

            servicoUtilizadores.alterarPerfil(user, novoPerfil);
            System.out.println("Perfil atualizado.");
        } catch (IllegalArgumentException e) {
            System.out.println("Perfil inválido.");
        } catch (OndalisException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void eliminarUtilizador(Scanner scanner) {
        try {
            System.out.print("Username a eliminar: ");
            String user = scanner.nextLine().trim();
            System.out.print("Tem a certeza que quer eliminar '" + user + "'? (S/N): ");
            if (!scanner.nextLine().trim().equalsIgnoreCase("S")) {
                System.out.println("Operação cancelada.");
                return;
            }
            servicoUtilizadores.removerUtilizador(user);
            System.out.println("Utilizador eliminado.");
        } catch (OndalisException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void criarCampanha(Scanner scanner) {
        try {
            System.out.print("Código: ");
            String codigo = scanner.nextLine().trim();
            System.out.print("Tipo (PERCENTAGEM, VALOR_FIXO, MESES_GRATIS): ");
            TipoCampanha tipo = TipoCampanha.valueOf(scanner.nextLine().trim().toUpperCase());
            System.out.print("Valor: ");
            BigDecimal valor = new BigDecimal(scanner.nextLine().trim());
            System.out.print("Data de início (AAAA-MM-DD): ");
            LocalDate inicio = LocalDate.parse(scanner.nextLine().trim());
            System.out.print("Data de fim (AAAA-MM-DD): ");
            LocalDate fim = LocalDate.parse(scanner.nextLine().trim());

            servicoCampanha.criarCampanha(codigo, tipo, valor, inicio, fim);
            System.out.println("Campanha criada.");
        } catch (IllegalArgumentException | DateTimeParseException e) {
            System.out.println("Dados inválidos.");
        } catch (OndalisException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void listarCampanhasAtivas(Scanner scanner) {
        try {
            System.out.print("Data (AAAA-MM-DD ou ENTER para " + DATA_PADRAO + "): ");
            String texto = scanner.nextLine().trim();
            LocalDate data;
            if (texto.isEmpty()) {
                data = DATA_PADRAO;
            } else {
                data = LocalDate.parse(texto);
            }
            listarCampanhas(servicoCampanha.listarEmVigor(data));
        } catch (DateTimeParseException e) {
            System.out.println("Data inválida.");
        } catch (OndalisException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void listarCampanhas(List<Campanha> campanhas) {
        try {
            if (campanhas.isEmpty()) {
                System.out.println("Sem campanhas.");
                return;
            }
            for (Campanha c : campanhas) {
                String estado = "";
                if (c.isTerminada()) {
                    estado = " | TERMINADA";
                }
                System.out.println("- " + c.getCodigo() + " | " + c.getTipo() + " | " + c.getValor() + " | " + c.getDataInicio() + " a " + c.getDataFim() + estado);
            }
        } catch (OndalisException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void terminarCampanha(Scanner scanner) {
        try {
            System.out.print("Código da campanha a terminar: ");
            String codigo = scanner.nextLine().trim();
            servicoCampanha.terminarCampanha(codigo);
            System.out.println("Campanha terminada.");
        } catch (OndalisException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
}

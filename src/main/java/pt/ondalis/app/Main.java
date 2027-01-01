package pt.ondalis.app;

import java.nio.file.Path;

import pt.ondalis.dominio.campanha.Campanha;
import pt.ondalis.dominio.cliente.Cliente;
import pt.ondalis.repositorio.Repositorio;
import pt.ondalis.repositorio.ficheiro.RepositorioCampanhasCsv;
import pt.ondalis.repositorio.ficheiro.RepositorioClientesCsv;
import pt.ondalis.repositorio.ficheiro.RepositorioUtilizadoresCsv;
import pt.ondalis.seguranca.Sessao;
import pt.ondalis.seguranca.Utilizador;
import pt.ondalis.servico.ServicoCampanha;
import pt.ondalis.servico.ServicoClientes;
import pt.ondalis.servico.ServicoUtilizadores;
import pt.ondalis.ui.ConsolaApp;

public class Main {

    public static void main(String[] args) {
        Path baseFicheiros = Path.of("src", "main", "java", "pt", "ondalis", "repositorio", "ficheiro");
        Path ficheiroUsers = baseFicheiros.resolve("utilizadores.csv");
        Path ficheiroCampanhasInicial = baseFicheiros.resolve("campanhas.csv");
        Path ficheiroCampanhasEstado = Path.of("estado", "campanhas.csv");
        Path ficheiroClientesInicial = baseFicheiros.resolve("clientes.csv");
        Path ficheiroClientesEstado = Path.of("estado", "clientes.csv");

        Repositorio<Utilizador, String> repoUsers = new RepositorioUtilizadoresCsv(ficheiroUsers);
        Repositorio<Campanha, String> repoCampanhas = new RepositorioCampanhasCsv(ficheiroCampanhasInicial, ficheiroCampanhasEstado);
        Repositorio<Cliente, String> repoClientes = new RepositorioClientesCsv(ficheiroClientesInicial, ficheiroClientesEstado);

        Sessao sessao = new Sessao();
        ServicoUtilizadores servicoUtilizadores = new ServicoUtilizadores(repoUsers, sessao);
        ServicoCampanha servicoCampanha = new ServicoCampanha(repoCampanhas, sessao);
        ServicoClientes servicoClientes = new ServicoClientes(repoClientes, sessao);

        new ConsolaApp(servicoUtilizadores, servicoCampanha, servicoClientes, sessao).executar();
    }
}

package pt.ondalis.app;

import pt.ondalis.repositorio.RepositorioUtilizadores;
import pt.ondalis.repositorio.RepositorioUtilizadoresMemoria;
import pt.ondalis.seguranca.Sessao;
import pt.ondalis.servico.ServicoSeguranca;
import pt.ondalis.ui.ConsolaApp;

public class Main {
    public static void main(String[] args) {
        RepositorioUtilizadores repo = new RepositorioUtilizadoresMemoria();
        Sessao sessao = new Sessao();
        ServicoSeguranca seguranca = new ServicoSeguranca(repo, sessao);

        new ConsolaApp(seguranca, sessao).executar();
    }
}
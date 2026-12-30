package pt.ondalis.servico;

import java.util.List;

import pt.ondalis.excecao.AcessoNegadoException;
import pt.ondalis.repositorio.RepositorioUtilizadores;
import pt.ondalis.seguranca.Perfil;
import pt.ondalis.seguranca.Sessao;
import pt.ondalis.seguranca.Utilizador;

public class ServicoSeguranca {
    private final RepositorioUtilizadores repositorio;
    private final Sessao sessao;

    public ServicoSeguranca(RepositorioUtilizadores repositorio, Sessao sessao) {
        this.repositorio = repositorio;
        this.sessao = sessao;
    }

    public boolean precisaCriarAdministrador() {
        return repositorio.estaVazio();
    }

    public Utilizador criarAdministradorInicial(String username, String password) {
        if (!precisaCriarAdministrador()) {
            throw new AcessoNegadoException("Já existe utilizador inicial configurado");
        }
        Utilizador admin = Utilizador.criar(username, password);
        repositorio.guardar(admin);
        return admin;
    }

    public Utilizador criarUtilizador(String username, String password, Perfil perfil) {
        sessao.exigirPerfil(Perfil.ADMINISTRADOR);
        Utilizador novo = Utilizador.criar(username, password, perfil);
        repositorio.guardar(novo);
        return novo;
    }

    public boolean login(String username, String password) {
        return repositorio.procurarPorNome(username)
                .filter(u -> u.verificarPassword(password))
                .map(u -> {
                    sessao.autenticar(u);
                    return true;
                })
                .orElse(false);
    }

    public void logout() {
        sessao.terminar();
    }

    public List<Utilizador> listarUtilizadores() {
        sessao.exigirPerfil(Perfil.ADMINISTRADOR);
        return repositorio.listarTodos();
    }
}
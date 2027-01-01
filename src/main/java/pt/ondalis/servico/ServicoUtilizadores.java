package pt.ondalis.servico;

import java.util.List;
import java.util.Optional;

import pt.ondalis.excecao.AcessoNegadoException;
import pt.ondalis.excecao.OndalisException;
import pt.ondalis.repositorio.Repositorio;
import pt.ondalis.seguranca.Perfil;
import pt.ondalis.seguranca.Sessao;
import pt.ondalis.seguranca.Utilizador;

public class ServicoUtilizadores {

    private final Repositorio<Utilizador, String> repositorio;
    private final Sessao sessao;

    public ServicoUtilizadores(Repositorio<Utilizador, String> repositorio, Sessao sessao) {
        this.repositorio = repositorio;
        this.sessao = sessao;
    }

    public boolean precisaCriarAdministrador() {
        return repositorio.estaVazio();
    }

    public Utilizador criarAdministradorInicial(String nome, String password) {
        if (!precisaCriarAdministrador()) {
            throw new AcessoNegadoException("Já existe utilizador inicial configurado.");
        }
        Utilizador admin = Utilizador.criar(nome, password);
        repositorio.guardar(admin);
        return admin;
    }

    public Utilizador criarUtilizador(String nome, String password, Perfil perfil) {
        sessao.exigirPerfil(Perfil.ADMINISTRADOR);
        String nomeLimpo = validarNome(nome);
        if (repositorio.procurarPorId(nomeLimpo).isPresent()) {
            throw new OndalisException("Já existe um utilizador com o nome: " + nomeLimpo);
        }
        Utilizador novo = Utilizador.criar(nomeLimpo, password, perfil);
        repositorio.guardar(novo);
        return novo;
    }

    public void alterarPerfil(String nome, Perfil novoPerfil) {
        sessao.exigirPerfil(Perfil.ADMINISTRADOR);
        String nomeLimpo = validarNome(nome);
        if (novoPerfil == null) {
            throw new OndalisException("Perfil obrigatório.");
        }
        Optional<Utilizador> encontrado = repositorio.procurarPorId(nomeLimpo);
        if (encontrado.isEmpty()) {
            throw new OndalisException("Utilizador não encontrado: " + nomeLimpo);
        }

        if (sessao.getAtual().getNome().equals(nomeLimpo) && novoPerfil != Perfil.ADMINISTRADOR) {
            throw new OndalisException("Não pode remover o perfil de administrador da própria conta.");
        }

        Utilizador utilizador = encontrado.get();
        utilizador.alterarPerfil(novoPerfil);
        repositorio.guardar(utilizador);
    }

    public void removerUtilizador(String nome) {
        sessao.exigirPerfil(Perfil.ADMINISTRADOR);
        String nomeLimpo = validarNome(nome);

        if (sessao.getAtual().getNome().equals(nomeLimpo)) {
            throw new OndalisException("Não pode eliminar o utilizador com sessão ativa.");
        }
        if (repositorio.procurarPorId(nomeLimpo).isEmpty()) {
            throw new OndalisException("Utilizador não encontrado: " + nomeLimpo);
        }

        repositorio.removerPorId(nomeLimpo);
    }

    public boolean login(String nome, String password) {
        if (nome == null || password == null) {
            return false;
        }
        Optional<Utilizador> encontrado = repositorio.procurarPorId(nome.trim());
        if (encontrado.isEmpty()) {
            return false;
        }
        Utilizador utilizador = encontrado.get();
        if (!utilizador.verificarPassword(password)) {
            return false;
        }
        sessao.autenticar(utilizador);
        return true;
    }

    public void logout() {
        sessao.terminar();
    }

    public List<Utilizador> listarUtilizadores() {
        sessao.exigirPerfil(Perfil.ADMINISTRADOR);
        return repositorio.listarTodos();
    }

    private String validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new OndalisException("Nome de utilizador obrigatório.");
        }
        return nome.trim();
    }
}

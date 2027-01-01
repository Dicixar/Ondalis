package pt.ondalis.seguranca;

import java.util.Arrays;
import java.util.Objects;

import pt.ondalis.excecao.AcessoNegadoException;

public class Sessao {

    private Utilizador atual;

    public void autenticar(Utilizador utilizador) {
        this.atual = Objects.requireNonNull(utilizador, "Utilizador obrigatório.");
    }

    public void terminar() {
        this.atual = null;
    }

    public boolean estaAutenticado() {
        return atual != null;
    }

    public Utilizador getAtual() {
        return atual;
    }

    public String usernameOuSistema() {
        if (atual != null) {
            return atual.getNome();
        }
        return "SISTEMA";
    }

    public void exigirPerfil(Perfil... permitidos) {
        if (atual == null) {
            throw new AcessoNegadoException("Sem sessão ativa.");
        }
        boolean autorizado = Arrays.asList(permitidos).contains(atual.getPerfil());
        if (!autorizado) {
            throw new AcessoNegadoException("Perfil " + atual.getPerfil() + " não tem permissão para esta operação.");
        }
    }
}

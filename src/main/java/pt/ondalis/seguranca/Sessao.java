package pt.ondalis.seguranca;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;

public class Sessao {
    private Utilizador atual;

    public void autenticar(Utilizador utilizador) {
        this.atual = Objects.requireNonNull(utilizador, "Utilizador obrigatório");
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
        return atual != null ? atual.getNome() : "SISTEMA";
    }

    public void exigirPerfil(Perfil... permitidos) {
        if (atual == null) {
            throw new SecurityException("Sem sessão ativa");
        }
        boolean autorizado = Arrays.asList(permitidos).contains(atual.getPerfil());
        if (!autorizado) {
            throw new SecurityException(
                "Perfil " + atual.getPerfil() + " Nao tem permissão para esta operação"
            );
        }
    }


    public static boolean login(Map<String, Utilizador> utilizadores, String name, String password, Sessao sessao) {
        Utilizador u = utilizadores.get(name);
        if (u == null || !u.verificarPassword(password)) {
            return false;
        }
        sessao.autenticar(u);
        return true;
    }
}
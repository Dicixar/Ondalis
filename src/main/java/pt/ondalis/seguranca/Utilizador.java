package pt.ondalis.seguranca;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;

import pt.ondalis.excecao.OndalisException;

public class Utilizador {

    private final String nome;
    private Perfil perfil;
    private final String salt;
    private final String passwordHash;

    private Utilizador(String nome, Perfil perfil, String salt, String passwordHash) {
        this.nome = nome;
        this.perfil = perfil;
        this.salt = salt;
        this.passwordHash = passwordHash;
    }

    public static Utilizador dePersistencia(String nome, Perfil perfil, String salt, String passwordHash) {
        String nomeLimpo = validarNome(nome);
        if (perfil == null) {
            throw new OndalisException("Perfil obrigatório.");
        }
        if (salt == null || salt.isBlank() || passwordHash == null || passwordHash.isBlank()) {
            throw new OndalisException("Dados de palavra-passe inválidos.");
        }
        return new Utilizador(nomeLimpo, perfil, salt.trim(), passwordHash.trim());
    }

    public static Utilizador criar(String nome, String password, Perfil perfil) {
        String nomeLimpo = validarNome(nome);
        if (password == null || password.isBlank()) {
            throw new OndalisException("Palavra-passe obrigatória.");
        }
        if (perfil == null) {
            throw new OndalisException("Perfil obrigatório.");
        }
        String salt = gerarSalt();
        return new Utilizador(nomeLimpo, perfil, salt, sha256(salt + password));
    }

    public static Utilizador criar(String nome, String password) {
        return criar(nome, password, Perfil.ADMINISTRADOR);
    }

    public void alterarPerfil(Perfil novoPerfil) {
        if (novoPerfil == null) {
            throw new OndalisException("Perfil obrigatório.");
        }
        this.perfil = novoPerfil;
    }

    public boolean verificarPassword(String password) {
        if (password == null) {
            return false;
        }
        return passwordHash.equals(sha256(salt + password));
    }

    private static String validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new OndalisException("Nome de utilizador obrigatório.");
        }
        String limpo = nome.trim();
        if (limpo.contains(";")) {
            throw new OndalisException("O nome de utilizador não pode conter ';'.");
        }
        for (int i = 0; i < limpo.length(); i++) {
            if (Character.isDigit(limpo.charAt(i))) {
                throw new OndalisException("O nome de utilizador não pode conter números.");
            }
        }
        return limpo;
    }

    private static String sha256(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static String gerarSalt() {
        byte[] bytes = new byte[8];
        new SecureRandom().nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    public String getNome() {
        return nome;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public String getSalt() {
        return salt;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}

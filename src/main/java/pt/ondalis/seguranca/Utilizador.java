package pt.ondalis.seguranca;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;

public class Utilizador {
    private final String nome;
    private final Perfil perfil;
    private final String salt;
    private final String passwordHash;

    private Utilizador(String nome, Perfil perfil, String salt, String passwordHash) {
        this.nome = nome;
        this.perfil = perfil;
        this.salt = salt;
        this.passwordHash = passwordHash;
    }

    public static Utilizador criar(String nome, String password, Perfil perfil) {
        String salt = gerarSalt();
        return new Utilizador(nome, perfil, salt, sha256(salt + password));
    }

    public static Utilizador criar(String nome, String password) {
        String salt = gerarSalt();
        return new Utilizador(nome, Perfil.ADMINISTRADOR, salt, sha256(salt + password));
    }

    public boolean verificarPassword(String password) {
        return passwordHash.equals(sha256(salt + password));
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
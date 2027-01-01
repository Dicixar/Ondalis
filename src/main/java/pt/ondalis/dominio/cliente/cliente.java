package pt.ondalis.dominio.cliente;

import java.math.BigDecimal;

import pt.ondalis.excecao.OndalisException;

public abstract class Cliente {

    private final String nif;
    private final String nome;
    private final BigDecimal dividaInicial;

    protected Cliente(String nif, String nome, BigDecimal dividaInicial) {
        if (!nifValido(nif)) {
            throw new OndalisException("O NIF deve ter exatamente 9 dígitos.");
        }
        if (nome == null || nome.isBlank()) {
            throw new OndalisException("O nome do cliente é obrigatório.");
        }
        if (dividaInicial == null || dividaInicial.compareTo(BigDecimal.ZERO) < 0) {
            throw new OndalisException("A dívida inicial não pode ser negativa.");
        }

        this.nif = nif.trim();
        this.nome = nome.trim();
        this.dividaInicial = dividaInicial;
    }

    private boolean nifValido(String nif) {
        if (nif == null) {
            return false;
        }
        String limpo = nif.trim();
        if (limpo.length() != 9) {
            return false;
        }
        for (int i = 0; i < limpo.length(); i++) {
            if (!Character.isDigit(limpo.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public abstract String getTipo();

    public abstract boolean temDescontoEmpresarial(int numCartoesMoveis);

    public boolean temDividaInicial() {
        return dividaInicial.compareTo(BigDecimal.ZERO) > 0;
    }

    public String getNif() {
        return nif;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getDividaInicial() {
        return dividaInicial;
    }
}

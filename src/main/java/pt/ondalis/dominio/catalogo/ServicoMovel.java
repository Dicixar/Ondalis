package pt.ondalis.dominio.catalogo;

import java.math.BigDecimal;

import pt.ondalis.excecao.OndalisException;

public class ServicoMovel extends Servico {

    private final int numCartoes;
    private final int gb;

    public ServicoMovel(int numCartoes, int gb) {
        if (numCartoes < 1) {
            throw new OndalisException("Deve incluir pelo menos 1 cartão móvel.");
        }
        if (gb < 5) {
            throw new OndalisException("Cada cartão tem no mínimo 5 GB incluídos.");
        }
        this.numCartoes = numCartoes;
        this.gb = gb;
    }

    @Override
    public String getTipo() {
        return "MOVEL";
    }

    @Override
    public BigDecimal precoBaseMensal() {
        int gbExtra = gb - 5;
        int precoPorCartao = 10 + gbExtra;
        return BigDecimal.valueOf((long) numCartoes * precoPorCartao);
    }

    @Override
    public boolean exigeInstalacao() {
        return false;
    }

    @Override
    public int getNumCartoesMoveis() {
        return numCartoes;
    }
}

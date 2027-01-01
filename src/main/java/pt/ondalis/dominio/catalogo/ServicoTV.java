package pt.ondalis.dominio.catalogo;

import java.math.BigDecimal;

import pt.ondalis.excecao.OndalisException;

public class ServicoTV extends Servico {

    private final int pacotesPremium;

    public ServicoTV(int pacotesPremium) {
        if (pacotesPremium < 0) {
            throw new OndalisException("O número de pacotes premium não pode ser negativo.");
        }
        this.pacotesPremium = pacotesPremium;
    }

    @Override
    public String getTipo() {
        return "TV";
    }

    @Override
    public BigDecimal precoBaseMensal() {
        return BigDecimal.valueOf(15 + (5L * pacotesPremium));
    }

    @Override
    public boolean exigeInstalacao() {
        return true;
    }
}

package pt.ondalis.dominio.catalogo;

import java.math.BigDecimal;

import pt.ondalis.excecao.OndalisException;

public class ServicoInternet extends Servico {

    private final BigDecimal precoMensal;

    public ServicoInternet(int velocidadeMbps) {
        if (velocidadeMbps == 100) {
            this.precoMensal = BigDecimal.valueOf(25);
        } else if (velocidadeMbps == 500) {
            this.precoMensal = BigDecimal.valueOf(30);
        } else if (velocidadeMbps == 1000) {
            this.precoMensal = BigDecimal.valueOf(40);
        } else {
            throw new OndalisException("Velocidade inválida: " + velocidadeMbps + " Mbps.");
        }
    }

    @Override
    public String getTipo() {
        return "INTERNET";
    }

    @Override
    public BigDecimal precoBaseMensal() {
        return precoMensal;
    }

    @Override
    public boolean exigeInstalacao() {
        return true;
    }
}

package pt.ondalis.dominio.catalogo;

import java.math.BigDecimal;

public abstract class Servico {

    public abstract String getTipo();

    public abstract BigDecimal precoBaseMensal();

    public abstract boolean exigeInstalacao();

    public int getNumCartoesMoveis() {
        return 0;
    }
}

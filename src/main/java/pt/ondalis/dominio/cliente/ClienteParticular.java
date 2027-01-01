package pt.ondalis.dominio.cliente;

import java.math.BigDecimal;

public class ClienteParticular extends Cliente {

    public ClienteParticular(String nif, String nome, BigDecimal dividaInicial) {
        super(nif, nome, dividaInicial);
    }

    @Override
    public String getTipo() {
        return "PARTICULAR";
    }

    @Override
    public boolean temDescontoEmpresarial(int numCartoesMoveis) {
        return false;
    }
}

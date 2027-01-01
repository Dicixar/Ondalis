package pt.ondalis.dominio.cliente;

import java.math.BigDecimal;

public class ClienteEmpresarial extends Cliente {

    public ClienteEmpresarial(String nif, String nome, BigDecimal dividaInicial) {
        super(nif, nome, dividaInicial);
    }

    @Override
    public String getTipo() {
        return "EMPRESARIAL";
    }

    @Override
    public boolean temDescontoEmpresarial(int numCartoesMoveis) {
        return numCartoesMoveis >= 10;
    }
}

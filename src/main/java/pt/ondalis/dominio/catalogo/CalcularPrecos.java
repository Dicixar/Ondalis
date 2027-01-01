package pt.ondalis.dominio.catalogo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import pt.ondalis.dominio.campanha.Campanha;
import pt.ondalis.dominio.cliente.Cliente;
import pt.ondalis.excecao.OndalisException;

public class CalcularPrecos {

    public BigDecimal calcularMensalidade(Cliente cliente, List<Servico> servicos, Campanha campanha, int numeroMes) {
        BigDecimal mensalidade = mensalidadeSemArredondar(cliente, servicos, campanha, numeroMes);
        return arredondar(mensalidade);
    }

    public BigDecimal calcularInstalacao(List<Servico> servicos, int fidelizacaoMeses) {
        boolean precisaInstalacao = false;
        for (Servico s : servicos) {
            if (s.exigeInstalacao()) {
                precisaInstalacao = true;
            }
        }

        BigDecimal valor;
        if (precisaInstalacao && fidelizacaoMeses != 24) {
            valor = BigDecimal.valueOf(60);
        } else {
            valor = BigDecimal.ZERO;
        }
        return arredondar(valor);
    }

    public BigDecimal calcularPrimeiraFatura(Cliente cliente, List<Servico> servicos, int fidelizacaoMeses, Campanha campanha) {
        return calcularFaturaMes(cliente, servicos, fidelizacaoMeses, campanha, 1);
    }

    public BigDecimal calcularFaturaMes(Cliente cliente, List<Servico> servicos, int fidelizacaoMeses, Campanha campanha, int numeroMes) {
        BigDecimal mensalidade = mensalidadeSemArredondar(cliente, servicos, campanha, numeroMes);
        BigDecimal total;
        if (numeroMes == 1) {
            total = mensalidade.add(calcularInstalacao(servicos, fidelizacaoMeses));
        } else {
            total = mensalidade;
        }
        return arredondar(total);
    }

    private BigDecimal mensalidadeSemArredondar(Cliente cliente, List<Servico> servicos, Campanha campanha, int numeroMes) {
        Set<String> tipos = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        int totalCartoes = 0;

        for (Servico s : servicos) {
            if (!tipos.add(s.getTipo())) {
                throw new OndalisException("Serviço duplicado: " + s.getTipo());
            }
            total = total.add(s.precoBaseMensal());
            totalCartoes = totalCartoes + s.getNumCartoesMoveis();
        }

        if (tipos.size() == 2) {
            total = total.multiply(new BigDecimal("0.90"));
        } else if (tipos.size() == 3) {
            total = total.multiply(new BigDecimal("0.80"));
        }

        if (cliente.temDescontoEmpresarial(totalCartoes)) {
            total = total.multiply(new BigDecimal("0.95"));
        }

        if (campanha != null) {
            total = campanha.aplicarDesconto(total, numeroMes);
        }

        return total;
    }

    private BigDecimal arredondar(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}

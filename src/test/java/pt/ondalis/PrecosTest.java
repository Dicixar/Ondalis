package pt.ondalis;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import pt.ondalis.dominio.campanha.Campanha;
import pt.ondalis.dominio.campanha.TipoCampanha;
import pt.ondalis.dominio.catalogo.CalcularPrecos;
import pt.ondalis.dominio.catalogo.Servico;
import pt.ondalis.dominio.catalogo.ServicoInternet;
import pt.ondalis.dominio.catalogo.ServicoMovel;
import pt.ondalis.dominio.catalogo.ServicoTV;
import pt.ondalis.dominio.cliente.Cliente;
import pt.ondalis.dominio.cliente.ClienteEmpresarial;
import pt.ondalis.dominio.cliente.ClienteParticular;

class PrecosTest {

    private final CalcularPrecos calculadora = new CalcularPrecos();

    @Test
    void CT01() {
        Cliente cliente = new ClienteParticular("200000000", "Marta Lopes", BigDecimal.ZERO);
        List<Servico> servicos = List.of(new ServicoInternet(500), new ServicoTV(1), new ServicoMovel(2, 10));

        assertEquals(new BigDecimal("64.00"), calculadora.calcularMensalidade(cliente, servicos, null, 1));
        assertEquals(new BigDecimal("64.00"), calculadora.calcularPrimeiraFatura(cliente, servicos, 24, null));
    }

    @Test
    void CT02() {
        Cliente cliente = new ClienteEmpresarial("300000000", "Padaria Central Lda", BigDecimal.ZERO);
        List<Servico> servicos = List.of(new ServicoInternet(1000), new ServicoMovel(12, 5));

        assertEquals(new BigDecimal("136.80"), calculadora.calcularMensalidade(cliente, servicos, null, 1));
        assertEquals(new BigDecimal("196.80"), calculadora.calcularPrimeiraFatura(cliente, servicos, 0, null));
    }

    @Test
    void CT03() {
        Cliente cliente = new ClienteParticular("400000000", "Rui Tavares", BigDecimal.ZERO);
        List<Servico> servicos = List.of(new ServicoMovel(1, 8));

        assertEquals(new BigDecimal("13.00"), calculadora.calcularMensalidade(cliente, servicos, null, 1));
        assertEquals(new BigDecimal("13.00"), calculadora.calcularPrimeiraFatura(cliente, servicos, 0, null));
    }

    @Test
    void CT07() {
        Cliente cliente = new ClienteParticular("500000000", "Marta Lopes", BigDecimal.ZERO);
        List<Servico> servicos = List.of(new ServicoInternet(500), new ServicoTV(1), new ServicoMovel(2, 10));
        Campanha bemVindo10 = new Campanha("BEMVINDO10", TipoCampanha.PERCENTAGEM, new BigDecimal("10"), LocalDate.of(2027, 3, 1), LocalDate.of(2027, 6, 30));

        assertEquals(new BigDecimal("57.60"), calculadora.calcularMensalidade(cliente, servicos, bemVindo10, 1));
        assertEquals(new BigDecimal("57.60"), calculadora.calcularPrimeiraFatura(cliente, servicos, 24, bemVindo10));
    }

    @Test
    void CT08() {
        Cliente cliente = new ClienteEmpresarial("600000000", "Padaria Central Lda", BigDecimal.ZERO);
        List<Servico> servicos = List.of(new ServicoInternet(1000), new ServicoMovel(12, 5));
        Campanha gratis2 = new Campanha("GRATIS2", TipoCampanha.MESES_GRATIS, new BigDecimal("2"), LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 31));

        assertEquals(new BigDecimal("60.00"), calculadora.calcularFaturaMes(cliente, servicos, 0, gratis2, 1));
        assertEquals(new BigDecimal("0.00"), calculadora.calcularFaturaMes(cliente, servicos, 0, gratis2, 2));
        assertEquals(new BigDecimal("136.80"), calculadora.calcularFaturaMes(cliente, servicos, 0, gratis2, 3));
    }
}

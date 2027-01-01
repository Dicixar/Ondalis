package pt.ondalis.dominio.campanha;

import java.math.BigDecimal;
import java.time.LocalDate;

import pt.ondalis.excecao.OndalisException;

public class Campanha {

    private final String codigo;
    private final TipoCampanha tipo;
    private final BigDecimal valor;
    private final LocalDate dataInicio;
    private final LocalDate dataFim;
    private boolean terminada;

    public Campanha(String codigo, TipoCampanha tipo, BigDecimal valor, LocalDate dataInicio, LocalDate dataFim) {
        this(codigo, tipo, valor, dataInicio, dataFim, false);
    }

    public Campanha(String codigo, TipoCampanha tipo, BigDecimal valor, LocalDate dataInicio, LocalDate dataFim, boolean terminada) {
        if (codigo == null || codigo.isBlank()) {
            throw new OndalisException("Código obrigatório.");
        }
        String codigoLimpo = codigo.trim().toUpperCase();
        if (codigoLimpo.contains(";")) {
            throw new OndalisException("O código não pode conter ';'.");
        }
        if (tipo == null) {
            throw new OndalisException("Tipo de campanha obrigatório.");
        }
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new OndalisException("O valor deve ser maior que zero.");
        }
        if (tipo == TipoCampanha.PERCENTAGEM && valor.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new OndalisException("A percentagem não pode ultrapassar 100.");
        }
        if (tipo == TipoCampanha.MESES_GRATIS && valor.remainder(BigDecimal.ONE).compareTo(BigDecimal.ZERO) != 0) {
            throw new OndalisException("Os meses grátis devem ser um número inteiro.");
        }
        if (dataInicio == null || dataFim == null) {
            throw new OndalisException("Datas obrigatórias.");
        }
        if (dataFim.isBefore(dataInicio)) {
            throw new OndalisException("A data de fim não pode ser anterior à data de início.");
        }

        this.codigo = codigoLimpo;
        this.tipo = tipo;
        this.valor = valor;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.terminada = terminada;
    }

    public boolean estaEmVigor(LocalDate data) {
        return data != null && !terminada && !data.isBefore(dataInicio) && !data.isAfter(dataFim);
    }

    public void terminar() {
        if (terminada) {
            throw new OndalisException("A campanha já está terminada.");
        }
        this.terminada = true;
    }

    public BigDecimal aplicarDesconto(BigDecimal mensalidade, int numeroMes) {
        if (mensalidade == null || mensalidade.compareTo(BigDecimal.ZERO) < 0) {
            throw new OndalisException("A mensalidade não pode ser nula ou negativa.");
        }
        if (numeroMes < 1) {
            throw new OndalisException("O número do mês deve ser pelo menos 1.");
        }
        return tipo.aplicarDesconto(mensalidade, valor, numeroMes);
    }

    public String getCodigo() {
        return codigo;
    }

    public TipoCampanha getTipo() {
        return tipo;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public boolean isTerminada() {
        return terminada;
    }
}

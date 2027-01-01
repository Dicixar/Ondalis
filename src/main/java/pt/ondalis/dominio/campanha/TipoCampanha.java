package pt.ondalis.dominio.campanha;

import java.math.BigDecimal;

public enum TipoCampanha {
    PERCENTAGEM {
        @Override
        public BigDecimal aplicarDesconto(BigDecimal mensalidade, BigDecimal valor, int numeroMes) {
            BigDecimal fator = BigDecimal.ONE.subtract(valor.divide(BigDecimal.valueOf(100)));
            return mensalidade.multiply(fator).max(BigDecimal.ZERO);
        }
    },
    VALOR_FIXO {
        @Override
        public BigDecimal aplicarDesconto(BigDecimal mensalidade, BigDecimal valor, int numeroMes) {
            return mensalidade.subtract(valor).max(BigDecimal.ZERO);
        }
    },
    MESES_GRATIS {
        @Override
        public BigDecimal aplicarDesconto(BigDecimal mensalidade, BigDecimal valor, int numeroMes) {
            if (numeroMes <= valor.intValue()) {
                return BigDecimal.ZERO;
            }
            return mensalidade;
        }
    };

    public abstract BigDecimal aplicarDesconto(BigDecimal mensalidade, BigDecimal valor, int numeroMes);
}

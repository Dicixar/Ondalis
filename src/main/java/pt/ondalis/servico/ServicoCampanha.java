package pt.ondalis.servico;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import pt.ondalis.dominio.campanha.Campanha;
import pt.ondalis.dominio.campanha.TipoCampanha;
import pt.ondalis.excecao.OndalisException;
import pt.ondalis.repositorio.Repositorio;
import pt.ondalis.seguranca.Perfil;
import pt.ondalis.seguranca.Sessao;

public class ServicoCampanha {

    private final Repositorio<Campanha, String> repositorio;
    private final Sessao sessao;

    public ServicoCampanha(Repositorio<Campanha, String> repositorio, Sessao sessao) {
        this.repositorio = repositorio;
        this.sessao = sessao;
    }

    public Campanha criarCampanha(String codigo, TipoCampanha tipo, BigDecimal valor,
                                  LocalDate dataInicio, LocalDate dataFim) {
        sessao.exigirPerfil(Perfil.ADMINISTRADOR);

        String codNormalizado = validarCodigo(codigo);
        if (repositorio.procurarPorId(codNormalizado).isPresent()) {
            throw new OndalisException("Já existe uma campanha com o código: " + codNormalizado);
        }

        Campanha campanha = new Campanha(codNormalizado, tipo, valor, dataInicio, dataFim);
        repositorio.guardar(campanha);
        return campanha;
    }

    public List<Campanha> listarCampanhas() {
        sessao.exigirPerfil(Perfil.ADMINISTRADOR);
        return repositorio.listarTodos();
    }

    public List<Campanha> listarEmVigor(LocalDate data) {
        sessao.exigirPerfil(Perfil.ADMINISTRADOR);
        return repositorio.listarTodos().stream()
                .filter(c -> c.estaEmVigor(data))
                .toList();
    }

    public void terminarCampanha(String codigo) {
        sessao.exigirPerfil(Perfil.ADMINISTRADOR);

        String codNormalizado = validarCodigo(codigo);
        Campanha campanha = repositorio.procurarPorId(codNormalizado)
                .orElseThrow(() -> new OndalisException("Campanha não encontrada: " + codNormalizado));

        campanha.terminar();
        repositorio.guardar(campanha);
    }

    private String validarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new OndalisException("O código da campanha é obrigatório.");
        }
        return codigo.trim().toUpperCase();
    }
}

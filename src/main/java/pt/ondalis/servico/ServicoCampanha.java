package pt.ondalis.servico;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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

    public Campanha criarCampanha(String codigo, TipoCampanha tipo, BigDecimal valor, LocalDate dataInicio, LocalDate dataFim) {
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
        List<Campanha> emVigor = new ArrayList<>();
        for (Campanha c : repositorio.listarTodos()) {
            if (c.estaEmVigor(data)) {
                emVigor.add(c);
            }
        }
        return emVigor;
    }

    public void terminarCampanha(String codigo) {
        sessao.exigirPerfil(Perfil.ADMINISTRADOR);

        String codNormalizado = validarCodigo(codigo);
        Optional<Campanha> encontrada = repositorio.procurarPorId(codNormalizado);
        if (encontrada.isEmpty()) {
            throw new OndalisException("Campanha não encontrada: " + codNormalizado);
        }

        Campanha campanha = encontrada.get();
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

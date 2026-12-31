package pt.ondalis.repositorio.ficheiro;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import pt.ondalis.dominio.campanha.Campanha;
import pt.ondalis.dominio.campanha.TipoCampanha;
import pt.ondalis.excecao.OndalisException;
import pt.ondalis.repositorio.Repositorio;

public class RepositorioCampanhasCsv implements Repositorio<Campanha, String> {

    private final Path ficheiroInicial;
    private final Path ficheiroEstado;
    private final Map<String, Campanha> campanhas = new LinkedHashMap<>();

    public RepositorioCampanhasCsv(Path ficheiroEstado) {
        this(null, ficheiroEstado);
    }

    public RepositorioCampanhasCsv(Path ficheiroInicial, Path ficheiroEstado) {
        this.ficheiroInicial = ficheiroInicial;
        this.ficheiroEstado = ficheiroEstado;
        carregar();
    }

    @Override
    public void guardar(Campanha campanha) {
        campanhas.put(campanha.getCodigo(), campanha);
        gravarTudo();
    }

    @Override
    public Optional<Campanha> procurarPorId(String codigo) {
        if (codigo == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(campanhas.get(codigo.trim().toUpperCase()));
    }

    @Override
    public List<Campanha> listarTodos() {
        return new ArrayList<>(campanhas.values());
    }

    @Override
    public void removerPorId(String codigo) {
        if (codigo == null) {
            return;
        }
        if (campanhas.remove(codigo.trim().toUpperCase()) != null) {
            gravarTudo();
        }
    }

    @Override
    public boolean estaVazio() {
        return campanhas.isEmpty();
    }

    private void carregar() {
        Path origem = null;
        if (ficheiroEstado != null && Files.exists(ficheiroEstado)) {
            origem = ficheiroEstado;
        } else if (ficheiroInicial != null && Files.exists(ficheiroInicial)) {
            origem = ficheiroInicial;
        }
        if (origem == null) {
            return;
        }
        try {
            List<String> linhas = Files.readAllLines(origem, StandardCharsets.UTF_8);
            for (int i = 0; i < linhas.size(); i++) {
                String linha = linhas.get(i).replace("\uFEFF", "").trim();
                if (linha.isEmpty()) {
                    continue;
                }
                String[] p = linha.split(";", -1);
                if (i == 0 && p[0].trim().equalsIgnoreCase("codigo")) {
                    continue;
                }
                if (p.length != 5 && p.length != 6) {
                    continue;
                }
                try {
                    String codigo = p[0].trim().toUpperCase();
                    if (campanhas.containsKey(codigo)) {
                        continue;
                    }
                    boolean terminada = p.length == 6 && Boolean.parseBoolean(p[5].trim());
                    Campanha c = Campanha.dePersistencia(
                            codigo,
                            TipoCampanha.valueOf(p[1].trim().toUpperCase()),
                            new BigDecimal(p[2].trim()),
                            LocalDate.parse(p[3].trim()),
                            LocalDate.parse(p[4].trim()),
                            terminada
                    );
                    campanhas.put(c.getCodigo(), c);
                } catch (RuntimeException ignored) {
                    // Ignora linha inválida
                }
            }
        } catch (IOException e) {
            throw new OndalisException("Erro ao ler campanhas de " + origem);
        }
    }

    private void gravarTudo() {
        try {
            Path pasta = ficheiroEstado.getParent();
            if (pasta != null) {
                Files.createDirectories(pasta);
            }
            List<String> linhas = new ArrayList<>();
            linhas.add("codigo;tipo;valor;inicio;fim;terminada");
            for (Campanha c : campanhas.values()) {
                linhas.add(String.join(";",
                        c.getCodigo(),
                        c.getTipo().name(),
                        c.getValor().toPlainString(),
                        c.getDataInicio().toString(),
                        c.getDataFim().toString(),
                        String.valueOf(c.isTerminada())
                ));
            }
            Files.write(
                    ficheiroEstado,
                    linhas,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );
        } catch (IOException e) {
            throw new OndalisException("Erro ao gravar campanhas em " + ficheiroEstado);
        }
    }
}

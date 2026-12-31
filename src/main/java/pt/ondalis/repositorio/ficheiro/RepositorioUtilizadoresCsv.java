package pt.ondalis.repositorio.ficheiro;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import pt.ondalis.excecao.OndalisException;
import pt.ondalis.repositorio.Repositorio;
import pt.ondalis.seguranca.Perfil;
import pt.ondalis.seguranca.Utilizador;

public class RepositorioUtilizadoresCsv implements Repositorio<Utilizador, String> {

    private final Path ficheiro;
    private final Map<String, Utilizador> utilizadores = new LinkedHashMap<>();

    public RepositorioUtilizadoresCsv(Path ficheiro) {
        this.ficheiro = ficheiro;
        carregar();
    }

    @Override
    public void guardar(Utilizador utilizador) {
        utilizadores.put(utilizador.getNome(), utilizador);
        gravarTudo();
    }

    @Override
    public Optional<Utilizador> procurarPorId(String nome) {
        if (nome == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(utilizadores.get(nome.trim()));
    }

    @Override
    public List<Utilizador> listarTodos() {
        return new ArrayList<>(utilizadores.values());
    }

    @Override
    public void removerPorId(String nome) {
        if (nome == null) {
            return;
        }
        if (utilizadores.remove(nome.trim()) != null) {
            gravarTudo();
        }
    }

    @Override
    public boolean estaVazio() {
        return utilizadores.isEmpty();
    }

    private void carregar() {
        if (!Files.exists(ficheiro)) {
            return;
        }
        try {
            List<String> linhas = Files.readAllLines(ficheiro, StandardCharsets.UTF_8);
            for (int i = 0; i < linhas.size(); i++) {
                String linha = linhas.get(i).replace("\uFEFF", "").trim();
                if (linha.isEmpty()) {
                    continue;
                }
                String[] partes = linha.split(";", -1);
                if (i == 0 && (partes[0].trim().equalsIgnoreCase("nome")
                        || partes[0].trim().equalsIgnoreCase("username"))) {
                    continue;
                }
                if (partes.length != 4) {
                    continue;
                }
                try {
                    String nome = partes[0].trim();
                    if (utilizadores.containsKey(nome)) {
                        continue;
                    }
                    Perfil perfil = Perfil.valueOf(partes[1].trim().toUpperCase());
                    Utilizador u = Utilizador.dePersistencia(
                            nome,
                            perfil,
                            partes[2].trim(),
                            partes[3].trim()
                    );
                    utilizadores.put(u.getNome(), u);
                } catch (RuntimeException ignored) {
                    // Ignora linha inválida
                }
            }
        } catch (IOException e) {
            throw new OndalisException("Erro ao ler utilizadores de " + ficheiro);
        }
    }

    private void gravarTudo() {
        try {
            Path pasta = ficheiro.getParent();
            if (pasta != null) {
                Files.createDirectories(pasta);
            }
            List<String> linhas = new ArrayList<>();
            linhas.add("nome;perfil;salt;passwordHash");
            for (Utilizador u : utilizadores.values()) {
                linhas.add(String.join(";",
                        u.getNome(),
                        u.getPerfil().name(),
                        u.getSalt(),
                        u.getPasswordHash()
                ));
            }
            Files.write(
                    ficheiro,
                    linhas,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );
        } catch (IOException e) {
            throw new OndalisException("Erro ao gravar utilizadores em " + ficheiro);
        }
    }
}

package pt.ondalis.repositorio.ficheiro;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import pt.ondalis.dominio.cliente.Cliente;
import pt.ondalis.dominio.cliente.ClienteEmpresarial;
import pt.ondalis.dominio.cliente.ClienteParticular;
import pt.ondalis.excecao.OndalisException;
import pt.ondalis.repositorio.Repositorio;

public class RepositorioClientesCsv implements Repositorio<Cliente, String> {

    private final Path ficheiroInicial;
    private final Path ficheiroEstado;
    private final Map<String, Cliente> clientes = new LinkedHashMap<>();

    public RepositorioClientesCsv(Path ficheiroEstado) {
        this(null, ficheiroEstado);
    }

    public RepositorioClientesCsv(Path ficheiroInicial, Path ficheiroEstado) {
        this.ficheiroInicial = ficheiroInicial;
        this.ficheiroEstado = ficheiroEstado;
        carregar();
    }

    @Override
    public void guardar(Cliente cliente) {
        clientes.put(cliente.getNif(), cliente);
        gravarTudo();
    }

    @Override
    public Optional<Cliente> procurarPorId(String nif) {
        if (nif == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(clientes.get(nif.trim()));
    }

    @Override
    public List<Cliente> listarTodos() {
        return new ArrayList<>(clientes.values());
    }

    @Override
    public void removerPorId(String nif) {
        if (nif == null) {
            return;
        }
        if (clientes.remove(nif.trim()) != null) {
            gravarTudo();
        }
    }

    @Override
    public boolean estaVazio() {
        return clientes.isEmpty();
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
                List<String> p = dividirLinhaCsv(linha);
                if (i == 0 && !p.isEmpty() && p.get(0).equalsIgnoreCase("nif")) {
                    continue;
                }
                if (p.size() != 4) {
                    continue;
                }
                try {
                    String nif = p.get(0);
                    if (clientes.containsKey(nif)) {
                        continue;
                    }
                    String nome = p.get(1);
                    String tipo = p.get(2).toUpperCase();
                    String dividaTexto = p.get(3);
                    if (!dividaValida(dividaTexto)) {
                        continue;
                    }
                    BigDecimal divida = new BigDecimal(dividaTexto);

                    Cliente cliente = null;
                    if (tipo.equals("PARTICULAR")) {
                        cliente = new ClienteParticular(nif, nome, divida);
                    } else if (tipo.equals("EMPRESARIAL")) {
                        cliente = new ClienteEmpresarial(nif, nome, divida);
                    }
                    if (cliente != null) {
                        clientes.put(cliente.getNif(), cliente);
                    }
                } catch (RuntimeException ignored) {
                }
            }
        } catch (IOException e) {
            throw new OndalisException("Erro ao ler clientes de " + origem);
        }
    }

    private void gravarTudo() {
        try {
            Path pasta = ficheiroEstado.getParent();
            if (pasta != null) {
                Files.createDirectories(pasta);
            }
            List<String> linhas = new ArrayList<>();
            linhas.add("nif;nome;tipo;divida");
            for (Cliente c : clientes.values()) {
                String nome = c.getNome();
                if (nome.contains(";")) {
                    nome = "\"" + nome + "\"";
                }
                linhas.add(String.join(";", c.getNif(), nome, c.getTipo(), c.getDividaInicial().toString()));
            }
            Files.write(ficheiroEstado, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new OndalisException("Erro ao gravar clientes em " + ficheiroEstado);
        }
    }

    private boolean dividaValida(String texto) {
        if (texto == null || texto.isEmpty()) {
            return false;
        }
        int pontos = 0;
        int casasDecimais = 0;
        for (int i = 0; i < texto.length(); i++) {
            char ch = texto.charAt(i);
            if (ch == '.') {
                pontos++;
                if (pontos > 1 || i == 0 || i == texto.length() - 1) {
                    return false;
                }
            } else if (Character.isDigit(ch)) {
                if (pontos == 1) {
                    casasDecimais++;
                    if (casasDecimais > 2) {
                        return false;
                    }
                }
            } else {
                return false;
            }
        }
        return true;
    }

    private List<String> dividirLinhaCsv(String linha) {
        List<String> campos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean entreAspas = false;

        for (int i = 0; i < linha.length(); i++) {
            char ch = linha.charAt(i);
            if (ch == '"') {
                entreAspas = !entreAspas;
            } else if (ch == ';' && !entreAspas) {
                campos.add(atual.toString().trim());
                atual.setLength(0);
            } else {
                atual.append(ch);
            }
        }
        campos.add(atual.toString().trim());
        return campos;
    }
}

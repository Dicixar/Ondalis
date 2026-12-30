package pt.ondalis.repositorio;

import pt.ondalis.seguranca.Utilizador;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class RepositorioUtilizadoresMemoria implements RepositorioUtilizadores {
    private final Map<String, Utilizador> utilizadores = new LinkedHashMap<>();

    @Override
    public void guardar(Utilizador utilizador) {
        utilizadores.put(utilizador.getNome(), utilizador);
    }

    @Override
    public Optional<Utilizador> procurarPorNome(String nome) {
        return Optional.ofNullable(utilizadores.get(nome));
    }

    @Override
    public List<Utilizador> listarTodos() {
        return new ArrayList<>(utilizadores.values());
    }

    @Override
    public boolean estaVazio() {
        return utilizadores.isEmpty();
    }
}
package pt.ondalis.servico;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import pt.ondalis.dominio.cliente.Cliente;
import pt.ondalis.dominio.cliente.ClienteEmpresarial;
import pt.ondalis.dominio.cliente.ClienteParticular;
import pt.ondalis.excecao.OndalisException;
import pt.ondalis.repositorio.Repositorio;
import pt.ondalis.seguranca.Perfil;
import pt.ondalis.seguranca.Sessao;

public class ServicoClientes {

    private final Repositorio<Cliente, String> repositorio;
    private final Sessao sessao;

    public ServicoClientes(Repositorio<Cliente, String> repositorio, Sessao sessao) {
        this.repositorio = repositorio;
        this.sessao = sessao;
    }

    public Cliente registarCliente(String nif, String nome, String tipo) {
        sessao.exigirPerfil(Perfil.COMERCIAL);

        if (nif == null || nif.isBlank()) {
            throw new OndalisException("O NIF é obrigatório.");
        }
        String nifLimpo = nif.trim();
        if (repositorio.procurarPorId(nifLimpo).isPresent()) {
            throw new OndalisException("Já existe um cliente com o NIF: " + nifLimpo);
        }
        if (tipo == null || tipo.isBlank()) {
            throw new OndalisException("O tipo de cliente é obrigatório.");
        }

        String tipoLimpo = tipo.trim().toUpperCase();
        Cliente cliente;
        if (tipoLimpo.equals("PARTICULAR")) {
            cliente = new ClienteParticular(nifLimpo, nome, BigDecimal.ZERO);
        } else if (tipoLimpo.equals("EMPRESARIAL")) {
            cliente = new ClienteEmpresarial(nifLimpo, nome, BigDecimal.ZERO);
        } else {
            throw new OndalisException("Tipo inválido. Use PARTICULAR ou EMPRESARIAL.");
        }

        repositorio.guardar(cliente);
        return cliente;
    }

    public List<Cliente> listarClientes() {
        sessao.exigirPerfil(Perfil.COMERCIAL);
        return repositorio.listarTodos();
    }

    public Optional<Cliente> pesquisarPorNif(String nif) {
        sessao.exigirPerfil(Perfil.COMERCIAL);
        if (nif == null || nif.isBlank()) {
            throw new OndalisException("O NIF é obrigatório.");
        }
        return repositorio.procurarPorId(nif.trim());
    }

    public List<Cliente> pesquisarPorNome(String nome) {
        sessao.exigirPerfil(Perfil.COMERCIAL);
        if (nome == null || nome.isBlank()) {
            throw new OndalisException("Indique um nome para pesquisar.");
        }

        String termo = nome.trim().toLowerCase();
        List<Cliente> encontrados = new ArrayList<>();
        for (Cliente c : repositorio.listarTodos()) {
            if (c.getNome().toLowerCase().contains(termo)) {
                encontrados.add(c);
            }
        }
        return encontrados;
    }
}

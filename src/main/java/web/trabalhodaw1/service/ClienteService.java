package web.trabalhodaw1.service;

import java.util.List;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import web.trabalhodaw1.common.enums.PapelUsuario;
import web.trabalhodaw1.common.enums.Status;
import web.trabalhodaw1.dto.cliente.ClienteCreateRequest;
import web.trabalhodaw1.dto.cliente.ClienteResponse;
import web.trabalhodaw1.dto.cliente.ClienteSearchRequest;
import web.trabalhodaw1.dto.cliente.ClienteUpdateRequest;
import web.trabalhodaw1.model.Cliente;
import web.trabalhodaw1.model.Usuario;
import web.trabalhodaw1.repository.ClienteRepository;
import web.trabalhodaw1.repository.UsuarioRepository;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;

    public ClienteService(ClienteRepository clienteRepository, UsuarioRepository usuarioRepository) {
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public Page<ClienteResponse> pesquisar(ClienteSearchRequest request, Pageable pageable) {
        if (request == null || request.isEmpty()) {
            return clienteRepository.findAllByStatus(Status.ATIVO, pageable)
                    .map(this::toResponse);
        }

        Cliente clienteFiltro = new Cliente();
        clienteFiltro.setId(request.id());
        clienteFiltro.setNome(request.nome());
        clienteFiltro.setCnh(request.cnh());
        clienteFiltro.setStatus(Status.ATIVO);

        ExampleMatcher matcher = ExampleMatcher.matching()
                .withIgnoreNullValues()
                .withIgnoreCase()
                .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING);

        return clienteRepository.findAll(Example.of(clienteFiltro, matcher), pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listarTodosAtivos() {
        return clienteRepository.findAllByStatusOrderByNomeAsc(Status.ATIVO)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Cliente buscarEntidadePorId(Long id) {
        return clienteRepository.findByIdAndStatus(id, Status.ATIVO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado"));
    }

    @Transactional(readOnly = true)
    public ClienteUpdateRequest buscarParaEdicao(Long id) {
        Cliente cliente = buscarEntidadePorId(id);
        return new ClienteUpdateRequest(
                cliente.getNome(),
                cliente.getCnh(),
                cliente.getDataNascimento(),
                cliente.getTelefone()
        );
    }

    @Transactional
    public void salvar(ClienteCreateRequest form) {
        if (clienteRepository.existsByCnhAndStatus(form.cnh(), Status.ATIVO)) {
            throw new IllegalArgumentException("Já existe um cliente cadastrado com a CNH informada.");
        }

        String username = StringUtils.hasText(form.nomeUsuario()) ? form.nomeUsuario().trim() : "user_" + form.cnh();
        if (usuarioRepository.existsByNomeUsuario(username)) {
            throw new IllegalArgumentException("O nome de usuário já está em uso.");
        }

        String senha = StringUtils.hasText(form.senha()) ? form.senha() : "123456";

        Usuario usuario = new Usuario();
        usuario.setNomeUsuario(username);
        usuario.setSenha(senha);
        usuario.setPapel(PapelUsuario.CLIENTE);
        usuario = usuarioRepository.save(usuario);

        Cliente cliente = new Cliente();
        cliente.setUsuario(usuario);
        cliente.setNome(form.nome());
        cliente.setCnh(form.cnh());
        cliente.setDataNascimento(form.dataNascimento());
        cliente.setTelefone(form.telefone());
        cliente.setStatus(Status.ATIVO);

        clienteRepository.save(cliente);
    }

    @Transactional
    public void atualizar(Long id, ClienteUpdateRequest request) {
        Cliente cliente = buscarEntidadePorId(id);

        if (clienteRepository.existsByCnhAndIdNotAndStatus(request.cnh(), id, Status.ATIVO)) {
            throw new IllegalArgumentException("Já existe outro cliente cadastrado com a CNH informada.");
        }

        cliente.setNome(request.nome());
        cliente.setCnh(request.cnh());
        cliente.setDataNascimento(request.dataNascimento());
        cliente.setTelefone(request.telefone());

        clienteRepository.save(cliente);
    }

    @Transactional
    public void remover(Long id) {
        Cliente cliente = buscarEntidadePorId(id);
        cliente.setStatus(Status.INATIVO);
        clienteRepository.save(cliente);
    }

    public ClienteResponse toResponse(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNome(),
                cliente.getCnh(),
                cliente.getDataNascimento(),
                cliente.getTelefone(),
                cliente.getUsuario() != null ? cliente.getUsuario().getNomeUsuario() : null
        );
    }
}

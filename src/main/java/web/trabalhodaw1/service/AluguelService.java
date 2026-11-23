package web.trabalhodaw1.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import web.trabalhodaw1.common.enums.Status;
import web.trabalhodaw1.dto.aluguel.AluguelCreateRequest;
import web.trabalhodaw1.dto.aluguel.AluguelDevolucaoRequest;
import web.trabalhodaw1.dto.aluguel.AluguelResponse;
import web.trabalhodaw1.dto.aluguel.AluguelSearchRequest;
import web.trabalhodaw1.model.Aluguel;
import web.trabalhodaw1.model.Carro;
import web.trabalhodaw1.model.Cliente;
import web.trabalhodaw1.repository.AluguelRepository;
import web.trabalhodaw1.repository.AluguelSpecs;
import web.trabalhodaw1.repository.CarroRepository;
import web.trabalhodaw1.repository.ClienteRepository;

@Service
public class AluguelService {

    private final AluguelRepository aluguelRepository;
    private final CarroRepository carroRepository;
    private final ClienteRepository clienteRepository;

    public AluguelService(AluguelRepository aluguelRepository,
                          CarroRepository carroRepository,
                          ClienteRepository clienteRepository) {
        this.aluguelRepository = aluguelRepository;
        this.carroRepository = carroRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public Page<AluguelResponse> pesquisar(AluguelSearchRequest filtro, Pageable pageable) {
        return aluguelRepository.findAll(AluguelSpecs.comFiltros(filtro), pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Aluguel buscarEntidadePorId(Long id) {
        return aluguelRepository.findByIdAndStatus(id, Status.ATIVO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aluguel não encontrado"));
    }

    @Transactional(readOnly = true)
    public AluguelResponse buscarPorId(Long id) {
        return toResponse(buscarEntidadePorId(id));
    }

    /**
     * Passo 1 e 2 da regra de negócio:
     * O cliente escolhe um veículo disponível.
     * O sistema registra a locação: cria o Aluguel (pago=false, A PAGAR)
     * e atualiza o veículo para ALUGADO (disponivel=false).
     */
    @Transactional
    public AluguelResponse registrarAluguel(AluguelCreateRequest form) {
        Cliente cliente = clienteRepository.findByIdAndStatus(form.clienteId(), Status.ATIVO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado"));

        Carro carro = carroRepository.findByIdAndStatus(form.carroId(), Status.ATIVO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Veículo não encontrado"));

        if (!carro.isDisponivel()) {
            throw new IllegalStateException("O veículo selecionado (" + carro.getModelo() + " - " + carro.getPlaca() + ") já está alugado no momento.");
        }

        BigDecimal valorDiaria = (form.valorDiaria() != null && form.valorDiaria().compareTo(BigDecimal.ZERO) > 0)
                ? form.valorDiaria()
                : carro.getValorDiaria();

        LocalDate dataAluguel = (form.dataAluguel() != null) ? form.dataAluguel() : LocalDate.now();

        // 1. Cria a entidade Aluguel
        Aluguel aluguel = new Aluguel();
        aluguel.setCliente(cliente);
        aluguel.setCarro(carro);
        aluguel.setValorDiaria(valorDiaria);
        aluguel.setDataAluguel(dataAluguel);
        aluguel.setDataRetorno(null);
        aluguel.setValorTotal(null);
        aluguel.setPago(false); // Fica A PAGAR
        aluguel.setStatus(Status.ATIVO);

        // 2. O carro fica ALUGADO
        carro.setDisponivel(false);
        carroRepository.save(carro);

        Aluguel salvo = aluguelRepository.save(aluguel);
        return toResponse(salvo);
    }

    /**
     * Passo 3 da regra de negócio:
     * O funcionário registra a devolução do veículo.
     * O sistema registra a data do retorno, calcula o total,
     * marca o aluguel como PAGO (pago=true) e disponibiliza novamente o carro (disponivel=true).
     */
    @Transactional
    public AluguelResponse registrarDevolucao(Long id, AluguelDevolucaoRequest form) {
        Aluguel aluguel = buscarEntidadePorId(id);

        if (aluguel.isPago()) {
            throw new IllegalStateException("Este aluguel já foi finalizado e pago anteriormente.");
        }

        LocalDate dataRetorno = (form.dataRetorno() != null) ? form.dataRetorno() : LocalDate.now();

        if (dataRetorno.isBefore(aluguel.getDataAluguel())) {
            throw new IllegalArgumentException("A data de retorno (" + dataRetorno + ") não pode ser anterior à data de início do aluguel (" + aluguel.getDataAluguel() + ").");
        }

        aluguel.setDataRetorno(dataRetorno);

        // Cálculo dos dias e do valor total
        long dias = ChronoUnit.DAYS.between(aluguel.getDataAluguel(), dataRetorno);
        if (dias <= 0) {
            dias = 1; // Mínimo de 1 diária
        }

        BigDecimal valorTotal = aluguel.getValorDiaria().multiply(BigDecimal.valueOf(dias));
        aluguel.setValorTotal(valorTotal);
        aluguel.setPago(true); // Muda para PAGO

        // Disponibiliza novamente o carro
        Carro carro = aluguel.getCarro();
        carro.setDisponivel(true);
        carroRepository.save(carro);

        Aluguel salvo = aluguelRepository.save(aluguel);
        return toResponse(salvo);
    }

    @Transactional
    public void cancelar(Long id) {
        Aluguel aluguel = buscarEntidadePorId(id);
        aluguel.setStatus(Status.INATIVO);

        // Se o aluguel estava em aberto, devolve o carro à frota
        if (!aluguel.isPago()) {
            Carro carro = aluguel.getCarro();
            carro.setDisponivel(true);
            carroRepository.save(carro);
        }

        aluguelRepository.save(aluguel);
    }

    public AluguelResponse toResponse(Aluguel a) {
        return new AluguelResponse(
                a.getId(),
                a.getCliente().getId(),
                a.getCliente().getNome(),
                a.getCliente().getCnh(),
                a.getCarro().getId(),
                a.getCarro().getPlaca(),
                a.getCarro().getModelo(),
                a.getCarro().getMarca(),
                a.getValorDiaria(),
                a.getDataAluguel(),
                a.getDataRetorno(),
                a.getValorTotal() != null ? a.getValorTotal() : a.calcularValorTotalPrevisto(),
                a.getDiasAlugados(),
                a.isPago(),
                a.getStatus()
        );
    }
}

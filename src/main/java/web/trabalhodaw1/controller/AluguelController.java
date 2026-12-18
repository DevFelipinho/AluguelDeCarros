package web.trabalhodaw1.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import web.trabalhodaw1.core.web.notification.NotificacaoSweetAlert2;
import web.trabalhodaw1.core.web.notification.TipoNotificacaoSweetAlert2;
import web.trabalhodaw1.core.web.pagination.PageWrapper;
import web.trabalhodaw1.dto.aluguel.AluguelCreateRequest;
import web.trabalhodaw1.dto.aluguel.AluguelDevolucaoRequest;
import web.trabalhodaw1.dto.aluguel.AluguelResponse;
import web.trabalhodaw1.dto.aluguel.AluguelSearchRequest;
import web.trabalhodaw1.dto.carro.CarroResponse;
import web.trabalhodaw1.dto.cliente.ClienteResponse;
import web.trabalhodaw1.service.AluguelService;
import web.trabalhodaw1.service.CarroService;
import web.trabalhodaw1.service.ClienteService;

@Slf4j
@Controller
@RequestMapping("/alugueis")
public class AluguelController {

    private final AluguelService aluguelService;
    private final ClienteService clienteService;
    private final CarroService carroService;

    public AluguelController(AluguelService aluguelService,
                             ClienteService clienteService,
                             CarroService carroService) {
        this.aluguelService = aluguelService;
        this.clienteService = clienteService;
        this.carroService = carroService;
    }

    @GetMapping
    public String pesquisar(AluguelSearchRequest request, Model model,
                            @PageableDefault(size = 7)
                            @SortDefault(sort = "id", direction = Sort.Direction.DESC)
                            Pageable pageable,
                            HttpServletRequest httpRequest,
                            HtmxRequest htmxRequest) {
        Page<AluguelResponse> pagina = aluguelService.pesquisar(request, pageable);
        log.info("Aluguéis pesquisados: {}", pagina.getContent());
        PageWrapper<AluguelResponse> paginaWrapper = new PageWrapper<>(pagina, httpRequest);
        model.addAttribute("pagina", paginaWrapper);
        model.addAttribute("aluguelSearchRequest", request != null ? request : new AluguelSearchRequest(null, null, null, null, null, null));
        return htmxRequest.isHtmxRequest() ? "alugueis/lista :: conteudo" : "alugueis/lista";
    }

    @GetMapping("/novo")
    public String abrirCadastro(@RequestParam(name = "carroId", required = false) Long carroId,
                                AluguelCreateRequest form,
                                HtmxRequest htmxRequest,
                                Model model,
                                Authentication authentication) {
        ClienteResponse cliente = clienteService.buscarPorNomeUsuario(authentication.getName());
        carregarDadosFormulario(model, cliente);

        AluguelCreateRequest createRequest = new AluguelCreateRequest(
                cliente.id(),
                form != null && form.carroId() != null ? form.carroId() : carroId,
                form != null && form.dataAluguel() != null ? form.dataAluguel() : LocalDate.now(),
                form != null ? form.valorDiaria() : null
        );
        model.addAttribute("aluguelCreateRequest", createRequest);
        return htmxRequest.isHtmxRequest() ? "alugueis/create :: formulario" : "alugueis/create";
    }

    @PostMapping
    public String cadastrar(@Valid AluguelCreateRequest form,
                            BindingResult resultado,
                            RedirectAttributes redirect,
                            HtmxRequest htmxRequest,
                            Model model,
                            Authentication authentication) {
        ClienteResponse cliente = clienteService.buscarPorNomeUsuario(authentication.getName());
        if (resultado.hasErrors()) {
            log.info("Aluguel inválido: {}", resultado.getAllErrors());
            carregarDadosFormulario(model, cliente);
            model.addAttribute("aluguelCreateRequest", form);
            return htmxRequest.isHtmxRequest() ? "alugueis/create :: formulario" : "alugueis/create";
        }

        try {
            AluguelCreateRequest aluguel = new AluguelCreateRequest(
                    cliente.id(), form.carroId(), form.dataAluguel(), form.valorDiaria());
            aluguelService.registrarAluguel(aluguel);
            redirect.addFlashAttribute("notificacaoSA2", new NotificacaoSweetAlert2(
                    "Aluguel registrado com sucesso! O veículo agora está ALUGADO.", TipoNotificacaoSweetAlert2.SUCCESS, 4000));
            return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/carros" : "redirect:/carros";
        } catch (IllegalStateException | IllegalArgumentException e) {
            resultado.addError(new FieldError("aluguelCreateRequest", "carroId", e.getMessage()));
            carregarDadosFormulario(model, cliente);
            model.addAttribute("aluguelCreateRequest", form);
            return htmxRequest.isHtmxRequest() ? "alugueis/create :: formulario" : "alugueis/create";
        }
    }

    @GetMapping("/admin/novo")
    public String abrirCadastroAdmin(@RequestParam(name = "carroId", required = false) Long carroId,
                                     AluguelCreateRequest form,
                                     HtmxRequest htmxRequest,
                                     Model model) {
        carregarDadosFormularioAdmin(model);
        AluguelCreateRequest createRequest = new AluguelCreateRequest(
                form != null ? form.clienteId() : null,
                form != null && form.carroId() != null ? form.carroId() : carroId,
                form != null && form.dataAluguel() != null ? form.dataAluguel() : LocalDate.now(),
                form != null ? form.valorDiaria() : null
        );
        model.addAttribute("aluguelCreateRequest", createRequest);
        return htmxRequest.isHtmxRequest() ? "alugueis/create-admin :: formulario" : "alugueis/create-admin";
    }

    @PostMapping("/admin")
    public String cadastrarAdmin(@Valid AluguelCreateRequest form,
                                 BindingResult resultado,
                                 RedirectAttributes redirect,
                                 HtmxRequest htmxRequest,
                                 Model model) {
        if (resultado.hasErrors()) {
            carregarDadosFormularioAdmin(model);
            model.addAttribute("aluguelCreateRequest", form);
            return htmxRequest.isHtmxRequest() ? "alugueis/create-admin :: formulario" : "alugueis/create-admin";
        }

        try {
            aluguelService.registrarAluguel(form);
            redirect.addFlashAttribute("notificacaoSA2", new NotificacaoSweetAlert2(
                    "Aluguel registrado com sucesso! O veículo agora está ALUGADO.", TipoNotificacaoSweetAlert2.SUCCESS, 4000));
            return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/alugueis" : "redirect:/alugueis";
        } catch (IllegalStateException | IllegalArgumentException e) {
            resultado.addError(new FieldError("aluguelCreateRequest", "carroId", e.getMessage()));
            carregarDadosFormularioAdmin(model);
            model.addAttribute("aluguelCreateRequest", form);
            return htmxRequest.isHtmxRequest() ? "alugueis/create-admin :: formulario" : "alugueis/create-admin";
        }
    }

    @GetMapping("/{id}/devolucao")
    public String abrirDevolucao(@PathVariable("id") Long id,
                                 Model model,
                                 RedirectAttributes redirect,
                                 HtmxRequest htmxRequest) {
        AluguelResponse aluguel = aluguelService.buscarPorId(id);
        if (aluguel.pago()) {
            redirect.addFlashAttribute("mensagem", "Este aluguel já teve sua devolução e pagamento concluídos.");
            return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/alugueis" : "redirect:/alugueis";
        }

        model.addAttribute("aluguel", aluguel);
        model.addAttribute("aluguelDevolucaoRequest", new AluguelDevolucaoRequest(LocalDate.now()));
        return htmxRequest.isHtmxRequest() ? "alugueis/devolucao :: formulario" : "alugueis/devolucao";
    }

    @PutMapping("/{id}/devolucao")
    public String registrarDevolucao(@PathVariable("id") Long id,
                                     @Valid AluguelDevolucaoRequest form,
                                     BindingResult resultado,
                                     RedirectAttributes redirect,
                                     HtmxRequest htmxRequest,
                                     Model model) {
        if (resultado.hasErrors()) {
            model.addAttribute("aluguel", aluguelService.buscarPorId(id));
            model.addAttribute("aluguelDevolucaoRequest", form);
            return htmxRequest.isHtmxRequest() ? "alugueis/devolucao :: formulario" : "alugueis/devolucao";
        }

        try {
            AluguelResponse atualizado = aluguelService.registrarDevolucao(id, form);
            redirect.addFlashAttribute("notificacaoSA2", new NotificacaoSweetAlert2(
                    "Devolução registrada com sucesso! Total: R$ " + atualizado.valorTotal() +
                            " (PAGO). Veículo liberado para locações.", TipoNotificacaoSweetAlert2.SUCCESS, 4000));
            return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/alugueis" : "redirect:/alugueis";
        } catch (IllegalArgumentException | IllegalStateException e) {
            resultado.addError(new FieldError("aluguelDevolucaoRequest", "dataRetorno", e.getMessage()));
            model.addAttribute("aluguel", aluguelService.buscarPorId(id));
            model.addAttribute("aluguelDevolucaoRequest", form);
            return htmxRequest.isHtmxRequest() ? "alugueis/devolucao :: formulario" : "alugueis/devolucao";
        }
    }

    @DeleteMapping("/{id}")
    public String cancelar(@PathVariable("id") Long id,
                           RedirectAttributes redirect,
                           HtmxRequest htmxRequest) {
        aluguelService.cancelar(id);
        redirect.addFlashAttribute("notificacaoSA2", new NotificacaoSweetAlert2(
                "Aluguel cancelado com sucesso!", TipoNotificacaoSweetAlert2.SUCCESS, 4000));
        return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/alugueis" : "redirect:/alugueis";
    }

    private void carregarDadosFormulario(Model model, ClienteResponse cliente) {
        List<CarroResponse> carrosDisponiveis = carroService.listarDisponiveis();
        model.addAttribute("cliente", cliente);
        model.addAttribute("carrosDisponiveis", carrosDisponiveis);
    }

    private void carregarDadosFormularioAdmin(Model model) {
        model.addAttribute("clientes", clienteService.listarTodosAtivos());
        model.addAttribute("carrosDisponiveis", carroService.listarDisponiveis());
    }
}

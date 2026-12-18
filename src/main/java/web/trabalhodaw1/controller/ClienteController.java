package web.trabalhodaw1.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import web.trabalhodaw1.core.web.notification.NotificacaoSweetAlert2;
import web.trabalhodaw1.core.web.notification.TipoNotificacaoSweetAlert2;
import web.trabalhodaw1.core.web.pagination.PageWrapper;
import web.trabalhodaw1.dto.cliente.ClienteCreateRequest;
import web.trabalhodaw1.dto.cliente.ClienteResponse;
import web.trabalhodaw1.dto.cliente.ClienteSearchRequest;
import web.trabalhodaw1.dto.cliente.ClienteUpdateRequest;
import web.trabalhodaw1.service.ClienteService;

@Slf4j
@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public String pesquisar(ClienteSearchRequest request, Model model,
                            @PageableDefault(size = 7)
                            @SortDefault(sort = "id", direction = Sort.Direction.ASC)
                            Pageable pageable,
                            HttpServletRequest httpRequest,
                            HtmxRequest htmxRequest) {
        Page<ClienteResponse> pagina = clienteService.pesquisar(request, pageable);
        log.info("Clientes pesquisados: {}", pagina.getContent());
        PageWrapper<ClienteResponse> paginaWrapper = new PageWrapper<>(pagina, httpRequest);
        model.addAttribute("pagina", paginaWrapper);
        model.addAttribute("clienteSearchRequest", request != null ? request : new ClienteSearchRequest(null, null, null));
        return htmxRequest.isHtmxRequest() ? "clientes/lista :: conteudo" : "clientes/lista";
    }

    @GetMapping("/novo")
    public String abrirCadastro(ClienteCreateRequest form, HtmxRequest htmxRequest, Model model) {
        model.addAttribute("clienteCreateRequest", form != null ? form : new ClienteCreateRequest("", "", null, "", "", ""));
        return htmxRequest.isHtmxRequest() ? "clientes/create :: formulario" : "clientes/create";
    }

    @PostMapping
    public String cadastrar(@Valid ClienteCreateRequest form,
                            BindingResult resultado,
                            RedirectAttributes redirect,
                            HtmxRequest htmxRequest,
                            Model model) {
        if (resultado.hasErrors()) {
            log.info("O cliente recebido para cadastrar não é válido. Erros: {}", resultado.getAllErrors());
            model.addAttribute("clienteCreateRequest", form);
            return htmxRequest.isHtmxRequest() ? "clientes/create :: formulario" : "clientes/create";
        }
        try {
            clienteService.salvar(form);
            redirect.addFlashAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2("Cliente cadastrado com sucesso!", TipoNotificacaoSweetAlert2.SUCCESS, 4000));
            return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/login" : "redirect:/login";
        } catch (IllegalArgumentException e) {
            resultado.addError(new FieldError("clienteCreateRequest", "cnh", e.getMessage()));
            model.addAttribute("clienteCreateRequest", form);
            return htmxRequest.isHtmxRequest() ? "clientes/create :: formulario" : "clientes/create";
        }
    }

    @GetMapping("/{id}/editar")
    public String abrirEdicao(@PathVariable("id") Long id, Model model, HtmxRequest htmxRequest) {
        ClienteUpdateRequest request = clienteService.buscarParaEdicao(id);
        model.addAttribute("request", request);
        model.addAttribute("id", id);
        return htmxRequest.isHtmxRequest() ? "clientes/edit :: formulario" : "clientes/edit";
    }

    @PutMapping("/{id}")
    public String atualizar(@PathVariable("id") Long id,
                            @Valid ClienteUpdateRequest request,
                            BindingResult resultado,
                            RedirectAttributes redirect,
                            HtmxRequest htmxRequest,
                            Model model) {
        model.addAttribute("id", id);
        if (resultado.hasErrors()) {
            log.info("O cliente recebido para editar não é válido. Erros: {}", resultado.getAllErrors());
            model.addAttribute("request", request);
            return htmxRequest.isHtmxRequest() ? "clientes/edit :: formulario" : "clientes/edit";
        }
        try {
            clienteService.atualizar(id, request);
            redirect.addFlashAttribute("notificacaoSA2",
                    new NotificacaoSweetAlert2("Cliente alterado com sucesso!", TipoNotificacaoSweetAlert2.SUCCESS, 4000));
            return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/clientes" : "redirect:/clientes";
        } catch (IllegalArgumentException e) {
            resultado.addError(new FieldError("request", "cnh", e.getMessage()));
            model.addAttribute("request", request);
            return htmxRequest.isHtmxRequest() ? "clientes/edit :: formulario" : "clientes/edit";
        }
    }

    @DeleteMapping("/{id}")
    public String remover(@PathVariable("id") Long id,
                          RedirectAttributes redirect,
                          HtmxRequest htmxRequest) {
        clienteService.remover(id);
        redirect.addFlashAttribute("notificacaoSA2",
                new NotificacaoSweetAlert2("Cliente removido com sucesso!", TipoNotificacaoSweetAlert2.SUCCESS, 4000));
        return htmxRequest.isHtmxRequest() ? "redirect:htmx:location:/clientes" : "redirect:/clientes";
    }
}

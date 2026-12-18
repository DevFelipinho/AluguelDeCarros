package web.trabalhodaw1.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;

@Controller
public class HomeController {

    @GetMapping({"/", "/index.html"})
    public String index(HtmxRequest htmxRequest) {
        return htmxRequest.isHtmxRequest() ? "index :: conteudo" : "index";
    }

    @GetMapping("/layout/header-atualizado")
    public String obterHeaderAtualizado() {
        return "layout/fragments/header :: usuariologinlogout";
    }

    @GetMapping("/layout/menu-atualizado")
    public String obterMenuAtualizado() {
        return "layout/fragments/menu :: menu";
    }
}

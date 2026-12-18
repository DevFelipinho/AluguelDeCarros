package web.trabalhodaw1.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import lombok.extern.slf4j.Slf4j;
import web.trabalhodaw1.service.RelatoriosService;

@Slf4j
@Controller
public class RelatoriosController {

    private final RelatoriosService relatoriosService;

    public RelatoriosController(RelatoriosService relatoriosService) {
        this.relatoriosService = relatoriosService;
    }

    @GetMapping("/relatorios/clientes-alugueis")
    public ResponseEntity<byte[]> gerarRelatorioClientesAlugueis() {
        log.debug("Gerando relatório de clientes com seus aluguéis");
        byte[] relatorio = relatoriosService.gerarRelatorioClientesAlugueis();
        if (relatorio == null) {
            return ResponseEntity.internalServerError().build();
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=ClientesComAlugueis.pdf")
                .body(relatorio);
    }

    @GetMapping("/relatorios/carros-alugueis")
    public ResponseEntity<byte[]> gerarRelatorioCarrosAlugueis() {
        log.debug("Gerando relatório da frota de carros com histórico de aluguéis");
        byte[] relatorio = relatoriosService.gerarRelatorioCarrosAlugueis();
        if (relatorio == null) {
            return ResponseEntity.internalServerError().build();
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=CarrosComAlugueis.pdf")
                .body(relatorio);
    }
}

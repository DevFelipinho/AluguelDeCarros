package web.trabalhodaw1.dto.aluguel;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

public record AluguelSearchRequest(
    Long id,
    String clienteNome,
    String carroPlaca,
    Boolean pago,
    @DateTimeFormat(pattern = "dd/MM/yyyy", fallbackPatterns = {"yyyy-MM-dd"})
    LocalDate dataAluguelInicio,
    @DateTimeFormat(pattern = "dd/MM/yyyy", fallbackPatterns = {"yyyy-MM-dd"})
    LocalDate dataAluguelFim
) {
    public boolean isEmpty() {
        return id == null &&
               (clienteNome == null || clienteNome.isBlank()) &&
               (carroPlaca == null || carroPlaca.isBlank()) &&
               pago == null &&
               dataAluguelInicio == null &&
               dataAluguelFim == null;
    }
}

package web.trabalhodaw1.dto.aluguel;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;

public record AluguelDevolucaoRequest(
    @NotNull(message = "A data de devolução é obrigatória")
    @DateTimeFormat(pattern = "dd/MM/yyyy", fallbackPatterns = {"yyyy-MM-dd"})
    LocalDate dataRetorno
) {
    public AluguelDevolucaoRequest {
        if (dataRetorno == null) {
            dataRetorno = LocalDate.now();
        }
    }
}

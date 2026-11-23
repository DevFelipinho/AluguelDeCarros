package web.trabalhodaw1.dto.aluguel;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;

public record AluguelCreateRequest(
    @NotNull(message = "Selecione o cliente")
    Long clienteId,

    @NotNull(message = "Selecione o veículo disponível")
    Long carroId,

    @NotNull(message = "A data de início do aluguel é obrigatória")
    @DateTimeFormat(pattern = "dd/MM/yyyy", fallbackPatterns = {"yyyy-MM-dd"})
    LocalDate dataAluguel,

    BigDecimal valorDiaria
) {
    public AluguelCreateRequest {
        if (dataAluguel == null) {
            dataAluguel = LocalDate.now();
        }
    }
}

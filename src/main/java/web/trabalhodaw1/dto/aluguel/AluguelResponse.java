package web.trabalhodaw1.dto.aluguel;

import java.math.BigDecimal;
import java.time.LocalDate;

import web.trabalhodaw1.common.enums.Status;

public record AluguelResponse(
    Long id,
    Long clienteId,
    String clienteNome,
    String clienteCnh,
    Long carroId,
    String carroPlaca,
    String carroModelo,
    String carroMarca,
    BigDecimal valorDiaria,
    LocalDate dataAluguel,
    LocalDate dataRetorno,
    BigDecimal valorTotal,
    long diasAlugados,
    boolean pago,
    Status status
) {
}

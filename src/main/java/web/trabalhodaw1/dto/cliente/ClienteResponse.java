package web.trabalhodaw1.dto.cliente;

import java.time.LocalDate;

public record ClienteResponse(
    Long id,
    String nome,
    String cnh,
    LocalDate dataNascimento,
    String telefone,
    String nomeUsuario
) {
}

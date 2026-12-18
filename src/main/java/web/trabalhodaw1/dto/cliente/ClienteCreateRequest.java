package web.trabalhodaw1.dto.cliente;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ClienteCreateRequest(
    @NotBlank(message = "O nome do cliente é obrigatório")
    String nome,

    @NotBlank(message = "A CNH é obrigatória")
    @Pattern(regexp = "^[0-9]{11}$", message = "A CNH deve conter exatamente 11 dígitos numéricos")
    String cnh,

    @DateTimeFormat(pattern = "dd/MM/yyyy", fallbackPatterns = {"yyyy-MM-dd"})
    LocalDate dataNascimento,

    String telefone,

    @NotBlank(message = "O nome de usuário é obrigatório")
    String nomeUsuario,

    @NotBlank(message = "A senha é obrigatória")
    String senha
) {
    public ClienteCreateRequest {
        if (nome != null) {
            nome = nome.trim();
        }
        if (cnh != null) {
            cnh = cnh.replaceAll("[^0-9]", "");
        }
    }
}

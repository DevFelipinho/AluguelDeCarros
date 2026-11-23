package web.trabalhodaw1.dto.cliente;

public record ClienteSearchRequest(
    Long id,
    String nome,
    String cnh
) {
    public boolean isEmpty() {
        return id == null &&
               (nome == null || nome.isBlank()) &&
               (cnh == null || cnh.isBlank());
    }
}

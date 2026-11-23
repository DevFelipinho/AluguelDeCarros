package web.trabalhodaw1.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import web.trabalhodaw1.common.enums.Status;
import web.trabalhodaw1.dto.aluguel.AluguelSearchRequest;
import web.trabalhodaw1.model.Aluguel;
import web.trabalhodaw1.model.Carro;
import web.trabalhodaw1.model.Cliente;

public class AluguelSpecs {

    public static Specification<Aluguel> comFiltros(AluguelSearchRequest filtro) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Apenas aluguéis ativos (não excluídos)
            predicates.add(cb.equal(root.get("status"), Status.ATIVO));

            if (filtro == null || filtro.isEmpty()) {
                return cb.and(predicates.toArray(new Predicate[0]));
            }

            if (filtro.id() != null) {
                predicates.add(cb.equal(root.get("id"), filtro.id()));
            }

            if (filtro.pago() != null) {
                predicates.add(cb.equal(root.get("pago"), filtro.pago()));
            }

            if (StringUtils.hasText(filtro.clienteNome())) {
                Join<Aluguel, Cliente> clienteJoin = root.join("cliente", JoinType.INNER);
                predicates.add(cb.like(cb.lower(clienteJoin.get("nome")), "%" + filtro.clienteNome().toLowerCase().trim() + "%"));
            }

            if (StringUtils.hasText(filtro.carroPlaca())) {
                Join<Aluguel, Carro> carroJoin = root.join("carro", JoinType.INNER);
                predicates.add(cb.like(cb.lower(carroJoin.get("placa")), "%" + filtro.carroPlaca().toLowerCase().trim() + "%"));
            }

            if (filtro.dataAluguelInicio() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("dataAluguel"), filtro.dataAluguelInicio()));
            }

            if (filtro.dataAluguelFim() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("dataAluguel"), filtro.dataAluguelFim()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}

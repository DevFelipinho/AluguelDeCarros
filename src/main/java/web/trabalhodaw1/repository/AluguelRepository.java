package web.trabalhodaw1.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

import web.trabalhodaw1.common.enums.Status;
import web.trabalhodaw1.model.Aluguel;

@Repository
public interface AluguelRepository extends JpaRepository<Aluguel, Long>, JpaSpecificationExecutor<Aluguel> {

    @Override
    @EntityGraph(attributePaths = {"cliente", "carro"})
    Page<Aluguel> findAll(@Nullable Specification<Aluguel> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"cliente", "carro"})
    Optional<Aluguel> findById(Long id);

    @EntityGraph(attributePaths = {"cliente", "carro"})
    Page<Aluguel> findAllByStatus(Status status, Pageable pageable);

    @EntityGraph(attributePaths = {"cliente", "carro"})
    Optional<Aluguel> findByIdAndStatus(Long id, Status status);

    @EntityGraph(attributePaths = {"cliente", "carro"})
    List<Aluguel> findAllByClienteIdAndStatusOrderByDataAluguelDesc(Long clienteId, Status status);

    @EntityGraph(attributePaths = {"cliente", "carro"})
    List<Aluguel> findAllByCarroIdAndStatusOrderByDataAluguelDesc(Long carroId, Status status);

    boolean existsByCarroIdAndPagoFalseAndStatus(Long carroId, Status status);

}

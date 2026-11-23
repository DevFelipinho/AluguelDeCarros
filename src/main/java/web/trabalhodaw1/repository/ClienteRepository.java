package web.trabalhodaw1.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import web.trabalhodaw1.common.enums.Status;
import web.trabalhodaw1.model.Cliente;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Page<Cliente> findAllByStatus(Status status, Pageable pageable);

    List<Cliente> findAllByStatusOrderByNomeAsc(Status status);

    Optional<Cliente> findByIdAndStatus(Long id, Status status);

    boolean existsByCnhAndStatus(String cnh, Status status);

    boolean existsByCnhAndIdNotAndStatus(String cnh, Long id, Status status);

}

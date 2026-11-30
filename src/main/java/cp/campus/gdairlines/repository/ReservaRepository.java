package cp.campus.gdairlines.repository;

import cp.campus.gdairlines.entity.Reserva;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaRepository extends JpaRepository<Reserva, String> {
    boolean existsByVuelo_Id(long vueloId);

    @EntityGraph(attributePaths = "vuelo")
    List<Reserva> findAllByOrderByCreadaEnDesc();

    @EntityGraph(attributePaths = "vuelo")
    List<Reserva> findAllByUsuario_CorreoOrderByCreadaEnDesc(String correo);
}

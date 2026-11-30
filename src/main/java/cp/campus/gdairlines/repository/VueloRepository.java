package cp.campus.gdairlines.repository;

import cp.campus.gdairlines.entity.Vuelo;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VueloRepository extends JpaRepository<Vuelo, Long> {
    List<Vuelo> findAllByOrderBySalidaAscIdAsc();

    @Query("""
            select v from Vuelo v
            where v.origen = :origen and v.destino = :destino and v.cupos > 0
              and v.salida >= :desde and v.salida < :hasta and v.salida > :ahora
            order by v.salida, v.precio, v.id
            """)
    List<Vuelo> buscar(@Param("origen") String origen, @Param("destino") String destino,
                      @Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta,
                      @Param("ahora") LocalDateTime ahora);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Vuelo v where v.id = :id")
    Optional<Vuelo> bloquear(@Param("id") long id);
}

package cp.campus.gdairlines.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "reservas")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reserva {
    @Id
    @Column(length = 32)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vuelo_id", nullable = false)
    private Vuelo vuelo;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, length = 254)
    private String correo;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precioConfirmado;

    @Column(nullable = false)
    private OffsetDateTime creadaEn;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_correo")
    private Usuario usuario;

    public Reserva(String codigo, Vuelo vuelo, String nombre, String correo,
                   OffsetDateTime creadaEn, Usuario usuario) {
        this.codigo = codigo;
        this.vuelo = vuelo;
        this.nombre = nombre;
        this.correo = correo;
        this.precioConfirmado = vuelo.getPrecio();
        this.creadaEn = creadaEn;
        this.usuario = usuario;
    }
}

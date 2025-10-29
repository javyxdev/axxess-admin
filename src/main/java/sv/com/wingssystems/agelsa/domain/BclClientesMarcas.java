package sv.com.wingssystems.agelsa.domain;

import lombok.Data;
import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Data
@Table(name = "bcl_clientes_marcas")
public class BclClientesMarcas implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CLIENTE_MARCA")
    private Integer idClienteMarca;

    @ManyToOne
    @JoinColumn(name = "ID_CLIENTE", referencedColumnName = "ID_CLIENTE")
    @NotFound(action = NotFoundAction.IGNORE)
    private BclClientes bclClientes;

    @ManyToOne
    @JoinColumn(name = "ID_MARCA", referencedColumnName = "ID_MARCA")
    @NotFound(action = NotFoundAction.IGNORE)
    private FarMarcas FarMarcas;

}

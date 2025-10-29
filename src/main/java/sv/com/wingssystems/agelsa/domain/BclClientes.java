package sv.com.wingssystems.agelsa.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import sv.com.wingssystems.agelsa.utils.Constants;
import sv.com.wingssystems.agelsa.utils.select2.S2Description;
import sv.com.wingssystems.agelsa.utils.select2.S2Id;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "bcl_clientes")
public class BclClientes implements Serializable {

    @Id
    @S2Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CLIENTE")
    private Integer idCliente;

    @Basic
    @S2Description
    @Column(name = "NOMBRE_CLIENTE")
    private String nombreCliente;

    @Basic
    @Column(name = "TELEFONO")
    private String telefono;

    @Column(name = "FECHA_CREACION")
    @JsonFormat(pattern = Constants.DATE_TIME_FORMAT)
    @CreatedDate
    private LocalDateTime fechaCreacion;

    @Column(name = "FECHA_MOD")
    @JsonFormat(pattern = Constants.DATE_TIME_FORMAT)
    @LastModifiedDate
    private LocalDateTime fechaMod;

    @Basic
    @Column(name = "ID_USUARIO_MOD")
    private String idUsuarioMod;

    @ManyToOne
    @JoinColumn(name = "ID_USUARIO_CREACION", referencedColumnName = "ID_USUARIO")
    @NotFound(action = NotFoundAction.IGNORE)
    private FarUsuarios farUsuarioCreacion;

    @ManyToOne
    @JoinColumn(name = "ID_UBICACION", referencedColumnName = "ID_UBICACION")
    @NotFound(action = NotFoundAction.IGNORE)
    private BclUbicaciones bclUbicaciones;

    public class DTO extends BclClientes{

    }

}

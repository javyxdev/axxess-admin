package sv.com.wingssystems.agelsa.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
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
@Table(name = "bcl_ubicaciones")
public class BclUbicaciones implements Serializable {

    @Id
    @S2Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_UBICACION")
    private Integer idUbicacion;

    @Basic
    @S2Description
    @Column(name = "NOMBRE_UBICACION")
    private String nombreUbicacion;

    @Basic
    @Column(name = "ACTIVO")
    private String activo;

    @Column(name = "FECHA_CREACION")
    @JsonFormat(pattern = Constants.DATE_TIME_FORMAT)
    @CreatedDate
    private LocalDateTime fechaCreacion;

    @Column(name = "FECHA_MOD")
    @JsonFormat(pattern = Constants.DATE_TIME_FORMAT)
    @LastModifiedDate
    private LocalDateTime fechaMod;

    @Basic
    @Column(name = "ID_USUARIO_CREACION")
    private String idUsuarioCreacion;

    @Basic
    @Column(name = "ID_USUARIO_MOD")
    private String idUsuarioMod;

    public class DTO extends BclUbicaciones{

    }

}

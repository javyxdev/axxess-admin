package sv.com.wingssystems.agelsa.domain;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;

@Data
@Entity
@Table(name = "far_usuarios")
public class FarUsuarios implements Serializable {

    @Id
    @Column(name = "ID_USUARIO")
    private String idUsuario;

    @Basic
    @Column(name = "NOMBRE_USUARIO")
    private String nombre;

    @Basic
    @Column(name = "CONTRASENA")
    private String contrasena;

    @Basic
    @Column(name = "EMAIL")
    private String email;

    @Basic
    @Column(name = "ACTIVO")
    private String activo;

    //@Basic
    //@Column(name = "ID_EMPRESA")
    //private Integer idEmpresa;

    @Basic
    @Column(name = "ID_SUCURSAL")
    private Integer idSucursal;

}

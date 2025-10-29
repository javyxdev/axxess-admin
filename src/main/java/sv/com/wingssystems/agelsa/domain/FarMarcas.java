package  sv.com.wingssystems.agelsa.domain;

import lombok.Data;
import sv.com.wingssystems.agelsa.utils.select2.S2Description;
import sv.com.wingssystems.agelsa.utils.select2.S2Id;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Data
@Table(name = "far_marcas")
public class FarMarcas implements Serializable {

    @Id
    @S2Id
    @Column(name = "ID_MARCA")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idMarca;

    @Basic
    @S2Description
    @Column(name = "NOMBRE_MARCA")
    private String nombreMarca;

    @Basic
    @Column(name = "ACTIVO")
    private String activo;

    /**
     * Only for SonarLint Issue
     */
    public class DTO extends FarMarcas {

    }
}

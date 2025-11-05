package pe.gob.serfor.mcsniffs.entity;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


@Getter
@Setter
public class ListaTrozaEntity extends AuditoriaEntity implements Serializable {
    private Integer idListaTroza;
    private String codigoListaTroza;
    private String titular;
    private Integer idPlanManejo;
    private Integer idNumeroListaTrozaDesktop;
    private Integer idTala;
    private String codigo;
    private String numResolucion;
    private String guiaTranspForestal;
    private String guiaEmision;
    private Integer idGuiaTransForestal;
    private String estado;
    private Integer idSincronizacion;
    private Integer idOrdProduccion;
    private String especie;
    private String dimensiones;
    private BigDecimal volumen;
    private String codigoArbol;
    private Date fechaTrozado;
    private String nombreComun;
    private String nombreCientifico;

    private BigDecimal diametroMayor;
    private BigDecimal diametroMenor;
}

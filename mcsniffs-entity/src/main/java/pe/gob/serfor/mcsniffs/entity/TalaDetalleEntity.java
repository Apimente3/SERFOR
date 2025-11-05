package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class TalaDetalleEntity extends AuditoriaEntity implements Serializable {

    private Integer idTalaDetalle;
    private Integer idTalaDetalleDesktop;
    private Integer idTalaDetalleCab;
    private String tipoTalaDetalle;
    private Integer idTala;
    private Integer idTalaDesktop;
    private Double diametroMa;
    private Double diametroMe;
    private Double longitud;
    private Double volumen;
    private String observaciones;
    private Integer nivelTrozado;
    private Integer idOrdenProduccion;
    private String estadoTalaDetalle;
    private Integer idSincronizacion;
    private Integer idListaTroza;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaTala;
    private String codigoTroza;
    private String codigoTrozaDespacho;
}

package pe.gob.serfor.mcsniffs.entity.Dto.Tala;

import java.io.Serializable;
import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

@Data
public class TalaDetalleDto extends AuditoriaEntity implements Serializable {
    private Integer idTalaDet;
    private Integer idTalaDetCab;
    private BigDecimal diametroMa;
    private BigDecimal diametroMe;
    private BigDecimal longitud;
    private BigDecimal volumen;
    private String tipoTalaDeta;
    private Integer idTala;
    private String observaciones;   
    private Integer nivelTrozado;
    private String estadoTalaDet; 
    private String fechaDespacho; 
    private String numeroGTF; 
    private String ordenProduccion; 
    private String procedenciaApp; 
    private Integer  idTalaMovil;
    private Integer idTalaDetCabMovil;
    private Integer idTalaDetMovil;
    //Datos de CensoForestal
    private String nombreComun;
    private String nombreCientifico;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaTala;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaTrozado;
    private String codigoArbol;
    private String tipoProducto;
    private String cantidad;
    private String presentacion;
    private String unidadMedida;

    //private Integer idTrozaDespacho;
    private String codigoListTrozaDespacho;

    private Integer idPlanManejo;
    //
    private Integer idCensoForestal;
    private Integer idCensoForestalDetalle;
    private Integer idListaTroza;
    private Boolean disponible;

    private String codigoTroza;
}

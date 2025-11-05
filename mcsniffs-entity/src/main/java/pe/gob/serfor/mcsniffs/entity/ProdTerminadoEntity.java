package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProdTerminadoEntity  extends AuditoriaEntity implements Serializable {
    private	Integer idProdTerminado;
    private	Integer idProdTerminadoDesktop;
    private	Integer idOrdProduccion;
    private	Integer trozas;
    private	BigDecimal volumen;
    private	Integer cantidad;
    private	BigDecimal volumentransformado;
    private	Integer tipoProducto;
    private	BigDecimal espesor;
    private	BigDecimal ancho;
    private	BigDecimal longitud;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private	Date fechaProdTerminado;
    private Integer idListaProductoTerminado;
    private Integer idSincronizacion;
    private String especie;
    private BigDecimal diametroMayor;
    private BigDecimal diametroMenor;
    private String unidadMedida;
    private Integer idEspecie;
    private Integer idCensoForestalDetalle;
    private String nombreComun;
    private String nombreCientifico;
    private String nombreTipoProducto;
}

package pe.gob.serfor.mcsniffs.dto.integracion;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
public class LothOperacionDetalleResponse {

    private Integer lothOperacionDetalleId;
    private Integer empresaId;
    private Integer operacionDetalleId;
    private Integer parentId;
    private Integer operacionId;
    private String procesoTipo;
    private String operacionTipo;
    private String especieCodigo;
    private Integer arbolesCantidad;
    private String productoCodigo;
    private Integer arbolId;
    private Integer secuencia;
    private String trozaId;
    private String numRef;
    private String codigoDespacho;
    private BigDecimal diametroMayor;
    private BigDecimal diametroMenor;
    private BigDecimal largo;
    private BigDecimal ancho;
    private BigDecimal espesor;
    private String embalajeId;
    private BigDecimal cantidad;
    private BigDecimal cantidadSalida;
    private String uMedida;
    private BigDecimal volumen;
    private BigDecimal entrada;
    private BigDecimal salida;
    private String numeroGTF;
    private String uniqueId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaCreado;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaModificado;
    private String estado;
    private Integer serverOperacionDetalleId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date procesoFechaIni;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date procesoFechaFin;
    private String notes;
    private Integer tieneRamas;
    private Integer createdBy;
    private Integer modifyBy;

    private Integer idCientifico;
    private Integer idComun;
    private String nombreComun;
    private String nombreCientifico;
    private String nombreProducto;
}

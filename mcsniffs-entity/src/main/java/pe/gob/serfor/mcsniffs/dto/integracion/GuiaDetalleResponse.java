package pe.gob.serfor.mcsniffs.dto.integracion;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
public class GuiaDetalleResponse {
    private Integer guiaDetalleId;
    private Integer guiaId;
    private Integer secuencia;
    private String sourceLotNumber;
    private String procedencia;
    private String especieCodigo;
    private String especieComun;
    private String especieCientifico;
    private String productoCodigo;
    private String embalajeId;
    private BigDecimal cantidad;
    private String uMedida;
    private BigDecimal total;
    private BigDecimal factorAserradoRollizo;
    private String listaNumero;
    private String codificacion;
    private Integer operacionDetalleId;
    private BigDecimal diametroMayor;
    private BigDecimal diametroMenor;
    private BigDecimal largo;
    private Integer parentGuiaDetalleId;
    private Integer produccionLoteId;
    private String estado;
    private Integer currentWorkFlowId;
    private String dJGtfNumero;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date dJGtfEmisionFecha;
    private BigDecimal especiePrecio;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date createdDate;
    private Integer createdBy;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date modifyDate;
    private Integer modifyBy;
    private Integer planId;
    private Integer isPietablar;

    private Integer resolucionId;
    private Integer idCientifico;
    private Integer idComun;

    private Integer idPlanOrigen;
    private Integer IdResolucionOrigen;
    private Integer idProducto;
    private String nombreProducto;

}

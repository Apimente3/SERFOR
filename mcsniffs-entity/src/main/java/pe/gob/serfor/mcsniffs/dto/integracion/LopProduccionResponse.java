package pe.gob.serfor.mcsniffs.dto.integracion;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class LopProduccionResponse {

    private Integer produccionId;
    private Integer establecimientoId;
    private Integer procesoTipoId;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date procesoFechaInicio;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date procesoFechaFin;
    private String loteNumero;
    private String loteDescripcion;
    private String especieCodigo;
    private BigDecimal ingresoNumeroPiezas;
    private BigDecimal ingresoVolumen;
    private BigDecimal produccionNumeroPiezas;
    private BigDecimal produccionVolumen;
    private String estado;
    private Integer currentWorkFlowId;
    private Integer inactive;
    private Integer createdBy;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date createdDate;
    private Integer modifyBy;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date modifyDate;
    private String especieComun;
    private String especieCientifico;
    private Integer planId;
    private Integer loteId;
    private Integer produccionTipoId;
    private Integer isFinalizado;
    private Integer resolucionId;
    private Integer planIdOrigen;
    private Integer idResolucionOrigen;

    private Integer idCientifico;
    private Integer idComun;

    private List<LopProduccionDetalleResponse> listDetalleProduccion;
}

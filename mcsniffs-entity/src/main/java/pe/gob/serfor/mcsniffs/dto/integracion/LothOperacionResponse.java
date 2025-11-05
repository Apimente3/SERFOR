package pe.gob.serfor.mcsniffs.dto.integracion;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class LothOperacionResponse {

    private Integer lothOperacionId;
    private Integer empresaId;
    private Integer fmPoaId;
    private Integer operacionId;
    private String procesoTipo;
    private String operacionTipo;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date operacionFecha;
    private String documentoTipoId;
    private String documentoNumero;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date documentoFecha;
    private String rucEmisorGtf;
    private String observaciones;
    private String estado;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaCreado;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaModificado;
    private String uniqueId;
    private String gtfNumero;
    private String libroTipoId;
    private BigDecimal cantidad;
    private BigDecimal volumen;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date createdDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date modifyDate;
    private Integer createdBy;
    private Integer modifyBy;

    private Integer idPlanOrigen;

    private List<LothOperacionDetalleResponse> listDetalle;
}

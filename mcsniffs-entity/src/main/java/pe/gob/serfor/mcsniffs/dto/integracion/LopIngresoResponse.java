package pe.gob.serfor.mcsniffs.dto.integracion;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.sql.Date;

@Getter
@Setter
public class LopIngresoResponse {
    private Integer ingresoId;
    private Integer establecimientoId;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fecha;
    private Integer guiaId;
    private Integer guiaDetalleId;
    private String codigoPlanta;
    private Integer cantidad;
    private BigDecimal volumen;
    private String estadoIngreso;
    private Integer currentWorkFlowId;
    private Integer inactive;
    private Integer createdBy;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date createdDate;
    private Integer modifyBy;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date modifyDate;
    private Integer parentIngresoId;
    private BigDecimal diametroMenor;
    private BigDecimal diametroMayor;
    private BigDecimal largo;
    private Integer userConsumo;
    private Integer userRetrozado;
    private String observacion;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaConsumo;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaRetrozado;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaTransformacion;
    private Integer userTransformacion;
    private String observacionRetrozado;
    private Integer idProveedor;
    private Integer produccionId;
    private Integer loteId;
    private String observacionIngreso;
    private Integer despachoGuiaDetalleId;
}

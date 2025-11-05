package pe.gob.serfor.mcsniffs.dto.integracion;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
public class LopProduccionDetalleResponse {

    private Integer produccionDetalleId;
    private Integer parentProduccionDetalleId;
    private Integer produccionId;
    private Integer correlativo;
    private Date produccionFecha;
    private String materialTipoId;
    private String produccionOrdenNumero;
    private Integer ingresoId;
    private String productoId;
    private String descripcion;
    private BigDecimal numeroPiezas;
    private BigDecimal volumen;
    private Integer currentWorkFlowId;
    private String inactive;
    private Integer createdBy;
    private Date createdDate;
    private Integer modifyBy;
    private Date modifyDate;
    private BigDecimal ancho;
    private BigDecimal espesor;
    private BigDecimal largo;
    private String listaPaquete;
    private String unidadMedidaId;
    private String embalajeId;
    private Integer isDespachado;
    private Integer guiaDetalleId;
    private Date reprocesoFecha;
    private String estado;
    private Integer isPieTablar;
    private Integer isSaldo;
    private Integer grupoProduccionDetalleId;
    private Date fechaAgrupado;
    private String observacion;
    private String observacionReproceso;
    private String observacionAgrupado;
    private Date fechaConsumointerno;
    private Integer isProporcional;
    private Integer itemProporcional;
    private BigDecimal porcentajeSubTotal;
    private String constancia;
    private String motivo;
    private Integer nuIdProducto;
}

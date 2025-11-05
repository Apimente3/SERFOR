package pe.gob.serfor.mcsniffs.entity.Dto.Sincronizacion;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.io.Serializable;
import java.util.Date;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GuiaTransporteForestalDto implements Serializable {
    private Integer idOrdenDesktop;
    private String nroGuiaTransporte;
    private String nroResolucion;
    private String nroTalonario;
    private String autoridadRegional;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss", timezone = "America/Lima")
    private Date fechaExpedicion;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss", timezone = "America/Lima")
    private Date fechaVencimiento;

    private String codigoOrigenRecurso;
    private String origenRecursoOtros;
    private String tituloHabilitante;
    private String ruc;
    private String razonSocial;
    private String repLegal;
    private String codigoTipoPlan;
    private String ubigeoRecurso;
    private String tipoComprobante;
    private String numeroComprobante;
    private String numeroGuiaRemision;
    private String tipoTransporte;
    private String tipoVehiculo;
    private String placa;
    private String licencia;
    private String guiaTransOrigen;
    private String observacion;
    private Integer emitido;
    private Integer idSincronizacion;
    private Integer idGuiaTransporteForestal;
    private Integer idGuiaTransporteForestalDesktop;

    private Integer pagoRegistrado;
    private Double totalDescuento;
    private Double montoTotal;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss", timezone = "America/Lima")
    private Date fechaComprobante;

    private String comentario;
    private String nombreArchivoOriginal;
    private String nombreArchivoGenerado;
    private String estadoGuia;
    private Integer idGuiaTransporteForestalGlobal;
    private String codigoGuidGTF;
    private Integer idPlanManejo;
    private String estadoPagadoDA;


    private String estado;
    private Integer idUsuarioRegistro;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss", timezone = "America/Lima")
    private Date fechaRegistro;

    private Integer idUsuarioModificacion;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss", timezone = "America/Lima")
    private Date fechaModificacion;
    
    private Integer idUsuarioElimina;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss", timezone = "America/Lima")
    private Date fechaElimina;
}

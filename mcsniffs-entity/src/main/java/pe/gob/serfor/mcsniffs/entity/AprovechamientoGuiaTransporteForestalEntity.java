package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AprovechamientoGuiaTransporteForestalEntity  extends AuditoriaEntity implements Serializable {
    private Integer idGuiaTransporteForestal;
    private String nroGuiaTransporte;
    private String nroResolucion;
    private String nroTalonario;
    private String autoridadRegional;
    private Date fechaExpedicion;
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
    private Integer pagoRegistrado;
    private Double totalDescuento;
    private Double montoTotal;
    private Date fechaComprobante;
    private String comentario;
    private String nombreArchivoOriginal;
    private String nombreArchivoGenerado;
    private String estadoGuia;
    private Integer idGuiaTransporteForestalGlobal;
    private String codigoGuidGTF;
    private Integer idPlanManejo;
    private String estadoPagoDA;
    
}

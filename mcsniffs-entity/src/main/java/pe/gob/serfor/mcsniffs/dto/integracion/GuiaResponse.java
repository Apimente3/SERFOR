package pe.gob.serfor.mcsniffs.dto.integracion;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class GuiaResponse {
    private Integer guiaId;
    private Integer empresaId;
    private String registroNumero;
    private Integer documentoTipoId;
    private String emisorRuc;
    private String numero;
    private String aRFFSCode;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaExpedicion;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaVencimiento;
    private Integer planId;
    private String recursoOrigenTipo;
    private String recursoNumero;
    private String zafra;
    private Integer poa;
    private String titularRuc;
    private Integer titularEstablecimientoId;
    private Integer resolucionId;
    private String resolucionNumero;
    private String planManejoTipo;
    private String recursoUbigeo;
    private String propietarioNombre;
    private String propietarioRuc;
    private String propietarioDni;
    private String propietarioDireccion;
    private String propietarioUbigeo;
    private String comprobanteTipo;
    private String comprobanteNumero;
    private Integer destinatarioEstablecimientoId;
    private String destinatarioNombre;
    private String destinatarioRuc;
    private String destinatarioDni;
    private String destinatarioDireccion;
    private String destinatarioUbigeo;
    private String guiaRemisionNumero;
    private String transporteTipo;
    private String vehiculoTipo;
    private String placaNumero;
    private Integer transportistaId;
    private String transportistaDni;
    private String transportistaNombre;
    private String transportistaLicenciaNumero;
    private String listaTrozaNumero;
    private String listaTrozaOrigen;
    private Integer parentGuiaId;
    private String gtfOrigenNumero;
    private BigDecimal volumen;
    private String observaciones;
    private String localKey;
    private String estado;
    private String reEmisionMotivoId;
    private Integer currentWorkFlowId;
    private Integer operacionTipoId;
    private Integer inactivo;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date createdDate;
    private Integer createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date modifyDate;
    private Integer modifyBy;
    private Integer primerPCId;
    private Integer soloConstancia;
    private String placaRemolque;
    private Integer nuEstadoQa;
    private String txObservacionQa;
    private String titularEstablecimientoAutorizacion;

    private Integer idPlanOrigen;
    private Integer IdResolucionOrigen;

    private Integer emisorIdPersona;//NU_EMISOR_ID_PERSONA
    private Integer emisorIdTipoDocumento;//NU_EMISOR_ID_TIPODOCUMENTO
    private Integer emisorIdTipoPersona;//NU_EMISOR_ID_TIPOPERSONA
    private String emisorNombres;//TX_EMISOR_NOMBRES
    private String emisorApellidoPaterno;//TX_EMISOR_APELLIDO_PATERNO
    private String emisorApellidoMaterno;//TX_EMISOR_APELLIDO_MATERNO
    private String emisorUbigeo;//TX_EMISOR_UBIGEO
    private String emisorDireccion;//TX_EMISOR_DIRECCION
    private Integer titularIdPersona;//NU_TITULAR_ID_PERSONA
    private Integer titularIdTipoDocumento;//NU_TITULAR_ID_TIPODOCUMENTO
    private Integer titularIdTipoPersona;//NU_TITULAR_ID_TIPOPERSONA
    private String titularNombres;//TX_TITULAR_NOMBRES
    private String titularApellidoPaterno;//TX_TITULAR_APELLIDO_PATERNO
    private String titularApellidoMaterno;//TX_TITULAR_APELLIDO_MATERNO
    private String titularUbigeo;//TX_TITULAR_UBIGEO
    private String titularDireccion;//TX_TITULAR_DIRECCION
    private Integer propietarioIdPersona;//NU_PROPIETARIO_ID_PERSONA
    private Integer propietarioIdTipoDocumento;//NU_PROPIETARIO_ID_TIPODOCUMENTO
    private Integer propietarioIdTipoPersona;//NU_PROPIETARIO_ID_TIPOPERSONA
    private String propietarioApellidoPaterno;//TX_PROPIETARIO_APELLIDO_PATERNO
    private String propietarioApellidoMaterno;//TX_PROPIETARIO_APELLIDO_MATERNO
    private Integer destinatarioIdTipoDocumento;//NU_DESTINATARIO_ID_TIPODOCUMENTO
    private Integer destinatarioIdTipoPersona;//NU_DESTINATARIO_ID_TIPOPERSONA
    private String destinatarioApellidoPaterno;//TX_DESTINATARIO_APELLIDO_PATERNO
    private String destinatarioApellidoMaterno;//TX_DESTINATARIO_APELLIDO_MATERNO

    private List<GuiaDetalleResponse> guiaDetalleResponseList;
}

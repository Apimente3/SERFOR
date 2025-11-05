package pe.gob.serfor.mcsniffs.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
@Data
public class PlanManejoEntity extends AuditoriaEntity implements Serializable {
    private Integer idPlanManejo;
    //private Integer idContrato;
    private String descripcion;
    private Integer idSolicitud;
    private Integer idTipoProceso;
    private Integer idTipoPlan;
    private short idTipoEscala;
    private Integer perEmpadronada;
    private Integer perTrabajan;
    private String aspectoComplementario;
    private String codigoParametro;
    private Integer idPlanManejoPadre;
    private Integer nroParcela;
    private Integer nroAnio;
    private SolicitudEntity solicitud;
    private TipoProcesoEntity tipoProceso;
    private TipoPlanEntity tipoPlan;
    private TipoEscalaEntity tipoEscala;
    private List<PlanManejoContratoEntity> listaPlanManejoContrato;
    private String descripcionContrato;
    private String codigoEstado;
    private String descripcionEstado;
    private String codEstado;
    //private Integer idPermisoForestal;
    private String codigoUnico;
    private String fecha;
    private String nombreTitular;
    private String docIdentidadTitular;
    private InformacionGeneralPlanificacionBosqueEntity infoGeneral;
    private String tipoPlanDesripcion;
    private Integer idLibroOperacionesPlanManejo;
    private Integer idLibroOperaciones;
    private String codigoTipoPlan;
    private Boolean remitido;
    private Integer vigencia;
    private String modalidad;
    private String modalidadTexto;
    private Integer idSolicitante;
    private String codigoEstadoPermiso;
    private String contratoConcesion;
    private Integer numPGMF;
    private String tipoClasePlan;
    private String descTipoClasePlan;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaPresentacion;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaRecepcion;
    private String codigoTramite;
    private Integer correlativo;
    private Integer idTituloHabilitante;
    private List<PGMFArchivoEntity> archivos;
    private String lugar;
    private String nombre;
    private String nroResolucion;
    private String nroInformeTecnico;
    private String fechaResolucion;

    private String txCabeceraPdf;
    private String txPiePaginaPf;

    //Del Regente
    private Number idRegenteForestal;
    private String numeroDocumentoRegente;
    private String nombreRegenteForestal;
    private String emailregente;
    private String numeroInscripcionRegistroRegente;
    private String contratoSuscritoTitularTituloHabilitante;
    private String certificadoHabilitacionRegente;
    private String domicilioLegalRegente;

    public PlanManejoEntity() {
    	this.infoGeneral = new InformacionGeneralPlanificacionBosqueEntity();
    }
}
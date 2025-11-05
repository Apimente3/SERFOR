package pe.gob.serfor.mcsniffs.dto.integracion;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Getter
@Setter
public class PlanManejoResponse {

    private int idPlanManejo; //@ID_PLAN_MANEJO INT,
    private String correlativoPmAprobado; //@NUMERO_PMF INT,
    private int idTituloHabilitante; //@ID_TITULOHABILITANTE INT,
    private String nuTituloHabilitante; //@NUMERO_TITULOHABILITANTE VARCHAR(40),
    private int idPlanManejoPadre; //@ID_PARENT_PLAN_MANEJO INT,
    private String nuDocumento; //@NUMERO_RESOLUCION VARCHAR(100),
    private String nPoa; //@NPOA INT ,
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaResolucion; //@FECHA_RESOLUCION DATETIME,
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaInicio; // DATETIME ,
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaFin; //@FECHA_FIN DATETIME ,
    private String codigoTipoTh; //@CODIGO_RECURSO CHAR(1) = NULL ,
    private String codSta; //@codsta VARCHAR(9) = NULL,
    private String servicio; //@SERVICIO INT ,
    private String numeroRegistro; //@NUMERO_REGISTRO VARCHAR(4)= NULL ,
    private int zafra; //@ZAFRA VARCHAR(4) ,
    private String parcelaCorta; //@PARCELA_CORTA VARCHAR(10) ,
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaPresentacion; //@FECHA_PRESENTACION DATETIME ,
    private Double area; //@AREA NUMERIC(11,3),
    private String montoAnual; //@MONTO_ANUAL NUMERIC(11,2) ,
    private String estado; //@ESTADO CHAR(1),
    private String ok; //OK CHAR(1),
    private String codigoOfiTra; //@CODIGO_OFITRA VARCHAR(3) = NULL,
    private String codigoOfiCrea; //CODIGO_OFICREAVARCHAR(3),
    private String codigoOfiModi; //@CODIGO_OFIMODI VARCHAR(3),
    private Integer idUsuarioRegistro; //@CODIGO_USUARIO_CREA VARCHAR(20),
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaCrea; //@FECHA_CREA DATETIME,
    private String idUsuarioModificacion;  //@CODIGO_USUARIO_MODIFICA VARCHAR(20) ,
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaModificacion; //@FECHA_MODIFICA DATETIME ,
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fecRec; //@fecrec DATETIME = NULL ,
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fecVal; //@fecval DATETIME = NULL ,
    private int idTipoPlan; //@ID_TIPO_PLAN VARCHAR(2),
    private int bdOrigen; //@BD_ORIGEN INT,
    private String tablaOrigen; //@TABLA_ORIGEN VARCHAR(50),
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaCarga; //@FECHA_CARGA DATETIME,
    private String idEmpresa; //@ID_EMPRESA INT
    private List<EspecieResponse> listEspecie;
    private List<RegenteResponse> listRegente;
    private List<ResolucionResponse> listResolucion;


}

package pe.gob.serfor.mcsniffs.dto.integracion;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;


@Getter
@Setter
@ToString(callSuper = true)
public class TituloHabilitanteResponse {

    private int idTituloHabilitante;
    private String numeroTituloHabilitante;
    private String idEmpresaForestal; // --@ID_EMPRESA_FORESTAL INT,--OBTENER AL MOMENTO DEL INSERT
    private String numeroDocumento; //--@NUMERO_RUC VARCHAR(11),
    private String codigoCuenca; //--CODIGO_CUENCA VARCHAR(3),--[codcuen],
    private String codActividad; // --@CODIGO_ACTIVIDAD VARCHAR(2),--[codactiv],
    private String codigoModalidad ; //--@CODIGO_PROPIEDAD CHAR(1),--[codprop],
    private String codigoDistrito; //--@CODIGO_DISTRITO CHAR(2),--[coddist],
    private String codigoProvincia; //--@CODIGO_PROVINCIA CHAR(2),--[codprov],
    private String codigoDepartamento; // --@CODIGO_DEPARTAMENTO CHAR(2),--[coddpto],
    private String codigoArffs; // --@CODIGO_ARFFS VARCHAR(3),--[codatffs],
    private String codSede; // --@CODIGO_SEDE VARCHAR(3),--[codsede],
    private String codPcon; // --@CODIGO_PCON VARCHAR(3) = NULL,--[codpcon],
    private String codigoRecurso; //--@CODIGO_RECURSO CHAR(1),--[codrecurso],
    private String codigoOficinaAsignada; // --@CODIGO_OFICINA_ASIGNADA VARCHAR(3) = NULL,--[codofiasi],
    private String codigoOficinaEmite; // --@CODIGO_OFICINA_EMITE VARCHAR(3)=NULL,--[codofiemi],
    private int area; // --@AREA --NUMERIC(11,3),--[area],
    private String nuDocumentoRep; // --@NUMERO_DOCUMENTO_REPRESENTANTE VARCHAR(9) = NULL,--[numdocrep],
    private String representanteLegal; // --@REPRESENTANTE_LEGAL VARCHAR(150) = NULL,--[replegal],
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaInicioVigencia; // --@FECHA_INICIO_VIGENCIA DATETIME,--[fecinivig],
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaFinVigencia; // --@FECHA_FIN_VIGENCIA DATETIME,--[fecfinvig],
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fecFirmaContrato; // --@FECHA_FIRMA DATETIME,--[fecfir],
    private String codigoContratoAnterior; //--@CODIGO_CONTRATO_ANTERIOR VARCHAR(40)=NULL,--[codcontant],
    private String numeroOri; //--@NUMERO_ORI VARCHAR(25) = NULL,--[numerori],
    private String numeroOrg; //--@nuemrorg VARCHAR(25) = NULL,--[nuemrorg],
    private String numeroRors; //--@numerors VARCHAR(25) = NULL,--[numerors],
    private String motivoSuspension; //  --@MOTIVO_SUSPENSION VARCHAR(50) = NULL,--[motivosus],
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaPgmf; // --@FECHA_PGMF DATETIME =NULL,--[fechapgm],
    private String montoOfertado; // --@MONTO_OFERTADO NUMERIC(18,2),--[montoof],
    private String nota; // --@NOTA VARCHAR(200),--[nota],
    private String estado; // --@ESTADO CHAR(1),--[estado],
    private String ok; // --@OK CHAR(1) = NULL,--[ok],
    private String codigoOficinaTramite; // --@CODIGO_OFICINA_TRAMITE VARCHAR(3) = NULL,--[codofitra],
    private String codigoOficinaCrea; // --@CODIGO_OFICINA_CREA VARCHAR(3) = NULL,--[codoficre],
    private String codigoOficinaModifica; // --@CODIGO_OFICINA_MODIFICA VARCHAR(3) = NULL,--[codofimod],
    private String codigoUsuarioCrea; // --@CODIGO_USUARIO_CREA VARCHAR(20) = NULL,--[codusucrea],
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date feccre; // --@feccre DATETIME = NULL,--[feccre] = NULL,
    private String codUsuMod; // --@codusumod VARCHAR(20) = NULL,--[codusumod],
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fecmod; // --@fecmod DATETIME = NULL,--[fecmod],
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fecrec; // --@fecrec DATETIME =NULL,--[fecrec],
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fecVal; // --@fecval DATETIME = NULL,--[fecval],
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fecActual; // --@FECHA_ACTUAL DATETIME = GETDATE(),--[timestamp_column],
    private int bdOrigen; // --@BD_ORIGEN INT,--[bdOrigen],
    private String tablaOrigen; // --@TABLA_ORIGEN VARCHAR(50),--[tablaOrigen],
    private int idTablaOrigen; // --@ID_TABLA_ORIGEN INT,--[idTablaOrigen],
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaCarga; // --@FECHA_CARGA DATETIME,--[fechaCarga],
    private String distritos; // --@DISTRITOS VARCHAR(100) = NULL,--[distritos],
    private int idEmpresa; // --@ID_EMPRESA INT,--[EmpresaId],
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaRegistro; // --@FECHA_CREACION DATETIME,--[CreatedDate],
    private int idUsuarioRegistro; // --@USUARIO_CREACION INT,--[CreatedBy],
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaModificacion; // --@FECHA_MODIFICACION DATETIME,--[ModifyDate],
    private int idUsuarioModificacion; // --@USUARIO_MODIFICACION INT,--[ModifyBy],
    private String codigoEstadoTh; // --@FUJO_ACTUAL INT,--[CurrentWorkFlowId],
    private int estadoQa; // -- @ESTADO_QA INT,--[QAId]
    private int planConsolidado; // --@PLAN_CONSOLIDADO INT,--[PlanConsolidado],
    private String nuRegLoth; // --@NUMERO_REGISTRO_LOTH VARCHAR(50) = NULL--[NumeroRegistroLoth]*/






}

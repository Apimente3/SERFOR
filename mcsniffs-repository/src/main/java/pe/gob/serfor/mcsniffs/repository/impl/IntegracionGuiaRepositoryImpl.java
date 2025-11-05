package pe.gob.serfor.mcsniffs.repository.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.dto.integracion.GuiaDetalleResponse;
import pe.gob.serfor.mcsniffs.dto.integracion.GuiaResponse;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.IntegracionGuiaRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;

@Repository
public class IntegracionGuiaRepositoryImpl extends JdbcDaoSupport implements IntegracionGuiaRepository {

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(IntegracionGuiaRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;
    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

    @Override
    public ResultClassEntity registrarGuia(GuiaResponse param) throws Exception {

        Integer spResult,spResultDetalle;
        String spCodRespuesta="", spCodRespuestaDetalle="", spMensRespuesta="", spMensRespuestaDetalle="" , idCab="", idDet="";
        ResultClassEntity response= new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("Integracion.PA_GUIA_REGISTRAR");

            processStored.registerStoredProcedureParameter("NU_ID_DEPENDENCIA",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_REGISTRO_NUMERO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_DOCUMENTO_TIPO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_RUC_EMISOR",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_NUMERO_GUIA",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_ARFFS_CODIGO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_EXPEDICION", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_VENCIMIENTO",Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_PLAN_MANEJO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_TIPO_RECURSO_ORIGEN",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_RECURSO_NUMERO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_ZAFRA",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_NUMERO_PO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_RUC_TITULAR",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_TITULAR_ESTABLECIMIENTO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_RESOLUCION",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_RESOLUCION_NUMERO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_TIPO_PLANMANEJO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_UBIGEO_RECURSO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_PROPIETARIO_NOMBRE",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_PROPIETARIO_RUC",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_PROPIETARIO_DNI",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_PROPIETARIO_DIRECCION",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_PROPIETARIO_UBIGEO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_TIPO_COMPROBANTE",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_COMPROBANTE_NUMERO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_DESTINATARIO_ESTABLECIMIENTO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_DESTINATARIO_NOMBRE",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_DESTINATARIO_RUC",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_DESTINATARIO_DNI",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_DESTINATARIO_DIRECCION",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_DESTINATARIO_UBIGEO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_GUIAREMISION_NUMERO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_TIPO_TRANSPORTE",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_TIPO_VEHICULO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_NUMERO_PLACA",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_TRANSPORTISTA",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_TRANSPORTISTA_DNI",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_TRANSPORTISTA_NOMBRE",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_TRANSPORTISTA_LICENCIA_NUMERO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_LISTA_TROZAS_NUMERO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_LISTA_TROZAS_ORIGEN",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_PARENT_GUIA",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_GTF_ORIGEN_NUMERO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_VOLUMEN", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_OBSERVACIONES",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_LOCAL_KEY",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_ESTADO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_REEMISION_MOTIVO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_FLUJO_ACTUAL",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_OPERACION_TIPO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_INACTIVO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_REGISTRO",Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_REGISTRO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_MODIFICACION",Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_MODIFICACION",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("ID_PRIMER_PC",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_SOLO_CONSTANCIA",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_PLACA_REMOLQUE",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ESTADO_QA",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_OBSERVACION_QA",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_TITULAR_ESTABLECIMIENTO_AUTORIZACION",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_SISTEMA_ORIGEN",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_GUIA_ORIGEN",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_ACTUALIZACION_ORIGEN",Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_PLAN_ORIGEN",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_RESOLUCION_ORIGEN",Integer.class, ParameterMode.IN);

            processStored.registerStoredProcedureParameter("NU_EMISOR_ID_PERSONA",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_EMISOR_ID_TIPODOCUMENTO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_EMISOR_ID_TIPOPERSONA",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_EMISOR_NOMBRES",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_EMISOR_APELLIDO_PATERNO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_EMISOR_APELLIDO_MATERNO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_EMISOR_UBIGEO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_EMISOR_DIRECCION",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_TITULAR_ID_PERSONA",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_TITULAR_ID_TIPODOCUMENTO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_TITULAR_ID_TIPOPERSONA",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_TITULAR_NOMBRES",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_TITULAR_APELLIDO_PATERNO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_TITULAR_APELLIDO_MATERNO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_TITULAR_UBIGEO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_TITULAR_DIRECCION",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_PROPIETARIO_ID_PERSONA",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_PROPIETARIO_ID_TIPODOCUMENTO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_PROPIETARIO_ID_TIPOPERSONA",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_PROPIETARIO_APELLIDO_PATERNO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_PROPIETARIO_APELLIDO_MATERNO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_DESTINATARIO_ID_TIPODOCUMENTO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_DESTINATARIO_ID_TIPOPERSONA",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_DESTINATARIO_APELLIDO_PATERNO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_DESTINATARIO_APELLIDO_MATERNO",String.class, ParameterMode.IN);

            processStored.registerStoredProcedureParameter("NU_ID_GUIA_RESPUESTA",Integer.class, ParameterMode.OUT);
            processStored.registerStoredProcedureParameter("CO_RESPUESTA",String.class, ParameterMode.OUT);
            processStored.registerStoredProcedureParameter("DE_RESPUESTA",String.class, ParameterMode.OUT);

            SpUtil.enableNullParams(processStored);

            processStored.setParameter("NU_ID_DEPENDENCIA",param.getEmpresaId());
            processStored.setParameter("TX_REGISTRO_NUMERO",param.getRegistroNumero());
            processStored.setParameter("NU_ID_DOCUMENTO_TIPO",param.getDocumentoTipoId());
            processStored.setParameter("TX_RUC_EMISOR",param.getEmisorRuc());
            processStored.setParameter("TX_NUMERO_GUIA",param.getNumero());
            processStored.setParameter("TX_ARFFS_CODIGO",param.getARFFSCode());
            processStored.setParameter("FE_FECHA_EXPEDICION",param.getFechaExpedicion());
            processStored.setParameter("FE_FECHA_VENCIMIENTO",param.getFechaVencimiento());
            processStored.setParameter("NU_ID_PLAN_MANEJO",param.getPlanId());
            processStored.setParameter("TX_TIPO_RECURSO_ORIGEN",param.getRecursoOrigenTipo());
            processStored.setParameter("TX_RECURSO_NUMERO",param.getRecursoNumero());
            processStored.setParameter("TX_ZAFRA",param.getZafra());
            processStored.setParameter("NU_NUMERO_PO",param.getPoa());
            processStored.setParameter("TX_RUC_TITULAR",param.getTitularRuc());
            processStored.setParameter("NU_ID_TITULAR_ESTABLECIMIENTO",param.getTitularEstablecimientoId());
            processStored.setParameter("NU_ID_RESOLUCION",param.getResolucionId());
            processStored.setParameter("TX_RESOLUCION_NUMERO",param.getResolucionNumero());
            processStored.setParameter("NU_ID_TIPO_PLANMANEJO",param.getPlanManejoTipo());
            processStored.setParameter("TX_UBIGEO_RECURSO",param.getRecursoUbigeo());
            processStored.setParameter("TX_PROPIETARIO_NOMBRE",param.getPropietarioNombre());
            processStored.setParameter("TX_PROPIETARIO_RUC",param.getPropietarioRuc());
            processStored.setParameter("TX_PROPIETARIO_DNI",param.getPropietarioDni());
            processStored.setParameter("TX_PROPIETARIO_DIRECCION",param.getPropietarioDireccion());
            processStored.setParameter("TX_PROPIETARIO_UBIGEO",param.getPropietarioUbigeo());
            processStored.setParameter("TX_TIPO_COMPROBANTE",param.getComprobanteTipo());
            processStored.setParameter("TX_COMPROBANTE_NUMERO",param.getComprobanteNumero());
            processStored.setParameter("NU_ID_DESTINATARIO_ESTABLECIMIENTO",param.getDestinatarioEstablecimientoId());
            processStored.setParameter("TX_DESTINATARIO_NOMBRE",param.getDestinatarioNombre());
            processStored.setParameter("TX_DESTINATARIO_RUC",param.getDestinatarioRuc());
            processStored.setParameter("TX_DESTINATARIO_DNI",param.getDestinatarioDni());
            processStored.setParameter("TX_DESTINATARIO_DIRECCION",param.getDestinatarioDireccion());
            processStored.setParameter("TX_DESTINATARIO_UBIGEO",param.getDestinatarioUbigeo());
            processStored.setParameter("TX_GUIAREMISION_NUMERO",param.getGuiaRemisionNumero());
            processStored.setParameter("TX_TIPO_TRANSPORTE",param.getTransporteTipo());
            processStored.setParameter("TX_TIPO_VEHICULO",param.getVehiculoTipo());
            processStored.setParameter("TX_NUMERO_PLACA",param.getPlacaNumero());
            processStored.setParameter("NU_ID_TRANSPORTISTA",param.getTransportistaId());
            processStored.setParameter("TX_TRANSPORTISTA_DNI",param.getTransportistaDni());
            processStored.setParameter("TX_TRANSPORTISTA_NOMBRE",param.getTransportistaNombre());
            processStored.setParameter("TX_TRANSPORTISTA_LICENCIA_NUMERO",param.getTransportistaLicenciaNumero());
            processStored.setParameter("TX_LISTA_TROZAS_NUMERO",param.getListaTrozaNumero());
            processStored.setParameter("TX_LISTA_TROZAS_ORIGEN",param.getListaTrozaOrigen());
            processStored.setParameter("NU_ID_PARENT_GUIA",param.getParentGuiaId());
            processStored.setParameter("TX_GTF_ORIGEN_NUMERO",param.getGtfOrigenNumero());
            processStored.setParameter("NU_VOLUMEN",param.getVolumen());
            processStored.setParameter("TX_OBSERVACIONES",param.getObservaciones());
            processStored.setParameter("TX_LOCAL_KEY",param.getLocalKey());
            processStored.setParameter("TX_ESTADO",param.getEstado());
            processStored.setParameter("TX_REEMISION_MOTIVO",param.getReEmisionMotivoId());
            processStored.setParameter("NU_ID_FLUJO_ACTUAL",param.getCurrentWorkFlowId());
            processStored.setParameter("NU_ID_OPERACION_TIPO",param.getOperacionTipoId());
            processStored.setParameter("NU_INACTIVO",param.getInactivo());
            processStored.setParameter("FE_FECHA_REGISTRO",param.getCreatedDate());
            processStored.setParameter("NU_ID_USUARIO_REGISTRO",param.getCreatedBy());
            processStored.setParameter("FE_FECHA_MODIFICACION",param.getModifyDate());
            processStored.setParameter("NU_ID_USUARIO_MODIFICACION",param.getModifyBy());
            processStored.setParameter("ID_PRIMER_PC",param.getPrimerPCId());
            processStored.setParameter("NU_ID_SOLO_CONSTANCIA",param.getSoloConstancia());
            processStored.setParameter("TX_PLACA_REMOLQUE",param.getPlacaRemolque());
            processStored.setParameter("NU_ESTADO_QA",param.getNuEstadoQa());
            processStored.setParameter("TX_OBSERVACION_QA",param.getTxObservacionQa());
            processStored.setParameter("TX_TITULAR_ESTABLECIMIENTO_AUTORIZACION",param.getTitularEstablecimientoAutorizacion());
            processStored.setParameter("NU_ID_SISTEMA_ORIGEN",1);
            processStored.setParameter("NU_ID_GUIA_ORIGEN",param.getGuiaId());
            processStored.setParameter("FE_FECHA_ACTUALIZACION_ORIGEN",null);
            processStored.setParameter("NU_ID_PLAN_ORIGEN",param.getIdPlanOrigen());
            processStored.setParameter("NU_ID_RESOLUCION_ORIGEN",param.getIdResolucionOrigen());

            processStored.setParameter("NU_EMISOR_ID_PERSONA",param.getEmisorIdPersona());
            processStored.setParameter("NU_EMISOR_ID_TIPODOCUMENTO",param.getEmisorIdTipoDocumento());
            processStored.setParameter("NU_EMISOR_ID_TIPOPERSONA",param.getEmisorIdTipoPersona());
            processStored.setParameter("TX_EMISOR_NOMBRES",param.getEmisorNombres());
            processStored.setParameter("TX_EMISOR_APELLIDO_PATERNO",param.getEmisorApellidoPaterno());
            processStored.setParameter("TX_EMISOR_APELLIDO_MATERNO",param.getEmisorApellidoMaterno());
            processStored.setParameter("TX_EMISOR_UBIGEO",param.getEmisorUbigeo());
            processStored.setParameter("TX_EMISOR_DIRECCION",param.getEmisorDireccion());
            processStored.setParameter("NU_TITULAR_ID_PERSONA",param.getTitularIdPersona());
            processStored.setParameter("NU_TITULAR_ID_TIPODOCUMENTO",param.getTitularIdTipoDocumento());
            processStored.setParameter("NU_TITULAR_ID_TIPOPERSONA",param.getTitularIdPersona());
            processStored.setParameter("TX_TITULAR_NOMBRES",param.getTitularNombres());
            processStored.setParameter("TX_TITULAR_APELLIDO_PATERNO",param.getTitularApellidoPaterno());
            processStored.setParameter("TX_TITULAR_APELLIDO_MATERNO",param.getTitularApellidoMaterno());
            processStored.setParameter("TX_TITULAR_UBIGEO",param.getTitularUbigeo());
            processStored.setParameter("TX_TITULAR_DIRECCION",param.getTitularDireccion());
            processStored.setParameter("NU_PROPIETARIO_ID_PERSONA",param.getPropietarioIdPersona());
            processStored.setParameter("NU_PROPIETARIO_ID_TIPODOCUMENTO",param.getPropietarioIdTipoDocumento());
            processStored.setParameter("NU_PROPIETARIO_ID_TIPOPERSONA",param.getPropietarioIdTipoPersona());
            processStored.setParameter("TX_PROPIETARIO_APELLIDO_PATERNO",param.getPropietarioApellidoPaterno());
            processStored.setParameter("TX_PROPIETARIO_APELLIDO_MATERNO",param.getPropietarioApellidoMaterno());
            processStored.setParameter("NU_DESTINATARIO_ID_TIPODOCUMENTO",param.getDestinatarioIdTipoDocumento());
            processStored.setParameter("NU_DESTINATARIO_ID_TIPOPERSONA",param.getDestinatarioIdTipoPersona());
            processStored.setParameter("TX_DESTINATARIO_APELLIDO_PATERNO",param.getDestinatarioApellidoPaterno());
            processStored.setParameter("TX_DESTINATARIO_APELLIDO_MATERNO",param.getDestinatarioApellidoMaterno());


            System.out.println("guia reg repository: ");
            processStored.execute();

            spResult = (Integer) processStored.getOutputParameterValue("NU_ID_GUIA_RESPUESTA");
            spCodRespuesta = (String) processStored.getOutputParameterValue("CO_RESPUESTA");
            spMensRespuesta = (String) processStored.getOutputParameterValue("DE_RESPUESTA");

            idCab = idCab + ","+param.getGuiaId();

            System.out.println("spResul: "+spResult);
            System.out.println("spCodRespuesta: "+spCodRespuesta);
            System.out.println("spMensRespuesta: "+spMensRespuesta);
            System.out.println("registrarGuia-idCab: "+idCab);

            if(param.getGuiaDetalleResponseList() == null){
                param.setGuiaDetalleResponseList(new ArrayList<>());
            }
            for (GuiaDetalleResponse guiaDetalleResponse : param.getGuiaDetalleResponseList()) {

                //OBTIENE DETALLE DE GUIAS
                StoredProcedureQuery processStoredRes = entityManager.createStoredProcedureQuery("Integracion.PA_GUIA_DETALLE_REGISTRAR");

                processStoredRes.registerStoredProcedureParameter("NU_ID_GUIA", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_SECUENCIA", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_CODIGO_LOTE_NUMERO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_PROCEDENCIA", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_ESPECIE_CODIGO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_CIENTIFICO", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_COMUN", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_ESPECIE_COMUN", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_ESPECIE_CIENTIFICO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_PRODUCTO_CODIGO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_PRODUCTO", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_EMBALAJE", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_CANTIDAD", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_UNIDAD_MEDIDA", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_TOTAL", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_FACTOR_ASERRADERO_ROLLIZO", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_LISTA_NUMERO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_CODIFICACION", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_OPERACION_DETALLE", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_DIAMETRO_MAYOR", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_DIAMETRO_MENOR", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_LARGO", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_PARENT_GUIA_DETALLE", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_PRODUCCION_LOTE", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_ESTADO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_FLUJO_ACTUAL", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_DJ_GTF_NUMERO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_DJ_FECHA_GTF_EMISION", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ESPECIE_PRECIO", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("FE_FECHA_REGISTRO", Date.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_USUARIO_REGISTRO", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("FE_FECHA_MODIFICACION", Date.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_USUARIO_MODIFICACION", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_PLAN_MANEJO", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_IS_PIETABLAR", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_RESOLUCION", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_SISTEMA_ORIGEN", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_GUIA_DETALLE_ORIGEN", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("FE_FECHA_ACTUALIZACION_ORIGEN", Date.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_PLAN_ORIGEN",Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_RESOLUCION_ORIGEN",Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_NOMBRE_PRODUCTO",String.class, ParameterMode.IN);

                processStoredRes.registerStoredProcedureParameter("NU_ID_GUIA_DETALLE_RESPUESTA", Integer.class, ParameterMode.OUT);
                processStoredRes.registerStoredProcedureParameter("CO_RESPUESTA", String.class, ParameterMode.OUT);
                processStoredRes.registerStoredProcedureParameter("DE_RESPUESTA", String.class, ParameterMode.OUT);

                SpUtil.enableNullParams(processStoredRes);

                processStoredRes.setParameter("NU_ID_GUIA", spResult);
                processStoredRes.setParameter("NU_SECUENCIA", guiaDetalleResponse.getSecuencia());
                processStoredRes.setParameter("TX_CODIGO_LOTE_NUMERO", guiaDetalleResponse.getSourceLotNumber());
                processStoredRes.setParameter("TX_PROCEDENCIA", guiaDetalleResponse.getProcedencia());
                processStoredRes.setParameter("TX_ESPECIE_CODIGO", guiaDetalleResponse.getEspecieCodigo());
                processStoredRes.setParameter("NU_ID_CIENTIFICO", guiaDetalleResponse.getIdCientifico());
                processStoredRes.setParameter("NU_ID_COMUN", guiaDetalleResponse.getIdComun());
                processStoredRes.setParameter("TX_ESPECIE_COMUN", guiaDetalleResponse.getEspecieComun());
                processStoredRes.setParameter("TX_ESPECIE_CIENTIFICO", guiaDetalleResponse.getEspecieCientifico());
                processStoredRes.setParameter("TX_PRODUCTO_CODIGO", guiaDetalleResponse.getProductoCodigo());
                processStoredRes.setParameter("NU_ID_PRODUCTO", guiaDetalleResponse.getIdProducto());// NO EXISTE ATRIBUTO
                processStoredRes.setParameter("NU_ID_EMBALAJE", guiaDetalleResponse.getEmbalajeId());
                processStoredRes.setParameter("NU_CANTIDAD", guiaDetalleResponse.getCantidad());
                processStoredRes.setParameter("TX_UNIDAD_MEDIDA", guiaDetalleResponse.getUMedida());
                processStoredRes.setParameter("NU_TOTAL", guiaDetalleResponse.getTotal());
                processStoredRes.setParameter("NU_FACTOR_ASERRADERO_ROLLIZO", guiaDetalleResponse.getFactorAserradoRollizo());
                processStoredRes.setParameter("TX_LISTA_NUMERO", guiaDetalleResponse.getListaNumero());
                processStoredRes.setParameter("TX_CODIFICACION", guiaDetalleResponse.getCodificacion());
                processStoredRes.setParameter("NU_ID_OPERACION_DETALLE", guiaDetalleResponse.getOperacionDetalleId());
                processStoredRes.setParameter("NU_DIAMETRO_MAYOR", guiaDetalleResponse.getDiametroMayor());
                processStoredRes.setParameter("NU_DIAMETRO_MENOR", guiaDetalleResponse.getDiametroMenor());
                processStoredRes.setParameter("NU_LARGO", guiaDetalleResponse.getLargo());
                processStoredRes.setParameter("NU_ID_PARENT_GUIA_DETALLE", guiaDetalleResponse.getParentGuiaDetalleId());
                processStoredRes.setParameter("NU_ID_PRODUCCION_LOTE", guiaDetalleResponse.getProduccionLoteId());
                processStoredRes.setParameter("TX_ESTADO", guiaDetalleResponse.getEstado());
                processStoredRes.setParameter("NU_ID_FLUJO_ACTUAL", guiaDetalleResponse.getCurrentWorkFlowId());
                processStoredRes.setParameter("TX_DJ_GTF_NUMERO", guiaDetalleResponse.getDJGtfNumero());
                processStoredRes.setParameter("TX_DJ_FECHA_GTF_EMISION", guiaDetalleResponse.getDJGtfEmisionFecha());
                processStoredRes.setParameter("NU_ESPECIE_PRECIO", guiaDetalleResponse.getEspeciePrecio());
                processStoredRes.setParameter("FE_FECHA_REGISTRO", guiaDetalleResponse.getCreatedDate());
                processStoredRes.setParameter("NU_ID_USUARIO_REGISTRO", guiaDetalleResponse.getCreatedBy());
                processStoredRes.setParameter("FE_FECHA_MODIFICACION", guiaDetalleResponse.getModifyDate());
                processStoredRes.setParameter("NU_ID_USUARIO_MODIFICACION", guiaDetalleResponse.getModifyBy());
                processStoredRes.setParameter("NU_ID_PLAN_MANEJO", guiaDetalleResponse.getPlanId());
                processStoredRes.setParameter("NU_IS_PIETABLAR", guiaDetalleResponse.getIsPietablar());
                processStoredRes.setParameter("NU_ID_RESOLUCION", guiaDetalleResponse.getResolucionId());
                processStoredRes.setParameter("NU_ID_SISTEMA_ORIGEN", 1);
                processStoredRes.setParameter("NU_ID_GUIA_DETALLE_ORIGEN", guiaDetalleResponse.getGuiaDetalleId());
                processStoredRes.setParameter("FE_FECHA_ACTUALIZACION_ORIGEN", null);
                processStoredRes.setParameter("NU_ID_PLAN_ORIGEN",guiaDetalleResponse.getIdPlanOrigen());
                processStoredRes.setParameter("NU_ID_RESOLUCION_ORIGEN",guiaDetalleResponse.getIdResolucionOrigen());
                processStoredRes.setParameter("TX_NOMBRE_PRODUCTO",guiaDetalleResponse.getNombreProducto());

                processStoredRes.execute();

                spResultDetalle = (Integer) processStoredRes.getOutputParameterValue("NU_ID_GUIA_DETALLE_RESPUESTA");
                spCodRespuestaDetalle = (String) processStored.getOutputParameterValue("CO_RESPUESTA");
                spMensRespuestaDetalle = (String) processStored.getOutputParameterValue("DE_RESPUESTA");

                if(spCodRespuestaDetalle.equals("10001")){
                    response.setData(spResultDetalle);
                    response.setSuccess(true);
                    response.setCodigo(Integer.parseInt(spCodRespuestaDetalle));
                    response.setMessage(spMensRespuestaDetalle);

                    idDet = idDet + guiaDetalleResponse.getGuiaDetalleId() +",";

                }else{
                    response.setSuccess(false);
                    response.setData(null);
                    response.setCodigo(Integer.parseInt(spCodRespuestaDetalle));
                    response.setMessage(spMensRespuestaDetalle);
                }

                System.out.println("spResultDetalle : "+spResultDetalle);
                System.out.println("spCodRespuestaDetalle: "+spCodRespuestaDetalle);
                System.out.println("spMensRespuestaDetalle: "+spMensRespuestaDetalle);

            }

            if(spCodRespuesta.equals("10001")){
                response.setData(spResult);
                response.setSuccess(true);
                response.setCodigo(Integer.parseInt(spCodRespuesta));
                response.setMessage(spMensRespuesta);
                response.setInformacion(idCab);
                response.setMessageExeption(idDet);

                System.out.println("idDet : "+idDet);

            }else{

                response.setSuccess(false);
                response.setData(null);
                response.setCodigo(Integer.parseInt(spCodRespuesta));
                response.setMessage(spMensRespuesta);
            }

            return  response;

        } catch (Exception e) {
            log.error("IntegracionTituloHabilitanteRepositoryImpl - registrar guia"+"Ocurrió un error :" + e.getMessage());

            response.setData(null);
            response.setSuccess(false);
            response.setMessageExeption("Error: "+e.getMessage());

            return  response;

        }

    }


}

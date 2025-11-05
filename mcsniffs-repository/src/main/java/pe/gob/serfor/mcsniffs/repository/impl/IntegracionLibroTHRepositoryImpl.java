package pe.gob.serfor.mcsniffs.repository.impl;


import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.dto.integracion.LothOperacionDetalleResponse;
import pe.gob.serfor.mcsniffs.dto.integracion.LothOperacionResponse;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.IntegracionLibroTHRepository;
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
public class IntegracionLibroTHRepositoryImpl extends JdbcDaoSupport implements IntegracionLibroTHRepository {


    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(IntegracionLibroCTPRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;
    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

    @Override
    public ResultClassEntity registrarLothOperacion(LothOperacionResponse param) throws Exception {

        Integer spResult,spResultDetalle;
        String spCodRespuesta="", spCodRespuestaDetalle="", spMensRespuesta="", spMensRespuestaDetalle="", idCab="" , idDet="";

        ResultClassEntity response= new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("Integracion.PA_LOTH_OPERACION_REGISTRAR");

            processStored.registerStoredProcedureParameter("NU_ID_DEPENDENCIA", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_PLAN_MANEJO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_OPERACION", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_PROCESO_TIPO", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_OPERACION_TIPO", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_OPERACION", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_ID_TIPO_DOCUMENTO", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_NUMERO_DOCUMENTO", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_DOCUMENTO", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_RUC_EMISOR_GTF", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_OBSERVACIONES", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_ESTADO", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_CREA", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_MODIFICA", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_ID_UNICO", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_GTF_NUMERO", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_ID_TIPO_LIBRO", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_CANTIDAD", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_VOLUMEN", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_REGISTRO", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_MODIFICACION", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_REGISTRO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_MODIFICACION", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_SISTEMA_ORIGEN", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_LOTH_OPERACION_ORIGEN", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_ACTUALIZACION_ORIGEN", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_PLAN_ORIGEN", Integer.class, ParameterMode.IN);

            processStored.registerStoredProcedureParameter("NU_ID_LOTH_OPERACION_RESPUESTA", Integer.class, ParameterMode.OUT);
            processStored.registerStoredProcedureParameter("CO_RESPUESTA", String.class, ParameterMode.OUT);
            processStored.registerStoredProcedureParameter("DE_RESPUESTA", String.class, ParameterMode.OUT);

            SpUtil.enableNullParams(processStored);

            processStored.setParameter("NU_ID_DEPENDENCIA",param.getEmpresaId());
            processStored.setParameter("NU_ID_PLAN_MANEJO",param.getFmPoaId());
            processStored.setParameter("NU_ID_OPERACION",param.getOperacionId());
            processStored.setParameter("TX_PROCESO_TIPO",param.getProcesoTipo());
            processStored.setParameter("TX_OPERACION_TIPO",param.getOperacionTipo());
            processStored.setParameter("TX_ID_TIPO_DOCUMENTO",param.getDocumentoTipoId());
            processStored.setParameter("TX_NUMERO_DOCUMENTO",param.getDocumentoNumero());
            processStored.setParameter("FE_FECHA_DOCUMENTO",param.getDocumentoFecha());
            processStored.setParameter("TX_RUC_EMISOR_GTF",param.getRucEmisorGtf());
            processStored.setParameter("TX_OBSERVACIONES",param.getObservaciones());
            processStored.setParameter("TX_ESTADO",param.getEstado()); // param.getIdTipoPlan()!=null?String.valueOf(param.getIdTipoPlan()):""
            processStored.setParameter("FE_FECHA_CREA",param.getFechaCreado());
            processStored.setParameter("FE_FECHA_MODIFICA",param.getFechaModificado());
            processStored.setParameter("TX_ID_UNICO",param.getUniqueId());
            processStored.setParameter("TX_GTF_NUMERO",param.getGtfNumero());
            processStored.setParameter("TX_ID_TIPO_LIBRO",param.getLibroTipoId());
            processStored.setParameter("NU_CANTIDAD",param.getCantidad());
            processStored.setParameter("NU_VOLUMEN",param.getVolumen());
            processStored.setParameter("FE_FECHA_REGISTRO",param.getCreatedDate());
            processStored.setParameter("FE_FECHA_MODIFICACION",param.getModifyDate());
            processStored.setParameter("NU_ID_USUARIO_REGISTRO",param.getCreatedBy());
            processStored.setParameter("NU_ID_USUARIO_MODIFICACION",param.getCreatedBy());
            processStored.setParameter("NU_ID_SISTEMA_ORIGEN", 1);
            processStored.setParameter("NU_ID_LOTH_OPERACION_ORIGEN",param.getLothOperacionId());
            processStored.setParameter("FE_FECHA_ACTUALIZACION_ORIGEN", null);
            processStored.setParameter("NU_ID_PLAN_ORIGEN",param.getIdPlanOrigen());

            processStored.execute();

            spResult = (Integer) processStored.getOutputParameterValue("NU_ID_LOTH_OPERACION_RESPUESTA");
            spCodRespuesta = (String) processStored.getOutputParameterValue("CO_RESPUESTA");
            spMensRespuesta = (String) processStored.getOutputParameterValue("DE_RESPUESTA");            System.out.println("spResul: "+spResult);

            idCab = idCab + ","+param.getLothOperacionId();
            System.out.println("registrarLothOperacion-idCab: "+idCab);

            if(param.getListDetalle() == null){
                param.setListDetalle(new ArrayList<>());
            }
            for (LothOperacionDetalleResponse lothOperacionDetalleResponse : param.getListDetalle()) {

                //OBTIENE DETALLE LOTH OPERACION
                StoredProcedureQuery processStoredRes = entityManager.createStoredProcedureQuery("Integracion.PA_LOTH_OPERACION_DETALLE_REGISTRAR");

                processStoredRes.registerStoredProcedureParameter("NU_ID_EMPRESA", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_OPERACION_DETALLE", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_PARENT", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_OPERACION", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_PROCESO_TIPO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_OPERACION_TIPO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_ESPECIE_CODIGO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_CANTIDAD_ARBOLES", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_PRODUCTO_CODIGO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_PRODUCTO", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_ARBOL", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_SECUENCIA", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_ID_TROZA", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_NUMERO_REFERENCIA", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_CODIGO_DESPACHO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_DIAMETRO_MAYOR", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_DIAMETRO_MENOR", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_LARGO", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ANCHO", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ESPESOR", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_ID_EMBALAJE", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_CANTIDAD", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_CANTIDAD_SALIDA", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_CODIGO_UNIDAD_MEDIDA", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_VOLUMEN", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ENTRADA", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_SALIDA", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_NUMERO_GTF", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_ID_UNICO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("FE_FECHA_CREADO", Date.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("FE_FECHA_MODIFICADO", Date.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_ESTADO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_SERVIDOR_OPERACION_DETALLE", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("FE_FECHA_PROCESO_INICIO", Date.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("FE_FECHA_PROCESO_FIN", Date.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_NOTAS", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_TIENE_RAMAS", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_USUARIO_REGISTRO", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_USUARIO_MODIFICACION", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("FE_FECHA_REGISTRO", Date.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("FE_FECHA_MODIFICACION", Date.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_SISTEMA_ORIGEN", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_LOTH_OPERACION_DETALLE_ORIGEN", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("FE_FECHA_ACTUALIZACION_ORIGEN", Date.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_CIENTIFICO", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_COMUN", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_NOMBRE_CIENTIFICO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_NOMBRE_COMUN", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_NOMBRE_PRODUCTO", String.class, ParameterMode.IN);

                processStoredRes.registerStoredProcedureParameter("NU_ID_LOTH_OPERACION_DETALLE_RESPUESTA", Integer.class, ParameterMode.OUT);
                processStoredRes.registerStoredProcedureParameter("CO_RESPUESTA", String.class, ParameterMode.OUT);
                processStoredRes.registerStoredProcedureParameter("DE_RESPUESTA", String.class, ParameterMode.OUT);

                SpUtil.enableNullParams(processStoredRes);

                processStoredRes.setParameter("NU_ID_EMPRESA", lothOperacionDetalleResponse.getEmpresaId());
                processStoredRes.setParameter("NU_ID_OPERACION_DETALLE", lothOperacionDetalleResponse.getOperacionDetalleId());
                processStoredRes.setParameter("NU_ID_PARENT", lothOperacionDetalleResponse.getParentId());
                processStoredRes.setParameter("NU_ID_OPERACION", lothOperacionDetalleResponse.getOperacionId());
                processStoredRes.setParameter("TX_PROCESO_TIPO", lothOperacionDetalleResponse.getProcesoTipo());
                processStoredRes.setParameter("TX_OPERACION_TIPO", lothOperacionDetalleResponse.getOperacionTipo());
                processStoredRes.setParameter("TX_ESPECIE_CODIGO", lothOperacionDetalleResponse.getEspecieCodigo());
                processStoredRes.setParameter("NU_CANTIDAD_ARBOLES", lothOperacionDetalleResponse.getArbolesCantidad());
                processStoredRes.setParameter("TX_PRODUCTO_CODIGO", lothOperacionDetalleResponse.getProductoCodigo());
                processStoredRes.setParameter("NU_ID_PRODUCTO", 0); // NO EXISTE ATRIBUTO
                processStoredRes.setParameter("NU_ID_ARBOL", lothOperacionDetalleResponse.getArbolId());
                processStoredRes.setParameter("NU_SECUENCIA", lothOperacionDetalleResponse.getSecuencia());
                processStoredRes.setParameter("TX_ID_TROZA", lothOperacionDetalleResponse.getTrozaId());
                processStoredRes.setParameter("TX_NUMERO_REFERENCIA", lothOperacionDetalleResponse.getNumRef());
                processStoredRes.setParameter("TX_CODIGO_DESPACHO", lothOperacionDetalleResponse.getCodigoDespacho());
                processStoredRes.setParameter("NU_DIAMETRO_MAYOR", lothOperacionDetalleResponse.getDiametroMayor());
                processStoredRes.setParameter("NU_DIAMETRO_MENOR", lothOperacionDetalleResponse.getDiametroMenor());
                processStoredRes.setParameter("NU_LARGO", lothOperacionDetalleResponse.getLargo());
                processStoredRes.setParameter("NU_ANCHO", lothOperacionDetalleResponse.getAncho());
                processStoredRes.setParameter("NU_ESPESOR", lothOperacionDetalleResponse.getEspesor());
                processStoredRes.setParameter("TX_ID_EMBALAJE", lothOperacionDetalleResponse.getEmbalajeId());
                processStoredRes.setParameter("NU_CANTIDAD", lothOperacionDetalleResponse.getCantidad());
                processStoredRes.setParameter("NU_CANTIDAD_SALIDA", lothOperacionDetalleResponse.getCantidadSalida());
                processStoredRes.setParameter("TX_CODIGO_UNIDAD_MEDIDA", lothOperacionDetalleResponse.getUMedida());
                processStoredRes.setParameter("NU_VOLUMEN", lothOperacionDetalleResponse.getVolumen());
                processStoredRes.setParameter("NU_ENTRADA", lothOperacionDetalleResponse.getEntrada());
                processStoredRes.setParameter("NU_SALIDA", lothOperacionDetalleResponse.getSalida());
                processStoredRes.setParameter("TX_NUMERO_GTF", lothOperacionDetalleResponse.getNumeroGTF());
                processStoredRes.setParameter("TX_ID_UNICO", lothOperacionDetalleResponse.getUniqueId());
                processStoredRes.setParameter("FE_FECHA_CREADO", lothOperacionDetalleResponse.getFechaCreado());
                processStoredRes.setParameter("FE_FECHA_MODIFICADO", lothOperacionDetalleResponse.getFechaModificado());
                processStoredRes.setParameter("TX_ESTADO", lothOperacionDetalleResponse.getEstado());
                processStoredRes.setParameter("NU_ID_SERVIDOR_OPERACION_DETALLE", lothOperacionDetalleResponse.getServerOperacionDetalleId());
                processStoredRes.setParameter("FE_FECHA_PROCESO_INICIO", lothOperacionDetalleResponse.getProcesoFechaIni());
                processStoredRes.setParameter("FE_FECHA_PROCESO_FIN", lothOperacionDetalleResponse.getProcesoFechaFin());
                processStoredRes.setParameter("TX_NOTAS", lothOperacionDetalleResponse.getNotes());
                processStoredRes.setParameter("NU_TIENE_RAMAS", lothOperacionDetalleResponse.getTieneRamas());
                processStoredRes.setParameter("NU_ID_USUARIO_REGISTRO", lothOperacionDetalleResponse.getCreatedBy());
                processStoredRes.setParameter("NU_ID_USUARIO_MODIFICACION", lothOperacionDetalleResponse.getModifyBy());
                processStoredRes.setParameter("FE_FECHA_REGISTRO", lothOperacionDetalleResponse.getFechaCreado());// NO EXISTE ATRIBUTO
                processStoredRes.setParameter("FE_FECHA_MODIFICACION", lothOperacionDetalleResponse.getFechaCreado());// NO EXISTE ATRIBUTO
                processStoredRes.setParameter("NU_ID_SISTEMA_ORIGEN", 1);
                processStoredRes.setParameter("NU_ID_LOTH_OPERACION_DETALLE_ORIGEN", lothOperacionDetalleResponse.getLothOperacionDetalleId());  //getOperacionDetalleId
                processStoredRes.setParameter("FE_FECHA_ACTUALIZACION_ORIGEN", null);
                processStoredRes.setParameter("NU_ID_CIENTIFICO", lothOperacionDetalleResponse.getIdCientifico());
                processStoredRes.setParameter("NU_ID_COMUN", lothOperacionDetalleResponse.getIdComun());
                processStoredRes.setParameter("TX_NOMBRE_CIENTIFICO", lothOperacionDetalleResponse.getNombreCientifico());
                processStoredRes.setParameter("TX_NOMBRE_COMUN", lothOperacionDetalleResponse.getNombreComun());
                processStoredRes.setParameter("TX_NOMBRE_PRODUCTO", lothOperacionDetalleResponse.getNombreProducto());

                processStoredRes.execute();

                spResultDetalle = (Integer) processStoredRes.getOutputParameterValue("NU_ID_LOTH_OPERACION_DETALLE_RESPUESTA");
                spCodRespuestaDetalle = (String) processStored.getOutputParameterValue("CO_RESPUESTA");
                spMensRespuestaDetalle = (String) processStored.getOutputParameterValue("DE_RESPUESTA");

                System.out.println("spResultDetalle : "+spResultDetalle);

                if(spCodRespuestaDetalle.equals("10001")){
                    response.setData(spResultDetalle);
                    response.setSuccess(true);
                    response.setCodigo(Integer.parseInt(spCodRespuestaDetalle));
                    response.setMessage(spMensRespuestaDetalle);

                    idDet = idDet + lothOperacionDetalleResponse.getLothOperacionDetalleId() +",";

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
                System.out.println("registrarLothOperacion-idDet:"+idDet);

            }else{

                response.setSuccess(false);
                response.setData(null);
                response.setCodigo(Integer.parseInt(spCodRespuesta));
                response.setMessage(spMensRespuesta);
            }
            return  response;

        } catch (Exception e) {
            log.error("IntegracionTituloHabilitanteRepositoryImpl - registrar LothOperacion"+"Ocurrió un error :" + e.getMessage());

            response.setData(null);
            response.setSuccess(false);
            response.setMessageExeption("Error: "+e.getMessage());

            return  response;

        }

    }


}

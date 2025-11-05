package pe.gob.serfor.mcsniffs.repository.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.dto.integracion.*;
import pe.gob.serfor.mcsniffs.dto.libroCTP.EstablecimientoResponse;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.IntegracionLibroCTPRepository;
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
import java.util.List;

@Repository
public class IntegracionLibroCTPRepositoryImpl extends JdbcDaoSupport implements IntegracionLibroCTPRepository {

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
    public List<EstablecimientoResponse> consultarLopEstablecimientos() throws Exception {
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("LibroOperacionesCTP.PA_LOCTP_ESTABLECIMIENTOS_LISTA");
            //processStored.registerStoredProcedureParameter("ID_ESTABLECIMIENTO", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            //processStored.setParameter("ID_ESTABLECIMIENTO", params.getIdEstablecimiento());

            processStored.execute();
            List<EstablecimientoResponse> result = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();

            if (spResult.size() >= 1) {
                EstablecimientoResponse ctp = null;
                for (Object[] row_ : spResult) {
                    ctp = new EstablecimientoResponse();

                    ctp.setIdEstablecimiento(row_[0] == null ? null : (Integer) row_[0]);
                    ctp.setIdTipo(row_[1] == null ? null : (String) row_[1]);
                    ctp.setRuc(row_[2] == null ? null : (String) row_[2]);
                    ctp.setRazonSocial(row_[3] == null ? null : (String) row_[3]);
                    ctp.setNumero(row_[4] == null ? null : (Integer) row_[4]);
                    ctp.setDireccion(row_[5] == null ? null : (String) row_[5]);
                    ctp.setUbigeo(row_[6] == null ?null: (String) row_[6]);
                    ctp.setIdEstablecimientoOrigen(row_[7] == null ?null: (Integer) row_[7]);

                    result.add(ctp);
                }
            }
            return  result;

        } catch (Exception e) {
            log.error("IntegracionLibroCTPRespositoryImpl - consultarCodigosLotes"+"Ocurrió un error :" + e);
            throw e;
        }

    }
    @Override
    public ResultClassEntity registrarLopProduccion(LopProduccionResponse param) throws Exception {

        Integer spResult=0,spResultDetalle=0;
        String spCodRespuesta="", spCodRespuestaDetalle="", spMensRespuesta="", spMensRespuestaDetalle="", idCab="" , idDet="";
        ResultClassEntity response= new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("Integracion.PA_LOP_PRODUCCION_REGISTRAR");

            processStored.registerStoredProcedureParameter("NU_ID_ESTABLECIMIENTO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_PROCESO_TIPO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_INICIO_PROCESO",Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_FIN_PROCESO",Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_LOTE_NUMERO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_LOTE_DESCRIPCION",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_ESPECIE_CODIGO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_CIENTIFICO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_COMUN",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_INGRESO_NUMERO_PIEZAS", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_INGRESO_VOLUMEN",BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_PRODUCCION_NUMERO_PIEZAS",BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_PRODUCCION_VOLUMEN",BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_ESTADO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_FLUJO_ACTUAL",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_INACTIVO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_REGISTRO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_REGISTRO",Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_MODIFICACION",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_MODIFICACION",Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_NOMBRE_CIENTIFICO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_NOMBRE_COMUN",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_PLAN_MANEJO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_LOTE",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_PRODUCCION_TIPO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_IS_FINALIZADO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_RESOLUCION",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_SISTEMA_ORIGEN",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_PRODUCCION_ORIGEN",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_ACTUALIZACION_ORIGEN",Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_PLAN_ORIGEN",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_RESOLUCION_ORIGEN",Integer.class, ParameterMode.IN);

            processStored.registerStoredProcedureParameter("NU_ID_PRODUCCION_RESPUESTA",Integer.class, ParameterMode.OUT);
            processStored.registerStoredProcedureParameter("CO_RESPUESTA",String.class, ParameterMode.OUT);
            processStored.registerStoredProcedureParameter("DE_RESPUESTA",String.class, ParameterMode.OUT);

            SpUtil.enableNullParams(processStored);
            System.out.println("declaracion ok 1");
            processStored.setParameter("NU_ID_ESTABLECIMIENTO",param.getEstablecimientoId());
            processStored.setParameter("NU_ID_PROCESO_TIPO",param.getProcesoTipoId());
            processStored.setParameter("FE_FECHA_INICIO_PROCESO",param.getProcesoFechaInicio());
            processStored.setParameter("FE_FECHA_FIN_PROCESO",param.getProcesoFechaFin());
            processStored.setParameter("TX_LOTE_NUMERO",param.getLoteNumero());
            processStored.setParameter("TX_LOTE_DESCRIPCION",param.getLoteDescripcion());
            processStored.setParameter("TX_ESPECIE_CODIGO",param.getEspecieCodigo());
            processStored.setParameter("NU_ID_CIENTIFICO",param.getIdCientifico()); // NO EXISTE ATRIBUTO
            processStored.setParameter("NU_ID_COMUN",param.getIdComun()); // NO EXISTE ATRIBUTO
            processStored.setParameter("NU_INGRESO_NUMERO_PIEZAS",param.getIngresoNumeroPiezas());
            processStored.setParameter("NU_INGRESO_VOLUMEN",param.getIngresoVolumen());
            processStored.setParameter("NU_PRODUCCION_NUMERO_PIEZAS",param.getProduccionNumeroPiezas());
            processStored.setParameter("NU_PRODUCCION_VOLUMEN",param.getProduccionVolumen());
            processStored.setParameter("TX_ESTADO",param.getEstado());
            processStored.setParameter("NU_ID_FLUJO_ACTUAL",param.getCurrentWorkFlowId());
            processStored.setParameter("NU_INACTIVO",param.getInactive());
            processStored.setParameter("NU_ID_USUARIO_REGISTRO",param.getCreatedBy());
            processStored.setParameter("FE_FECHA_REGISTRO",param.getCreatedDate());
            processStored.setParameter("NU_ID_USUARIO_MODIFICACION",param.getModifyBy());
            processStored.setParameter("FE_FECHA_MODIFICACION",param.getModifyDate());
            processStored.setParameter("TX_NOMBRE_CIENTIFICO",param.getEspecieCientifico());
            processStored.setParameter("TX_NOMBRE_COMUN",param.getEspecieComun());
            processStored.setParameter("NU_ID_PLAN_MANEJO",param.getPlanId());
            processStored.setParameter("NU_ID_LOTE",param.getLoteId());
            processStored.setParameter("NU_ID_PRODUCCION_TIPO",param.getProduccionTipoId());
            processStored.setParameter("NU_IS_FINALIZADO",param.getIsFinalizado());
            processStored.setParameter("NU_ID_RESOLUCION",param.getResolucionId());
            processStored.setParameter("NU_ID_SISTEMA_ORIGEN",1);
            processStored.setParameter("NU_ID_PRODUCCION_ORIGEN",param.getProduccionId());
            processStored.setParameter("FE_FECHA_ACTUALIZACION_ORIGEN",null);
            processStored.setParameter("NU_ID_PLAN_ORIGEN",param.getPlanIdOrigen());
            processStored.setParameter("NU_ID_RESOLUCION_ORIGEN",param.getIdResolucionOrigen());
            System.out.println("declaracion ok 2");
            processStored.execute();

            spResult = (Integer) processStored.getOutputParameterValue("NU_ID_PRODUCCION_RESPUESTA");
            spCodRespuesta = (String) processStored.getOutputParameterValue("CO_RESPUESTA");
            spMensRespuesta = (String) processStored.getOutputParameterValue("DE_RESPUESTA");
            System.out.println("produccion id pre : "+param.getProduccionId());
            System.out.println("idcab pre: "+idCab);
            idCab = idCab + ","+param.getProduccionId();

            System.out.println("spResul: "+spResult);
            System.out.println("spCodRespuesta: "+spCodRespuesta);
            System.out.println("spMensRespuesta: "+spMensRespuesta);
            System.out.println("registrarLopProduccion-idCab: "+idCab);
            if(param.getListDetalleProduccion() == null){
                param.setListDetalleProduccion(new ArrayList<>());
            }
            for (LopProduccionDetalleResponse lopProduccionDetalleResponse : param.getListDetalleProduccion()) {

                //OBTIENE DETALLE LOP PRODUCCION
                StoredProcedureQuery processStoredRes = entityManager.createStoredProcedureQuery("Integracion.PA_LOP_PRODUCCION_DETALLE_REGISTRAR");

                processStoredRes.registerStoredProcedureParameter("NU_ID_PARENT_PRODUCCION_DETALLE", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_PRODUCCION", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_CORRELATIVO", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("FE_FECHA_PRODUCCION", Date.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_ID_MATERIAL_TIPO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_PRODUCCION_ORDEN_NUMERO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_INGRESO", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_CODIGO_PRODUCTO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_PRODUCTO", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_DESCRIPCION", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_NUMERO_PIEZAS", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_VOLUMEN", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_FLUJO_ACTUAL", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_INACTIVO", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_USUARIO_REGISTRO", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("FE_FECHA_REGISTRO", Date.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_USUARIO_MODIFICACION", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("FE_FECHA_MODIFICACION", Date.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ANCHO", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ESPESOR", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_LARGO", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_CODIGO_PAQUETE", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_ID_UNIDAD_MEDIDA", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_ID_EMBALAJE", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_IS_DESPACHADO", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_GUIA_DETALLE", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("FE_FECHA_REPROCESO", Date.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_ESTADO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_IS_PIE_TABLAR", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_IS_SALDO", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_GRUPO_PRODUCCION_DETALLE", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("FE_FECHA_AGRUPADO", Date.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_OBSERVACION", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_OBSERVACION_REPROCESO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_OBSERVACION_AGRUPADO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("FE_FECHA_CONSUMO_INTERNO", Date.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_IS_PROPORCIONAL", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ITEM_PROPORCIONAL", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_PROCENTAJE_SUBTOTAL", BigDecimal.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_CONSTACIA", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_MOTIVO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_SISTEMA_ORIGEN", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_PRODUCCION_DETALLE_ORIGEN", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("FE_FECHA_ACTUALIZACION_ORIGEN", Date.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_PRODUCCION_ORIGEN", Integer.class, ParameterMode.IN);

                processStoredRes.registerStoredProcedureParameter("NU_ID_PRODUCCION_DETALLE_RESPUESTA", Integer.class, ParameterMode.OUT);
                processStoredRes.registerStoredProcedureParameter("CO_RESPUESTA", String.class, ParameterMode.OUT);
                processStoredRes.registerStoredProcedureParameter("DE_RESPUESTA", String.class, ParameterMode.OUT);

                SpUtil.enableNullParams(processStoredRes);

                processStoredRes.setParameter("NU_ID_PARENT_PRODUCCION_DETALLE", lopProduccionDetalleResponse.getParentProduccionDetalleId());
                processStoredRes.setParameter("NU_ID_PRODUCCION", spResult);
                processStoredRes.setParameter("NU_CORRELATIVO", lopProduccionDetalleResponse.getCorrelativo());
                processStoredRes.setParameter("FE_FECHA_PRODUCCION", lopProduccionDetalleResponse.getProduccionFecha());
                processStoredRes.setParameter("TX_ID_MATERIAL_TIPO", lopProduccionDetalleResponse.getMaterialTipoId());
                processStoredRes.setParameter("TX_PRODUCCION_ORDEN_NUMERO", lopProduccionDetalleResponse.getProduccionOrdenNumero());
                processStoredRes.setParameter("NU_ID_INGRESO", lopProduccionDetalleResponse.getIngresoId());
                processStoredRes.setParameter("TX_CODIGO_PRODUCTO", lopProduccionDetalleResponse.getProductoId()); // NO EXISTE ATRIBUTO
                processStoredRes.setParameter("NU_ID_PRODUCTO", lopProduccionDetalleResponse.getNuIdProducto());
                processStoredRes.setParameter("TX_DESCRIPCION", lopProduccionDetalleResponse.getDescripcion());
                processStoredRes.setParameter("NU_NUMERO_PIEZAS", lopProduccionDetalleResponse.getNumeroPiezas());
                processStoredRes.setParameter("NU_VOLUMEN", lopProduccionDetalleResponse.getVolumen());
                processStoredRes.setParameter("NU_ID_FLUJO_ACTUAL", lopProduccionDetalleResponse.getCurrentWorkFlowId());
                processStoredRes.setParameter("NU_INACTIVO", lopProduccionDetalleResponse.getInactive());
                processStoredRes.setParameter("NU_ID_USUARIO_REGISTRO", lopProduccionDetalleResponse.getCreatedBy());
                processStoredRes.setParameter("FE_FECHA_REGISTRO", lopProduccionDetalleResponse.getCreatedDate());
                processStoredRes.setParameter("NU_ID_USUARIO_MODIFICACION", lopProduccionDetalleResponse.getModifyBy());
                processStoredRes.setParameter("FE_FECHA_MODIFICACION", lopProduccionDetalleResponse.getModifyDate());
                processStoredRes.setParameter("NU_ANCHO", lopProduccionDetalleResponse.getAncho());
                processStoredRes.setParameter("NU_ESPESOR", lopProduccionDetalleResponse.getEspesor());
                processStoredRes.setParameter("NU_LARGO", lopProduccionDetalleResponse.getLargo());
                processStoredRes.setParameter("TX_CODIGO_PAQUETE", lopProduccionDetalleResponse.getListaPaquete());
                processStoredRes.setParameter("TX_ID_UNIDAD_MEDIDA", lopProduccionDetalleResponse.getUnidadMedidaId());
                processStoredRes.setParameter("TX_ID_EMBALAJE", lopProduccionDetalleResponse.getEmbalajeId());
                processStoredRes.setParameter("NU_IS_DESPACHADO", lopProduccionDetalleResponse.getIsDespachado());
                processStoredRes.setParameter("NU_ID_GUIA_DETALLE", lopProduccionDetalleResponse.getGuiaDetalleId());
                processStoredRes.setParameter("FE_FECHA_REPROCESO", lopProduccionDetalleResponse.getReprocesoFecha());
                processStoredRes.setParameter("TX_ESTADO", lopProduccionDetalleResponse.getEstado());
                processStoredRes.setParameter("NU_IS_PIE_TABLAR", lopProduccionDetalleResponse.getIsPieTablar());
                processStoredRes.setParameter("NU_IS_SALDO", lopProduccionDetalleResponse.getIsSaldo());
                processStoredRes.setParameter("NU_ID_GRUPO_PRODUCCION_DETALLE", lopProduccionDetalleResponse.getGrupoProduccionDetalleId());
                processStoredRes.setParameter("FE_FECHA_AGRUPADO", lopProduccionDetalleResponse.getFechaAgrupado());
                processStoredRes.setParameter("TX_OBSERVACION", lopProduccionDetalleResponse.getObservacion());
                processStoredRes.setParameter("TX_OBSERVACION_REPROCESO", lopProduccionDetalleResponse.getObservacionReproceso());
                processStoredRes.setParameter("TX_OBSERVACION_AGRUPADO", lopProduccionDetalleResponse.getObservacionAgrupado());
                processStoredRes.setParameter("FE_FECHA_CONSUMO_INTERNO", lopProduccionDetalleResponse.getFechaConsumointerno());
                processStoredRes.setParameter("NU_IS_PROPORCIONAL", lopProduccionDetalleResponse.getIsProporcional());
                processStoredRes.setParameter("NU_ITEM_PROPORCIONAL", lopProduccionDetalleResponse.getItemProporcional());
                processStoredRes.setParameter("NU_PROCENTAJE_SUBTOTAL", lopProduccionDetalleResponse.getPorcentajeSubTotal());
                processStoredRes.setParameter("TX_CONSTACIA", lopProduccionDetalleResponse.getConstancia());
                processStoredRes.setParameter("TX_MOTIVO", lopProduccionDetalleResponse.getMotivo());
                processStoredRes.setParameter("NU_ID_SISTEMA_ORIGEN", 1);
                processStoredRes.setParameter("NU_ID_PRODUCCION_DETALLE_ORIGEN", lopProduccionDetalleResponse.getProduccionDetalleId());
                processStoredRes.setParameter("FE_FECHA_ACTUALIZACION_ORIGEN", null); // NO EXISTE ATRIBUTO
                processStoredRes.setParameter("NU_ID_PRODUCCION_ORIGEN", lopProduccionDetalleResponse.getProduccionId());

                processStoredRes.execute();

                spResultDetalle = (Integer) processStoredRes.getOutputParameterValue("NU_ID_PRODUCCION_DETALLE_RESPUESTA");
                spCodRespuestaDetalle = (String) processStored.getOutputParameterValue("CO_RESPUESTA");
                spMensRespuestaDetalle = (String) processStored.getOutputParameterValue("DE_RESPUESTA");

                if(spCodRespuestaDetalle.equals("10001")){
                    response.setData(spResultDetalle);
                    response.setSuccess(true);
                    response.setCodigo(Integer.parseInt(spCodRespuestaDetalle));
                    response.setMessage(spMensRespuestaDetalle);

                    idDet = idDet + lopProduccionDetalleResponse.getProduccionDetalleId().toString() +",";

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
                response.setInformacionDetalle(idDet);
                System.out.println("registrarLopProduccion-idDet:"+idDet);

            }else{

                response.setSuccess(false);
                response.setData(null);
                response.setCodigo(Integer.parseInt(spCodRespuesta));
                response.setMessage(spMensRespuesta);
            }

            return  response;

        } catch (Exception e) {
            log.error("IntegracionTituloHabilitanteRepositoryImpl - registrar LothOperacion"+"Ocurrió un error :" + e.getMessage());
            System.out.println("error en dao produccion: "+e);
            response.setData(null);
            response.setSuccess(false);
            response.setMessageExeption("Error: "+e.getMessage());

            return  response;

        }

    }

    @Override
    public ResultClassEntity registrarLopLote(LopLoteResponse param) throws Exception {

        Integer spResult,spResultLoteEspecie, spResultLoteRecuperacion ;
        String spCodRespuesta="", spCodRespuestaLoteEspecie="", spCodRespuestaLoteRecup="", spMensRespuesta="", spMensRespuestaLoteEspecie="",  spMensRespuestaLoteRecup="",
                idCab="", idLoteEspecie="", idLoteRecuperacion="";
        ResultClassEntity response= new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("Integracion.PA_LOTE_REGISTRAR");

            processStored.registerStoredProcedureParameter("TX_LOTE_NUMERO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_ESTABLECIMIENTO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_LOTE_DESCRIPCION",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_LOTE_OBSERVACIONES",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_ESPECIE_CODIGO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_CIENTIFICO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_COMUN",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_INICIO_PROCESO",Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_FIN_PROCESO",Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_ESTADO",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_INACTIVO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_REGISTRO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_MODIFICACION",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_CREACION",Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_MODIFICACION",Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_INICIO_PRODUCCION",Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_FIN_PRODUCCION",Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_TIPO_LOTE",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NI_IS_FINALIZADO",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_ORDEN_PRODUCCION",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_SUSTENTO_AMPLIACION",String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_SISTEMA_ORIGEN",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_LOTE_ORIGEN",Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_ACTUALIZACION_ORIGEN",Date.class, ParameterMode.IN);

            processStored.registerStoredProcedureParameter("NU_ID_LOTE_RESPUESTA",Integer.class, ParameterMode.OUT);
            processStored.registerStoredProcedureParameter("CO_RESPUESTA",String.class, ParameterMode.OUT);
            processStored.registerStoredProcedureParameter("DE_RESPUESTA",String.class, ParameterMode.OUT);

            SpUtil.enableNullParams(processStored);

            processStored.setParameter("TX_LOTE_NUMERO",param.getLoteNumero());
            processStored.setParameter("NU_ID_ESTABLECIMIENTO",param.getEstablecimientoId());
            processStored.setParameter("TX_LOTE_DESCRIPCION",param.getLoteDescripcion());
            processStored.setParameter("TX_LOTE_OBSERVACIONES",param.getLoteObservaciones());
            processStored.setParameter("TX_ESPECIE_CODIGO",param.getEspecieCodigo());
            processStored.setParameter("NU_ID_CIENTIFICO",0); //NO EXISTE ATRIBUTO
            processStored.setParameter("NU_ID_COMUN",0); //NO EXISTE ATRIBUTO
            processStored.setParameter("FE_FECHA_INICIO_PROCESO",param.getProcesoFechaInicio());
            processStored.setParameter("FE_FECHA_FIN_PROCESO",param.getProcesoFechaFin());
            processStored.setParameter("TX_ESTADO",param.getEstado());
            processStored.setParameter("NU_INACTIVO",param.getInactive());
            processStored.setParameter("NU_ID_USUARIO_REGISTRO",param.getCreatedBy());
            processStored.setParameter("NU_ID_USUARIO_MODIFICACION",param.getModifyBy());
            processStored.setParameter("FE_FECHA_CREACION",param.getCreatedDate());
            processStored.setParameter("FE_FECHA_MODIFICACION",param.getModifyDate());
            processStored.setParameter("FE_FECHA_INICIO_PRODUCCION",param.getProduccionFechaInicio());
            processStored.setParameter("FE_FECHA_FIN_PRODUCCION",param.getProduccionFechaFin());
            processStored.setParameter("NU_ID_TIPO_LOTE",param.getTipoLoteId());
            processStored.setParameter("NI_IS_FINALIZADO",param.getIsFinalizado());
            processStored.setParameter("TX_ORDEN_PRODUCCION",param.getOrdenProduccion());
            processStored.setParameter("TX_SUSTENTO_AMPLIACION",param.getSustentoAmpliacion());
            processStored.setParameter("NU_ID_SISTEMA_ORIGEN",1);
            processStored.setParameter("NU_ID_LOTE_ORIGEN",param.getLoteId());
            processStored.setParameter("FE_FECHA_ACTUALIZACION_ORIGEN",null);

            processStored.execute();

            spResult = (Integer) processStored.getOutputParameterValue("NU_ID_LOTE_RESPUESTA");
            spCodRespuesta = (String) processStored.getOutputParameterValue("CO_RESPUESTA");
            spMensRespuesta = (String) processStored.getOutputParameterValue("DE_RESPUESTA");

            idCab = idCab + ","+param.getLoteId();

            System.out.println("spResul: "+spResult);
            System.out.println("spCodRespuesta: "+spCodRespuesta);
            System.out.println("spMensRespuesta: "+spMensRespuesta);

            if(param.getListEspeciesLotes() == null){
                param.setListEspeciesLotes(new ArrayList<>());
            }
            System.out.println("especies re: "+param.getListEspeciesLotes().size());
            for (LopLoteEspecieResponse lopLoteEspecieResponse : param.getListEspeciesLotes()) {

                //OBTIENE LISTA DE LOTES ESPECIE
                StoredProcedureQuery processStoredRes = entityManager.createStoredProcedureQuery("Integracion.PA_LOTE_ESPECIE_REGISTRAR");

                processStoredRes.registerStoredProcedureParameter("NU_ID_LOTE", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("TX_ESPECIE_CODIGO", String.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_CIENTIFICO", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_COMUN", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_SISTEMA_ORIGEN", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_LOTE_ESPECIE_ORIGEN", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("FE_FECHA_ACTUALIZACION_ORIGEN", Date.class, ParameterMode.IN);

                processStoredRes.registerStoredProcedureParameter("NU_ID_LOTE_ESPECIE_RESPUESTA", Integer.class, ParameterMode.OUT);
                processStoredRes.registerStoredProcedureParameter("CO_RESPUESTA", String.class, ParameterMode.OUT);
                processStoredRes.registerStoredProcedureParameter("DE_RESPUESTA", String.class, ParameterMode.OUT);

                SpUtil.enableNullParams(processStoredRes);
                System.out.println("LOTE ID FK: "+spResult);
                processStoredRes.setParameter("NU_ID_LOTE", spResult);
                processStoredRes.setParameter("TX_ESPECIE_CODIGO", lopLoteEspecieResponse.getEspecieCodigo());
                processStoredRes.setParameter("NU_ID_CIENTIFICO", 0);//NO EXISTE ATRIBUTO
                processStoredRes.setParameter("NU_ID_COMUN", 0); //NO EXISTE ATRIBUTO
                processStoredRes.setParameter("NU_ID_SISTEMA_ORIGEN", 1);
                processStoredRes.setParameter("NU_ID_LOTE_ESPECIE_ORIGEN", lopLoteEspecieResponse.getLoteEspecieId()); //NO EXISTE ATRIBUTO
                processStoredRes.setParameter("FE_FECHA_ACTUALIZACION_ORIGEN", null);

                processStoredRes.execute();

                spResultLoteEspecie = (Integer) processStoredRes.getOutputParameterValue("NU_ID_LOTE_ESPECIE_RESPUESTA");
                spCodRespuestaLoteEspecie = (String) processStored.getOutputParameterValue("CO_RESPUESTA");
                spMensRespuestaLoteEspecie = (String) processStored.getOutputParameterValue("DE_RESPUESTA");

                if(spCodRespuestaLoteEspecie.equals("10001")){
                    response.setData(spResultLoteEspecie);
                    response.setSuccess(true);
                    response.setCodigo(Integer.parseInt(spCodRespuestaLoteEspecie));
                    response.setMessage(spMensRespuestaLoteEspecie);
                    idLoteEspecie = idLoteEspecie + lopLoteEspecieResponse.getLoteEspecieId() +",";

                }else{
                    response.setSuccess(false);
                    response.setData(null);
                    response.setCodigo(Integer.parseInt(spCodRespuestaLoteEspecie));
                    response.setMessage(spMensRespuestaLoteEspecie);
                }

                System.out.println("spResultLoteEspecie : "+spResultLoteEspecie);
                System.out.println("spCodRespuestaLoteEspecie: "+spCodRespuestaLoteEspecie);
                System.out.println("spMensRespuestaLoteEspecie: "+spMensRespuestaLoteEspecie);

            }

            if(param.getListRecupetacionLotes() == null){
                param.setListRecupetacionLotes(new ArrayList<>());
            }
            for (LopLoteRecuperacionResponse lopLoteRecuperacionResponse : param.getListRecupetacionLotes()) {

                //OBTIENE LISTA DE LOTES RECUPERACION
                StoredProcedureQuery processStoredRes = entityManager.createStoredProcedureQuery("Integracion.PA_LOTE_RECUPERACION_REGISTRAR");

                processStoredRes.registerStoredProcedureParameter("NU_ID_LOTE", Integer.class, ParameterMode.IN);
                processStoredRes.registerStoredProcedureParameter("NU_ID_LOTE_RECUPERADO", Integer.class, ParameterMode.IN);

                //processStoredRes.registerStoredProcedureParameter("NU_ID_LOTE_ESPECIE_RESPUESTA", Integer.class, ParameterMode.OUT);
                processStoredRes.registerStoredProcedureParameter("CO_RESPUESTA", String.class, ParameterMode.OUT);
                processStoredRes.registerStoredProcedureParameter("DE_RESPUESTA", String.class, ParameterMode.OUT);

                SpUtil.enableNullParams(processStoredRes);

                processStoredRes.setParameter("NU_ID_LOTE", spResult); //lopLoteRecuperacionResponse.getLoteId()
                processStoredRes.setParameter("NU_ID_LOTE_RECUPERADO", lopLoteRecuperacionResponse.getLoteRecuperadoId());

                processStoredRes.execute();

                //spResultLoteRecuperacion = (Integer) processStoredRes.getOutputParameterValue("NU_ID_LOTE_ESPECIE_RESPUESTA");
                spCodRespuestaLoteRecup = (String) processStored.getOutputParameterValue("CO_RESPUESTA");
                spMensRespuestaLoteRecup = (String) processStored.getOutputParameterValue("DE_RESPUESTA");

                if(spCodRespuestaLoteRecup.equals("10001")){
                    response.setData(spCodRespuestaLoteRecup);
                    response.setSuccess(true);
                    response.setCodigo(Integer.parseInt(spCodRespuestaLoteRecup));
                    response.setMessage(spMensRespuestaLoteRecup);
                    idLoteRecuperacion = idLoteRecuperacion + lopLoteRecuperacionResponse.getLoteId() +",";

                }else{
                    response.setSuccess(false);
                    response.setData(null);
                    response.setCodigo(Integer.parseInt(spCodRespuestaLoteRecup));
                    response.setMessage(spMensRespuestaLoteRecup);
                }

                //System.out.println("spResultLoteRecuperacion : "+spResultLoteRecuperacion);
                System.out.println("spCodRespuestaLoteRecup: "+spCodRespuestaLoteRecup);
                System.out.println("spMensRespuestaLoteRecup: "+spMensRespuestaLoteRecup);

            }

            if(spCodRespuesta.equals("10001")){
                response.setData(spResult);
                response.setSuccess(true);
                response.setCodigo(Integer.parseInt(spCodRespuesta));
                response.setMessage(spMensRespuesta);
                response.setInformacion(idCab);
                response.setMessageExeption(idLoteEspecie);
                response.setInnerException(idLoteRecuperacion);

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

    @Override
    public ResultClassEntity registrarLopIngreso(LopIngresoResponse param) throws Exception {

        Integer spResult;
        String spCodRespuesta="", spMensRespuesta="", idCab="";
        ResultClassEntity response= new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("Integracion.PA_LOP_INGRESO_REGISTRAR");

            processStored.registerStoredProcedureParameter("NU_ID_ESTABLECIMIENTO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_GUIA", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_GUIA_DETALLE", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_CODIGO_PLANTA", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_CANTIDAD", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_VOLUMEN", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_ESTADO_INGRESO", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_FLUJO_ACTUAL", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_INACTIVO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_REGISTRO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_REGISTRO", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_MODIFICACION", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_MODIFICACION", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_PARENT_INGRESO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_DIAMETRO_MENOR", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_DIAMETRO_MAYOR", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_LARGO", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_CONSUMO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_RETROZADO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_OBSERVACION", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_CONSUMO", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_RETROZADO", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_TRANSFORMACION", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_TRANSFORMACION", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_OBSERVACION_RETROZADO", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_PROVEEDOR", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_PRODUCCION", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_LOTE", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_OBSERVACION_INGRESO", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_GUIA_DETALLE_DESPACHO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_SISTEMA_ORIGEN", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_LOP_INGRESO_ORIGEN", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_ACTUALIZACION_ORIGEN", Date.class, ParameterMode.IN);

            processStored.registerStoredProcedureParameter("NU_ID_LOP_INGRESO_RESPUESTA", Integer.class, ParameterMode.OUT);
            processStored.registerStoredProcedureParameter("CO_RESPUESTA", String.class, ParameterMode.OUT);
            processStored.registerStoredProcedureParameter("DE_RESPUESTA", String.class, ParameterMode.OUT);

            SpUtil.enableNullParams(processStored);

            processStored.setParameter("NU_ID_ESTABLECIMIENTO", param.getEstablecimientoId());
            processStored.setParameter("FE_FECHA", param.getFecha());
            processStored.setParameter("NU_ID_GUIA", param.getGuiaId());
            processStored.setParameter("NU_ID_GUIA_DETALLE", param.getGuiaDetalleId());
            processStored.setParameter("TX_CODIGO_PLANTA", param.getCodigoPlanta());
            processStored.setParameter("NU_CANTIDAD", param.getCantidad());
            processStored.setParameter("NU_VOLUMEN", param.getVolumen());
            processStored.setParameter("TX_ESTADO_INGRESO", param.getEstadoIngreso());
            processStored.setParameter("NU_ID_FLUJO_ACTUAL", 0);
            processStored.setParameter("NU_INACTIVO", param.getInactive());
            processStored.setParameter("NU_ID_USUARIO_REGISTRO", param.getCreatedBy());
            processStored.setParameter("FE_FECHA_REGISTRO", param.getCreatedDate());
            processStored.setParameter("NU_ID_USUARIO_MODIFICACION", param.getModifyBy());
            processStored.setParameter("FE_FECHA_MODIFICACION", param.getModifyDate());
            processStored.setParameter("NU_ID_PARENT_INGRESO", param.getParentIngresoId());
            processStored.setParameter("NU_DIAMETRO_MENOR", param.getDiametroMenor());
            processStored.setParameter("NU_DIAMETRO_MAYOR", param.getDiametroMayor());
            processStored.setParameter("NU_LARGO", param.getLargo());
            processStored.setParameter("NU_ID_USUARIO_CONSUMO", param.getUserConsumo());
            processStored.setParameter("NU_ID_USUARIO_RETROZADO", param.getUserRetrozado());
            processStored.setParameter("TX_OBSERVACION", param.getObservacion());
            processStored.setParameter("FE_FECHA_CONSUMO", param.getFechaConsumo());
            processStored.setParameter("FE_FECHA_RETROZADO", param.getFechaRetrozado());
            processStored.setParameter("FE_FECHA_TRANSFORMACION", param.getFechaTransformacion());
            processStored.setParameter("NU_ID_USUARIO_TRANSFORMACION", param.getUserTransformacion());
            processStored.setParameter("TX_OBSERVACION_RETROZADO", param.getObservacionRetrozado());
            processStored.setParameter("NU_ID_PROVEEDOR", param.getIdProveedor());
            processStored.setParameter("NU_ID_PRODUCCION", param.getProduccionId());
            processStored.setParameter("NU_ID_LOTE", param.getLoteId());
            processStored.setParameter("TX_OBSERVACION_INGRESO", param.getObservacionIngreso());
            processStored.setParameter("NU_ID_GUIA_DETALLE_DESPACHO", param.getDespachoGuiaDetalleId());
            processStored.setParameter("NU_ID_SISTEMA_ORIGEN", 1);
            processStored.setParameter("NU_ID_LOP_INGRESO_ORIGEN", param.getIngresoId());
            processStored.setParameter("FE_FECHA_ACTUALIZACION_ORIGEN", null);

            processStored.execute();

            spResult = (Integer) processStored.getOutputParameterValue("NU_ID_LOP_INGRESO_RESPUESTA");
            spCodRespuesta = (String) processStored.getOutputParameterValue("CO_RESPUESTA");
            spMensRespuesta = (String) processStored.getOutputParameterValue("DE_RESPUESTA");
            System.out.println("spResul: "+spResult);

            idCab = idCab + ","+param.getIngresoId();

            response.setData(spResult);
            response.setSuccess(true);
            response.setMessage("Se registró la información correctamente.");

            if(spCodRespuesta.equals("10001")){
                response.setData(spResult);
                response.setSuccess(true);
                response.setCodigo(Integer.parseInt(spCodRespuesta));
                response.setMessage(spMensRespuesta);
                response.setInformacion(idCab);

            }else{

                response.setSuccess(false);
                response.setData(null);
                response.setCodigo(Integer.parseInt(spCodRespuesta));
                response.setMessage(spMensRespuesta);
            }
            return  response;

        } catch (Exception e) {
            log.error("IntegracionTituloHabilitanteRepositoryImpl - registrarLopIngreso"+"Ocurrió un error :" + e.getMessage());

            response.setData(null);
            response.setSuccess(false);
            response.setMessageExeption("Error: "+e.getMessage());

            return  response;
        }
    }

    @Override
    public ResultClassEntity registrarLopLoteCodigo(LopLoteCodigoResponse param) throws Exception {

        String spResult;
        String spCodRespuesta="", spMensRespuesta="", idCab="";
        ResultClassEntity response= new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("Integracion.PA_LOTE_CODIGO_REGISTRAR");

            processStored.registerStoredProcedureParameter("NU_ANHO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_ESTABLECIMIENTO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_CODIGO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_REGISTRO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_REGISTRO", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_MODIFICACION", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_MODIFICACION", Date.class, ParameterMode.IN);

            processStored.registerStoredProcedureParameter("CO_RESPUESTA",String.class, ParameterMode.OUT);
            processStored.registerStoredProcedureParameter("DE_RESPUESTA",String.class, ParameterMode.OUT);

            SpUtil.enableNullParams(processStored);

            processStored.setParameter("NU_ANHO", param.getNuAnho());
            processStored.setParameter("NU_ID_ESTABLECIMIENTO", param.getNuEstablecimientoId());
            processStored.setParameter("NU_CODIGO", param.getNuCodigo());
            processStored.setParameter("NU_ID_USUARIO_REGISTRO", param.getNuIdUsuarioRegistro());
            processStored.setParameter("FE_FECHA_REGISTRO", param.getFeFechaRegistro());
            processStored.setParameter("NU_ID_USUARIO_MODIFICACION", param.getNuIdUsuarioModificacion());
            processStored.setParameter("FE_FECHA_MODIFICACION", param.getFeFechaModificacion());

            processStored.execute();

            spResult = (String) processStored.getOutputParameterValue("CO_RESPUESTA");
            spCodRespuesta = (String) processStored.getOutputParameterValue("CO_RESPUESTA");
            spMensRespuesta = (String) processStored.getOutputParameterValue("DE_RESPUESTA");
            System.out.println("spResul: "+spResult);

            idCab = idCab + ","+param.getNuEstablecimientoId();

            response.setData(spResult);
            response.setSuccess(true);
            response.setMessage("Se registró la información correctamente.");

            if(spCodRespuesta.equals("10001")){
                response.setData(spResult);
                response.setSuccess(true);
                response.setCodigo(Integer.parseInt(spCodRespuesta));
                response.setMessage(spMensRespuesta);
                response.setInformacion(idCab);

            }else{

                response.setSuccess(false);
                response.setData(null);
                response.setCodigo(Integer.parseInt(spResult));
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

    @Override
    public ResultClassEntity registrarLopProveedor(LopProveedorResponse param) throws Exception {

        Integer spResult;
        String spCodRespuesta="", spMensRespuesta="", idCab="";
        ResultClassEntity response= new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("Integracion.PA_LOP_PROVEEDOR_REGISTRAR");

            processStored.registerStoredProcedureParameter("NU_ID_ESTABLECIMIENTO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_RUC", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_NUMERO_CONTRATO", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_PLAN_MANEJO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_SUNAT_RUC_ESTADO", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_SUNAT_RUC_CONDICION", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_SUNAT_ESTADO_FECHA", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_ESTADO", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_REGISTRO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_REGISTRO", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_MODIFICACION", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_MODIFICACION", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_NUMERO_PROVEEDOR", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_ID_ORIGEN_RECURSO", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_RESOLUCION", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_ESTABLECIMIENTO_ORIGEN", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_PARENT_PROVEEDOR", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_SISTEMA_ORIGEN", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_LOP_PROVEEDOR_ORIGEN", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_ACTUALIZACION_ORIGEN", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_PLAN_ORIGEN", Integer.class, ParameterMode.IN);

            processStored.registerStoredProcedureParameter("NU_ID_LOP_PROVEEDOR_RESPUESTA", Integer.class, ParameterMode.OUT);
            processStored.registerStoredProcedureParameter("CO_RESPUESTA",String.class, ParameterMode.OUT);
            processStored.registerStoredProcedureParameter("DE_RESPUESTA",String.class, ParameterMode.OUT);

            SpUtil.enableNullParams(processStored);

            processStored.setParameter("NU_ID_ESTABLECIMIENTO", param.getEstablecimientoId());
            processStored.setParameter("TX_RUC", param.getRuc());
            processStored.setParameter("TX_NUMERO_CONTRATO", param.getContratoNo());
            processStored.setParameter("NU_ID_PLAN_MANEJO", param.getPlanId());
            processStored.setParameter("TX_SUNAT_RUC_ESTADO", param.getSunatRucEstado());
            processStored.setParameter("TX_SUNAT_RUC_CONDICION", param.getSunatRucCondicion());
            processStored.setParameter("FE_SUNAT_ESTADO_FECHA", param.getSunatStatusFecha());
            processStored.setParameter("TX_ESTADO", param.getEstado());
            processStored.setParameter("NU_ID_USUARIO_REGISTRO", param.getCreatedBy());
            processStored.setParameter("FE_FECHA_REGISTRO", param.getCreatedDate());
            processStored.setParameter("NU_ID_USUARIO_MODIFICACION", param.getModifyBy());
            processStored.setParameter("FE_FECHA_MODIFICACION", param.getModifyDate());
            processStored.setParameter("NU_NUMERO_PROVEEDOR", param.getNumProveedor());
            processStored.setParameter("TX_ID_ORIGEN_RECURSO", param.getOrigenRecursoId());
            processStored.setParameter("TX_RESOLUCION", param.getResolucion());
            processStored.setParameter("NU_ID_ESTABLECIMIENTO_ORIGEN", param.getEstablecimientoOrigenId());
            processStored.setParameter("NU_ID_PARENT_PROVEEDOR", param.getParentId());
            processStored.setParameter("NU_ID_SISTEMA_ORIGEN", 1);
            processStored.setParameter("NU_ID_LOP_PROVEEDOR_ORIGEN", param.getProveedorId());
            processStored.setParameter("FE_FECHA_ACTUALIZACION_ORIGEN", null);
            processStored.setParameter("NU_ID_PLAN_ORIGEN", param.getPlanIdOrigen());

            processStored.execute();

            spResult = (Integer) processStored.getOutputParameterValue("NU_ID_LOP_PROVEEDOR_RESPUESTA");
            spCodRespuesta = (String) processStored.getOutputParameterValue("CO_RESPUESTA");
            spMensRespuesta = (String) processStored.getOutputParameterValue("DE_RESPUESTA");
            System.out.println("spResul: "+spResult);

            idCab = idCab + ","+param.getProveedorId();

            response.setData(spResult);
            response.setSuccess(true);
            response.setMessage("Se registró la información correctamente.");

            if(spCodRespuesta.equals("10001")){
                response.setData(spResult);
                response.setSuccess(true);
                response.setCodigo(Integer.parseInt(spCodRespuesta));
                response.setMessage(spMensRespuesta);
                response.setInformacion(idCab);

            }else{

                response.setSuccess(false);
                response.setData(null);
                response.setCodigo(Integer.parseInt(spCodRespuesta));
                response.setMessage(spMensRespuesta);
            }
            return  response;

        } catch (Exception e) {
            log.error("IntegracionTituloHabilitanteRepositoryImpl - registrarLopProveedor"+"Ocurrió un error :" + e.getMessage());

            response.setData(null);
            response.setSuccess(false);
            response.setMessageExeption("Error: "+e.getMessage());

            return  response;
        }
    }

    @Override
    public ResultClassEntity registrarLopRegistro(LopRegistroResponse param) throws Exception {

        Integer spResult;
        String spCodRespuesta="", spMensRespuesta="", idCab="";
        ResultClassEntity response= new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("Integracion.PA_LOP_REGISTRO_REGISTRAR");

            processStored.registerStoredProcedureParameter("TX_NUMERO_REGISTRO", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_ESTABLECIMIENTO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("TX_DESCRIPCION", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ESTADO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_REGISTRO_LOP", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_REGISTRO", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_USUARIO_MODIFICACION", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_REGISTRO", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_MODIFICACION", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_SISTEMA_ORIGEN", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NU_ID_LOP_REGISTRO_ORIGEN", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FE_FECHA_ACTUALIZACION_ORIGEN", Date.class, ParameterMode.IN);

            processStored.registerStoredProcedureParameter("NU_ID_LOP_REGISTRO_RESPUESTA", Integer.class, ParameterMode.OUT);
            processStored.registerStoredProcedureParameter("CO_RESPUESTA",String.class, ParameterMode.OUT);
            processStored.registerStoredProcedureParameter("DE_RESPUESTA",String.class, ParameterMode.OUT);

            SpUtil.enableNullParams(processStored);

            processStored.setParameter("TX_NUMERO_REGISTRO", param.getNumeroRegistro());
            processStored.setParameter("NU_ID_ESTABLECIMIENTO", param.getEstablecimientoId());
            processStored.setParameter("TX_DESCRIPCION", param.getDescripcion());
            processStored.setParameter("NU_ESTADO", param.getEstado());
            processStored.setParameter("FE_FECHA_REGISTRO_LOP", param.getFechaRegistro());
            processStored.setParameter("NU_ID_USUARIO_REGISTRO", param.getCreatedBy());
            processStored.setParameter("NU_ID_USUARIO_MODIFICACION", param.getModifyBy());
            processStored.setParameter("FE_FECHA_REGISTRO", param.getCreatedDate());
            processStored.setParameter("FE_FECHA_MODIFICACION", param.getModifyDate());
            processStored.setParameter("NU_ID_SISTEMA_ORIGEN", 1);
            processStored.setParameter("NU_ID_LOP_REGISTRO_ORIGEN", param.getRegistroId());
            processStored.setParameter("FE_FECHA_ACTUALIZACION_ORIGEN", null);
            processStored.execute();

            spResult = (Integer) processStored.getOutputParameterValue("NU_ID_LOP_REGISTRO_RESPUESTA");
            spCodRespuesta = (String) processStored.getOutputParameterValue("CO_RESPUESTA");
            spMensRespuesta = (String) processStored.getOutputParameterValue("DE_RESPUESTA");
            System.out.println("spResul: "+spResult);

            idCab = idCab + ","+param.getRegistroId();

            response.setData(spResult);
            response.setSuccess(true);
            response.setMessage("Se registró la información correctamente.");

            if(spCodRespuesta.equals("10001")){
                response.setData(spResult);
                response.setSuccess(true);
                response.setCodigo(Integer.parseInt(spCodRespuesta));
                response.setMessage(spMensRespuesta);
                response.setInformacion(idCab);

            }else{

                response.setSuccess(false);
                response.setData(null);
                response.setCodigo(Integer.parseInt(spCodRespuesta));
                response.setMessage(spMensRespuesta);
            }
            return  response;

        } catch (Exception e) {
            log.error("IntegracionTituloHabilitanteRepositoryImpl - registrar LopRegistro"+"Ocurrió un error :" + e.getMessage());

            response.setData(null);
            response.setSuccess(false);
            response.setMessageExeption("Error: "+e.getMessage());

            return  response;
        }
    }

}

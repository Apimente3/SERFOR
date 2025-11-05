package pe.gob.serfor.mcsniffs.repository.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.entity.ManejoBosqEntity;
import pe.gob.serfor.mcsniffs.entity.ManejoBosqueEspecieEntity;
import pe.gob.serfor.mcsniffs.entity.OrdenProduccionEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.ManejoBosqueEspecieRepository;
import pe.gob.serfor.mcsniffs.repository.OrdenProduccionRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;

import pe.gob.serfor.mcsniffs.entity.ProdTerminadoEntity;
@Repository("repositoryOrdenProduccion")
public class OrdenProduccionRepositoryImpl extends JdbcDaoSupport implements OrdenProduccionRepository{

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(OrdenProduccionRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;
    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }

    @Override
    public ResultClassEntity RegistrarOrdenProduccion(List<OrdenProduccionEntity> param) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        List<OrdenProduccionEntity> list = new ArrayList<OrdenProduccionEntity>();
        try{
            for(OrdenProduccionEntity p:param){

            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("Sincronizacion.pa_OrdenProduccion_Registrar");

            processStored.registerStoredProcedureParameter("idOrdenDesktop", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaConsumo", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idResolucion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("observacion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("estado", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaRegistro", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioModificacion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaModificacion", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaElimina", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idSincronizacion", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idOrdenDesktop", p.getIdOrdenDesktop());
            processStored.setParameter("fechaConsumo", p.getFechaConsumo());
            processStored.setParameter("idResolucion", p.getIdResolucion());
            processStored.setParameter("idPlanManejo", p.getIdPlanManejo());
            processStored.setParameter("observacion", p.getObservacion());
            processStored.setParameter("estado", p.getEstado());
            processStored.setParameter("idUsuarioRegistro", p.getIdUsuarioRegistro());
            processStored.setParameter("fechaRegistro", p.getFechaRegistro());
            processStored.setParameter("idUsuarioModificacion", p.getIdUsuarioModificacion());
            processStored.setParameter("fechaModificacion", p.getFechaModificacion());
            processStored.setParameter("idUsuarioElimina", p.getIdUsuarioElimina());
            processStored.setParameter("fechaElimina", p.getFechaElimina());
            processStored.setParameter("idSincronizacion", p.getIdSincronizacion());
            processStored.execute();
            List<Object[]> spResult_ =processStored.getResultList();
            if (spResult_.size() >= 1) {
                for (Object[] row : spResult_) {
                    OrdenProduccionEntity obj = new OrdenProduccionEntity() ;
                    obj.setIdOrdenProduccion((Integer) row[0]);
                    obj.setIdOrdenDesktop((Integer) row[1]);
                    obj.setFechaConsumo((Date) row[2]);
                    obj.setIdResolucion((Integer) row[3]);
                    obj.setEstado((String) row[4]);
                    obj.setIdUsuarioRegistro((Integer) row[5]);
                    obj.setFechaRegistro((Date) row[6]);
                    obj.setIdUsuarioModificacion((Integer) row[7]);
                    obj.setFechaModificacion((Date) row[8]);
                    obj.setIdUsuarioElimina((Integer) row[9]);
                    obj.setFechaElimina((Date) row[10]);
                    obj.setIdSincronizacion((Integer) row[11]);
                    list.add(obj);
                  }
               }
            }
            result.setData(list);
            result.setSuccess(true);
            result.setMessage("Se registró Orden Produccion correctamente.");
            return  result;
        }
        catch (Exception e){
            log.error("OrdenProduccionRepositoryImpl - registrarOrdenProduccion"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }



    @Override
    public ResultClassEntity ListarOrdenProduccion(OrdenProduccionEntity ordenProduccion) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try{
            List<OrdenProduccionEntity> list = new ArrayList<OrdenProduccionEntity>();
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("Sincronizacion.pa_OrdenProduccion_Listar");
            processStored.registerStoredProcedureParameter("idOrdenProduccion", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idOrdenProduccion", ordenProduccion.getIdOrdenProduccion());
            processStored.execute();
            
            List<Object[]> spResult_ =processStored.getResultList();

            if (spResult_.size() >= 1) {
                for (Object[] row : spResult_) {
                    OrdenProduccionEntity obj = new OrdenProduccionEntity() ;
                    obj.setIdOrdenProduccion((Integer) row[0]);
                    obj.setIdOrdenDesktop((Integer) row[1]);
                    obj.setFechaConsumo((Date) row[2]);
                    obj.setIdResolucion((Integer) row[3]);
                    obj.setEstado((String) row[4]);
                    obj.setIdUsuarioRegistro((Integer) row[5]);
                    obj.setFechaRegistro((Date) row[6]);
                    obj.setIdUsuarioModificacion((Integer) row[7]);
                    obj.setFechaModificacion((Date) row[8]);
                    obj.setIdUsuarioElimina((Integer) row[9]);
                    obj.setFechaElimina((Date) row[10]);
                    list.add(obj);
                }
            }

            result.setData(list);
            result.setSuccess(true);
            result.setMessage("Se registró la Orden Produccion correctamente.");
            return  result;
        } catch (Exception e) {
            log.error("OrdenProduccionRepositoryImpl - listarOrdenProduccion"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage(
                    "Ocurrió un error. No se pudo registrar la Orden Produccion");
            result.setInnerException(e.getMessage());
            return result;
        }
    }

    @Override               
    public ResultClassEntity registrarOrdenProduccionProductoTerminado(List<ProdTerminadoEntity> item) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        List<ProdTerminadoEntity> list = new ArrayList<ProdTerminadoEntity>();

           
        try {
            for(ProdTerminadoEntity p:item){
            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("Aprovechamiento.pa_OrdenProduccionProductoTerminado_Registrar");
            processStored.registerStoredProcedureParameter("idProdTerminadoDesktop", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idOrdProduccion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idSincronizacion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("trozas", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("volumen", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("cantidad", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("volumentransformado", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoProducto", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("espesor", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("ancho", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("longitud", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idListaProdTerminado", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaProdTerminado", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idCensoForestalDetalle", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("diametroMA", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("diametroME", BigDecimal.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("estado", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaRegistro", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioModificacion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaModificacion", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaElimina", Date.class, ParameterMode.IN);
            

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idProdTerminadoDesktop", p.getIdProdTerminadoDesktop());
            processStored.setParameter("idOrdProduccion", p.getIdOrdProduccion());
            processStored.setParameter("idSincronizacion", p.getIdSincronizacion());
            processStored.setParameter("trozas", p.getTrozas());
            processStored.setParameter("volumen", p.getVolumen());
            processStored.setParameter("cantidad", p.getCantidad());
            processStored.setParameter("volumentransformado", p.getVolumentransformado());
            processStored.setParameter("tipoProducto", p.getTipoProducto());
            processStored.setParameter("espesor", p.getEspesor());
            processStored.setParameter("ancho", p.getAncho());
            processStored.setParameter("longitud", p.getLongitud());
            processStored.setParameter("idListaProdTerminado", p.getIdListaProductoTerminado());
            processStored.setParameter("fechaProdTerminado", p.getFechaProdTerminado());
            processStored.setParameter("idCensoForestalDetalle", p.getIdCensoForestalDetalle());
            processStored.setParameter("diametroMA", p.getDiametroMayor());
            processStored.setParameter("diametroME", p.getDiametroMenor());
            processStored.setParameter("estado", p.getEstado());
            processStored.setParameter("idUsuarioRegistro", p.getIdUsuarioRegistro());
            processStored.setParameter("fechaRegistro", p.getFechaRegistro());
            processStored.setParameter("idUsuarioModificacion", p.getIdUsuarioModificacion());
            processStored.setParameter("fechaModificacion", p.getFechaModificacion());
            processStored.setParameter("idUsuarioElimina", p.getIdUsuarioElimina());
            processStored.setParameter("fechaElimina", p.getFechaElimina());
            processStored.execute();
            
            }
            result.setSuccess(true);
            result.setMessage("Se registró la Orden Produccion Producto Terminado correctamente.");
            return result;
        } catch (Exception e) {
            log.error("OrdenProduccionRepositoryImpl - registrarOrdenProduccionProductoTerminado"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage(
                    "Ocurrió un error. No se pudo registrar la Orden Produccion Producto Terminado - Rep.Impl.");
            result.setInnerException(e.getMessage());
            return result;
        }
    }

    @Override
    public ResultClassEntity listarOrdenProduccionProductoTerminado(ProdTerminadoEntity param) {
        ResultClassEntity result = new ResultClassEntity();
        try{
            List<ProdTerminadoEntity> list  = new ArrayList<ProdTerminadoEntity>();
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("Aprovechamiento.pa_OrdenProduccionProductoTerminado_Listar");
            processStored.registerStoredProcedureParameter("idProdTerminado", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idOrdProduccion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idSincronizacion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageNum", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageSize", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idProdTerminado", param.getIdProdTerminado());
            processStored.setParameter("idOrdProduccion", param.getIdOrdProduccion());
            processStored.setParameter("idSincronizacion", param.getIdSincronizacion());
            processStored.setParameter("pageNum", param.getPageNum());
            processStored.setParameter("pageSize", param.getPageSize());

            processStored.execute();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                for (Object[] row : spResult) {
                    ProdTerminadoEntity obj = new ProdTerminadoEntity();

                    obj.setIdProdTerminado((Integer) row[0]);
                    obj.setIdOrdProduccion(row[1]==null?null:(Integer) row[1]);
                    obj.setIdSincronizacion(row[2]==null?null:(Integer) row[2]);
                    obj.setIdListaProductoTerminado(row[3]==null?null:(Integer) row[3]);
                    obj.setTrozas(row[4]==null?null:(Integer) row[4]);
                    obj.setVolumen(row[5]==null?null:(BigDecimal) row[5]);
                    obj.setCantidad(row[6]==null?null:(Integer) row[6]);
                    obj.setVolumentransformado(row[7]==null?null:(BigDecimal) row[7]);
                    obj.setTipoProducto(row[8]==null?null:(Integer) row[8]);
                    obj.setEspesor(row[9]==null?null:(BigDecimal) row[9]);
                    obj.setAncho(row[10]==null?null:(BigDecimal) row[10]);
                    obj.setLongitud(row[11]==null?null:(BigDecimal) row[11]);
                    obj.setFechaProdTerminado(row[12]==null?null:(Date) row[12]);

                    obj.setNombreComun(row[14]==null?null:(String) row[14]);
                    obj.setNombreCientifico(row[15]==null?null:(String) row[15]);
                    list.add(obj);
                    result.setTotalRecord(row[13] == null ?null :(Integer) row[13]);
                    Date ts = obj.getFechaProdTerminado();
                    System.out.println("fecha--> "+ts);
                }
            }
            result.setData(list);
            result.setSuccess(true);
            result.setMessage("Se realizó la acción Listar Producto Terminado de la Orden de Producción correctamente.");
            return  result;
        }
        catch (Exception e){
            log.error("OrdenProduccionRepositoryImpl - listarOrdenProduccionProductoTerminado"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error. No se pudo realizar la acción Listar Producto Terminado de la Orden de Producción.");
            return  result;
        }
    }

    @Override
    public ResultClassEntity ListarOrdenProduccionweb(OrdenProduccionEntity ordenProduccion) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try{
            List<OrdenProduccionEntity> list = new ArrayList<OrdenProduccionEntity>();
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("[Aprovechamiento].[pa_ProductoTerminado_listar]");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idSincronizacion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageNum", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageSize", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", ordenProduccion.getIdPlanManejo());
            processStored.setParameter("idSincronizacion", ordenProduccion.getIdSincronizacion());
            processStored.setParameter("pageNum", ordenProduccion.getPageNum());
            processStored.setParameter("pageSize", ordenProduccion.getPageSize());
            processStored.execute();
            
            List<Object[]> spResult_ =processStored.getResultList();

            if (spResult_.size() >= 1) {
                for (Object[] row : spResult_) {
                    OrdenProduccionEntity obj = new OrdenProduccionEntity() ;
                    obj.setIdListaProductoTerminado((Integer) row[0]);
                    obj.setCantidadProducto((Integer) row[1]);
                    obj.setTitular((String) row[2]);
                    obj.setResolucion((String) row[3]);
                    obj.setIdOrdenProductoTerminado((Integer) row[4]);
                    obj.setCodigoListaProductoTerminado((String) row[5]);
                    obj.setIdPlanManejo((Integer) row[6]);
                    list.add(obj);
                }
            }

            result.setData(list);
            result.setSuccess(true);
            result.setMessage("Se listo la Orden Produccion correctamente.");
            return  result;
        } catch (Exception e) {
            log.error("OrdenProduccionRepositoryImpl - listarOrdenProduccionweb"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage(
                    "Ocurrió un error. No se pudo listar la Orden Produccion");
            result.setInnerException(e.getMessage());
            return result;
        }
    }
    @Override
    public ResultClassEntity listarOrdenProduccionProductoTerminadoWeb(ProdTerminadoEntity param) {
        ResultClassEntity result = new ResultClassEntity();
        try{
            List<ProdTerminadoEntity> list  = new ArrayList<ProdTerminadoEntity>();
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("[Aprovechamiento].[pa_ProductoTerminadoDetalle_listar]");
            processStored.registerStoredProcedureParameter("idListaProductoTerminado", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idSincronizacion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageNum", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageSize", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idListaProductoTerminado", param.getIdListaProductoTerminado());
            processStored.setParameter("idSincronizacion", param.getIdSincronizacion());
            processStored.setParameter("pageNum", param.getPageNum());
            processStored.setParameter("pageSize", param.getPageSize());
            processStored.execute();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1) {
                for (Object[] row : spResult) {
                    ProdTerminadoEntity obj = new ProdTerminadoEntity();

                    obj.setIdProdTerminado((Integer) row[0]);
                    obj.setNombreComun((String) row[1]);
                    obj.setNombreCientifico((String) row[2]);
                    obj.setNombreTipoProducto((String) row[3]);
                    obj.setLongitud(row[4]== null ? null :(BigDecimal) row[4]);
                    obj.setVolumen(row[5] == null ? null :(BigDecimal) row[5]);
                    obj.setDiametroMayor(row[6] == null ? null :(BigDecimal) row[6]);
                    obj.setDiametroMenor(row[7] == null ? null :(BigDecimal) row[7]);
                    obj.setIdEspecie((Integer) row[8]);
                    obj.setIdOrdProduccion((Integer) row[9]);
                    list.add(obj);
                }
            }
            result.setData(list);
            result.setSuccess(true);
            result.setMessage("Se Listo Correctamente");
            return  result;
        }
        catch (Exception e){
            log.error("OrdenProduccionRepositoryImpl - listarOrdenProduccionProductoTerminadoWeb"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }    
}

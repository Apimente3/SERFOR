package pe.gob.serfor.mcsniffs.repository.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.entity.ListaTrozaEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Tala.TalaDetalleDto;
import pe.gob.serfor.mcsniffs.repository.ListaTrozaRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Repository("listaTrozaRepository")
public class ListaTrozaRepositoryImpl extends JdbcDaoSupport implements ListaTrozaRepository {

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(ListaTrozaRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;
    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }


    @Override
    public ResultClassEntity listarListaTroza(ListaTrozaEntity obj){
        ResultClassEntity result = new ResultClassEntity();
        List<ListaTrozaEntity> lista = new ArrayList<>();

        try{
            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("Aprovechamiento.pa_ListaTroza_Listar");

            processStored.registerStoredProcedureParameter("idListaTroza", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idNumeroListaTrozaDesktop", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idSincronizacion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageNum", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageSize", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idListaTroza", obj.getIdListaTroza());
            processStored.setParameter("idNumeroListaTrozaDesktop", obj.getIdNumeroListaTrozaDesktop());
            processStored.setParameter("idSincronizacion", obj.getIdSincronizacion());
            processStored.setParameter("idPlanManejo", obj.getIdPlanManejo());
            processStored.setParameter("pageNum", obj.getPageNum());
            processStored.setParameter("pageSize", obj.getPageSize());

            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if (spResult != null && !spResult.isEmpty()) {
                ListaTrozaEntity c = null;

                for (Object[] row : spResult) {
                    c = new ListaTrozaEntity();
                    c.setIdListaTroza(row[0] == null ? null : (Integer) row[0]);
                    c.setIdNumeroListaTrozaDesktop(row[1] == null ? null : (Integer) row[1]);
                    c.setIdTala(row[2] == null ? null : (Integer) row[2]);
                    c.setIdSincronizacion(row[3] == null ? null : (Integer) row[3]);
                    c.setCodigo(row[4] == null ? null : (String) row[4]);
                    c.setVolumen(row[5] == null ? null : (BigDecimal) row[5]);
                    c.setTitular(row[6] == null ? null : (String) row[6]);
                    c.setIdPlanManejo(row[7] == null ? null : (Integer) row[7]);
                    c.setNumResolucion(row[8] == null ? null : (String) row[8]);
                    c.setIdGuiaTransForestal(row[9] == null ? null : (Integer) row[9]);
                    c.setGuiaEmision(row[10] == null ? null : (String) row[10]);
                    c.setEstado(row[11] == null ? null : (String) row[11]);

                    c.setGuiaTranspForestal(row[12] == null ? null : (String) row[12]);
                    lista.add(c);

                    //result.setTotalRecord(row[5] == null ?null :(Integer) row[5]);
                }
            }
            result.setData(lista);
            result.setSuccess(true);
            result.setMessage("Se obtuvo las listas de trozas correctamente.");
            return result;

        }catch (Exception e) {
            log.error("ListaTrozaRepositoryImpl - listarListaTroza"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error. No se pudo obtener las listas de trozas");
            return result;
        }
    }

    @Override
    public ResultClassEntity listarTrozaConsumida(ListaTrozaEntity obj){
        ResultClassEntity result = new ResultClassEntity();
        List<ListaTrozaEntity> lista = new ArrayList<>();

        try{
            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("[Aprovechamiento].[pa_ListaTrozasConsumidas_Listar]");

            processStored.registerStoredProcedureParameter("idOrdProduccion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idSincronizacion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageNum", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageSize", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idOrdProduccion", obj.getIdOrdProduccion());
            processStored.setParameter("idSincronizacion", obj.getIdSincronizacion());
            processStored.setParameter("pageNum", obj.getPageNum());
            processStored.setParameter("pageSize", obj.getPageSize());

            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if (spResult != null && !spResult.isEmpty()) {
                ListaTrozaEntity c = null;

                for (Object[] row : spResult) {
                    c = new ListaTrozaEntity();
                    c.setIdTala(row[0] == null ? null : (Integer) row[0]);
                    c.setIdOrdProduccion(row[1] == null ? null : (Integer) row[1]);
                    c.setEspecie(row[2] == null ? null : (String) row[2]);
                    c.setDimensiones(row[3] == null ? null : (String) row[3]);
                    c.setVolumen(row[4] == null ? null : (BigDecimal) row[4]);
                    c.setCodigoArbol(row[5] == null ? null : (String) row[5]);
                    c.setFechaTrozado(row[6] == null ? null : (Date) row[6]);
                    c.setNombreComun(row[7] == null ? null : (String) row[7]);
                    c.setNombreCientifico(row[8] == null ? null : (String) row[8]);

                    c.setDiametroMayor(row[4] == null ? null : (BigDecimal) row[9]);
                    c.setDiametroMenor(row[4] == null ? null : (BigDecimal) row[10]);

                    lista.add(c);

                    //result.setTotalRecord(row[5] == null ?null :(Integer) row[5]);
                }
            }
            result.setData(lista);
            result.setSuccess(true);
            result.setMessage("Se obtuvo las listas de trozas Consumidas correctamente.");
            return result;

        }catch (Exception e) {
            log.error("ListaTrozaRepositoryImpl - listarTrozaConsumida"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error. No se pudo obtener las listas de trozas Consumidas");
            return result;
        }
    }

    @Override
    public ResultClassEntity registrarListaTroza(List<ListaTrozaEntity> listaTrozaEntityList) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        List<ListaTrozaEntity> list = new ArrayList<ListaTrozaEntity>();
        try{
            for(ListaTrozaEntity p:listaTrozaEntityList){

                StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("Sincronizacion.pa_Lista_Troza_Registrar");
                processStored.registerStoredProcedureParameter("idNumeroListaTrozaDesktop", Integer.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("idTala", Integer.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("codigo", String.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("estado", String.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("fechaRegistro", Date.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("idUsuarioModificacion", Integer.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("fechaModificacion", Date.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("fechaElimina", Date.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("idSincronizacion", Integer.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("idGuiaTransForestal", Integer.class, ParameterMode.IN);
                SpUtil.enableNullParams(processStored);
                processStored.setParameter("idNumeroListaTrozaDesktop", p.getIdNumeroListaTrozaDesktop());
                processStored.setParameter("idTala", p.getIdTala());
                processStored.setParameter("codigo", p.getCodigo());
                processStored.setParameter("estado", p.getEstado());
                processStored.setParameter("idUsuarioRegistro", p.getIdUsuarioRegistro());
                processStored.setParameter("fechaRegistro", p.getFechaRegistro());
                processStored.setParameter("idUsuarioModificacion", p.getIdUsuarioModificacion());
                processStored.setParameter("fechaModificacion", p.getFechaModificacion());
                processStored.setParameter("idUsuarioElimina", p.getIdUsuarioElimina());
                processStored.setParameter("fechaElimina", p.getFechaElimina());
                processStored.setParameter("idSincronizacion", p.getIdSincronizacion());
                processStored.setParameter("idPlanManejo", p.getIdPlanManejo());
                processStored.setParameter("idGuiaTransForestal", p.getIdGuiaTransForestal());
                processStored.execute();
                List<Object[]> spResult_ =processStored.getResultList();
                if (spResult_.size() >= 1) {
                    for (Object[] row : spResult_) {
                        ListaTrozaEntity obj = new ListaTrozaEntity() ;
                        obj.setIdListaTroza((Integer) row[0]);
                        obj.setIdNumeroListaTrozaDesktop((Integer) row[1]);
                        obj.setIdTala((Integer) row[2]);
                        obj.setEstado((String) row[3]);
                        obj.setCodigo((String) row[4]);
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
            result.setMessage("Se registró la lista de troza correctamente.");
            return  result;
        }
        catch (Exception e){
            log.error("ListaTrozaRepositoryImpl - registrarListaTroza"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }

    @Override
    public ResultClassEntity listarListaTrozaDetalle(ListaTrozaEntity obj){
        ResultClassEntity result = new ResultClassEntity();
        List<TalaDetalleDto> lista = new ArrayList<>();

        try{
            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("[Sincronizacion].[pa_ListaTrozaDetalle_Listar]");

            processStored.registerStoredProcedureParameter("idListaTroza", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idNumeroListaTrozaDesktop", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idSincronizacion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageNum", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageSize", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idListaTroza", obj.getIdListaTroza());
            processStored.setParameter("idNumeroListaTrozaDesktop", obj.getIdNumeroListaTrozaDesktop());
            processStored.setParameter("idSincronizacion", obj.getIdSincronizacion());
            processStored.setParameter("idPlanManejo", obj.getIdPlanManejo());
            processStored.setParameter("pageNum", obj.getPageNum());
            processStored.setParameter("pageSize", obj.getPageSize());

            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if (spResult != null && !spResult.isEmpty()) {
                TalaDetalleDto c = null;

                for (Object[] row : spResult) {
                    c = new TalaDetalleDto();
                    c.setIdCensoForestalDetalle(row[0] == null ? null : (Integer) row[0]);
                    c.setIdCensoForestal(row[1] == null ? null : (Integer) row[1]);
                    c.setIdPlanManejo(row[2] == null ? null : (Integer) row[2]);
                    c.setIdTalaDetCab(row[3] == null ? null : (Integer) row[3]);
                    c.setNombreComun(row[4] == null ? null : (String) row[4]);
                    c.setNombreCientifico(row[5] == null ? null : (String) row[5]);
                    c.setCodigoArbol(row[6] == null ? null : (String) row[6]);
                    c.setDiametroMa(row[7] == null ? null : (BigDecimal) row[7]);
                    c.setDiametroMe(row[8] == null ? null : (BigDecimal) row[8]);
                    c.setLongitud(row[9] == null ? null : (BigDecimal) row[9]);
                    c.setVolumen(row[10] == null ? null : (BigDecimal) row[10]);
                    c.setFechaTrozado(row[11] == null ? null : (Date) row[11]);
                    c.setTipoProducto(row[12] == null ? null : (String) row[12]);
                    c.setCantidad(row[13] == null ? null : (String) row[13]);
                    c.setPresentacion(row[14] == null ? null : (String) row[14]);
                    c.setUnidadMedida(row[15] == null ? null : (String) row[15]);
                    c.setIdTalaDet(row[16] == null ? null : (Integer) row[16]);

                    c.setCodigoTroza(row[17] == null? null : (String) row[17]);
                    lista.add(c);
                }
            }
            result.setData(lista);
            result.setSuccess(true);
            result.setMessage("Se obtuvo las listas de trozas detalle correctamente.");
            return result;

        }catch (Exception e) {
            log.error("ListaTrozaRepositoryImpl - listarListaTrozaDetalle"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error. No se pudo obtener las listas de trozas detalle");
            return result;
        }
    }
}

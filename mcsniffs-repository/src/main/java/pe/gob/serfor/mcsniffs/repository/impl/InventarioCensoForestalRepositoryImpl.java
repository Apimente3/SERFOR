package pe.gob.serfor.mcsniffs.repository.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.InventarioCensoDetalleDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.InventarioCensoSincronizarDto;
import pe.gob.serfor.mcsniffs.entity.InventarioCensoForestalDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.InventarioCensoForestalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.repository.InventarioCensoForestalRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Repository
public class InventarioCensoForestalRepositoryImpl implements InventarioCensoForestalRepository {
    private static final Logger log = LogManager.getLogger(InventarioCensoForestalRepositoryImpl.class);
    @PersistenceContext
    private EntityManager em;
    @Override
    public ResultEntity eliminarInventarioCensoforestal(Integer idPlanManejo, String tipo, Integer idUsuario) throws Exception {
        ResultEntity result = new ResultEntity();
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_INVENTARIOCENSO_FORESTAL_ELIMINAR");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("tipo", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idUsuario", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("resultado", Integer.class, ParameterMode.INOUT);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("tipo", tipo);
        processStored.setParameter("idUsuario", idUsuario);
        try {
            // Execute query
            processStored.execute();

            Integer resultado = (Integer) processStored.getOutputParameterValue("resultado");
            result.setItem(resultado);
            result.setIsSuccess(true);
            result.setMessage("Se lista la información correctamente.");
            return result;

        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - eliminarInventarioCensoforestal" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public ResultEntity eliminarInventarioCensoforestalDema(Integer idPlanManejo, String tipo, Integer idUsuario) throws Exception {
        ResultEntity result = new ResultEntity();
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_INVENTARIOCENSO_FORESTAL_ELIMINAR");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("tipo", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idUsuario", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("resultado", Integer.class, ParameterMode.INOUT);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("tipo", tipo);
        processStored.setParameter("idUsuario", idUsuario);
        try {
            // Execute query
            processStored.execute();

            Integer resultado = (Integer) processStored.getOutputParameterValue("resultado");
            result.setItem(resultado);
            result.setIsSuccess(true);
            result.setMessage("Se lista la información correctamente.");
            return result;

        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - eliminarInventarioCensoforestal" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }



    @Override
    public ResultEntity consultarInventarioCensoforestalActivo(Integer idPlanManejo, String tipo) throws Exception {
        ResultEntity result = new ResultEntity();
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_INVENTARIOCENSO_FORESTAL_CONSULTAR_ACTIVO ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("tipo", String.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("tipo", tipo);
        try {
            // Execute query
            processStored.execute();

            List<InventarioCensoForestalEntity> inventarioCensoForestalList = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1){
                InventarioCensoForestalEntity es = null;
                for (Object[] row_: spResult){
                    es = new InventarioCensoForestalEntity();
                    es.setIdPlanManejo(row_[0]==null?null:(Integer) row_[0]);
                    es.setIdInvenCensoForestal(row_[1]==null?null:(Integer) row_[1]);
                    es.setCodigoMetodocarga(row_[2]==null?null:(Character) row_[2]);
                    es.setIdArchivo(row_[3]==null?null:(Integer) row_[3]);
                    es.setNombreArchivo(row_[4]==null?null:(String) row_[4]);
                    es.setObservacion(row_[5]==null?null:(String) row_[5]);
                    inventarioCensoForestalList.add(es);
                }
            }
            result.setData(inventarioCensoForestalList);
            result.setIsSuccess(true);
            result.setMessage("Se lista la información correctamente.");
            return result;

        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - consultarInventarioCensoforestalActivo" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public ResultEntity consultarInventarioCensoforestalActivoDema(Integer idPlanManejo, String tipo) throws Exception {
        ResultEntity result = new ResultEntity();
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.PA_INVENTARIOCENSO_FORESTAL_CONSULTAR_ACTIVO ");
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("tipo", String.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idPlanManejo", idPlanManejo);
        processStored.setParameter("tipo", tipo);
        try {
            // Execute query
            processStored.execute();

            List<InventarioCensoForestalEntity> inventarioCensoForestalList = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1){
                InventarioCensoForestalEntity es = null;
                for (Object[] row_: spResult){
                    es = new InventarioCensoForestalEntity();
                    es.setIdPlanManejo(row_[0]==null?null:(Integer) row_[0]);
                    es.setIdInvenCensoForestal(row_[1]==null?null:(Integer) row_[1]);
                    es.setCodigoMetodocarga(row_[2]==null?null:(Character) row_[2]);
                    es.setIdArchivo(row_[3]==null?null:(Integer) row_[3]);
                    es.setNombreArchivo(row_[4]==null?null:(String) row_[4]);
                    inventarioCensoForestalList.add(es);
                }
            }
            result.setData(inventarioCensoForestalList);
            result.setIsSuccess(true);
            result.setMessage("Se lista la información correctamente.");
            return result;

        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - consultarInventarioCensoforestalActivoDema" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }


    @Override
    public ResultEntity listarEspecieInventarioCensoForestal(Integer idPlanManejo) throws Exception {
        ResultEntity result = new ResultEntity();
        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_inventariocenso_forestal_listarEspecie");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", idPlanManejo);
            processStored.execute();
            List<InventarioCensoForestalDetalleEntity> inventarioCensoForestalList=new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1){
                
                InventarioCensoForestalDetalleEntity es = null;
                for (Object[] row_: spResult){
                    es = new InventarioCensoForestalDetalleEntity();
                    es.setFamilia(row_[0]==null?null:(String) row_[0]);
                    es.setIdNombreCientifico(row_[1]==null?null:(Integer) row_[1]);
                    BigDecimal dmc = (BigDecimal) row_[2];
                    es.setDmc(row_[2]==null?null:(Double) dmc.doubleValue());
                    inventarioCensoForestalList.add(es);
                }
            }
            result.setData(inventarioCensoForestalList);
            result.setIsSuccess(true);
            result.setMessage("Se lista la información correctamente.");
            return result;

        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - listarEspecieInventarioCensoForestal" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public ResultEntity listarEspecieSincronizado(Integer idPlanManejo) throws Exception {
        ResultEntity result = new ResultEntity();
        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_InventarioCensoForestalDetalle_ListarEspecies");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", idPlanManejo);
            processStored.execute();
            List<InventarioCensoSincronizarDto> inventarioCensoForestalList=new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1){
                
                InventarioCensoSincronizarDto item = null;
                for (Object[] row_: spResult){
                    item = new InventarioCensoSincronizarDto();
                    item.setIdInventarioCensoForestalDetalle(row_[0]==null?null:(Integer) row_[0]);
                    item.setCodigoArbol(row_[1]==null?null:(String) row_[1]);
                    item.setNombreCientifico(row_[2]==null?null:(String) row_[2]);
                    item.setTipoOperacion(row_[3]==null?null:(String) row_[3]);
                    item.setNombreOperacion(row_[4]==null?null:(String) row_[4]);
                    item.setNombreProducto(row_[5]==null?null:(String) row_[5]);
                    item.setCalidadFuste(row_[6]==null?null:(String) row_[6]);
                    BigDecimal dap = (BigDecimal) row_[7];
                    item.setDap(row_[7]==null?null:(Double) dap.doubleValue());
                    BigDecimal volumen = (BigDecimal) row_[8];
                    item.setVolumen(row_[8]==null?null:(Double) volumen.doubleValue());
                    inventarioCensoForestalList.add(item);
                }
            }
            result.setData(inventarioCensoForestalList);
            result.setIsSuccess(true);
            result.setMessage("Se lista la información correctamente.");
            return result;

        } catch (Exception e) {
            log.error("InventarioCensoForestalRepositoryImpl - listarEspecieSincronizado" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }
}

package pe.gob.serfor.mcsniffs.repository.impl;

 
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;

import pe.gob.serfor.mcsniffs.entity.LogAuditoriaEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.MesaPartes.MesaPartesDto;
import pe.gob.serfor.mcsniffs.repository.LogAuditoriaRepository;
import pe.gob.serfor.mcsniffs.repository.MesaPartesRepository;
import pe.gob.serfor.mcsniffs.repository.util.LogAuditoria;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

@Repository
public class MesaPartesRepositoryImpl extends JdbcDaoSupport implements MesaPartesRepository {
    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    @Autowired
    LogAuditoriaRepository logAuditoriaRepository;

    private static final Logger log = LogManager.getLogger(MesaPartesRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }


    @Override
    public List<MesaPartesDto> listarMesaPartes(MesaPartesDto dto) throws Exception {
      
        List<MesaPartesDto> lista = new ArrayList<MesaPartesDto>();

        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_MesaPartes_Listar");
            processStored.registerStoredProcedureParameter("idMesaPartes", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
           // processStored.registerStoredProcedureParameter("codigo", String.class, ParameterMode.IN);
            //processStored.registerStoredProcedureParameter("P_PAGENUM", Integer.class, ParameterMode.IN);
           // processStored.registerStoredProcedureParameter("P_PAGESIZE", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idMesaPartes",dto.getIdMesaPartes());
            processStored.setParameter("idPlanManejo",dto.getIdPlanManejo());
            //processStored.setParameter("codigo",dto.getCodigo());
            //processStored.setParameter("P_PAGENUM", dto.getPageNum());
           // processStored.setParameter("P_PAGESIZE", dto.getPageSize());

            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if(spResult!=null){
                MesaPartesDto temp = null;
                if (spResult.size() >= 1){
                    for (Object[] row : spResult) {

                        temp = new MesaPartesDto();
                        temp.setIdMesaPartes(row[0]==null?null:(Integer) row[0]);
                        temp.setIdPlanManejo(row[1]==null?null:(Integer) row[1]);
                        temp.setFechaPresentacion(row[2]==null?null:(Date) row[2]);
                        temp.setEstadoPlanManejoMesaPartes(row[3]==null?null:(String) row[3]);
                        temp.setFechaEstadoMesaPartes(row[4]==null?null:(Date) row[4]);
                        temp.setMaximoObs(row[5]==null?null:(String) row[5]);
                        temp.setNotificacion(row[6]==null?null:(String) row[6]);
                        temp.setFechaNotificacion(row[7]==null?null:(Date) row[7]);
                        temp.setCodigoTramite(row[8]==null?null:(String) row[8]);
                        temp.setRequisitoConforme(row[9]==null?null:(Boolean) row[9]);
                        temp.setEstado(String.valueOf(row[10]==null?null:(Character) row[10]));
                        temp.setIdUsuarioRegistro(row[11]==null?null:(Integer) row[11]);
                        temp.setFechaRegistro(row[12]==null?null:(Date) row[12]);
                        temp.setIdUsuarioModificacion(row[13]==null?null:(Integer) row[13]);
                        temp.setFechaModificacion(row[14]==null?null:(Date) row[14]);
                        temp.setIdUsuarioElimina(row[15]==null?null:(Integer) row[15]);
                        temp.setFechaElimina(row[16]==null?null:(Date) row[16]);
                        lista.add(temp);
                    }
                }
            }

            return lista;
        } catch (Exception e) {
            log.error("MesaPartesRepositoryImpl - listarMesaPartes"+"Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public List<MesaPartesDto> listarMesaParte(Integer idMesaPartes,Integer idPlanManejo) throws Exception {

        List<MesaPartesDto> lista = new ArrayList<MesaPartesDto>();

        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_MesaPartes_Listar");
            processStored.registerStoredProcedureParameter("idMesaPartes", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            // processStored.registerStoredProcedureParameter("codigo", String.class, ParameterMode.IN);
            //processStored.registerStoredProcedureParameter("P_PAGENUM", Integer.class, ParameterMode.IN);
            // processStored.registerStoredProcedureParameter("P_PAGESIZE", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idMesaPartes",idMesaPartes);
            processStored.setParameter("idPlanManejo",idPlanManejo);
            //processStored.setParameter("codigo",dto.getCodigo());
            //processStored.setParameter("P_PAGENUM", dto.getPageNum());
            // processStored.setParameter("P_PAGESIZE", dto.getPageSize());

            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if(spResult!=null){
                MesaPartesDto temp = null;
                if (spResult.size() >= 1){
                    for (Object[] row : spResult) {

                        temp = new MesaPartesDto();
                        temp.setIdMesaPartes(row[0]==null?null:(Integer) row[0]);
                        temp.setIdPlanManejo(row[1]==null?null:(Integer) row[1]);
                        temp.setFechaPresentacion(row[2]==null?null:(Date) row[2]);
                        temp.setEstadoPlanManejoMesaPartes(row[3]==null?null:(String) row[3]);
                        temp.setFechaPresentacion(row[4]==null?null:(Date) row[4]);
                        temp.setMaximoObs(row[5]==null?null:(String) row[5]);
                        temp.setNotificacion(row[6]==null?null:(String) row[6]);
                        temp.setFechaNotificacion(row[7]==null?null:(Date) row[7]);
                        temp.setCodigoTramite(row[8]==null?null:(String) row[8]);
                        temp.setRequisitoConforme(row[9]==null?null:(Boolean) row[9]);
                        temp.setEstado(row[10]==null?null:String.valueOf((Character) row[10]));
                        temp.setIdUsuarioRegistro(row[11]==null?null:(Integer) row[11]);
                        temp.setFechaRegistro(row[12]==null?null:(Date) row[12]);
                        temp.setIdUsuarioModificacion(row[13]==null?null:(Integer) row[13]);
                        temp.setFechaModificacion(row[14]==null?null:(Date) row[14]);
                        temp.setIdUsuarioElimina(row[15]==null?null:(Integer) row[15]);
                        temp.setFechaElimina(row[16]==null?null:(Date) row[16]);
                        temp.setCorreo(row[17]==null?null:(String) row[17]);
                        temp.setTitular(row[18]==null?null:(String) row[18]);
                        temp.setTipoPlan(row[19]==null?null:(String) row[19]);
                        lista.add(temp);
                    }
                }
            }

            return lista;
        } catch (Exception e) {
            log.error("MesaPartesRepositoryImpl - listarMesaPartes"+"Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }
    @Override
    public ResultClassEntity registrarMesaPartes(MesaPartesDto dto) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_MesaPartes_Registrar");
            processStored.registerStoredProcedureParameter("idMesaPartes", Integer.class, ParameterMode.INOUT);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaPresentacion", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("estadoPlanManejoMdp", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaEstadoMdp", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("maximoObs", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("notificacion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaNotificacion", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoTramite", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("requisitoConforme", Boolean.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioModificacion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioEliminacion", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idMesaPartes", dto.getIdMesaPartes());
            processStored.setParameter("idPlanManejo", dto.getIdPlanManejo());
            processStored.setParameter("fechaPresentacion", dto.getFechaPresentacion());
            processStored.setParameter("estadoPlanManejoMdp", dto.getEstadoPlanManejoMesaPartes());
            processStored.setParameter("fechaEstadoMdp", dto.getFechaEstadoMesaPartes());
            processStored.setParameter("maximoObs", dto.getMaximoObs());
            processStored.setParameter("notificacion", dto.getNotificacion());
            processStored.setParameter("fechaNotificacion", dto.getFechaNotificacion());
            processStored.setParameter("codigoTramite", dto.getCodigoTramite());
            processStored.setParameter("requisitoConforme", dto.getRequisitoConforme());
            processStored.setParameter("idUsuarioRegistro", dto.getIdUsuarioRegistro());
            processStored.setParameter("idUsuarioModificacion", dto.getIdUsuarioModificacion());
            processStored.setParameter("idUsuarioEliminacion", dto.getIdUsuarioElimina());
            processStored.execute();
            /*BigDecimal idMesaPartes;
            List<Object[]> spResult = processStored.getResultList();
            if(spResult!=null) {
                if (spResult.size() >= 1) {
                    for (Object[] row : spResult) {
                        idMesaPartes=(BigDecimal) row[0];
                    }

                    //dto.setIdMesaPartes(spResult.get(0)==null?null:Integer.parseInt((spResult.get(0).toString())));
                }
            }*/

            Integer id = (Integer) processStored.getOutputParameterValue("idMesaPartes");
            dto.setIdMesaPartes(id);
            result.setData(dto);
            result.setSuccess(true);
            result.setMessage("Se registró mesa partes correctamente.");
            LogAuditoriaEntity logAuditoriaEntity = new LogAuditoriaEntity(
                    LogAuditoria.Table.T_MVC_PLANMANEJO,
                    LogAuditoria.ACTUALIZAR,
                    LogAuditoria.DescripcionAccion.Actualizar.T_MVC_PLANMANEJO + dto.getIdPlanManejo(),
                    dto.getIdUsuarioRegistro());
            logAuditoriaRepository.RegistrarLogAuditoria(logAuditoriaEntity);
            return  result;

        } catch (Exception e) {
            log.error("MesaPartesRepositoryImpl - registrarMesaPartes"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }


    @Override
    public ResultClassEntity eliminarMesaPartes(MesaPartesDto dto) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_MesaPartes_Eliminar");
            processStored.registerStoredProcedureParameter("idMesaPartes", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);

            processStored.setParameter("idMesaPartes", dto.getIdMesaPartes());
            processStored.setParameter("idUsuarioElimina", dto.getIdUsuarioElimina());
            processStored.execute();
            result.setSuccess(true);
            result.setMessage("Se eliminó mesa partes correctamente.");
            return  result;

        } catch (Exception e) {
            log.error("MesaPartesRepositoryImpl - eliminarMesaPartes"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }


    @Override
    public List<MesaPartesDto> listarMesaPartesSendEmail(Integer idPlanManejo) throws Exception {
      
        List<MesaPartesDto> lista = new ArrayList<MesaPartesDto>();

        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("dbo.pa_MesaPartes_SendEmail");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", idPlanManejo);

            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if(spResult!=null){
                MesaPartesDto temp = null;
                if (spResult.size() >= 1){
                    for (Object[] row : spResult) {

                        temp = new MesaPartesDto();
                        temp.setIdPlanManejo(row[0]==null?null:(Integer) row[0]);
                        temp.setCorreo(row[1]==null?null:(String) row[1]);
          
                        lista.add(temp);
                    }
                }
            }

            return lista;
        } catch (Exception e) {
            log.error("MesaPartesRepositoryImpl - listarMesaPartesSendEmail"+"Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public Integer obtenerNumeroObservacion(Integer idPlanManejo) throws Exception {
        Integer numeroObservacion = 0;
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_MesaPartes_ObtenerNumeroObservacion");
            processStored.registerStoredProcedureParameter("IdPlanManejo", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("IdPlanManejo", idPlanManejo);
            processStored.execute();
            List<Object[]> spResult = processStored.getResultList();
            if(spResult!=null){
                if (spResult.size() >= 1){
                    for (Object[] row : spResult) {
                        numeroObservacion = row[0] == null ? 0 : Integer.parseInt((String) row[0]);
                    }
                }
            }
            return  numeroObservacion;

        } catch (Exception e) {
            log.error("MesaPartesRepositoryImpl - obtenerNumeroObservacion"+"Ocurrió un error :" + e.getMessage());
            return  numeroObservacion;
        }
    }
 
}

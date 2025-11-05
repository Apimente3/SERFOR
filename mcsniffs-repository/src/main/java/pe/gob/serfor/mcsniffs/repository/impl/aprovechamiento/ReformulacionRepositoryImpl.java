package pe.gob.serfor.mcsniffs.repository.impl.aprovechamiento;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.entity.LogAuditoriaEntity;
import pe.gob.serfor.mcsniffs.entity.PlanManejoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ContratoReformulacionResponse;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ReformulacionBandejaDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;
import pe.gob.serfor.mcsniffs.repository.LogAuditoriaRepository;
import pe.gob.serfor.mcsniffs.repository.aprovechamiento.ReformulacionRepository;
import pe.gob.serfor.mcsniffs.repository.util.LogAuditoria;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;


@Repository("ReformulacionRepository")
public class ReformulacionRepositoryImpl extends JdbcDaoSupport implements ReformulacionRepository {
    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    @Autowired
    LogAuditoriaRepository logAuditoriaRepository;

    private static final Logger log = LogManager.getLogger(ReformulacionRepositoryImpl.class);

    @PersistenceContext
    private EntityManager em;

    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }

    @Override
    public ResultClassEntity listarContratoReformulacion(String documento,String idTipoPlan){
        ResultClassEntity result = new ResultClassEntity();
        List<ContratoReformulacionResponse> lista = new ArrayList<ContratoReformulacionResponse>();

        try {
            StoredProcedureQuery processStored = em
                    .createStoredProcedureQuery("Aprovechamiento.pa_Contrato_Reformulacion_Filtrar");
            processStored.registerStoredProcedureParameter("numDocumento", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoTipoPlan", String.class, ParameterMode.IN);


            SpUtil.enableNullParams(processStored);
            processStored.setParameter("numDocumento", documento);
            processStored.setParameter("codigoTipoPlan", idTipoPlan);


            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if (spResult != null) {

                if (spResult.size() >= 1) {
                    for (Object[] row : spResult) {

                        ContratoReformulacionResponse c = new ContratoReformulacionResponse();
                        c.setIdContrato((Integer) row[0]);
                        c.setTituloHabilitante((String) row[1]);
                       
                        lista.add(c);

                    }
                }
            }
            

            result.setData(lista);
            result.setSuccess(true);
            result.setMessage("listarContratoReformulacion correctamente.");
            return result;
        } catch (Exception e) {
            log.error("ContratoRepositoryImpl - listarContratoReformulacion" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }


    @Override
    public ResultClassEntity listarPlanManejoReformulacion(Integer idContrato,String codigoTipoPlan){
        ResultClassEntity result = new ResultClassEntity();
        List<ContratoReformulacionResponse> lista = new ArrayList<ContratoReformulacionResponse>();

        try {
            StoredProcedureQuery processStored = em
                    .createStoredProcedureQuery("Aprovechamiento.pa_PlanManejo_Reformulacion_Filtrar");
            processStored.registerStoredProcedureParameter("idContrato", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoTipoPlan", String.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idContrato", idContrato);
            processStored.setParameter("codigoTipoPlan", codigoTipoPlan);


            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if (spResult != null) {

                if (spResult.size() >= 1) {
                    for (Object[] row : spResult) {

                        ContratoReformulacionResponse c = new ContratoReformulacionResponse();
                        c.setIdPlanManejo((Integer) row[0]);
                        c.setDescripcionPlanManejoTipoPlan((String) row[1]);
                       
                        lista.add(c);

                    }
                }
            }
            

            result.setData(lista);
            result.setSuccess(true);
            result.setMessage("listarPlanManejoReformulacion correctamente.");
            return result;
        } catch (Exception e) {
            log.error("ContratoRepositoryImpl - listarPlanManejoReformulacion" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }


    @Override
    public ResultClassEntity validarVigenciaContratoReformulacion(Integer idContrato,Integer idPlanManejo){
        ResultClassEntity result = new ResultClassEntity();
        ContratoReformulacionResponse c = new ContratoReformulacionResponse();

        try {
            StoredProcedureQuery processStored = em
                    .createStoredProcedureQuery("Aprovechamiento.pa_Contrato_Reformulacion_ValidarVigencia");
            processStored.registerStoredProcedureParameter("idContrato", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idContrato", idContrato);
            processStored.setParameter("idPlanManejo", idPlanManejo);


            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
         
            if (spResult != null) {

                if (spResult.size() >= 1) {
                    for (Object[] row : spResult) {

                      
                        c.setIdContrato((Integer) row[0]);
                        c.setIdPlanManejo((Integer) row[1]);
                        c.setVigencia((Boolean) row[2]);

                        if ((Boolean)row[2]) {

                            result.setMessage("El Contrato se encuentra vigente.");
                        }
                        else{
                            result.setMessage("El Contrato no se encuentra vigente.");
                        }
            
                    }
                }
            }
            

            result.setData(c);
            result.setSuccess(true);
           
            return result;
        } catch (Exception e) {
            log.error("ContratoRepositoryImpl - validarVigenciaContratoReformulacion" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public Pageable<List<ReformulacionBandejaDto>> listarBandeja(Integer idPlanManejo, Integer nroSolicitud,String codigoEstado,
    Integer  idTipoPlan ,String codigoTipoPlan,String nroDocumento,
    Page p) throws Exception {

        try {

            StoredProcedureQuery sp = em.createStoredProcedureQuery("Aprovechamiento.pa_PlanManejo_Reformulacion_ListarPorFiltro");
            sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("nroSolicitud", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("codigoEstado", String.class, ParameterMode.IN);

            sp.registerStoredProcedureParameter("idTipoPlan", Integer.class, ParameterMode.IN);
            //sp.registerStoredProcedureParameter("idTipoProceso", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("codigoTipoPlan", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("nroDocumento", String.class, ParameterMode.IN);
            
            //sp.registerStoredProcedureParameter("ubigeos", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("offset", Long.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("pageSize", Long.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("sortField", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("sortType", String.class, ParameterMode.IN);

            SpUtil.enableNullParams(sp);

            sp.setParameter("idPlanManejo", idPlanManejo);
            sp.setParameter("nroSolicitud", nroSolicitud);
            sp.setParameter("codigoEstado", codigoEstado);
            sp.setParameter("idTipoPlan", idTipoPlan);
            //sp.setParameter("idTipoProceso", idTipoProceso);
            sp.setParameter("codigoTipoPlan", codigoTipoPlan);
            sp.setParameter("nroDocumento", nroDocumento);
            //sp.setParameter("ubigeos", ubigeos);
            sp.setParameter("offset", p.getOffset());
            sp.setParameter("pageSize", p.getPageSize());
            sp.setParameter("sortField", p.getSortField());
            sp.setParameter("sortType", p.getSortType());
            sp.execute();
            return this.setBandeja(p, sp.getResultList());
        } catch (Exception e) {
            log.error("ReformulacionRepositoryImpl - listarBandeja" + "Ocurrió un error :" + e.getMessage());
            return this.setBandeja(p, null);
        }
    }
    @Override
    public Pageable<List<ReformulacionBandejaDto>> listarBandejaEval(Integer idPlanManejo, Integer nroSolicitud,String codigoEstado,String tipoTH,
                                                                 String ubigeos, Page p) throws Exception {

        try {

            StoredProcedureQuery sp = em.createStoredProcedureQuery("Aprovechamiento.pa_PlanManejo_Reformulacion_ListarPorFiltroEval");
            sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("nroSolicitud", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("codigoEstado", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("tipoTH", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("ubigeos", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("offset", Long.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("pageSize", Long.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("sortField", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("sortType", String.class, ParameterMode.IN);

            SpUtil.enableNullParams(sp);

            sp.setParameter("idPlanManejo", idPlanManejo);
            sp.setParameter("nroSolicitud", nroSolicitud);
            sp.setParameter("codigoEstado", codigoEstado);
            sp.setParameter("tipoTH", tipoTH);
            sp.setParameter("ubigeos", ubigeos);
            sp.setParameter("offset", p.getOffset());
            sp.setParameter("pageSize", p.getPageSize());
            sp.setParameter("sortField", p.getSortField());
            sp.setParameter("sortType", p.getSortType());
            sp.execute();
            return this.setBandejaEval(p, sp.getResultList());
        } catch (Exception e) {
            log.error("ReformulacionRepositoryImpl - listarBandejaEval" + "Ocurrió un error :" + e.getMessage());
            return this.setBandeja(p, null);
        }
    }



    private Pageable<List<ReformulacionBandejaDto>> setBandeja(Page page, List<Object[]> dataDb)
            throws Exception {
        Pageable<List<ReformulacionBandejaDto>> pageable = new Pageable<>(page);
        List<ReformulacionBandejaDto> items = new ArrayList<>();
        for (Object[] row : dataDb) {
            ReformulacionBandejaDto item = new ReformulacionBandejaDto();
            item.setIdPlanManejo(row[0] != null ? (Integer) row[0] : null);
            item.setNroSolicitud(row[1] != null ? (Integer) row[1] : null);
            item.setIdPlanManejoPadre(row[2] != null ? (Integer) row[2] : null);            
            item.setCodigoEstado(row[3] != null ? (String) row[3] : null);
            item.setEstado(row[4] != null ? (String) row[4] : null);
            item.setFechaRegistro(row[5] == null ? null : (Date) row[5]);
            item.setNombreCompletoElaborador(row[6] == null ? null : (String) row[6]);
            item.setCodigoUnico(row[7] == null ? null : (String) row[7]);
            item.setIdContrato(row[9] == null ? null : (Integer) row[9]);
            item.setIdTipoPlan(row[10] == null ? null : (Integer) row[10]);
            items.add(item);
            pageable.setTotalRecords(SpUtil.toLong(row[8]));
        }
        pageable.setData(items);
        pageable.setSuccess(true);
        if (!items.isEmpty()) {
            pageable.setMessage("Se obtuvo registros.");
        } else {
            pageable.setMessage("No se encontró registros.");
            pageable.setTotalRecords(Long.valueOf(0));
        }

        return pageable;
    }

    private Pageable<List<ReformulacionBandejaDto>> setBandejaEval(Page page, List<Object[]> dataDb)
            throws Exception {
        Pageable<List<ReformulacionBandejaDto>> pageable = new Pageable<>(page);
        List<ReformulacionBandejaDto> items = new ArrayList<>();
        for (Object[] row : dataDb) {
            ReformulacionBandejaDto item = new ReformulacionBandejaDto();
            item.setNroSolicitud(row[0] != null ? (Integer) row[0] : null);
            item.setIdPlanManejo(row[1] != null ? (Integer) row[1] : null);
            item.setIdPlanManejoPadre(row[2] != null ? (Integer) row[2] : null);
            item.setCodigoEstado(row[3] != null ? (String) row[3] : null);
            item.setEstado(row[4] != null ? (String) row[4] : null);
            item.setFechaRegistro(row[5] == null ? null : (Date) row[5]);
            item.setNombreCompletoElaborador(row[6] == null ? null : (String) row[6]);
            item.setCodigoUnico(row[7] == null ? null : (String) row[7]);
            item.setIdContrato(row[9] == null ? null : (Integer) row[9]);
            item.setIdTipoPlan(row[10] == null ? null : (Integer) row[10]);
            item.setCodigoTramite(row[11] == null ? null : (String) row[11]);
            item.setFechaRegistroMesadepartes(row[12] == null ? null : (Date) row[12]);
            item.setCodigoTipoPlan(row[13] == null ? null : (String) row[13]);
            item.setNombreTipoPlan(row[14] == null ? null : (String) row[14]);

            items.add(item);
            pageable.setTotalRecords(SpUtil.toLong(row[8]));
        }
        pageable.setData(items);
        pageable.setSuccess(true);
        if (!items.isEmpty()) {
            pageable.setMessage("Se obtuvo registros.");
        } else {
            pageable.setMessage("No se encontró registros.");
            pageable.setTotalRecords(Long.valueOf(0));
        }

        return pageable;
    }

    
    @Override
    public ResultClassEntity reformularPlanManejo(PlanManejoEntity planManejoEntity) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("Aprovechamiento.pa_PlanManejo_reformular");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.INOUT);
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", planManejoEntity.getIdPlanManejo());
            processStored.setParameter("idUsuarioRegistro", planManejoEntity.getIdUsuarioRegistro());

            processStored.execute();
            

            result.setSuccess(true);
            result.setMessage("Se registró plan manejo correctamente.");

            LogAuditoriaEntity logAuditoriaEntity = new LogAuditoriaEntity(
                    LogAuditoria.Table.T_MAC_CENSOFORESTAL,
                    LogAuditoria.ACTUALIZAR,
                    LogAuditoria.DescripcionAccion.Actualizar.T_MAC_CENSOFORESTAL + planManejoEntity.getIdPlanManejo().toString(),
                    planManejoEntity.getIdUsuarioRegistro());

            logAuditoriaRepository.RegistrarLogAuditoria(logAuditoriaEntity);

            LogAuditoriaEntity logAuditoriaEntityPlanManejo = new LogAuditoriaEntity(
                    LogAuditoria.Table.T_MVC_PLANMANEJO,
                    LogAuditoria.REGISTRAR,
                    LogAuditoria.DescripcionAccion.Registrar.T_MVC_PLANMANEJO + planManejoEntity.getIdPlanManejo().toString(),
                    planManejoEntity.getIdUsuarioRegistro());

            logAuditoriaRepository.RegistrarLogAuditoria(logAuditoriaEntityPlanManejo);


          

                result.setData(planManejoEntity);
                result.setMessage(
                                "Se registró el plan de manejo " + planManejoEntity.getIdPlanManejo().toString()
                                                + " correctamente");
       


            return result;
        } catch (Exception e) {
            log.error("ReformulacionRepositoryImpl - registrarPlanManejo" + "Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }


    
    @Override
    public ResultClassEntity registrarPlanManejoReformulacion(PlanManejoEntity planManejoEntity) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("Aprovechamiento.pa_PlanManejo_ReformulacionRegistrar");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.INOUT);
            processStored.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idTipoProceso", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idTipoPlan", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoEscala", Short.class, ParameterMode.IN);

            processStored.registerStoredProcedureParameter("idPlanManejoPadre", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoClasePlan", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", planManejoEntity.getIdPlanManejo());
            processStored.setParameter("descripcion", planManejoEntity.getDescripcion());
            processStored.setParameter("idTipoProceso", planManejoEntity.getIdTipoProceso());
            processStored.setParameter("idTipoPlan", planManejoEntity.getIdTipoPlan());
            processStored.setParameter("tipoEscala", planManejoEntity.getIdTipoEscala());
            
            processStored.setParameter("idPlanManejoPadre", planManejoEntity.getIdPlanManejoPadre());
            processStored.setParameter("idUsuarioRegistro", planManejoEntity.getIdUsuarioRegistro());
            processStored.setParameter("tipoClasePlan", planManejoEntity.getTipoClasePlan());
 

            processStored.execute();
            Integer id = (Integer) processStored.getOutputParameterValue("idPlanManejo");
            planManejoEntity.setIdPlanManejo(id);

            result.setSuccess(true);

            LogAuditoriaEntity logAuditoriaEntity = new LogAuditoriaEntity(
                    LogAuditoria.Table.T_MAC_CENSOFORESTAL,
                    LogAuditoria.ACTUALIZAR,
                    LogAuditoria.DescripcionAccion.Actualizar.T_MAC_CENSOFORESTAL + id,
                    planManejoEntity.getIdUsuarioRegistro());

            logAuditoriaRepository.RegistrarLogAuditoria(logAuditoriaEntity);

            LogAuditoriaEntity logAuditoriaEntityPlanManejo = new LogAuditoriaEntity(
                    LogAuditoria.Table.T_MVC_PLANMANEJO,
                    LogAuditoria.REGISTRAR,
                    LogAuditoria.DescripcionAccion.Registrar.T_MVC_PLANMANEJO + id,
                    planManejoEntity.getIdUsuarioRegistro());

            logAuditoriaRepository.RegistrarLogAuditoria(logAuditoriaEntityPlanManejo);


          

                result.setData(planManejoEntity);
                result.setMessage(
                                "Se registró el reformulo el plan " + planManejoEntity.getIdPlanManejo().toString()
                                                + " correctamente");
       


            return result;
        } catch (Exception e) {
            log.error("ReformulacionRepositoryImpl - reformularPlanManejo" + "Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }
    
}

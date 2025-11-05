package pe.gob.serfor.mcsniffs.repository.impl;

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
import pe.gob.serfor.mcsniffs.entity.SolicitudOpinionEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.SolicitudOpinion.SolicitudOpinionDto;
import pe.gob.serfor.mcsniffs.repository.LogAuditoriaRepository;
import pe.gob.serfor.mcsniffs.repository.SolicitudOpinionRepository;
import pe.gob.serfor.mcsniffs.repository.util.LogAuditoria;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

@Repository
public class SolicitudOpinionRepositoryImpl extends JdbcDaoSupport implements SolicitudOpinionRepository {
    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;
    private static final Logger log = LogManager.getLogger(SolicitudOpinionRepositoryImpl.class);
    @PersistenceContext
    private EntityManager em;

    @Autowired
    LogAuditoriaRepository logAuditoriaRepository;

    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

    @Override
    public ResultClassEntity ListarSolicitudOpinion(SolicitudOpinionDto param) {
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("PlanManejo.pa_SolicitudOpinion_Listar");
            sp.registerStoredProcedureParameter("idSolicitudOpinion", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("siglaEntidad", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("tipoDocGestion", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("tipoDocumento", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("estSolicitudOpinion", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("nroDocGestion", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("fechaDocGestion", Date.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("pageNum", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("pageSize", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(sp);
            sp.setParameter("idSolicitudOpinion", param.getIdSolicitudOpinion());
            sp.setParameter("siglaEntidad", param.getSiglaEntidad());
            sp.setParameter("tipoDocGestion", param.getTipoDocGestion());
            sp.setParameter("tipoDocumento", param.getTipoDocumento());
            sp.setParameter("estSolicitudOpinion", param.getEstSolicitudOpinion());
            sp.setParameter("nroDocGestion", param.getNroDocGestion());
            sp.setParameter("fechaDocGestion", param.getFechaDocGestion());
            sp.setParameter("idUsuarioRegistro", param.getIdUsuarioRegistro());
            sp.setParameter("pageNum", param.getPageNum());
            sp.setParameter("pageSize", param.getPageSize());
            sp.execute();
            List<SolicitudOpinionDto> list = new ArrayList<SolicitudOpinionDto>();
            List<Object[]> spResult =sp.getResultList();
            if (spResult!= null && !spResult.isEmpty()){
                for (Object[] row : spResult) {
                    SolicitudOpinionDto obj = new SolicitudOpinionDto();
                    obj.setIdSolicitudOpinion((Integer) row[0]);
                    obj.setSiglaEntidad((String) row[1]);
                    obj.setTipoDocGestion((String) row[2]);
                    obj.setTipoDocGestionTexto((String) row[3]);
                    obj.setNroDocGestion((Integer) row[4]);
                    obj.setFechaDocGestion((Date) row[5]);
                    obj.setEstadoSolicitudOpinion((String) row[6]);
                    obj.setEstadoSolicitudOpinionTexto((String) row[7]);
                    obj.setAsunto((String) row[8]);
                    obj.setTipoDocumento((String) row[9]);
                    obj.setIdPlanManejo((Integer) row[10]);
                    result.setTotalRecord((Integer) row[11]);
                    obj.setIdArchivo((Integer) row[12]);
                    obj.setNumeroDocumento((String) row[13]);
                    obj.setCodigoTipoDocumento((String) row[14]);
                    list.add(obj);
                }
            }
            result.setData(list);
            result.setSuccess(true);
            result.setMessage(spResult.size()>0?"Información encontrada":"No se encontró información");
            return  result;
        } catch (Exception e) {
            log.error("SolicitudOpinionRepositoryImpl - listarSolicitudOpinion"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }

    }

    @Override
    public ResultClassEntity RegistrarSolicitudOpinion(SolicitudOpinionDto param) {
        ResultClassEntity result = new ResultClassEntity();
        try{
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("dbo.pa_SolicitudOpinion_Registrar");
            processStored.registerStoredProcedureParameter("siglaEntidad", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoDocGestion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("nroDocGestion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaDocGestion", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("estSolicitudOpinion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("documentoGestion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoDocumento", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroDocumento", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("asunto", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idArchivo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idSolOpinion", Integer.class, ParameterMode.INOUT);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("siglaEntidad", param.getSiglaEntidad());
            processStored.setParameter("tipoDocGestion", param.getTipoDocGestion());
            processStored.setParameter("nroDocGestion", param.getNroDocGestion());
            processStored.setParameter("fechaDocGestion", param.getFechaDocGestion());
            processStored.setParameter("estSolicitudOpinion", param.getEstSolicitudOpinion());
            processStored.setParameter("documentoGestion", param.getDocumentoGestion());
            processStored.setParameter("tipoDocumento", param.getTipoDocumento());
            processStored.setParameter("numeroDocumento", param.getNumeroDocumento());
            processStored.setParameter("asunto", param.getAsunto());
            processStored.setParameter("idArchivo", param.getIdArchivo());
            processStored.setParameter("idUsuarioRegistro", param.getIdUsuarioRegistro());
            processStored.setParameter("idSolOpinion", param.getIdSolicitudOpinion());
            processStored.execute();

            Integer idSolOpinion = (Integer) processStored.getOutputParameterValue("idSolOpinion");

            param.setIdSolicitudOpinion(idSolOpinion);

            result.setData(param);
            result.setSuccess(true);
            result.setMessage("Se registró Solicitud Opinión correctamente.");
            return  result;
        }
        catch (Exception e){
            log.error("SolicitudOpinionRepositoryImpl - registrarSolicitudOpinion"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }

    @Override
    public ResultClassEntity eliminarSolicitudOpinion(SolicitudOpinionDto param) {
        ResultClassEntity result = new ResultClassEntity();
        try{
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("dbo.pa_SolicitudOpinion_Eliminar");
            processStored.registerStoredProcedureParameter("idSolicitudOpinion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idSolicitudOpinion", param.getIdSolicitudOpinion());
            processStored.setParameter("idUsuarioElimina", param.getIdUsuarioElimina());
 
            processStored.execute();
 
            result.setSuccess(true);
            result.setMessage("Se eliminó la Solicitud Opinión correctamente.");
            return  result;
        }
        catch (Exception e){
            log.error("SolicitudOpinionRepositoryImpl - eliminarSolicitudOpinion"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }

    @Override
    public ResultClassEntity ActualizarSolicitudOpinion(SolicitudOpinionDto param) {
        ResultClassEntity result = new ResultClassEntity();
        try{
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_SolicitudOpinion_Actualizar");
            processStored.registerStoredProcedureParameter("idSolicitudOpinion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("estSolicitudOpinion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("esFavorable", Boolean.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoDoc", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoDocumento", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaEmision", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idArchivo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioModificacion", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idSolicitudOpinion", param.getIdSolicitudOpinion());
            processStored.setParameter("estSolicitudOpinion", param.getEstSolicitudOpinion());
            processStored.setParameter("esFavorable", param.getEsFavorable());
            processStored.setParameter("descripcion", param.getDescripcion());
            processStored.setParameter("tipoDoc", param.getTipoDoc());
            processStored.setParameter("tipoDocumento", param.getTipoDocumento());
            processStored.setParameter("fechaEmision", param.getFechaEmision());
            processStored.setParameter("idArchivo", param.getIdArchivo());
            processStored.setParameter("idUsuarioModificacion", param.getIdUsuarioModificacion());
            processStored.execute();
            result.setSuccess(true);
            result.setMessage("Se actualizó Solicitud Opinión correctamente.");
            return  result;
        }
        catch (Exception e){
            log.error("SolicitudOpinionRepositoryImpl - actualizarSolicitudOpinion"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }

    @Override
    public ResultClassEntity ActualizarSolicitudOpinionArchivo(SolicitudOpinionDto param) {
        ResultClassEntity result = new ResultClassEntity();
        try{
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_SolicitudOpinionArchivo_Actualizar");
            processStored.registerStoredProcedureParameter("idSolicitudOpinion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("documentoOficio", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("documentoRespuesta", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioModificacion", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idSolicitudOpinion", param.getIdSolicitudOpinion());
            processStored.setParameter("documentoOficio", param.getDocumentoOficio());
            processStored.setParameter("documentoRespuesta", param.getDocumentoRespuesta());
            processStored.setParameter("idUsuarioModificacion", param.getIdUsuarioModificacion());
            processStored.execute();
            result.setSuccess(true);
            result.setMessage("Se registró Archivo correctamente.");
            return  result;
        }
        catch (Exception e){
            log.error("SolicitudOpinionRepositoryImpl - actualizarSolicitudOpinionArchivo"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            result.setMessage(e.getMessage());
            return  result;
        }
    }

    @Override
    public ResultClassEntity EliminarSolicitudOpinionArchivo(SolicitudOpinionDto param) {
        ResultClassEntity result = new ResultClassEntity();
        try{
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_SolicitudOpinionArchivo_Eliminar");
            processStored.registerStoredProcedureParameter("idSolicitudOpinion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idArchivo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idSolicitudOpinion", param.getIdSolicitudOpinion());
            processStored.setParameter("idArchivo", param.getIdArchivo());
            processStored.setParameter("idUsuarioElimina", param.getIdUsuarioElimina());
            processStored.execute();
            result.setSuccess(true);
            result.setMessage("Se eliminó Solicitud Opinión Archivo correctamente.");
            return  result;
        }
        catch (Exception e){
            log.error("SolicitudOpinionRepositoryImpl - eliminarSolicitudOpinionArchivo"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }

    @Override
    public ResultClassEntity ObtenerSolicitudOpinion(SolicitudOpinionDto param) {
        ResultClassEntity result = new ResultClassEntity();
        try {
            log.info("ObtenerSolicitudOpinion - ObtenerSolicitudOpinion \n"+param.toString());
            StoredProcedureQuery sp = em.createStoredProcedureQuery("dbo.pa_SolicitudOpinion_Obtener");
            sp.registerStoredProcedureParameter("idSolicitudOpinion", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(sp);
            sp.setParameter("idSolicitudOpinion", param.getIdSolicitudOpinion());
            sp.execute();
            SolicitudOpinionDto obj = new SolicitudOpinionDto();
            List<Object[]> spResult =sp.getResultList();
            if (spResult!= null && !spResult.isEmpty()){
                for (Object[] row : spResult) {

                    obj.setIdSolicitudOpinion((Integer) row[0]);
                    obj.setSiglaEntidad((String) row[1]);
                    obj.setTipoDocGestion((String) row[2]);
                    obj.setTipoDocGestionTexto((String) row[3]);
                    obj.setNroDocGestion((Integer) row[4]);
                    obj.setFechaDocGestion((Date) row[5]);
                    obj.setEstadoSolicitudOpinion((String) row[6]);
                    obj.setEstadoSolicitudOpinionTexto((String) row[7]);
                    obj.setAsunto((String) row[8]);
                    obj.setFechaEmision((Date) row[9]);
                    obj.setTipoDoc((String) row[10]);
                    obj.setDescripcion((String) row[11]);
                    obj.setEsFavorable((Boolean) row[12]);
                    obj.setDocumentoGestion((Integer) row[13]);
                    obj.setDocumentoOficio((Integer) row[14]);
                    obj.setDocumentoRespuesta((Integer) row[15]);
                    obj.setEstSolicitudOpinion((String) row[16]);
                    obj.setNombreDocumentoOficio((String) row[17]);
                    obj.setNombreDocumentoRespuesta((String) row[18]);
                    obj.setTipoDocumento((String) row[19]);
                    obj.setNombreDocumentoArchivo((String) row[20]);
                    obj.setIdArchivo((Integer) row[21]);
                    obj.setNumeroDocumento((String) row[22]);
                }
            }
            result.setData(obj);
            result.setSuccess(true);
            return  result;
        } catch (Exception e) {
            log.error("SolicitudOpinionRepositoryImpl - obtenerSolicitudOpinion"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }

    /**
     * @autor: Rafael Azaña [28/10-2021]
     * @modificado: Danny Nazario [30/12/2021]
     * @descripción: {Registrar y Actualizar la solicitud de opinion de la evaluacion}
     * @param:SolicitudOpinionEntity
     */
    @PersistenceContext
    private EntityManager entityManager;



    @Override
    public ResultClassEntity RegistrarSolicitudOpinionEvaluacion(List<SolicitudOpinionEntity> list) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        List<SolicitudOpinionEntity> list_ = new ArrayList<>();
        LogAuditoriaEntity logAuditoriaEntity;
        Integer idSolOpinionOut = 0;

        try {
            for (SolicitudOpinionEntity p : list) {
                StoredProcedureQuery sp = entityManager.createStoredProcedureQuery("PlanManejo.pa_SolicitudOpinionEvaluacion_Registrar");
                sp.registerStoredProcedureParameter("idSolOpinion", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("codSolicitud", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("subCodSolicitud", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("tipoDocumento", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("numDocumento", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("fechaDocumento", Timestamp.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("asunto", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("entidad", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("idArchivo", Integer.class, ParameterMode.IN);
                SpUtil.enableNullParams(sp);
                sp.setParameter("idSolOpinion", p.getIdSolOpinion());
                sp.setParameter("idPlanManejo", p.getIdPlanManejo());
                sp.setParameter("codSolicitud", p.getCodSolicitud());
                sp.setParameter("subCodSolicitud", p.getSubCodSolicitud());
                sp.setParameter("tipoDocumento", p.getTipoDocumento());
                sp.setParameter("numDocumento", p.getNumDocumento());
                sp.setParameter("fechaDocumento", p.getFechaDocumento());
                sp.setParameter("asunto", p.getAsunto());
                sp.setParameter("entidad", p.getEntidad());
                sp.setParameter("idUsuarioRegistro", p.getIdUsuarioRegistro());
                sp.setParameter("descripcion", p.getDescripcion());
                sp.setParameter("idArchivo", p.getIdArchivo());
                sp.execute();
                List<Object[]> spResult_ = sp.getResultList();

                if (!spResult_.isEmpty()) {
                    for (Object[] row_ : spResult_) {
                        SolicitudOpinionEntity obj_ = new SolicitudOpinionEntity();
                        obj_.setIdSolOpinion((Integer) row_[0]);

                        obj_.setIdPlanManejo((Integer) row_[1]);
                        obj_.setCodSolicitud((String) row_[2]);
                        obj_.setSubCodSolicitud((String) row_[3]);
                        obj_.setTipoDocumento((String) row_[4]);
                        obj_.setNumDocumento((String) row_[5]);
                        obj_.setFechaDocumento((Timestamp) row_[6]);
                        obj_.setAsunto((String) row_[7]);
                        obj_.setEntidad((String) row_[8]);
                        obj_.setDescripcion((String) row_[9]);
                        obj_.setIdArchivo((Integer) row_[10]);
                        list_.add(obj_);
                        idSolOpinionOut= ((Integer) row_[0]);

                    }
                }
                if( p.getIdSolOpinion() == null || p.getIdSolOpinion() == 0 ) {
                    logAuditoriaEntity = new LogAuditoriaEntity(
                            LogAuditoria.Table.T_MVC_SOLICITUD_OPINION,
                            LogAuditoria.REGISTRAR,
                            LogAuditoria.DescripcionAccion.Registrar.T_MVC_SOLICITUD_OPINION + idSolOpinionOut,
                            p.getIdUsuarioRegistro());

                }else{
                    logAuditoriaEntity = new LogAuditoriaEntity(
                            LogAuditoria.Table.T_MVC_SOLICITUD_OPINION,
                            LogAuditoria.ACTUALIZAR,
                            LogAuditoria.DescripcionAccion.Actualizar.T_MVC_SOLICITUD_OPINION + p.getIdSolOpinion(),
                            p.getIdUsuarioRegistro());

                }
                logAuditoriaRepository.RegistrarLogAuditoria(logAuditoriaEntity);

            }
            result.setData(list_);
            result.setSuccess(true);
            result.setMessage("Se registró la Solicitud de opinión correctamente.");

            return result;
        } catch (Exception e) {
            log.error("SolicitudOpinionRepositoryImpl - registrarSolicitudOpinionEvaluacion"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }


    @Override
    public ResultClassEntity RegistrarSolicitudOpinionEvaluacionProcesoOferta(List<SolicitudOpinionEntity> list) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        List<SolicitudOpinionEntity> list_ = new ArrayList<>();
        LogAuditoriaEntity logAuditoriaEntity;
        Integer idSolOpinionOut = 0;

        try {
            for (SolicitudOpinionEntity p : list) {
                StoredProcedureQuery sp = entityManager.createStoredProcedureQuery("TituloHabilitante.pa_SolicitudOpinionEvaluacionProcesoOferta_Registrar");
                sp.registerStoredProcedureParameter("idSolOpinion", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("codSolicitud", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("subCodSolicitud", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("tipoDocumento", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("numDocumento", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("fechaDocumento", Timestamp.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("asunto", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("entidad", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("idArchivo", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("idArchivoShape", Integer.class, ParameterMode.IN);
                SpUtil.enableNullParams(sp);
                sp.setParameter("idSolOpinion", p.getIdSolOpinion());
                sp.setParameter("idPlanManejo", p.getIdPlanManejo());
                sp.setParameter("codSolicitud", p.getCodSolicitud());
                sp.setParameter("subCodSolicitud", p.getSubCodSolicitud());
                sp.setParameter("tipoDocumento", p.getTipoDocumento());
                sp.setParameter("numDocumento", p.getNumDocumento());
                sp.setParameter("fechaDocumento", p.getFechaDocumento());
                sp.setParameter("asunto", p.getAsunto());
                sp.setParameter("entidad", p.getEntidad());
                sp.setParameter("idUsuarioRegistro", p.getIdUsuarioRegistro());
                sp.setParameter("descripcion", p.getDescripcion());
                sp.setParameter("idArchivo", p.getIdArchivo());
                sp.setParameter("idArchivoShape", p.getIdArchivoShape());
                sp.execute();
                List<Object[]> spResult_ = sp.getResultList();

                if (!spResult_.isEmpty()) {
                    for (Object[] row_ : spResult_) {
                        SolicitudOpinionEntity obj_ = new SolicitudOpinionEntity();
                        obj_.setIdSolOpinion((Integer) row_[0]);

                        obj_.setIdPlanManejo((Integer) row_[1]);
                        obj_.setCodSolicitud((String) row_[2]);
                        obj_.setSubCodSolicitud((String) row_[3]);
                        obj_.setTipoDocumento((String) row_[4]);
                        obj_.setNumDocumento((String) row_[5]);
                        obj_.setFechaDocumento((Timestamp) row_[6]);
                        obj_.setAsunto((String) row_[7]);
                        obj_.setEntidad((String) row_[8]);
                        obj_.setDescripcion((String) row_[9]);
                        obj_.setIdArchivo((Integer) row_[10]);
                        obj_.setIdArchivoShape((Integer) row_[11]);
                        list_.add(obj_);
                        idSolOpinionOut= ((Integer) row_[0]);

                    }
                }
                if( p.getIdSolOpinion() == null || p.getIdSolOpinion() == 0 ) {
                    logAuditoriaEntity = new LogAuditoriaEntity(
                            LogAuditoria.Table.T_MVC_SOLICITUD_OPINION,
                            LogAuditoria.REGISTRAR,
                            LogAuditoria.DescripcionAccion.Registrar.T_MVC_SOLICITUD_OPINION + idSolOpinionOut,
                            p.getIdUsuarioRegistro());

                }else{
                    logAuditoriaEntity = new LogAuditoriaEntity(
                            LogAuditoria.Table.T_MVC_SOLICITUD_OPINION,
                            LogAuditoria.ACTUALIZAR,
                            LogAuditoria.DescripcionAccion.Actualizar.T_MVC_SOLICITUD_OPINION + p.getIdSolOpinion(),
                            p.getIdUsuarioRegistro());

                }
                logAuditoriaRepository.RegistrarLogAuditoria(logAuditoriaEntity);

            }
            result.setData(list_);
            result.setSuccess(true);
            result.setMessage("Se registró la Solicitud de opinión correctamente.");

            return result;
        } catch (Exception e) {
            log.error("SolicitudOpinionRepositoryImpl - registrarSolicitudOpinionEvaluacionProcesoOferta "+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }
    
    

    /**
     * @autor: Rafael Azaña [28/10-2021]
     * @modificado:
     * @descripción: {Listar la solicitud de opinion de la evaluacion}
     * @param:SolicitudOpinionEntity
     */

    @Override
    public List<SolicitudOpinionEntity> ListarSolicitudOpinionEvaluacion(Integer idPlanManejo, String codSolicitud, String subCodSolicitud,String tipoDocumentoGestion,String numDocumentoGestion,String estadoSolicitud) throws Exception {
        List<SolicitudOpinionEntity> lista = new ArrayList<SolicitudOpinionEntity>();
        try {
            int idDetalle=0;
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_SolicitudOpinionEvaluacion_Listar");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codSolicitud", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("subCodSolicitud", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoDocumentoGestion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numDocumentoGestion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("estadoSolicitud", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", idPlanManejo);
            processStored.setParameter("codSolicitud", codSolicitud);
            processStored.setParameter("subCodSolicitud", subCodSolicitud);
            processStored.setParameter("tipoDocumentoGestion", tipoDocumentoGestion);
            processStored.setParameter("numDocumentoGestion", numDocumentoGestion);
            processStored.setParameter("estadoSolicitud", estadoSolicitud);
            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if(spResult!=null){

                if (spResult.size() >= 1){
                    for (Object[] row : spResult) {

                        SolicitudOpinionEntity temp = new SolicitudOpinionEntity();
                        temp.setIdSolOpinion((Integer) row[0]);
                        temp.setIdPlanManejo((Integer) row[1]);
                        temp.setCodSolicitud((String) row[2]);
                        temp.setSubCodSolicitud((String) row[3]);
                        temp.setTipoDocumento((String) row[4]);
                        temp.setNumDocumento((String) row[5]);
                        temp.setFechaDocumento((Timestamp) row[6]);
                        temp.setAsunto((String) row[7]);
                        temp.setEntidad((String) row[8]);
                        temp.setNombreEntidad((String) row[9]);
                        temp.setDescripcion((String) row[10]);
                        temp.setIdArchivo((Integer) row[11]);
                        temp.setDescripcionTipoDocumento((String) row[12]);
                        temp.setEstadoSolicitud((String) row[13]);
                        temp.setDescripcionEstadoSolicitud((String) row[14]);
                        temp.setFechaEmision((Date) row[15]);
                        temp.setNombreDocumentoOficio((String) row[16]);
                        temp.setDocumentoOficio((Integer) row[17]);
                        temp.setNombreDocumentoRespuesta((String) row[18]);
                        temp.setDocumentoRespuesta((Integer) row[19]);
                        temp.setTipoDocGestion((String) row[20]);
                        temp.setTipoDocGestionTexto((String) row[21]);
                        temp.setNroDocGestion((Integer) row[22]);
                        temp.setFechaDocGestion((Date) row[23]);
                        temp.setEsFavorable(row[24] != null && (Boolean) row[24]);
                        lista.add(temp);
                    }
                }
            }
            return lista;
        } catch (Exception e) {
            log.error("SolicitudOpinionRepositoryImpl - listarSolicitudOpinionEvaluacion"+"Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public List<SolicitudOpinionEntity> ListarSolicitudOpinionEvaluacionProcesoOferta(Integer idPlanManejo, String codSolicitud, String subCodSolicitud,String tipoDocumentoGestion,String numDocumentoGestion,String estadoSolicitud) throws Exception {
        List<SolicitudOpinionEntity> lista = new ArrayList<SolicitudOpinionEntity>();
        try {
            int idDetalle=0;
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("TituloHabilitante.pa_SolicitudOpinionEvaluacionProcesoOferta_Listar");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codSolicitud", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("subCodSolicitud", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoDocumentoGestion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numDocumentoGestion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("estadoSolicitud", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", idPlanManejo);
            processStored.setParameter("codSolicitud", codSolicitud);
            processStored.setParameter("subCodSolicitud", subCodSolicitud);
            processStored.setParameter("tipoDocumentoGestion", tipoDocumentoGestion);
            processStored.setParameter("numDocumentoGestion", numDocumentoGestion);
            processStored.setParameter("estadoSolicitud", estadoSolicitud);
            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if(spResult!=null){

                if (spResult.size() >= 1){
                    for (Object[] row : spResult) {

                        SolicitudOpinionEntity temp = new SolicitudOpinionEntity();
                        temp.setIdSolOpinion((Integer) row[0]);
                        temp.setIdPlanManejo((Integer) row[1]);
                        temp.setCodSolicitud((String) row[2]);
                        temp.setSubCodSolicitud((String) row[3]);
                        temp.setTipoDocumento((String) row[4]);
                        temp.setNumDocumento((String) row[5]);
                        temp.setFechaDocumento((Timestamp) row[6]);
                        temp.setAsunto((String) row[7]);
                        temp.setEntidad((String) row[8]);
                        temp.setNombreEntidad((String) row[9]);
                        temp.setDescripcion((String) row[10]);
                        temp.setIdArchivo((Integer) row[11]);
                        temp.setDescripcionTipoDocumento((String) row[12]);
                        temp.setEstadoSolicitud((String) row[13]);
                        temp.setDescripcionEstadoSolicitud((String) row[14]);
                        temp.setFechaEmision((Date) row[15]);
                        temp.setNombreDocumentoOficio((String) row[16]);
                        temp.setDocumentoOficio((Integer) row[17]);
                        temp.setNombreDocumentoRespuesta((String) row[18]);
                        temp.setDocumentoRespuesta((Integer) row[19]);
                        temp.setTipoDocGestion((String) row[20]);
                        temp.setTipoDocGestionTexto((String) row[21]);
                        temp.setNroDocGestion((Integer) row[22]);
                        temp.setFechaDocGestion((Date) row[23]);
                        temp.setEsFavorable(row[24] != null && (Boolean) row[24]);
                        temp.setIdArchivoShape((Integer) row[25]);
                        lista.add(temp);
                    }
                }
            }
            return lista;
        } catch (Exception e) {
            log.error("SolicitudOpinionRepositoryImpl - ListarSolicitudOpinionEvaluacionProcesoOferta "+"Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }


    /**
     * @autor: Rafael Azaña [28/10-2021]
     * @modificado:
     * @descripción: {Eliminar la solicitud de opinion de la evaluacion}
     * @param:SolicitudOpinionEntity
     */

    @Override
    public ResultClassEntity EliminarSolicitudOpinionEvaluacion(SolicitudOpinionEntity param) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
            
        StoredProcedureQuery processStored = entityManager
        .createStoredProcedureQuery("[PlanManejo].[pa_SolicitudOpinionEvaluacion_Eliminar]");
            processStored.registerStoredProcedureParameter("idSolOpinion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);

            processStored.setParameter("idSolOpinion", param.getIdSolOpinion());
            processStored.setParameter("idUsuarioElimina", param.getIdUsuarioElimina());

            processStored.execute();

            result.setData(param);
            result.setSuccess(true);
            result.setMessage("Se eliminó el registro correctamente.");
            return result;
        } catch (Exception e) {
            log.error("SolicitudOpinionRepositoryImpl - eliminarSolicitudOpinionEvaluacion"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }




    @Override
    public ResultClassEntity RegistrarSolicitudOpinionProcesoOferta(List<SolicitudOpinionEntity> list) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        List<SolicitudOpinionEntity> list_ = new ArrayList<>();
        LogAuditoriaEntity logAuditoriaEntity;
        Integer idSolOpinionOut = 0;

        try {
            for (SolicitudOpinionEntity p : list) {
                StoredProcedureQuery sp = entityManager.createStoredProcedureQuery("TituloHabilitante.pa_SolicitudOpinionProcesoOferta_Registrar");
                sp.registerStoredProcedureParameter("idSolOpinion", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("codSolicitud", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("subCodSolicitud", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("tipoDocumento", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("numDocumento", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("fechaDocumento", Timestamp.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("asunto", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("entidad", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("idArchivo", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("idArchivoShape", Integer.class, ParameterMode.IN);
                SpUtil.enableNullParams(sp);
                sp.setParameter("idSolOpinion", p.getIdSolOpinion());
                sp.setParameter("idPlanManejo", p.getIdPlanManejo());
                sp.setParameter("codSolicitud", p.getCodSolicitud());
                sp.setParameter("subCodSolicitud", p.getSubCodSolicitud());
                sp.setParameter("tipoDocumento", p.getTipoDocumento());
                sp.setParameter("numDocumento", p.getNumDocumento());
                sp.setParameter("fechaDocumento", p.getFechaDocumento());
                sp.setParameter("asunto", p.getAsunto());
                sp.setParameter("entidad", p.getEntidad());
                sp.setParameter("idUsuarioRegistro", p.getIdUsuarioRegistro());
                sp.setParameter("descripcion", p.getDescripcion());
                sp.setParameter("idArchivo", p.getIdArchivo());
                sp.setParameter("idArchivo", p.getIdArchivoShape());
                sp.execute();
                List<Object[]> spResult_ = sp.getResultList();

                if (!spResult_.isEmpty()) {
                    for (Object[] row_ : spResult_) {
                        SolicitudOpinionEntity obj_ = new SolicitudOpinionEntity();
                        obj_.setIdSolOpinion((Integer) row_[0]);

                        obj_.setIdPlanManejo((Integer) row_[1]);
                        obj_.setCodSolicitud((String) row_[2]);
                        obj_.setSubCodSolicitud((String) row_[3]);
                        obj_.setTipoDocumento((String) row_[4]);
                        obj_.setNumDocumento((String) row_[5]);
                        obj_.setFechaDocumento((Timestamp) row_[6]);
                        obj_.setAsunto((String) row_[7]);
                        obj_.setEntidad((String) row_[8]);
                        obj_.setDescripcion((String) row_[9]);
                        obj_.setIdArchivo((Integer) row_[10]);
                        obj_.setIdArchivoShape((Integer) row_[11]);
                        list_.add(obj_);
                        idSolOpinionOut= ((Integer) row_[0]);

                    }
                }
                if( p.getIdSolOpinion() == null || p.getIdSolOpinion() == 0 ) {
                    logAuditoriaEntity = new LogAuditoriaEntity(
                            LogAuditoria.Table.T_MVC_SOLICITUD_OPINION,
                            LogAuditoria.REGISTRAR,
                            LogAuditoria.DescripcionAccion.Registrar.T_MVC_SOLICITUD_OPINION + idSolOpinionOut,
                            p.getIdUsuarioRegistro());

                }else{
                    logAuditoriaEntity = new LogAuditoriaEntity(
                            LogAuditoria.Table.T_MVC_SOLICITUD_OPINION,
                            LogAuditoria.ACTUALIZAR,
                            LogAuditoria.DescripcionAccion.Actualizar.T_MVC_SOLICITUD_OPINION + p.getIdSolOpinion(),
                            p.getIdUsuarioRegistro());

                }
                logAuditoriaRepository.RegistrarLogAuditoria(logAuditoriaEntity);

            }
            result.setData(list_);
            result.setSuccess(true);
            result.setMessage("Se registró la Solicitud de opinión correctamente.");

            return result;
        } catch (Exception e) {
            log.error("SolicitudOpinionRepositoryImpl - RegistrarSolicitudOpinionProcesoOferta"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }


    
    @Override
    public List<SolicitudOpinionEntity> ListarSolicitudOpinionProcesoOferta(Integer idPlanManejo, String codSolicitud, String subCodSolicitud,String tipoDocumentoGestion,String numDocumentoGestion,String estadoSolicitud) throws Exception {
        List<SolicitudOpinionEntity> lista = new ArrayList<SolicitudOpinionEntity>();
        try {
            int idDetalle=0;
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("TituloHabilitante.pa_SolicitudOpinionProcesoOferta_Listar");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codSolicitud", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("subCodSolicitud", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoDocumentoGestion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numDocumentoGestion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("estadoSolicitud", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", idPlanManejo);
            processStored.setParameter("codSolicitud", codSolicitud);
            processStored.setParameter("subCodSolicitud", subCodSolicitud);
            processStored.setParameter("tipoDocumentoGestion", tipoDocumentoGestion);
            processStored.setParameter("numDocumentoGestion", numDocumentoGestion);
            processStored.setParameter("estadoSolicitud", estadoSolicitud);
            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if (spResult!= null && !spResult.isEmpty()){
            
                    for (Object[] row : spResult) {
                        SolicitudOpinionEntity temp = new SolicitudOpinionEntity();
                        temp.setIdSolOpinion((row[0] != null) ? (Integer) row[0] : 0);      
                        temp.setIdPlanManejo((row[1] != null) ? (Integer) row[1] : 0);  
                        temp.setCodSolicitud((String) row[2]);
                        temp.setSubCodSolicitud((String) row[3]);
                        temp.setTipoDocumento((String) row[4]);
                        temp.setNumDocumento((String) row[5]);
                        temp.setFechaDocumento((Timestamp) row[6]);
                        temp.setAsunto((String) row[7]);
                        temp.setEntidad((String) row[8]);
                        temp.setNombreEntidad((String) row[9]);
                        temp.setDescripcion((String) row[10]);
                        temp.setIdArchivo((row[11] != null) ? (Integer) row[11] : 0);
                        temp.setDescripcionTipoDocumento((String) row[12]);
                        temp.setEstadoSolicitud((String) row[13]);
                        temp.setDescripcionEstadoSolicitud((String) row[14]);
                        temp.setFechaEmision((Date) row[15]);
                        temp.setNombreDocumentoOficio((String) row[16]);
                        temp.setDocumentoOficio((row[17] != null) ? (Integer) row[17] : 0);
                        temp.setNombreDocumentoRespuesta((String) row[18]);
                        temp.setDocumentoRespuesta((row[19] != null) ? (Integer) row[19] : 0);
                        temp.setTipoDocGestion((String) row[20]);
                        temp.setTipoDocGestionTexto((String) row[21]);
                        temp.setNroDocGestion((row[22] != null) ? (Integer) row[22] : 0);
                        temp.setFechaDocGestion((Date) row[23]);
                        temp.setEsFavorable(row[24] != null && (Boolean) row[24]);
                        temp.setIdArchivoShape((row[25] != null) ? (Integer) row[25] : 0);
                        lista.add(temp);
                    }
            }
            
            return lista;
        } catch (Exception e) {
            log.error("SolicitudOpinionRepositoryImpl - ListarSolicitudOpinionProcesoOferta"+"Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }


    @Override
    public ResultClassEntity EliminarSolicitudOpinionProcesoOferta(SolicitudOpinionEntity param) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
            
        StoredProcedureQuery processStored = entityManager
        .createStoredProcedureQuery("[TituloHabilitante].[pa_SolicitudOpinionProcesoOferta_Eliminar]");
            processStored.registerStoredProcedureParameter("idSolOpinion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);

            processStored.setParameter("idSolOpinion", param.getIdSolOpinion());
            processStored.setParameter("idUsuarioElimina", param.getIdUsuarioElimina());

            processStored.execute();

            result.setData(param);
            result.setSuccess(true);
            result.setMessage("Se eliminó el registro correctamente.");
            return result;
        } catch (Exception e) {
            log.error("SolicitudOpinionRepositoryImpl - EliminarSolicitudOpinionProcesoOferta"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }




}

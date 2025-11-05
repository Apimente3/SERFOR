package pe.gob.serfor.mcsniffs.repository.impl;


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

import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.EvaluacionCampoAutoridad.EvaluacionCampoAutoridadDto;
import pe.gob.serfor.mcsniffs.entity.Dto.EvaluacionCampoInfraccion.EvaluacionCampoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.LibroOperaciones.LibroOperacionesPlanManejoDto;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoEntidad;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoEntity;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoInfraccionEntity;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoNotificar;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.InfraccionEntity;
import pe.gob.serfor.mcsniffs.repository.EvaluacionCampoRespository;
import pe.gob.serfor.mcsniffs.repository.LogAuditoriaRepository;
import pe.gob.serfor.mcsniffs.repository.util.LogAuditoria;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

@Repository
public class EvaluacionCampoRespositoryImpl extends JdbcDaoSupport implements EvaluacionCampoRespository{
    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    @Autowired
    LogAuditoriaRepository logAuditoriaRepository;

    private static final Logger log = LogManager.getLogger(EvaluacionCampoRespositoryImpl.class);
    @PersistenceContext
    private EntityManager entityManager;
    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

    @Override
    public ResultClassEntity registroEvaluacionCampo(EvaluacionCampoEntity p) {
        ResultClassEntity result = new ResultClassEntity();
        try{

          //  obtenerEvaluacionCampo
        StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("planmanejo.pa_EvaluacionCampo_Registrar");
        processStored.registerStoredProcedureParameter("idEvaluacionCampo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idEvaluacionCampoEstado", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("cites", Boolean.class, ParameterMode.IN);
        // processStored.registerStoredProcedureParameter("fechaInicioEvaluacion", Date.class, ParameterMode.IN);
        // processStored.registerStoredProcedureParameter("fechaFinEvaluacion", Date.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("fechaInicioImpedimentos", Date.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("fechaFinImpedimentos", Date.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("comunidadNativaCampesina", Boolean.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("resultadoFavorable", Boolean.class, ParameterMode.IN);

        processStored.registerStoredProcedureParameter("usuarioRegistro", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("documentoGestion", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("tipoDocumentoGestion", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idInspector", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("comentario", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idArchivo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("fechaDocumento", Date.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("numeroDocumento", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("tipoDocumento", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("asunto", String.class, ParameterMode.IN);
        //resultado
        processStored.registerStoredProcedureParameter("tipoDocumentoResultado", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("numeroDocumentoResultado", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("fechaDocumentoResultado", Date.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idArchivoResultado", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("fechaInicioNotificarTitular", Date.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("fechaFinNotificarTitular", Date.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("fechaDocumentoNotificarTitular", Date.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("numeroDocumentoNotificarTitular", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("asuntoNotificarTitular", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("check", Boolean.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("motivoSuspension", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("fechaInicioSuspension", Date.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("fechaFinSuspension", Date.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("fechaDocumentoSuspension", Date.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("numeroDocumentoSuspension", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("asuntoSuspension", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("asuntoInfo", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("feFechaDocumentoInfo", Date.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("codigoPerfil", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("descripcionPerfil", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("inspector", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("tipoInspeccion", String.class, ParameterMode.IN);

         processStored.registerStoredProcedureParameter("idEval", Integer.class, ParameterMode.OUT);    
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idEvaluacionCampo", p.getIdEvaluacionCampo());
        processStored.setParameter("idEvaluacionCampoEstado", p.getIdEvaluacionCampoEstado());
        processStored.setParameter("cites", p.getCites());
        processStored.setParameter("fechaInicioImpedimentos", p.getFechaInicioImpedimentos());
        processStored.setParameter("fechaFinImpedimentos", p.getFechaFinImpedimentos());
        processStored.setParameter("comunidadNativaCampesina", p.getComunidadNatidadCampesina());
        processStored.setParameter("resultadoFavorable", p.getResultadoFavorable());

        processStored.setParameter("usuarioRegistro", p.getIdUsuarioRegistro());
        processStored.setParameter("documentoGestion", p.getDocumentoGestion());
        processStored.setParameter("tipoDocumentoGestion", p.getTipoDocumentoGestion());
        processStored.setParameter("idInspector", p.getIdInspector());
        processStored.setParameter("comentario", p.getComentario());
        processStored.setParameter("idArchivo", p.getIdArchivo());
        processStored.setParameter("idPlanManejo", p.getIdPlanManejo());
        processStored.setParameter("fechaDocumento", p.getFechaDocumento());
        processStored.setParameter("numeroDocumento", p.getNumeroDocumento());
        processStored.setParameter("tipoDocumento", p.getTipoDocumento());
        processStored.setParameter("asunto", p.getAsunto());

        processStored.setParameter("tipoDocumentoResultado", p.getTipoDocumentoResultado());
        processStored.setParameter("numeroDocumentoResultado", p.getNumeroDocumentoResultado());
        processStored.setParameter("fechaDocumentoResultado", p.getFechaDocumentoResultado());
        processStored.setParameter("idArchivoResultado", p.getIdArchivoResultado());
        processStored.setParameter("fechaInicioNotificarTitular", p.getFechaInicioNotificarTitular());
        processStored.setParameter("fechaFinNotificarTitular", p.getFechaFinNotificarTitular());
        processStored.setParameter("fechaDocumentoNotificarTitular", p.getFechaDocumentoNotificarTitular());
        processStored.setParameter("numeroDocumentoNotificarTitular", p.getNumeroDocumentoNotificarTitular());
        processStored.setParameter("asuntoNotificarTitular", p.getAsuntoNotificarTitular());
        processStored.setParameter("check", p.getCheck());
        processStored.setParameter("motivoSuspension", p.getMotivoSuspension());
        processStored.setParameter("fechaInicioSuspension", p.getFechaInicioSuspension());
        processStored.setParameter("fechaFinSuspension", p.getFechaFinSuspension());
        processStored.setParameter("fechaDocumentoSuspension", p.getFechaDocumentoSuspension());
        processStored.setParameter("numeroDocumentoSuspension", p.getNumeroDocumentoSuspension());
        processStored.setParameter("asuntoSuspension", p.getAsuntoSuspension());
        processStored.setParameter("asuntoInfo", p.getAsuntoInfo());
        processStored.setParameter("feFechaDocumentoInfo", p.getFeFechaDocumentoInfo());
        processStored.setParameter("codigoPerfil", p.getCodigoPerfil());
        processStored.setParameter("descripcionPerfil", p.getDescripcionPerfil());
        processStored.setParameter("inspector", p.getInspector());
        processStored.setParameter("tipoInspeccion", p.getTipoInspeccion());

        processStored.execute();
        Integer idEvaluacionCampo = Integer.parseInt(""+processStored.getOutputParameterValue("idEval"));
        result.setCodigo(idEvaluacionCampo);
        result.setMessage("Se registró la Evaluación de Campo correctamente.");
        result.setSuccess(true);

        LogAuditoriaEntity logAuditoriaEntity;

        if(p.getIdEvaluacionCampo() == null || p.getIdEvaluacionCampo() == 0){

            logAuditoriaEntity = new LogAuditoriaEntity(
                    LogAuditoria.Table.T_MVC_EVALUACION_CAMPO,
                    LogAuditoria.REGISTRAR,
                    LogAuditoria.DescripcionAccion.Registrar.T_MVC_EVALUACION_CAMPO + idEvaluacionCampo,
                    p.getIdUsuarioRegistro());

        }else {

            logAuditoriaEntity = new LogAuditoriaEntity(
                    LogAuditoria.Table.T_MVC_EVALUACION_CAMPO,
                    LogAuditoria.ACTUALIZAR,
                    LogAuditoria.DescripcionAccion.Actualizar.T_MVC_EVALUACION_CAMPO + p.getIdEvaluacionCampo(),
                    p.getIdUsuarioRegistro());

                if(p.getListNotificar()!=null && p.getListNotificar().size()>0){

                    for(EvaluacionCampoNotificar dto : p.getListNotificar()) {
                            StoredProcedureQuery processStored_ = entityManager.createStoredProcedureQuery("planmanejo.pa_EvaluacionCampoNotificar_Registrar");
                            processStored_.registerStoredProcedureParameter("idEvaluacionCampoNotificar", Integer.class, ParameterMode.IN);
                            processStored_.registerStoredProcedureParameter("idEvaluacionCampo", Integer.class, ParameterMode.IN);
                            processStored_.registerStoredProcedureParameter("asunto", String.class, ParameterMode.IN);
                            processStored_.registerStoredProcedureParameter("entidad", String.class, ParameterMode.IN);
                            processStored_.registerStoredProcedureParameter("idArchivo", Integer.class, ParameterMode.IN);
                            processStored_.registerStoredProcedureParameter("idTipoDocumento", String.class, ParameterMode.IN);
                            processStored_.registerStoredProcedureParameter("numeroDocumento", String.class, ParameterMode.IN);
                            processStored_.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);

                            SpUtil.enableNullParams(processStored_);
                            processStored_.setParameter("idEvaluacionCampoNotificar", dto.getIdEvaluacionCampoNotificar());
                            processStored_.setParameter("idEvaluacionCampo", idEvaluacionCampo);
                            processStored_.setParameter("asunto", dto.getAsunto());
                            processStored_.setParameter("entidad", dto.getEntidad());
                            processStored_.setParameter("idArchivo", dto.getIdArchivo());
                            processStored_.setParameter("idTipoDocumento", dto.getIdTipoDocumento());
                            processStored_.setParameter("numeroDocumento", dto.getNumeroDocumento());
                            processStored_.setParameter("idUsuarioRegistro", dto.getIdUsuarioRegistro());

                            processStored_.execute();


                        }

                }

        }
        logAuditoriaRepository.RegistrarLogAuditoria(logAuditoriaEntity);
        return result;
        }
        catch (Exception e){
            log.error("EvaluacionCampoRespositoryImpl- registroEvaluacionCampo"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }


    @Override
    public ResultClassEntity registroEvaluacionCampoEntidad(List<EvaluacionCampoEntidad>list) {
        ResultClassEntity result = new ResultClassEntity();
     
        try {

        for(EvaluacionCampoEntidad p:list){



        }
            result.setSuccess(true);
            result.setMessage("Se registró correctamente.");
            return result;
        } catch (Exception e) {
            log.error("EvaluacionCampoImpl - registroEvaluacionCampoEntidad"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }

    @Override
    public ResultClassEntity NotificacionEvaluacionCampo(EvaluacionCampoEntity p) {
        ResultClassEntity result = new ResultClassEntity();
        try{

            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_EvaluacionCampo_Notificacion");
            processStored.registerStoredProcedureParameter("idEvaluacionCampo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idEvaluacionCampoEstado", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idEvaluacionCampo", p.getIdEvaluacionCampo());
            processStored.setParameter("idEvaluacionCampoEstado", p.getIdEvaluacionCampoEstado());
            processStored.setParameter("idUsuarioRegistro", p.getIdUsuarioRegistro());
            processStored.execute();

            result.setSuccess(true);
            result.setMessage("Se envio la notificación correctamente.");

            LogAuditoriaEntity logAuditoriaEntity = new LogAuditoriaEntity(
                    LogAuditoria.Table.T_MVC_EVALUACION_CAMPO,
                    LogAuditoria.ACTUALIZAR,
                    LogAuditoria.DescripcionAccion.Actualizar.T_MVC_EVALUACION_CAMPO + p.getIdEvaluacionCampo(),
                    p.getIdUsuarioRegistro());

            logAuditoriaRepository.RegistrarLogAuditoria(logAuditoriaEntity);


            return  result;
        }
        catch (Exception e){
            log.error("EvaluacionCampoRespositoryImpl- notificacionEvaluacionCampo"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }

    }
    @Override
    public ResultClassEntity obtenerEvaluacionCampo(EvaluacionCampoEntity p) {
        ResultClassEntity result = new ResultClassEntity();
        try{

            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_EvaluacionCampo_Obtener");
            processStored.registerStoredProcedureParameter("idEvaluacionCampo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idEvaluacionCampo", p.getIdEvaluacionCampo());
            processStored.setParameter("idPlanManejo", p.getIdPlanManejo());
            processStored.execute();
            List<Object[]> spResult =processStored.getResultList();
            EvaluacionCampoEntity obj = new EvaluacionCampoEntity();
            if (spResult.size() >= 1) {
                for (Object[] row : spResult) {
                    obj.setIdEvaluacionCampo((Integer)row[0]) ;
                    obj.setIdEvaluacionCampoEstado((Integer)row[1]) ;
                    obj.setDocumentoGestion((Integer)row[2]); ;
                    obj.setCites((Boolean)row[3]) ;
                   // obj.setFechaInicioEvaluacion((Date)row[4]) ;
                   // obj.setFechaFinEvaluacion((Date)row[5]) ;
                    obj.setFechaInicioImpedimentos((Date)row[4]); ;
                    obj.setFechaFinImpedimentos((Date)row[5]) ;
                    obj.setComunidadNatidadCampesina((Boolean)row[6]) ;
                    obj.setResultadoFavorable((Boolean) row[7]) ;
                    obj.setNotificacion((Boolean) row[8]) ;
                    obj.setIdEvaluacionCampoVersion((Integer) row[9]) ;
                    obj.setTipoDocumentoGestion((String)row[10]) ;
                    obj.setEvaluacionCampoEstado((String)row[11]) ;
                    obj.setTitular((String) row[12]);
                    obj.setNumThActoAdmin((String) row[13]);
                    obj.setIdUsuarioRegistro((Integer) row[14]);
                    obj.setTipoDocumentoGestionTexto((String) row[15]);
                    obj.setComentario((String) row[16]);
                    obj.setIdInspector((Integer) row[17]);     
                    obj.setFechaDocumento((Date)row[18]);
                    obj.setNumeroDocumento((String) row[19]);
                    obj.setTipoDocumento((String) row[20]);
                    obj.setAsunto((String) row[21]);                   
                    //resultado
                    obj.setTipoDocumentoResultado((String) row[22]);
                    obj.setNumeroDocumentoResultado((String) row[23]);
                    obj.setFechaDocumentoResultado((Date)row[24]);
                    obj.setIdArchivoResultado((Integer) row[25]);

                    obj.setFechaInicioNotificarTitular((Date)row[26]);
                    obj.setFechaFinNotificarTitular((Date)row[27]);
                    obj.setFechaDocumentoNotificarTitular((Date)row[28]);
                    obj.setNumeroDocumentoNotificarTitular((String)row[29]);
                    obj.setAsuntoNotificarTitular((String)row[30]);
                    obj.setCheck((Boolean)row[31]);
                    obj.setMotivoSuspension((String)row[32]);
                    obj.setFechaInicioSuspension((Date)row[33]);
                    obj.setFechaFinSuspension((Date)row[34]);
                    obj.setFechaDocumentoSuspension((Date)row[35]);
                    obj.setNumeroDocumentoSuspension((String)row[36]);
                    obj.setAsuntoSuspension((String)row[37]);
                    obj.setFechaNotificacionSuspension((Date)row[38]);
                    obj.setFechaNotificacionTitular((Date)row[39]);
                    obj.setNotificacionSuspension((Boolean)row[40]);
                    obj.setIdPlanManejo(row[41]!=null?(Integer)row[41]:0);
                    obj.setFechaRegistro((Date)row[42]);
                    obj.setDescripcionPlan((String)row[43]);
                    obj.setCodigoEstado((String)row[44]);
                }
            }


            result.setData(obj);
            result.setSuccess(true);
            result.setMessage("Se envio la notificación correctamente.");
            return  result;
        }
        catch (Exception e){
            log.error("EvaluacionCampoRespositoryImpl- obtenerEvaluacionCampo"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }

    }
     @Override
      public ResultClassEntity obtenerEvaluacionCampoNotificar(EvaluacionCampoEntity p) {
        ResultClassEntity result = new ResultClassEntity();
        List<EvaluacionCampoNotificar> list = new ArrayList<EvaluacionCampoNotificar>();
        
        try{

            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_EvaluacionCampoNotificar_Listar");
            processStored.registerStoredProcedureParameter("idEvaluacionCampo", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idEvaluacionCampo", p.getIdEvaluacionCampo());

            processStored.execute();
            List<Object[]> spResult =processStored.getResultList();
            EvaluacionCampoNotificar obj = new EvaluacionCampoNotificar();
            if (spResult.size() >= 1) {
                for (Object[] row : spResult) {
                    obj.setIdEvaluacionCampoNotificar((Integer)row[0]) ;
                    obj.setIdEvaluacionCampo((Integer)row[1]) ;
                    obj.setAsunto((String)row[2]); ;
                    obj.setEntidad((String)row[3]) ; 
                    obj.setIdArchivo((Integer)row[4]); ;
                    obj.setIdTipoDocumento((String)row[5]) ;
                    obj.setNumeroDocumento((String)row[6]) ;
                    

                   list.add(obj);
                }
            }


            result.setData(list);
            result.setSuccess(true);
            result.setMessage("Se envio la notificación correctamente.");
            return  result;
        }
        catch (Exception e){
            log.error("EvaluacionCampoRespositoryImpl- obtenerEvaluacionCampo"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }

    }

     @Override
      public ResultClassEntity eliminarEvaluacionCampoNotificar(EvaluacionCampoNotificar p) {
        ResultClassEntity result = new ResultClassEntity();
        List<EvaluacionCampoNotificar> list = new ArrayList<EvaluacionCampoNotificar>();
        
        try{

            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_EvaluacionCampoNotificar_Eliminar");
            processStored.registerStoredProcedureParameter("idEvaluacionCampoNotificar", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idEvaluacionCampoNotificar", p.getIdEvaluacionCampoNotificar());
            processStored.setParameter("idUsuarioRegistro", p.getIdUsuarioRegistro());

            processStored.execute();

            result.setSuccess(true);
            result.setMessage("Se elimino correctamente.");
            return  result;
        }
        catch (Exception e){
            log.error("EvaluacionCampoRespositoryImpl- obtenerEvaluacionCampo"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }

    }
    @Override
    public ResultClassEntity obtenerEvaluacionOcular(EvaluacionCampoEntity p) {
        ResultClassEntity result = new ResultClassEntity();
        try{

            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_EvaluacionOcular_Obtener");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejo", p.getIdPlanManejo());

            processStored.execute();
            List<Object[]> spResult =processStored.getResultList();
            EvaluacionCampoEntity obj = new EvaluacionCampoEntity();
            if (spResult.size() >= 1) {
                for (Object[] row : spResult) {
                    obj.setIdEvaluacionCampo((Integer)row[0]) ;
                    obj.setIdEvaluacionCampoEstado((Integer)row[1]) ;
                    obj.setDocumentoGestion((Integer)row[2]); ;
                    obj.setCites((Boolean)row[3]) ;
                  //  obj.setFechaInicioEvaluacion((Date)row[4]) ;
                  //  obj.setFechaFinEvaluacion((Date)row[5]) ;
                    obj.setFechaInicioImpedimentos((Date)row[6]); ;
                    obj.setFechaFinImpedimentos((Date)row[7]) ;
                    obj.setComunidadNatidadCampesina((Boolean)row[8]) ;
                    obj.setResultadoFavorable((Boolean) row[9]) ;
                    obj.setNotificacion((Boolean) row[10]) ;
                    obj.setIdEvaluacionCampoVersion((Integer) row[11]) ;
                    obj.setTipoDocumentoGestion((String)row[12]) ;
                    obj.setEvaluacionCampoEstado((String)row[13]) ;
                    obj.setTitular((String) row[14]);
                    obj.setNumThActoAdmin((String) row[15]);
                    obj.setIdUsuarioRegistro((Integer) row[16]);
                    obj.setTipoDocumentoGestionTexto((String) row[17]);
                }
            }


            result.setData(obj);
            result.setSuccess(true);
            result.setMessage("Se obtuvo la inspeccionOcular.");
            return  result;
        }
        catch (Exception e){
            log.error("EvaluacionCampoRespositoryImpl- obtenerEvaluacionOcular"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }

    }

    @Override
    public ResultClassEntity registroEvaluacionCampoArchivo(EvaluacionCampoArchivoEntity p) {

        ResultClassEntity result = new ResultClassEntity();
        log.info("revisarParametros: {}", p.toString());

        try{

        StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_EvaluacionCampoArchivo_Registrar");
        processStored.registerStoredProcedureParameter("idEvaluacionCampoArchivo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idEvaluacionCampo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idArchivo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idTipoDocumento", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idTipoSeccionArchivo", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("description", String.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idEvaluacionCampoArchivo", p.getIdEvaluacionCampoArchivo());
        processStored.setParameter("idEvaluacionCampo", p.getIdEvaluacionCampo());
        processStored.setParameter("idArchivo", p.getIdArchivo());
        processStored.setParameter("idTipoDocumento", p.getIdTipoDocumento());
        processStored.setParameter("idTipoSeccionArchivo", p.getIdTipoSeccionArchivo());
        processStored.setParameter("idUsuarioRegistro", p.getIdUsuarioRegistro());
            processStored.setParameter("description", p.getDescription());
        processStored.execute();
        List<Object[]> spResult =processStored.getResultList();
            EvaluacionCampoArchivoEntity temp = new EvaluacionCampoArchivoEntity();
        if (spResult.size() >= 1) {
            for (Object[] row : spResult) {
                temp.setIdEvaluacionCampoArchivo((Integer) row[0]);
                temp.setIdEvaluacionCampo((Integer) row[1]);
                temp.setIdArchivo((Integer) row[2]);
                temp.setIdTipoDocumento((String) row[3]);
                temp.setIdTipoSeccionArchivo((Integer) row[4]);
                temp.setNombre((String) row[5]);
                temp.setTipoDocumento((String) row[6]);
                temp.setDescription((String) row[7]);
            }
        }
        result.setData(temp);
        result.setSuccess(true);
        result.setMessage("Se registró el archivo correctamente.");
        return  result;
    } catch (Exception e){
        log.error("EvaluacionCampoRespositoryImpl- registroEvaluacionCampoArchivo"+"Ocurrió un error :" + e.getMessage());
        result.setSuccess(false);
        result.setMessage("Ocurrió un error.");
        return  result;
     }
    }
    @Override
    public ResultClassEntity eliminarEvaluacionCampoArchivo(EvaluacionCampoArchivoEntity p) {

        ResultClassEntity result = new ResultClassEntity();

        try{

            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_EvaluacionCampoArchivo_Eliminar");
            processStored.registerStoredProcedureParameter("idEvaluacionCampoArchivo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idEvaluacionCampoArchivo", p.getIdEvaluacionCampoArchivo());
            processStored.setParameter("idUsuarioRegistro", p.getIdUsuarioRegistro());
            processStored.execute();
            result.setSuccess(true);
            result.setMessage("Se eliminó el registro correctamente.");
            return  result;
        } catch (Exception e){
            log.error("EvaluacionCampoRespositoryImpl- eliminarEvaluacionCampoArchivo"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }

    @Override
    public ResultClassEntity listarPorSeccionEvaluacionCampoArchivo(EvaluacionCampoArchivoEntity p) {

        ResultClassEntity result = new ResultClassEntity();
        List<EvaluacionCampoArchivoEntity> list = new ArrayList<EvaluacionCampoArchivoEntity>();
        try{

            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_EvaluacionCampoArchivo_ListarPorSeccion");
            processStored.registerStoredProcedureParameter("idEvaluacionCampo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idTipoSeccionArchivo", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idEvaluacionCampo", p.getIdEvaluacionCampo());
            processStored.setParameter("idTipoSeccionArchivo", p.getIdTipoSeccionArchivo());

            processStored.execute();
            List<Object[]> spResult =processStored.getResultList();

            if (spResult.size() >= 1) {
                for (Object[] row : spResult) {
                    EvaluacionCampoArchivoEntity temp = new EvaluacionCampoArchivoEntity();
                    temp.setIdEvaluacionCampoArchivo((Integer) row[0]);
                    temp.setIdEvaluacionCampo((Integer) row[1]);
                    temp.setIdTipoSeccionArchivo((Integer) row[2]);
                    temp.setIdArchivo((Integer) row[3]);
                    temp.setIdTipoDocumento((String) row[4]);
                    temp.setNombre((String) row[5]);
                    temp.setTipoDocumento((String) row[6]);
                    list.add(temp);

                }
            }
            result.setData(list);
            result.setSuccess(true);
            return  result;
        } catch (Exception e){
            log.error("EvaluacionCampoRespositoryImpl- listarPorSeccionEvaluacionCampoArchivo"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }
    @Override
    public ResultClassEntity listarEvaluacionCampoArchivoInspeccion(EvaluacionCampoArchivoEntity p) {

        ResultClassEntity result = new ResultClassEntity();
        List<EvaluacionCampoArchivoEntity> list = new ArrayList<EvaluacionCampoArchivoEntity>();
        try{

            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_EvaluacionCampoArchivoInspeccion_Listar");
            processStored.registerStoredProcedureParameter("idEvaluacionCampo", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idEvaluacionCampo", p.getIdEvaluacionCampo());

            processStored.execute();
            List<Object[]> spResult =processStored.getResultList();

            if (spResult.size() >= 1) {
                for (Object[] row : spResult) {
                    EvaluacionCampoArchivoEntity temp = new EvaluacionCampoArchivoEntity();
                    temp.setIdEvaluacionCampoArchivo((Integer) row[0]);
                    temp.setIdEvaluacionCampo((Integer) row[1]);
                    temp.setIdTipoSeccionArchivo((Integer) row[2]);
                    temp.setIdArchivo((Integer) row[3]);
                    temp.setIdTipoDocumento((String) row[4]);
                    temp.setNombre((String) row[5]);
                    temp.setTipoDocumento((String) row[6]);
                    temp.setAccept((String) row[7]);
                    temp.setExtension((String) row[8]);
                    temp.setDescription((String) row[9]);
                    list.add(temp);

                }
            }
            result.setData(list);
            result.setSuccess(true);
            return  result;
        } catch (Exception e){
            log.error("EvaluacionCampoRespositoryImpl- listarEvaluacionCampoArchivoInspeccion"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }
    @Override
    public ResultClassEntity obtenerEvaluacionCampoArchivo(
            EvaluacionCampoArchivoEntity p) {

        ResultClassEntity result = new ResultClassEntity();
        List<EvaluacionCampoArchivoEntity> objList=new ArrayList<EvaluacionCampoArchivoEntity>();
        try{

            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("dbo.pa_EvaluacionCampoArchivo_Listar");
            processStored.registerStoredProcedureParameter("idEvaluacionCampo", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idEvaluacionCampo", p.getIdEvaluacionCampo());

            processStored.execute();
            List<Object[]> spResult =processStored.getResultList();

            if (spResult.size() >= 1) {
                for (Object[] row : spResult) {
                    EvaluacionCampoArchivoEntity obj = new EvaluacionCampoArchivoEntity();
                    obj.setIdEvaluacionCampoArchivo((Integer)row[0]);
                    obj.setIdEvaluacionCampo((Integer)row[1]) ;
                    obj.setIdArchivo((Integer)row[2]);
                    obj.setIdTipoSeccionArchivo((Integer)row[3]);
                    obj.setIdTipoDocumento((String)row[4]);
                    obj.setNombre((String)row[5]);
                    obj.setTipoDocumento((String)row[6]);
                    objList.add(obj);

                }
            }
            result.setData(objList);
            result.setSuccess(true);
            return  result;
        } catch (Exception e){
            log.error("EvaluacionCampoRespositoryImpl- obtenerEvaluacionCampoArchivo"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }

    @Override
    public ResultClassEntity listarEvaluacionCampo(EvaluacionCampoDto p) {
        ResultClassEntity result = new ResultClassEntity();
        List<EvaluacionCampoDto> objList=new ArrayList<EvaluacionCampoDto>();
        try{

            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("planmanejo.pa_EvaluacionCampo_Listar");
            processStored.registerStoredProcedureParameter("idEvaluacionCampo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idEvaluacionCampoEstado", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("titular", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("apellidoTitular", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numTHActoAdmin", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idEvaluacionVersion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageNum", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pagSize", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("documentoGestion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoDocumentoGestion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idEvaluacionCampo", p.getIdEvaluacionCampo());
            processStored.setParameter("idEvaluacionCampoEstado", p.getIdEvaluacionCampoEstado());
            processStored.setParameter("titular", p.getTitular());
            processStored.setParameter("apellidoTitular", p.getApellidoTitular());
            processStored.setParameter("numTHActoAdmin", p.getNumThActoAdmin());
            processStored.setParameter("idEvaluacionVersion", p.getIdEvaluacionCampoVersion());
            processStored.setParameter("pageNum", p.getPageNum());
            processStored.setParameter("pagSize", p.getPageSize());
            processStored.setParameter("documentoGestion", p.getDocumentoGestion());
            processStored.setParameter("tipoDocumentoGestion", p.getTipoDocumentoGestion());
            processStored.setParameter("idPlanManejo", p.getIdPlanManejo());

            processStored.execute();
            List<Object[]> spResult =processStored.getResultList();
            if (spResult.size() >= 1) {
                for (Object[] row : spResult) {
                    EvaluacionCampoDto obj=new EvaluacionCampoDto();
                    obj.setIdEvaluacionCampo((Integer)row[0]) ;
                    obj.setIdEvaluacionCampoEstado((Integer)row[1]) ;
                    obj.setDocumentoGestion((Integer)row[2]); 
                    obj.setCites((Boolean)row[3]) ;
                    obj.setFechaInicioEvaluacion((Date)row[4]) ;
                    obj.setFechaFinEvaluacion((Date)row[5]) ;
                    obj.setFechaInicioImpedimentos((Date)row[6]); ;
                    obj.setFechaFinImpedimentos((Date)row[7]) ;
                    obj.setComunidadNatidadCampesina((Boolean)row[8]) ;
                    obj.setResultadoFavorable((Boolean) row[9]) ;
                    obj.setNotificacion((Boolean) row[10]) ;
                    obj.setIdEvaluacionCampoVersion((Integer) row[11]) ;
                    obj.setTipoDocumentoGestion((String)row[12]) ;
                    obj.setEvaluacionCampoEstado((String)row[13]) ;
                    obj.setTitular((String) row[14]);
                    obj.setNumThActoAdmin((String) row[15]);
                    obj.setIdUsuarioRegistro((Integer) row[16]);
                    obj.setTipoDocumentoGestionTexto((String) row[17]);
                    obj.setIdArchivo((Integer) row[18]);
                    result.setTotalRecord((Integer) row[19]);
                    obj.setFechaRegistro((Date) row[20]);
                    obj.setFeFechaDocumentoInfo((Date) row[21]);
                    obj.setAsuntoInfo((String) row[22]);
                    obj.setNumeroDocumento((String) row[23]);
                    obj.setInspector((row[24] == null ? "" : (String) row[24]));
                    obj.setFechaInspeccion((row[25] == null ? null : (Date) row[25]));
                    obj.setFechaInforme((row[26] == null ? null : (Date) row[26]));
                    obj.setIdArchivoResultado((row[27] == null ? 0 : (Integer) row[27]));
                    obj.setCodigoPerfil((row[28] == null ? "" : (String) row[28]));
                    obj.setDescripcionPerfil((row[29] == null ? "" : (String) row[29]));


                    objList.add(obj);

                }
            }
            result.setData(objList);
            result.setSuccess(true);
            return  result;
        } catch (Exception e){
            log.error("EvaluacionCampoRespositoryImpl- listarEvaluacionCampo"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }


    }


    @Override
    public ResultClassEntity filtrarEvaluacion(EvaluacionCampoDto p) {
        ResultClassEntity result = new ResultClassEntity();
        List<EvaluacionCampoDto> objList=new ArrayList<EvaluacionCampoDto>();
        try{

            log.info(p.getIdEvaluacionCampo());
            log.info(p.toString());

            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("planmanejo.pa_EvaluacionCampo_ListarPorFiltro");
            processStored.registerStoredProcedureParameter("idEvaluacionCampo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idEvaluacionCampoEstado", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("titular", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("apellidoTitular", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numTHActoAdmin", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idEvaluacionVersion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageNum", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pagSize", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroDocumento", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoDocumentoGestion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoPlan", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoPerfil", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("ubigeos", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoInspeccion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idAutoridadDependencia", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idEvaluacionCampo", p.getIdEvaluacionCampo());
            processStored.setParameter("idEvaluacionCampoEstado", p.getIdEvaluacionCampoEstado());
            processStored.setParameter("titular", p.getTitular());
            processStored.setParameter("apellidoTitular", p.getApellidoTitular());
            processStored.setParameter("numTHActoAdmin", p.getNumThActoAdmin());
            processStored.setParameter("idEvaluacionVersion", p.getIdEvaluacionCampoVersion());
            processStored.setParameter("pageNum", p.getPageNum());
            processStored.setParameter("pagSize", p.getPageSize());
            processStored.setParameter("numeroDocumento", p.getNumeroDocumento());
            processStored.setParameter("tipoDocumentoGestion", p.getTipoDocumentoGestion());
            processStored.setParameter("idPlanManejo", p.getIdPlanManejo());
            processStored.setParameter("tipoPlan", p.getTipoPlan());
            processStored.setParameter("codigoPerfil", p.getCodigoPerfil());
            processStored.setParameter("ubigeos", p.getUbigeos());
            processStored.setParameter("tipoInspeccion", p.getTipoInspeccion());
            processStored.setParameter("idAutoridadDependencia", p.getIdAutoridadDependencia());
            processStored.execute();
            List<Object[]> spResult =processStored.getResultList();
            if (spResult.size() >= 1) {
                for (Object[] row : spResult) {
                    EvaluacionCampoDto obj=new EvaluacionCampoDto();
                    obj.setIdEvaluacionCampo((Integer)row[0]) ;
                    obj.setIdEvaluacionCampoEstado((Integer)row[1]) ;
                    obj.setDocumentoGestion((Integer)row[2]);
                    obj.setCites((Boolean)row[3]) ;
                    obj.setFechaInicioEvaluacion((Date)row[4]) ;
                    obj.setFechaFinEvaluacion((Date)row[5]) ;
                    obj.setFechaInicioImpedimentos((Date)row[6]); ;
                    obj.setFechaFinImpedimentos((Date)row[7]) ;
                    obj.setComunidadNatidadCampesina((Boolean)row[8]) ;
                    obj.setResultadoFavorable((Boolean) row[9]) ;
                    obj.setNotificacion((Boolean) row[10]) ;
                    obj.setIdEvaluacionCampoVersion((Integer) row[11]) ;
                    obj.setTipoDocumentoGestion((String)row[12]) ;
                    obj.setEvaluacionCampoEstado((String)row[13]) ;
                    obj.setTitular((String) row[14]);
                    obj.setNumThActoAdmin((String) row[15]);
                    obj.setIdUsuarioRegistro((Integer) row[16]);
                    obj.setTipoDocumentoGestionTexto((String) row[17]);
                    obj.setIdArchivo((Integer) row[18]);
                    result.setTotalRecord((Integer) row[19]);
                    obj.setFechaRegistro((Date) row[20]);
                    obj.setTipoPlan((String) row[21]);
                    obj.setIdPlanManejo(row[22]!=null?(Integer) row[22]:0);
                    obj.setNumeroDocumento((String) row[23]);
                    objList.add(obj);

                }
            }
            result.setData(objList);
            result.setSuccess(true);
            return  result;
        } catch (Exception e){
            log.error("EvaluacionCampoRespositoryImpl- listarEvaluacionCampo"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }


    }
    
}

package pe.gob.serfor.mcsniffs.repository.impl;

import org.apache.logging.log4j.LogManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.entity.*;

//import pe.gob.serfor.mcsniffs.entity.Dto.SolicitudConcesion.ResponsableExperienciaLaboralDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.CapacitacionDto;
import pe.gob.serfor.mcsniffs.repository.LogAuditoriaRepository;
import pe.gob.serfor.mcsniffs.repository.ProcesoOfertaRepository;
import pe.gob.serfor.mcsniffs.repository.util.LogAuditoria;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Repository
public class ProcesoOfertaRepositoryImpl extends JdbcDaoSupport implements ProcesoOfertaRepository {
    /**
     * @autor: JaquelineDB [13-06-2021]
     * @modificado:
     * @descripción: {Servicio de Proceso oferta en esta clase consultan
     * todo lo referente a esta tabla}
     *
     */
    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    @Autowired
    LogAuditoriaRepository logAuditoriaRepository;

   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ProcesoOfertaRepositoryImpl.class);

    @PersistenceContext
    private EntityManager em;


    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

    /**
     * @autor: JaquelineDB [13-06-2021]
     * @modificado:
     * @descripción: {Guarda e proceso en oferta}
     * @param:consulta
     */
    @Override
    public ResultClassEntity guardarProcesoOferta(ProcesoOfertaEntity obj) throws Exception{
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("dbo.pa_ProcesoOferta_insertar");
            sp.registerStoredProcedureParameter("idTipoProceso", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("agrupada", Boolean.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("asociada", Boolean.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("codigoGrupo", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("idStatusProceso", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("idProOferta", Integer.class, ParameterMode.OUT);
            SpUtil.enableNullParams(sp);
            sp.setParameter("idTipoProceso", obj.getIdTipoProceso());
            sp.setParameter("agrupada", obj.getAgrupada());
            sp.setParameter("asociada", obj.getAsociada());
            sp.setParameter("codigoGrupo", obj.getCodigoGrupo());
            sp.setParameter("idStatusProceso", obj.getIdStatusProceso());
            sp.setParameter("idUsuarioRegistro", obj.getIdUsuarioRegistro());
            sp.execute();
            Integer idProOferta = (Integer) sp.getOutputParameterValue("idProOferta");
            result.setCodigo(idProOferta);
            result.setSuccess(true);
            result.setMessage("Se inició el proceso.");
            return result;
        } catch (Exception e) {
            log.error("ProcesoOfertaRepositoryImpl - guardarProcesoOferta"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
            return result;
        }
    }

    /**
     * @autor: JaquelineDB [15-06-2021]
     * @modificado:
     * @descripción: {Lista los procesos en oferta}
     * @param:ProcesoOfertaRequestEntity
     */
    @Override
    public ResultClassEntity listarProcesoOferta(ProcesoOfertaRequestEntity obj) {
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_ProcesoOferta_ListarPorFiltros");
            processStored.registerStoredProcedureParameter("idProcesoOferta", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idTipoProceso", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idStatusProceso", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("agrupada", Boolean.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageNum", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageSize", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioConsulta", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("perfil", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idProcesoOferta", obj.getIdProcesoOferta());
            processStored.setParameter("idTipoProceso", obj.getIdTipoProceso());
            processStored.setParameter("idStatusProceso", obj.getIdStatusProceso());
            processStored.setParameter("agrupada", obj.getAgrupada());
            processStored.setParameter("pageNum", obj.getPageNum());
            processStored.setParameter("pageSize", obj.getPageSize());
            processStored.setParameter("idUsuarioConsulta", obj.getIdUsuarioConsulta());
            processStored.setParameter("perfil", obj.getPerfil());
            processStored.execute();
            List<Object[]> spResult =processStored.getResultList();
            List<ProcesoOfertaEntity>lstproceso=new ArrayList<>();
            if (spResult!= null && !spResult.isEmpty()){
                for (Object[] row : spResult) {
                    ProcesoOfertaEntity po = new ProcesoOfertaEntity();
                    po.setIdProcesoOferta((Integer) row[11]);
                    po.setIdTipoProceso((Integer) row[12]);
                    po.setNombreTipoProceso((String) row[13]);
                    po.setIdUnidadAprovechamientoTexto((String) row[14]);

                    po.setUbicacionUnidadAprovechamiento((String) row[15]);
                    po.setSuperficieUnidadAprovechamiento((String) row[16]);
                    po.setAgrupada((Boolean) row[17]);
                    po.setAgrupadaTexto((String) row[18]);
                    po.setAsociada((Boolean) row[19]);
                    po.setAsociadaTexto((String) row[20]);
                    po.setCodigoGrupo((String) row[21]);
                    po.setIdStatusProceso((Integer) row[22]);
                    po.setNombreStatusProceso((String) row[23]);
                    po.setRazonSocial((String) row[24]);
                    po.setNombrePersona((String) row[25]);
                    po.setNumeroDocumento((String) row[26]);
                    po.setNombreRegente((String) row[27]);
                    po.setFechaPostulacion((Date) row[28]);
                    result.setTotalRecord((Integer) row[30]);
                    lstproceso.add(po);
                }
            }

            result.setData(lstproceso);
            result.setSuccess(true);
            result.setMessage("Se listaron los procesos en oferta correctamente.");
            return result;
        } catch (Exception e) {
            log.error("ProcesoOfertaRepositoryImpl - listarProcesoOferta"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
            return result;
        }
    }

    /**
     * @autor: JaquelineDB [15-06-2021]
     * @modificado:
     * @descripción: {Actualiza el estatus del proceso en oferta}
     * @param:ProcesoOfertaRequestEntity
     */
    @Override
    public ResultClassEntity actualizarEsttatusProcesoOferta(Integer IdProcesoOferta, Integer IdEstatus, Integer IdUsuarioModificacion){

        ResultClassEntity result = new ResultClassEntity();
        try{
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("dbo.pa_ProcesoOferta_actualizarestatus");
            processStored.registerStoredProcedureParameter("idProcesoOferta", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idEstatus", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioModificacion", Integer.class, ParameterMode.IN);
            processStored.setParameter("idProcesoOferta", IdProcesoOferta);
            processStored.setParameter("idEstatus", IdEstatus);
            processStored.setParameter("idUsuarioModificacion", IdUsuarioModificacion);
            processStored.execute();
            result.setSuccess(true);
            result.setMessage("Se actualizó el proceso de oferta.");

            LogAuditoriaEntity logAuditoriaEntity = new LogAuditoriaEntity(
                    LogAuditoria.Table.T_MAD_PROCESO_OFERTA,
                    LogAuditoria.ACTUALIZAR,
                    LogAuditoria.DescripcionAccion.Registrar.T_MAD_PROCESO_OFERTA + IdProcesoOferta,
                    IdUsuarioModificacion);

            logAuditoriaRepository.RegistrarLogAuditoria(logAuditoriaEntity);

            return  result;
        }
        catch (Exception e){
            log.error("ProcesoOfertaRepositoryImpl - actualizarEsttatusProcesoOferta"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
            return  result;
        }
    }

    /**
     * @autor: Julio Meza [16-11-2021]
     * @modificado:
     * @descripción: {Elimina un Proceso de oferta, tb elimina el registro de las uas seleccionadas}
     * @param:ProcesoOfertaRequestEntity
     */
    @Override
    public ResultClassEntity eliminarProcesoOferta(ProcesoOfertaRequestEntity procesoOfertaRequestEntity) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("dbo.pa_ProcesoOferta_Eliminar");
            processStored.registerStoredProcedureParameter("idProcesoOferta", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);
            processStored.setParameter("idProcesoOferta", procesoOfertaRequestEntity.getIdProcesoOferta());
            processStored.setParameter("idUsuarioElimina", procesoOfertaRequestEntity.getIdUsuarioElimina());
            processStored.execute();
            result.setData(procesoOfertaRequestEntity);
            result.setSuccess(true);
            result.setMessage("Se eliminó el Proceso de Oferta correctamente.");
            return  result;

        } catch (Exception e) {
            log.error("ProcesoOfertaRepositoryImpl - eliminarProcesoOferta"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
            return  result;
        }
    }


    @Override
    public ResultClassEntity listaProcesoOferta(ProcesoOfertaDtoInput obj) {
        ResultClassEntity result = new ResultClassEntity();
        try {

            StoredProcedureQuery processStored = em.createStoredProcedureQuery("TituloHabilitante.pa_ProcesoOferta_Listar");
            processStored.registerStoredProcedureParameter("idProcesoOferta", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroProceso", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("descripcionEstadoProceso", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("P_PAGENUM", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("P_PAGESIZE", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("perfil", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idProcesoOferta", obj.getIdProcesoOferta());
            processStored.setParameter("numeroProceso", obj.getNumeroProceso());
            processStored.setParameter("descripcionEstadoProceso", obj.getDescripcionEstadoProceso());
            processStored.setParameter("P_PAGENUM", obj.getPageNum());
            processStored.setParameter("P_PAGESIZE", obj.getPageSize());
            processStored.setParameter("perfil", obj.getPerfil());
            processStored.execute();
            List<Object[]> spResult =processStored.getResultList();

            List<ProcesoOfertaDto>listaProceso=new ArrayList<>();
    
            if (spResult!= null && !spResult.isEmpty()){
                for (Object[] row : spResult) {
                    ProcesoOfertaDto procesoOfertaDto = new ProcesoOfertaDto();
                    procesoOfertaDto.setIdProcesoOferta((Integer) row[0]);
                    procesoOfertaDto.setNumeroProceso((String) row[1]);
                    procesoOfertaDto.setDescripcionEstadoProceso((String) row[2]);
                    procesoOfertaDto.setAutoridad((String) row[3]);
                    procesoOfertaDto.setFechaPublicacion((Date) row[4]);
                    procesoOfertaDto.setFechaFinalizacion((Date) row[5]);            
                    result.setTotalRecord((Integer) row[6]);
                    listaProceso.add(procesoOfertaDto);
                }
            }

            result.setData(listaProceso);
            result.setSuccess(true);
            result.setMessage("Se listaron los procesos en oferta correctamente.");
            return result;
        } catch (Exception e) {
            log.error("ProcesoOfertaRepositoryImpl - listarProcesoOferta"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
            return result;
        }
    }

    @Override
    public ResultClassEntity secuenciaProcesoOferta(ProcesoOfertaDtoInput obj) {
        ResultClassEntity result = new ResultClassEntity();
        try {

            StoredProcedureQuery processStored = em.createStoredProcedureQuery("TituloHabilitante.pa_ProcesoOferta_Secuencia");
            processStored.registerStoredProcedureParameter("perfil", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codautoridad", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idAutoridadForestal", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("NumeroProceso", String.class, ParameterMode.OUT); // Debes registrar el parámetro de salida

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("perfil", obj.getPerfil());
            processStored.setParameter("codautoridad", obj.getCodautoridad());
            processStored.setParameter("idAutoridadForestal", obj.getIdAutoridadForestal());
            processStored.execute();
            List<ProcesoOfertaDto>listaProceso=new ArrayList<>();

            String NumeroProceso = (String) processStored.getOutputParameterValue("NumeroProceso");

            ProcesoOfertaDto procesoOfertaSecuenciaDto = new ProcesoOfertaDto();
            procesoOfertaSecuenciaDto.setNumeroProceso((String) NumeroProceso);
            listaProceso.add(procesoOfertaSecuenciaDto);

            result.setData(listaProceso);
            result.setSuccess(true);
            result.setMessage("Se listaron los procesos en oferta correctamente.");
            return result;
        } catch (Exception e) {
            log.error("ProcesoOfertaRepositoryImpl - secuenciaProcesoOferta, Ocurrió un error : " + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
            return result;
        }
    }

    @Override
    public ResultClassEntity eliminarProcessOferta(ProcesoOfertaDtoInput obj) {
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = em
                    .createStoredProcedureQuery("Concesion.pa_ProcesoOferta_Eliminar");
            processStored.registerStoredProcedureParameter("idProcesoOferta", Integer.class,
                    ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idProcesoOferta", obj.getIdProcesoOferta());
            processStored.setParameter("idUsuarioElimina", obj.getIdUsuarioElimina());
            processStored.execute();
            result.setSuccess(true);
            result.setMessage("Se eliminó el proceso de oferta.");
            return result;
        } catch (Exception e) {
            log.error("ProcesoOfertaRepositoryImpl - eliminarProcessOferta"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }

    @Override
    public ResultClassEntity registrarProcesoOferta(ProcesoOfertaDto dto) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("Concesion.pa_ProcesoOferta_Registrar");
            processStored.registerStoredProcedureParameter("idProcesoOferta", Integer.class, ParameterMode.INOUT);
            processStored.registerStoredProcedureParameter("codigoTipoProceso", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroProceso", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaPublicacion", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaFinalizacion", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("estadoProceso", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idAutoridad", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);

            processStored.setParameter("idProcesoOferta", dto.getIdProcesoOferta());
            processStored.setParameter("codigoTipoProceso", dto.getCodigoTipoProceso());
            processStored.setParameter("numeroProceso", dto.getNumeroProceso());
            processStored.setParameter("fechaPublicacion", dto.getFechaPublicacion());
            processStored.setParameter("fechaFinalizacion", dto.getFechaFinalizacion());
            processStored.setParameter("estadoProceso", dto.getEstadoProceso());
            processStored.setParameter("idAutoridad", dto.getIdAutoridad());
            processStored.setParameter("idUsuarioRegistro", dto.getIdUsuarioRegistro());
            processStored.execute();

            Integer id = (Integer) processStored.getOutputParameterValue("idProcesoOferta");
            dto.setIdProcesoOferta(id);

            result.setSuccess(true);
            result.setMessage("Se registró correctamente.");


            return  result;

        } catch (Exception e) {
            log.error("ProcesoOfertaRepositoryImpl - registrarProcesoOferta"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }

    @Override
    public ResultClassEntity actualizarEstadoProcesoOferta(ProcesoOfertaDto dto){

        ResultClassEntity result = new ResultClassEntity();
        try{
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("Concesion.pa_EstadoProcesoOferta_Actualizar");
            processStored.registerStoredProcedureParameter("idProcesoOferta", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("estadoProceso", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioModificacion", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);

            processStored.setParameter("idProcesoOferta", dto.getIdProcesoOferta());
            processStored.setParameter("estadoProceso", dto.getEstadoProceso());
            processStored.setParameter("idUsuarioModificacion", dto.getIdUsuarioModificacion());
            processStored.execute();
            result.setSuccess(true);
            result.setMessage("Se actualizó el estado proceso oferta correctamente.");

         /*    LogAuditoriaEntity logAuditoriaEntity = new LogAuditoriaEntity(
                    LogAuditoria.Table.T_MVC_PROCESO_OFERTA,
                    LogAuditoria.ACTUALIZAR,
                    LogAuditoria.DescripcionAccion.Registrar.T_MVC_PROCESO_OFERTA + dto.getIdProcesoOferta(),
                    dto.getIdUsuarioModificacion());

            logAuditoriaRepository.RegistrarLogAuditoria(logAuditoriaEntity); */

            return  result;
        }
        catch (Exception e){
            log.error("ProcesoOfertaRepositoryImpl - actualizarEstadoProcesoOferta"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
            return  result;
        }
    }


    /*
     * Titulo Habitante
     */

    @Override
    public ResultClassEntity registrarProcesoOfertaTituloHabilitante(ProcesoOfertaDto dto) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("Concesion.pa_ProcesoOferta_Registrar");
            processStored.registerStoredProcedureParameter("idProcesoOferta", Integer.class, ParameterMode.INOUT);
            processStored.registerStoredProcedureParameter("codigoTipoProceso", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroProceso", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaPublicacion", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaFinalizacion", Date.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("estadoProceso", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idAutoridad", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);

            processStored.setParameter("idProcesoOferta", dto.getIdProcesoOferta());
            processStored.setParameter("codigoTipoProceso", dto.getCodigoTipoProceso());
            processStored.setParameter("numeroProceso", dto.getNumeroProceso());
            processStored.setParameter("fechaPublicacion", dto.getFechaPublicacion());
            processStored.setParameter("fechaFinalizacion", dto.getFechaFinalizacion());
            processStored.setParameter("estadoProceso", dto.getEstadoProceso());
            processStored.setParameter("idAutoridad", dto.getIdAutoridad());
            processStored.setParameter("idUsuarioRegistro", dto.getIdUsuarioRegistro());
            processStored.execute();

            Integer id = (Integer) processStored.getOutputParameterValue("idProcesoOferta");
            dto.setIdProcesoOferta(id);

            result.setSuccess(true);
            result.setMessage("Se registró correctamente.");


            return  result;

        } catch (Exception e) {
            log.error("ProcesoOfertaRepositoryImpl - registrarProcesoOferta"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }


    @Override
    public ResultClassEntity actualizarEstadoProcesoOfertaTituloHabilitante(ProcesoOfertaDto dto){

        ResultClassEntity result = new ResultClassEntity();
        try{
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("TituloHabilitante.pa_EstadoProcesoOferta_Actualizar");
            processStored.registerStoredProcedureParameter("idProcesoOferta", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("estadoProceso", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioModificacion", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);

            processStored.setParameter("idProcesoOferta", dto.getIdProcesoOferta());
            processStored.setParameter("estadoProceso", dto.getEstadoProceso());
            processStored.setParameter("idUsuarioModificacion", dto.getIdUsuarioModificacion());
            processStored.execute();
            result.setSuccess(true);
            result.setMessage("Se actualizó el estado proceso oferta correctamente.");

         /*    LogAuditoriaEntity logAuditoriaEntity = new LogAuditoriaEntity(
                    LogAuditoria.Table.T_MVC_PROCESO_OFERTA,
                    LogAuditoria.ACTUALIZAR,
                    LogAuditoria.DescripcionAccion.Registrar.T_MVC_PROCESO_OFERTA + dto.getIdProcesoOferta(),
                    dto.getIdUsuarioModificacion());

            logAuditoriaRepository.RegistrarLogAuditoria(logAuditoriaEntity); */

            return  result;
        }
        catch (Exception e){
            log.error("ProcesoOfertaRepositoryImpl - actualizarEstadoProcesoOfertaTituloHabilitante"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
            return  result;
        }
    }


}

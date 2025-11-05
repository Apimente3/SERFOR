package pe.gob.serfor.mcsniffs.repository.impl;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.Parameter;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.query.procedure.internal.ProcedureParameterImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;

import pe.gob.serfor.mcsniffs.entity.ActividadSilviculturalDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.ActividadSilviculturalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDetallePgmfDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDto;
import pe.gob.serfor.mcsniffs.repository.ActividadSilviculturalRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

/**
 * @autor: Harry Coa [18-08-2021]
 * @modificado:
 * @descripción: {Repository actividades silviculturales}
 */
@Repository
public class ActividadSilviculturalRepositoryImpl extends JdbcDaoSupport implements ActividadSilviculturalRepository {

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(ActividadSilviculturalRepositoryImpl.class);

    @PersistenceContext
    private EntityManager em;

    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }

    @Override
    public ResultClassEntity<ActividadSilviculturalDto> ListarActividadSilviculturalFiltroTipo(Integer idPlanManejo,
            String idTipo) throws Exception {
        ResultClassEntity<ActividadSilviculturalDto> resultProc = new ResultClassEntity<>();
        try {
            ActividadSilviculturalDto objeto = new ActividadSilviculturalDto();
            StoredProcedureQuery store = em.createStoredProcedureQuery("PlanManejo.pa_ActividadSilvicultural_ListarFiltroTipo");
            store.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            store.registerStoredProcedureParameter("idTipo", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(store);
            store.setParameter("idPlanManejo", idPlanManejo);
            store.setParameter("idTipo", idTipo);

            store.execute();

            List<Object[]> result = store.getResultList();
            List<ActividadSilviculturalDetalleDto> list = new ArrayList<>();
            if (result != null && !result.isEmpty()) {
                for (Object[] row : result) {
                    ActividadSilviculturalDetalleDto data = new ActividadSilviculturalDetalleDto();
                    // Object[] item = result.get(0);
                    objeto.setIdActividadSilvicultural((Integer) row[1]);
                    data.setIdPlanManejo((Integer) row[0]);
                    data.setIdActividadSilvicultural((Integer) row[1]);
                    data.setIdActividadSilviculturalDet((Integer) row[8]);
                    data.setCodActividad((String) row[3]);
                    data.setActividad(row[16]!=null?(String) row[16]:"");
                    data.setMonitoreo(row[4]!=null?String.valueOf((Character) row[4]):"");
                    data.setAnexo(row[5]!=null?String.valueOf((Character) row[5]):"");
                    data.setDescripcionDetalle(row[13]!=null?(String) row[13]:"");
                    data.setObservacionDetalle(row[20]!=null?(String) row[20]:"");
                    data.setDescripcion(row[6]!=null?(String) row[6]:"");
                    data.setIdTipoTratamiento(row[10]!=null?(String) row[10]:"");
                    data.setEquipo(row[17]!=null?(String) row[17]:"");
                    data.setInsumo(row[18]!=null?(String) row[18]:"");
                    data.setPersonal(row[19]!=null?(String) row[19]:"");
                    data.setAccion(row[12]!=null?(Boolean) row[12]:false);

                    list.add(data);
                }
            }
            objeto.setListaDetalle(list);
            resultProc.setData(objeto);
            resultProc.setSuccess(true);
            return resultProc;
        } catch (Exception e) {
            log.error("ActividadSilviculturalRepositoryImpl - listarActividadSilviculturalFiltroTipo"+"Ocurrió un error :" + e.getMessage());
            resultProc.setSuccess(false);
            resultProc.setMessage("Ocurrió un error.");
            return resultProc;
        }
    }


    @Override
    public ResultClassEntity<List<ActividadSilviculturalDto>> ListarActividadSilviculturalCabecera(Integer idPlanManejo)
            throws Exception {
        ResultClassEntity<List<ActividadSilviculturalDto>> resultProc = new ResultClassEntity<>();

        try {
            List<ActividadSilviculturalDto> resultList = new ArrayList<>();
            StoredProcedureQuery store = em.createStoredProcedureQuery("PlanManejo.pa_ActividadSilviculturalCabecera_Listar");
            store.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            store.setParameter("idPlanManejo", idPlanManejo);

            store.execute();
            List<Object[]> result = store.getResultList();

            if (result != null && !result.isEmpty()) {
                for (Object[] row : result) {
                    ActividadSilviculturalDto data = new ActividadSilviculturalDto();

                    // Object[] item = result.get(0);
                    data.setIdPlanManejo((Integer) row[0]);
                    data.setIdActividadSilvicultural((Integer) row[1]);
                    data.setCodActividad((String) row[2]);
                    data.setActividad((String) row[3]);
                    data.setMonitoreo(String.valueOf((Character) row[4]));
                    data.setAnexo(String.valueOf((Character) row[5]));
                    data.setDescripcion((String) row[6]);
                    data.setObservacion((String) row[7]);

                    resultList.add(data);
                }
            }

            resultProc.setData(resultList);
            resultProc.setSuccess(true);
            return resultProc;
        } catch (Exception e) {
            log.error("ActividadSilviculturalRepositoryImpl - listarActividadSilviculturalCabecera"+"Ocurrió un error :" + e.getMessage());
            resultProc.setSuccess(false);
            resultProc.setMessage("Ocurrió un error.");
            return resultProc;
        }

    }

    @Override
    public ResultClassEntity RegistrarActividadSilvicultural(List<ActividadSilviculturalEntity> list) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        List<ActividadSilviculturalEntity> list_ = new ArrayList<>();
        try {
            for (ActividadSilviculturalEntity p : list) {
                StoredProcedureQuery sp = em.createStoredProcedureQuery("PlanManejo.pa_ActividadSilvicultural_Registrar");
                sp.registerStoredProcedureParameter("idActSilvicultural", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("codigoTipoActSilvicultural", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("actividad", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("monitoreo", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("anexo", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("observacion", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("accion", Boolean.class, ParameterMode.IN);
                setStoreProcedureEnableNullParameters(sp);
                sp.setParameter("idActSilvicultural", p.getIdActSilvicultural());
                sp.setParameter("codigoTipoActSilvicultural", p.getCodigoTipoActSilvicultural());
                sp.setParameter("actividad", p.getActividad());
                sp.setParameter("monitoreo", p.getMonitoreo());
                sp.setParameter("anexo", p.getAnexo());
                sp.setParameter("descripcion", p.getDescripcion());
                sp.setParameter("observacion", p.getObservacion());
                sp.setParameter("idPlanManejo", p.getIdPlanManejo());
                sp.setParameter("idUsuarioRegistro", p.getIdUsuarioRegistro());
                sp.setParameter("accion", p.getAccion());
                sp.execute();
                List<Object[]> spResult_ = sp.getResultList();

                if (!spResult_.isEmpty()) {
                    for (Object[] row_ : spResult_) {
                        ActividadSilviculturalEntity obj_ = new ActividadSilviculturalEntity();
                        obj_.setIdActSilvicultural((Integer) row_[0]);
                        obj_.setCodigoTipoActSilvicultural((String) row_[1]);
                        obj_.setActividad((String) row_[2]);
                        obj_.setMonitoreo(String.valueOf((Character) row_[3]));
                        obj_.setAnexo(String.valueOf((Character) row_[4]));
                        obj_.setDescripcion((String) row_[5]);
                        obj_.setObservacion((String) row_[6]);
                        obj_.setIdPlanManejo((Integer) row_[7]);
                        obj_.setAccion((Boolean) row_[8]);
                        List<ActividadSilviculturalDetalleEntity> listDet = new ArrayList<>();

                        if (p.getListActividadSilvicultural()!=null && !p.getListActividadSilvicultural().isEmpty()) {
                            for (ActividadSilviculturalDetalleEntity param : p.getListActividadSilvicultural()) {
                                StoredProcedureQuery pa = em
                                        .createStoredProcedureQuery("PlanManejo.pa_ActividadSilviculturalDetalle_Registrar");
                                pa.registerStoredProcedureParameter("idActividadSilviculturalDet", Integer.class,
                                        ParameterMode.IN);
                                pa.registerStoredProcedureParameter("idTipo", String.class, ParameterMode.IN);
                                pa.registerStoredProcedureParameter("idTipoTratamiento", String.class, ParameterMode.IN);
                                pa.registerStoredProcedureParameter("tipoTratamiento", String.class, ParameterMode.IN);
                                pa.registerStoredProcedureParameter("accion", Boolean.class, ParameterMode.IN);
                                pa.registerStoredProcedureParameter("accionSilvicultural", Boolean.class, ParameterMode.IN);
                                pa.registerStoredProcedureParameter("descripcionDetalle", String.class, ParameterMode.IN);
                                pa.registerStoredProcedureParameter("tratamiento", String.class, ParameterMode.IN);
                                pa.registerStoredProcedureParameter("justificacion", String.class, ParameterMode.IN);
                                pa.registerStoredProcedureParameter("idActSilvicultural", Integer.class, ParameterMode.IN);
                                pa.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
                                setStoreProcedureEnableNullParameters(pa);
                                pa.setParameter("idActividadSilviculturalDet", param.getIdActividadSilviculturalDet());
                                pa.setParameter("idTipo", param.getIdTipo());
                                pa.setParameter("idTipoTratamiento", param.getIdTipoTratamiento());
                                pa.setParameter("tipoTratamiento", param.getTipoTratamiento());
                                pa.setParameter("accion", param.getAccion());
                                pa.setParameter("accionSilvicultural", param.getAccionSilvicultural());
                                pa.setParameter("descripcionDetalle", param.getDescripcionDetalle());
                                pa.setParameter("tratamiento", param.getTratamiento());
                                pa.setParameter("justificacion", param.getJustificacion());
                                pa.setParameter("idActSilvicultural", obj_.getIdActSilvicultural());
                                pa.setParameter("idUsuarioRegistro", param.getIdUsuarioRegistro());
                                pa.execute();
                                List<Object[]> spResult = pa.getResultList();
                                if (!spResult.isEmpty()) {
                                    ActividadSilviculturalDetalleEntity obj = null;
                                    for (Object[] row : spResult) {
                                        obj = new ActividadSilviculturalDetalleEntity();
                                        obj.setIdActividadSilviculturalDet((Integer) row[0]);
                                        obj.setIdTipo((String) row[1]);
                                        obj.setIdTipoTratamiento((String) row[2]);
                                        obj.setTipoTratamiento((String) row[3]);
                                        obj.setAccion((Boolean) row[4]);
                                        obj.setDescripcionDetalle((String) row[5]);
                                        obj.setTratamiento((String) row[6]);
                                        obj.setJustificacion((String) row[7]);
                                        obj.setIdActSilvicultural((Integer) row[8]);
    
                                        // obj.setAccionSilvicultural((boolean) row[9]);
                                        listDet.add(obj);
    
                                    }
                                }
                            }
                        }

                        obj_.setListActividadSilvicultural(listDet);
                        list_.add(obj_);
                    }
                }
            }
            result.setData(list_);
            result.setSuccess(true);
            result.setMessage("Se registró la actividad silvicultural correctamente.");
            return result;
        } catch (Exception e) {
            log.error("ActividadSilviculturalRepositoryImpl - registrarActividadSilvicultural"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }

    @Override
    public List<ActividadSilviculturalDetalleDto> ListarActividadSilvicultural(Integer idPlanManejo, String codigoPlan)
            throws Exception {
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("PlanManejo.pa_ActividadSilvicultural_ListarPGMF");
            sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("codigoTipo", String.class, ParameterMode.IN);
            setStoreProcedureEnableNullParameters(sp);
            sp.setParameter("idPlanManejo", idPlanManejo);
            sp.setParameter("codigoTipo", codigoPlan);
            sp.execute();
            List<ActividadSilviculturalDetalleDto> resultDet = new ArrayList<>();
            List<Object[]> spResultDet = sp.getResultList();
            if (!spResultDet.isEmpty()) {
                ActividadSilviculturalDetalleDto temp = null;
                for (Object[] row : spResultDet) {
                    temp = new ActividadSilviculturalDetalleDto();
                    temp.setIdActSilvicultural(row[0]==null ? null :(Integer) row[0]);
                    temp.setCodActividad(row[1]==null ? null :(String) row[1] );
                    temp.setActividad(row[2]==null ? null :(String) row[2] );
                    temp.setMonitoreo(row[3]==null ? null :String.valueOf((Character) row[3]));
                    temp.setAnexo(row[4]==null ? null :String.valueOf((Character) row[4]));
                    temp.setDescripcion(row[5]==null ? null :(String) row[5]);
                    temp.setObservacion(row[6]==null ? null :(String) row[6]);
                    temp.setIdPlanManejo(row[7]==null ? null :(Integer) row[7]);
                    temp.setAccion(row[8]==null ? false :(boolean) row[8]);

                    resultDet.add(temp);
                }
            }
            return resultDet;
        } catch (Exception e) {
            log.error("ActividadSilviculturalRepositoryImpl - listarActividadSilvicultural"+"Ocurrió un error :" + e.getMessage());
            return null;
        }
    }
    @Override
    public ResultClassEntity RegistrarLaborSilvicultural(List<ActividadSilviculturalEntity> list) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        List<ActividadSilviculturalEntity> list_ = new ArrayList<>();
        try {
            for (ActividadSilviculturalEntity p : list) {
                StoredProcedureQuery sp = em.createStoredProcedureQuery("PlanManejo.pa_ActividadSilvicultural_Registrar");
                sp.registerStoredProcedureParameter("idActSilvicultural", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("codigoTipoActSilvicultural", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("actividad", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("monitoreo", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("anexo", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("observacion", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
                setStoreProcedureEnableNullParameters(sp);
                sp.setParameter("idActSilvicultural", p.getIdActSilvicultural());
                sp.setParameter("codigoTipoActSilvicultural", p.getCodigoTipoActSilvicultural());
                sp.setParameter("actividad", p.getActividad());
                sp.setParameter("monitoreo", p.getMonitoreo());
                sp.setParameter("anexo", p.getAnexo());
                sp.setParameter("descripcion", p.getDescripcion());
                sp.setParameter("observacion", p.getObservacion());
                sp.setParameter("idPlanManejo", p.getIdPlanManejo());
                sp.setParameter("idUsuarioRegistro", p.getIdUsuarioRegistro());
                sp.execute();
                List<Object[]> spResult_ = sp.getResultList();

                if (!spResult_.isEmpty()) {
                    for (Object[] row_ : spResult_) {
                        ActividadSilviculturalEntity obj_ = new ActividadSilviculturalEntity();
                        obj_.setIdActSilvicultural(row_[0] != null ? (Integer) row_[0] : null);
                        obj_.setCodigoTipoActSilvicultural(row_[1] != null ? (String) row_[1] : null);
                        obj_.setActividad(row_[2] != null ? (String) row_[2] : null);
                        obj_.setMonitoreo(row_[3] != null ? String.valueOf((Character) row_[3]) : null);
                        obj_.setAnexo(row_[4] != null ? String.valueOf((Character) row_[4]) : null);
                        obj_.setDescripcion(row_[5] != null ? (String) row_[5] : null);
                        obj_.setObservacion(row_[6] != null ? (String) row_[6] : null);
                        obj_.setIdPlanManejo(row_[7] != null ? (Integer) row_[7] : null);
                        List<ActividadSilviculturalDetalleEntity> listDet = new ArrayList<>();
                        for (ActividadSilviculturalDetalleEntity param : p.getListActividadSilvicultural()) {
                            StoredProcedureQuery pa = em
                                    .createStoredProcedureQuery("PlanManejo.pa_LaborSilvicultural_Registrar");
                            pa.registerStoredProcedureParameter("idActividadSilviculturalDet", Integer.class,
                                    ParameterMode.IN);
                            pa.registerStoredProcedureParameter("idTipo", String.class, ParameterMode.IN);
                            pa.registerStoredProcedureParameter("idTipoTratamiento", String.class, ParameterMode.IN);
                            pa.registerStoredProcedureParameter("tipoTratamiento", String.class, ParameterMode.IN);
                            pa.registerStoredProcedureParameter("accion", Boolean.class, ParameterMode.IN);
                            pa.registerStoredProcedureParameter("descripcionDetalle", String.class, ParameterMode.IN);
                            pa.registerStoredProcedureParameter("tratamiento", String.class, ParameterMode.IN);
                            pa.registerStoredProcedureParameter("justificacion", String.class, ParameterMode.IN);
                            pa.registerStoredProcedureParameter("actividad", String.class, ParameterMode.IN);
                            pa.registerStoredProcedureParameter("equipo", String.class, ParameterMode.IN);
                            pa.registerStoredProcedureParameter("insumo", String.class, ParameterMode.IN);
                            pa.registerStoredProcedureParameter("personal", String.class, ParameterMode.IN);
                            pa.registerStoredProcedureParameter("observacionDetalle", String.class, ParameterMode.IN);
                            pa.registerStoredProcedureParameter("detalle", String.class, ParameterMode.IN);
                            pa.registerStoredProcedureParameter("idActSilvicultural", Integer.class, ParameterMode.IN);
                            pa.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
                            setStoreProcedureEnableNullParameters(pa);
                            pa.setParameter("idActividadSilviculturalDet", param.getIdActividadSilviculturalDet());
                            pa.setParameter("idTipo", param.getIdTipo());
                            pa.setParameter("idTipoTratamiento", param.getIdTipoTratamiento());
                            pa.setParameter("tipoTratamiento", param.getTipoTratamiento());
                            pa.setParameter("accion", param.getAccion());
                            pa.setParameter("descripcionDetalle", param.getDescripcionDetalle());
                            pa.setParameter("tratamiento", param.getTratamiento());
                            pa.setParameter("justificacion", param.getJustificacion());
                            pa.setParameter("actividad", param.getActividad());
                            pa.setParameter("equipo", param.getEquipo());
                            pa.setParameter("insumo", param.getInsumo());
                            pa.setParameter("personal", param.getPersonal());
                            pa.setParameter("observacionDetalle", param.getObservacionDetalle());
                            pa.setParameter("detalle", param.getDetalle());
                            pa.setParameter("idActSilvicultural", obj_.getIdActSilvicultural());
                            pa.setParameter("idUsuarioRegistro", param.getIdUsuarioRegistro());
                            pa.execute();
                            List<Object[]> spResult = pa.getResultList();
                            if (!spResult.isEmpty()) {
                                ActividadSilviculturalDetalleEntity obj = null;
                                for (Object[] row : spResult) {
                                    obj = new ActividadSilviculturalDetalleEntity();
                                    obj.setIdActividadSilviculturalDet(row[0] != null ? (Integer) row[0] : null);
                                    obj.setIdTipo(row[1] != null ? (String) row[1] : null);
                                    obj.setIdTipoTratamiento(row[2] != null ? (String) row[2] : null);
                                    obj.setTipoTratamiento(row[3] != null ? (String) row[3] : null);
                                    obj.setAccion(row[4] != null ? (boolean) row[4] : null);
                                    obj.setDescripcionDetalle(row[5] != null ? (String) row[5] : null);
                                    obj.setTratamiento(row[6] != null ? (String) row[6] : null);
                                    obj.setJustificacion(row[7] != null ? (String) row[7] : null);
                                    obj.setActividad(row[8] != null ? (String) row[8] : null);
                                    obj.setEquipo(row[9] != null ? (String) row[9] : null);
                                    obj.setInsumo(row[10] != null ? (String) row[10] : null);
                                    obj.setPersonal(row[11] != null ? (String) row[11] : null);
                                    obj.setObservacionDetalle(row[12] != null ? (String) row[12] : null);
                                    obj.setIdActSilvicultural(row[13] != null ? (Integer) row[13] : null);
                                    obj.setDetalle(row[14] != null ? (String) row[14] : null);
                                    listDet.add(obj);
                                }
                            }
                        }
                        obj_.setListActividadSilvicultural(listDet);
                        list_.add(obj_);
                    }
                }
            }
            result.setData(list_);
            result.setSuccess(true);
            result.setMessage("Se registró la actividad silvicultural correctamente.");
            return result;
        } catch (Exception e) {
            log.error("ActividadSilviculturalRepositoryImpl - registrarLaborSilvicultural"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }

    private ActividadSilviculturalDto setResultData(List<Object[]> dataDb) throws Exception {
        ActividadSilviculturalDto data = null;
        if (dataDb != null && !dataDb.isEmpty()) {
            data = new ActividadSilviculturalDto();
            Object[] item = dataDb.get(0);
            data.setIdPlanManejo((Integer) item[0]);
            data.setIdActividadSilvicultural((Integer) item[1]);
             //data.setCodActividad((String) item[2]);
            data.setActividad((String) item[3]);
            data.setMonitoreo(String.valueOf((Character) item[4]));
            data.setAnexo(String.valueOf((Character) item[5]));
            data.setDescripcion((String) item[6]);
            data.setObservacion((String) item[7]);
            ActividadSilviculturalDetalleEntity detalle = null;
            for (Object[] row : dataDb) {
                detalle = new ActividadSilviculturalDetalleEntity();
                detalle.setIdActividadSilviculturalDet((Integer) row[8]);
                detalle.setIdTipo((String) row[9]);
                detalle.setIdTipoTratamiento((String) row[10]);
                detalle.setTipoTratamiento((String) row[11]);
                detalle.setAccion(row[12] == null ? false : (boolean) row[12]);
                detalle.setDescripcionDetalle((String) row[13]);
                detalle.setTratamiento((String) row[14]);
                detalle.setJustificacion((String) row[15]);
                detalle.setActividad((String) row[16]);
                detalle.setEquipo((String) row[17]);
                detalle.setInsumo((String) row[18]);
                detalle.setPersonal((String) row[19]);
                detalle.setObservacionDetalle((String) row[20]);
                if (row.length > 22)
                    detalle.setDetalle((String) row[22]);
                /* data.getDetalle().add(detalle); */
            }
        }
        return data;
    }

    @Override
    public ResultClassEntity EliminarActividadSilviculturalPgmf(
            ActividadSilviculturalDetalleEntity actividadSilviculturalDetalleEntity) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = em
                    .createStoredProcedureQuery("PlanManejo.pa_ActividadSilvicultural_EliminarPgmf");
            processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idActividadSilviculturalDet", Integer.class,
                    ParameterMode.IN);
            processStored.setParameter("idUsuarioElimina", actividadSilviculturalDetalleEntity.getIdUsuarioElimina());
            processStored.setParameter("idActividadSilviculturalDet",
                    actividadSilviculturalDetalleEntity.getIdActividadSilviculturalDet());
            processStored.execute();

            result.setSuccess(true);
            result.setMessage("Se eliminó el registro correctamente.");
            return result;
        } catch (Exception e) {
            log.error("ActividadSilviculturalRepositoryImpl - eliminarActividadSilviculturalPgmf"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }

    @Override
    public ResultClassEntity EliminarActividadSilviculturalDema(
            ActividadSilviculturalDetalleEntity actividadSilviculturalDetalleEntity) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = em
                    .createStoredProcedureQuery("PlanManejo.pa_ActividadSilvicultural_EliminarDema");
            processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idActividadSilviculturalDet", Integer.class,
                    ParameterMode.IN);
            processStored.setParameter("idUsuarioElimina", actividadSilviculturalDetalleEntity.getIdUsuarioElimina());
            processStored.setParameter("idActividadSilviculturalDet",
                    actividadSilviculturalDetalleEntity.getIdActividadSilviculturalDet());
            processStored.execute();

            result.setSuccess(true);
            result.setMessage("Se eliminó el registro correctamente.");
            return result;
        } catch (Exception e) {
            log.error("ActividadSilviculturalRepositoryImpl - eliminarActividadSilviculturalDema"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }


    @Override
    public ResultClassEntity listarActividadSilvicultural(ActividadSilviculturalDto param) throws Exception {
        ResultClassEntity result = new ResultClassEntity<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("PlanManejo.pa_ActividadSilvicultural_Listar");
            sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("codigoTipo", String.class, ParameterMode.IN);
            sp.setParameter("idPlanManejo", param.getIdPlanManejo());
            sp.setParameter("codigoTipo", param.getCodigoTipo());
            setStoreProcedureEnableNullParameters(sp);
            sp.execute();

            List<ActividadSilviculturalDto> lista = new ArrayList<>();
            List<Object[]> spResult = sp.getResultList();
            if (spResult.size() >= 1){
                ActividadSilviculturalDto temp = null;
                for (Object[] row: spResult){
                    temp = new ActividadSilviculturalDto();
                     
                    temp.setIdActividadSilvicultural(row[0]==null ? null :(Integer) row[0]);
                    temp.setCodigoTipo(row[1]==null ? null :(String) row[1] );
                    temp.setActividad(row[2]==null ? null :(String) row[2] );
                    temp.setMonitoreo(row[3]==null ? null :String.valueOf((Character) row[3]));
                    temp.setAnexo(row[4]==null ? null :String.valueOf((Character) row[4]));
                    temp.setDescripcion(row[5]==null ? null :(String) row[5]);
                    temp.setObservacion(row[6]==null ? null :(String) row[6]);
                    temp.setIdPlanManejo(row[7]==null ? null :(Integer) row[7]);

                    lista.add(temp);
                }
            }
            result.setData(lista);
            result.setSuccess(true);
            return result;
        } catch (Exception e) {
            log.error("ActividadSilviculturalRepositoryImpl - listarActividadSilvicultural"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }



    @Override
    public ResultClassEntity listarActividadSilviculturalDetalle(ActividadSilviculturalDto param) throws Exception {
        ResultClassEntity result = new ResultClassEntity<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("PlanManejo.pa_ActividadSilviculturalDetalle_Listar");
            sp.registerStoredProcedureParameter("idActividadSilvicultural", Integer.class, ParameterMode.IN);
            sp.setParameter("idActividadSilvicultural", param.getIdActividadSilvicultural());

            setStoreProcedureEnableNullParameters(sp);
            sp.execute();

            List<ActividadSilviculturalDetalleDto> lista = new ArrayList<>();
            List<Object[]> spResult = sp.getResultList();
            if (spResult.size() >= 1){
                ActividadSilviculturalDetalleDto temp = null;
                for (Object[] row: spResult){
                    temp = new ActividadSilviculturalDetalleDto();
                     
                    temp.setIdActividadSilviculturalDet(row[0]==null ? null : (Integer) row[0]);
                    temp.setIdTipo(row[1]==null ? null :(String) row[1]);
                    temp.setIdTipoTratamiento(row[2]==null ? null :(String) row[2]);
                    temp.setTipoTratamiento(row[3]==null ? null :(String) row[3]); 
                    temp.setAccion(row[4]==null ? null :(Boolean) row[4]);
                    temp.setDescripcionDetalle(row[5]==null ? null :(String) row[5]);
                    temp.setTratamiento(row[6]==null ? null :(String) row[6]);
                    temp.setJustificacion(row[7]==null ? null :(String) row[7]);
                    temp.setActividad(row[8]==null ? null :(String) row[8]);
                    temp.setInsumo(row[9]==null ? null :(String) row[9]);
                    temp.setPersonal(row[10]==null ? null :(String) row[10]);
                    temp.setObservacion(row[11]==null ? null :(String) row[11]);
                    temp.setIdActividadSilvicultural(row[12]==null ? null :(Integer) row[12]);
                    temp.setAccionSilvicultural(row[13]==null ? null :(Boolean) row[13]);
                    temp.setDetalle(row[14]==null ? null :(String) row[14]);
               
                    
                    lista.add(temp);
                }
            }
            result.setData(lista);
            result.setSuccess(true);
            return result;
        } catch (Exception e) {
            log.error("ActividadSilviculturalRepositoryImpl - listarActividadSilvicultural"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }

    public void setStoreProcedureEnableNullParameters(StoredProcedureQuery storedProcedureQuery) {
        if (storedProcedureQuery == null || storedProcedureQuery.getParameters() == null)
            return;

        for (Parameter parameter : storedProcedureQuery.getParameters()) {
            ((ProcedureParameterImpl) parameter).enablePassingNulls(true);
        }
    }


    @Override
    public ResultClassEntity eliminarActividadSilvicultural(ActividadSilviculturalDto param) throws Exception {
        ResultClassEntity result = new ResultClassEntity<>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("PlanManejo.pa_ActividadSilvicultural_Eliminar");
            sp.registerStoredProcedureParameter("idActividadSilvicultural", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);
            sp.setParameter("idActividadSilvicultural", param.getIdActividadSilvicultural());
            sp.setParameter("idUsuarioElimina", param.getIdUsuarioElimina());
            setStoreProcedureEnableNullParameters(sp);
            sp.execute();
 
            result.setSuccess(true);
            result.setMessage("Se eliminó correctamente");
            return result;
        } catch (Exception e) {
            log.error("ActividadSilviculturalRepositoryImpl - eliminarActividadSilvicultural"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return result;
        }
    }
}

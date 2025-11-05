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

import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.MesaPartes.MesaPartesDetalleDto;
import pe.gob.serfor.mcsniffs.repository.MesaPartesDetalleRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

@Repository
public class MesaPartesDetalleRepositoryImpl extends JdbcDaoSupport implements MesaPartesDetalleRepository {
    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(MesaPartesRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }


    @Override
    public List<MesaPartesDetalleDto> listarMesaPartesDetalle(MesaPartesDetalleDto dto) throws Exception {
        
        List<MesaPartesDetalleDto> lista = new ArrayList<MesaPartesDetalleDto>();

        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_MesaPartesDetalle_Listar");
            processStored.registerStoredProcedureParameter("idPlanManejoMesaPartesDetalle", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejoMesaPartes", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejoMesaPartesDetalle",dto.getIdMesaPartesDet());
            processStored.setParameter("idPlanManejoMesaPartes",dto.getIdMesaPartes());

            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if(spResult!=null){
                MesaPartesDetalleDto temp = null;
                if (spResult.size() >= 1){
                    for (Object[] row : spResult) {

                        temp = new MesaPartesDetalleDto();
                        temp.setIdMesaPartesDet(row[0]==null?null:(Integer) row[0]);
                        temp.setIdMesaPartes(row[1]==null?null:(Integer) row[1]);
                        temp.setCodigo(row[2]==null?null:(String) row[2]);
                        temp.setConforme(row[3]==null?null:(Boolean) row[3]);
                        temp.setObservacion(row[4]==null?null:(String) row[4]);
                        temp.setDescripcion(row[5]==null?null:(String) row[5]);
                        temp.setIdArchivo(row[6]==null?null:(Integer) row[6]);
                        temp.setIdPlanManejoArchivo(row[7]==null?null:(Integer) row[7]);
                        temp.setEstado(row[8]==null?null:String.valueOf((Character) row[8]));
                        temp.setIdUsuarioRegistro(row[9]==null?null:(Integer) row[9]);
                        temp.setFechaRegistro(row[10]==null?null:(Date) row[10]);
                        temp.setIdUsuarioModificacion(row[11]==null?null:(Integer) row[11]);
                        temp.setFechaModificacion(row[12]==null?null:(Date) row[12]);
                        temp.setIdUsuarioElimina(row[13]==null?null:(Integer) row[13]);
                        temp.setFechaElimina(row[14]==null?null:(Date) row[14]);
                        temp.setNombreDocumento(row[15]==null?null:(String) row[15]);
                        lista.add(temp);
                    }
                }
            }

            return lista;
        } catch (Exception e) {
            log.error("MesaPartesDetalleRepositoryImpl - listarMesaPartesDetalle"+"Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public ResultClassEntity registrarMesaPartesDetalle(MesaPartesDetalleDto dto) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_MesaPartesDetalle_Registrar");
            processStored.registerStoredProcedureParameter("idPlanManejoMesaPartesDetalle", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejoMesaPartes", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoTipo", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("conforme", Boolean.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("observacion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idArchivo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejoArchivo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioModificacion", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);

            processStored.setParameter("idPlanManejoMesaPartesDetalle", dto.getIdMesaPartesDet());
            processStored.setParameter("idPlanManejoMesaPartes", dto.getIdMesaPartes());
            processStored.setParameter("codigoTipo", dto.getCodigo());
            processStored.setParameter("conforme", dto.getConforme());
            processStored.setParameter("observacion", dto.getObservacion());
            processStored.setParameter("descripcion", dto.getDescripcion());
            processStored.setParameter("idArchivo", dto.getIdArchivo());
            processStored.setParameter("idPlanManejoArchivo", dto.getIdPlanManejoArchivo());
            processStored.setParameter("idUsuarioRegistro", dto.getIdUsuarioRegistro());
            processStored.setParameter("idUsuarioModificacion", dto.getIdUsuarioModificacion());

            processStored.execute();
            result.setSuccess(true);
            result.setMessage("Se registro Mesa de Partes Detalle correctamente.");
            return  result;

        } catch (Exception e) {
            log.error("MesaPartesDetalleRepositoryImpl - registrarMesaPartesDetalle"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }

    @Override
    public ResultClassEntity eliminarMesaPartesDetalle(MesaPartesDetalleDto dto) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_MesaPartesDetalle_Eliminar");
            processStored.registerStoredProcedureParameter("idPlanManejoMesaPartesDetalle", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);

            processStored.setParameter("idPlanManejoMesaPartesDetalle", dto.getIdMesaPartesDet());
            processStored.setParameter("idUsuarioElimina", dto.getIdUsuarioElimina());
            processStored.execute();
            result.setSuccess(true);
            result.setMessage("Se eliminó mesa partes detalle correctamente.");
            return  result;

        } catch (Exception e) {
            log.error("MesaPartesDetalleRepositoryImpl - eliminarMesaPartesDetalle"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }    
 
}

package pe.gob.serfor.mcsniffs.repository.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.repository.ManejoBosqueEspecieProtegerRepository;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ManejoBosqueEspecieProtegerRepositoryImpl extends JdbcDaoSupport implements ManejoBosqueEspecieProtegerRepository {

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(ManejoBosqueEspecieProtegerRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;
    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

    @Override
    public ResultClassEntity RegistrarManejoBosqueEspecieProteger(List<ManejoBosqueEspecieProtegerEntity> param) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try{
            List<ManejoBosqueEspecieProtegerEntity> list = new ArrayList<ManejoBosqueEspecieProtegerEntity>();
            for(ManejoBosqueEspecieProtegerEntity p:param){
                StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_ManejoBosqueEspecieProteger_Registrar");
                processStored.registerStoredProcedureParameter("idManBosqueEspPro", Integer.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("idManejoBosque", Integer.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("idTipoEspecie", String.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("tipoEspecie", String.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("idNombreComun", short.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("idNombreCientifico", short.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("especie", String.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("justification", String.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("estado", String.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
                processStored.setParameter("idManBosqueEspPro", p.getIdManejoBosqueEspecie());
                processStored.setParameter("idManejoBosque", p.getIdManejoBosque());
                processStored.setParameter("idPlanManejo", p.getIdPlanManejo());
                processStored.setParameter("idTipoEspecie", p.getIdTipoEspecie());
                processStored.setParameter("tipoEspecie", p.getTipoEspecie());
                processStored.setParameter("idNombreComun", p.getIdEspecie());
                processStored.setParameter("idNombreCientifico", p.getIdEspecie());
                processStored.setParameter("especie", p.getEspecie());
                processStored.setParameter("justification", p.getJustification());
                processStored.setParameter("estado", p.getEstado());
                processStored.setParameter("idUsuarioRegistro", p.getIdUsuarioRegistro());
                processStored.execute();
                List<Object[]> spResult_ =processStored.getResultList();

                if (spResult_.size() >= 1) {
                    for (Object[] row : spResult_) {
                        ManejoBosqueEspecieProtegerEntity obj = new ManejoBosqueEspecieProtegerEntity();
                        obj.setIdManejoBosqueEspecie((Integer) row[0]);
                        obj.setIdPlanManejo((Integer) row[1]);
                        obj.setIdTipoEspecie((String) row[2]);
                        obj.setTipoEspecie((String) row[3]);
                        obj.setIdNombreComun((short) row[4]);
                        obj.setIdNombreCientifico((short) row[5]);
                        obj.setEspecie((String) row[6]);
                        obj.setJustification((String) row[7]);
                        obj.setNombreComun((String) row[8]);
                        obj.setNombreCientifico((String) row[9]);
                        list.add(obj);
                    }
                }
            }
            result.setData(list);
            result.setSuccess(true);
            result.setMessage("Se registró especificación de camino.");
            return  result;
        }
        catch (Exception e){
            log.error("ManejoBosqueAprovechamientoRepositoryImpl - registrarManejoBosqueEspecieProteger"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }

    @Override
    public ResultClassEntity EliminarManejoBosqueEspecieProteger(ManejoBosqueEspecieProtegerEntity manejoBosqueEspecieProteger) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try{
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_ManejoBosqueEspecieProteger_Eliminar");
            processStored.registerStoredProcedureParameter("idManejoBosqueEspecie", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);
            processStored.setParameter("idManejoBosqueEspecie", manejoBosqueEspecieProteger.getIdManejoBosqueEspecie());
            processStored.setParameter("idUsuarioElimina", manejoBosqueEspecieProteger.getIdUsuarioElimina());
            processStored.execute();

            result.setSuccess(true);
            result.setMessage("Se eliminó registro.");
            return  result;
        }
        catch (Exception e){
            log.error("ManejoBosqueAprovechamientoRepositoryImpl - eliminarManejoBosqueEspecieProteger"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }

    @Override
    public ResultClassEntity ListarManejoBosqueEspecieProteger(PlanManejoEntity planManejo) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        List<ManejoBosqueEspecieProtegerEntity> list = new ArrayList<ManejoBosqueEspecieProtegerEntity>();
        try{
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_ManejoBosqueEspecieProteger_Listar");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.setParameter("idPlanManejo", planManejo.getIdPlanManejo());
            processStored.execute();
            List<Object[]> spResult_ =processStored.getResultList();
            System.out.println("ESPECIES A PROTEGER CONSULTA: "+spResult_.size());
            if (spResult_.size() >= 1) {
                for (Object[] row : spResult_) {
                    ManejoBosqueEspecieProtegerEntity obj = new ManejoBosqueEspecieProtegerEntity();
                    obj.setIdManejoBosqueEspecie((Integer) row[0]);
                    obj.setIdPlanManejo((Integer) row[1]);
                    obj.setIdTipoEspecie((String) row[2]);
                    obj.setTipoEspecie((String) row[3]);
                    obj.setIdNombreComun((short) row[4]);
                    obj.setIdNombreCientifico((short) row[5]);
                    obj.setEspecie((String) row[6]);
                    obj.setJustification((String) row[7]);
                    obj.setNombreComun((String) row[8]);
                    obj.setNombreCientifico((String) row[9]);
                    list.add(obj);
                }
            }
            System.out.println("ESPECIES A PROTEGER CONSULTA 2: "+list.size());
            result.setData(list);
            result.setSuccess(true);
            result.setMessage("Se eliminó registro correctamente.");
            return  result;
        }
        catch (Exception e){
            log.error("ManejoBosqueAprovechamientoRepositoryImpl - ListarManejoBosqueEspecieProteger"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }
}

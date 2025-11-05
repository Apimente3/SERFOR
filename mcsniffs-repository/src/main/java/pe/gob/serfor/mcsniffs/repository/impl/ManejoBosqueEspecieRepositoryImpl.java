package pe.gob.serfor.mcsniffs.repository.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.entity.ManejoBosqEntity;
import pe.gob.serfor.mcsniffs.entity.ManejoBosqueEntity;
import pe.gob.serfor.mcsniffs.entity.ManejoBosqueEspecieEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.ManejoBosqueEspecieRepository;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ManejoBosqueEspecieRepositoryImpl extends JdbcDaoSupport implements ManejoBosqueEspecieRepository {

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(ManejoBosqueEspecieRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;
    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

    @Override
    public ResultClassEntity RegistrarManejoBosqueEspecie(List<ManejoBosqueEspecieEntity> param) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try{
            List<ManejoBosqueEspecieEntity> list = new ArrayList<ManejoBosqueEspecieEntity>();
            for(ManejoBosqueEspecieEntity p:param){
                StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_ManejoBosqueEspecie_Registrar");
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
                processStored.registerStoredProcedureParameter("codigoAccion", String.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("dmcPropuesto", BigDecimal.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("codigoProductos", String.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("nombreProductos", String.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("grupoComercial", String.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("dmc", BigDecimal.class, ParameterMode.IN);
                processStored.registerStoredProcedureParameter("categoria", String.class, ParameterMode.IN);
                processStored.setParameter("idManejoBosqueEspecie", p.getIdManejoBosqueEspecie());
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
                processStored.setParameter("codigoAccion", p.getCodigoAccion());
                processStored.setParameter("dmcPropuesto", p.getDmcPropuesto());
                processStored.setParameter("codigoProductos", p.getCodigoProductos());
                processStored.setParameter("nombreProductos", p.getNombreProductos());
                processStored.setParameter("grupoComercial", p.getGrupoComercial());
                processStored.setParameter("dmc", p.getDmc());
                processStored.setParameter("categoria", p.getCategoria());
                processStored.execute();
                List<Object[]> spResult_ =processStored.getResultList();

                if (spResult_.size() >= 1) {
                    for (Object[] row : spResult_) {
                        ManejoBosqueEspecieEntity obj = new ManejoBosqueEspecieEntity();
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
                        obj.setCodigoAccion((String) row[10]);
                        obj.setDmcPropuesto((BigDecimal) row[11]);
                        obj.setCodigoProductos((String) row[12]);
                        obj.setNombreProductos((String) row[13]);
                        obj.setGrupoComercial((String) row[14]);
                        obj.setDmc((BigDecimal) row[15]);
                        obj.setCategoria((String) row[16]);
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
    public ResultClassEntity EliminarManejoBosqueEspecie(ManejoBosqueEspecieEntity manejoBosqueEspecie) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try{
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_ManejoBosqueEspecie_Eliminar");
            processStored.registerStoredProcedureParameter("idManejoBosqueEspecie", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);
            processStored.setParameter("idManejoBosqueEspecie", manejoBosqueEspecie.getIdManejoBosqueEspecie());
            processStored.setParameter("idUsuarioElimina", manejoBosqueEspecie.getIdUsuarioElimina());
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
    public ResultClassEntity ListarManejoBosqueEspecie(ManejoBosqueEntity manejoBosque) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        List<ManejoBosqueEspecieEntity> list = new ArrayList<ManejoBosqueEspecieEntity>();
        try{
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_ManejoBosqueEspecie_Listar");
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idManejoBosque", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("accion", String.class, ParameterMode.IN);
            processStored.setParameter("idPlanManejo", manejoBosque.getIdPlanManejo());
            processStored.setParameter("idManejoBosque", manejoBosque.getIdManejoBosque());
            processStored.setParameter("accion", manejoBosque.getCodigoAccion());
            processStored.execute();
            List<Object[]> spResult_ =processStored.getResultList();
            System.out.println("ESPECIES A PROTEGER CONSULTA: "+spResult_.size());
            if (spResult_.size() >= 1) {
                for (Object[] row : spResult_) {
                    ManejoBosqueEspecieEntity obj = new ManejoBosqueEspecieEntity();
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
                    obj.setCodigoAccion((String) row[10]);
                    obj.setDmcPropuesto((BigDecimal) row[11]);
                    obj.setCodigoProductos((String) row[12]);
                    obj.setNombreProductos((String) row[13]);
                    obj.setGrupoComercial((String) row[14]);
                    obj.setDmc((BigDecimal) row[15]);
                    obj.setCategoria((String) row[16]);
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

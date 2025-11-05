package pe.gob.serfor.mcsniffs.repository.impl;

import pe.gob.serfor.mcsniffs.repository.MedidaCautelarRepository;

import java.math.BigDecimal;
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
import pe.gob.serfor.mcsniffs.entity.Dto.MedidaCautelar.MedidaCautelarDto;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

@Repository
public class MedidaCautelarRepositoryImpl extends JdbcDaoSupport implements MedidaCautelarRepository{

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(MedidaCautelarRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }

    @Override
    public List<MedidaCautelarDto> listarMedidaCautelar(MedidaCautelarDto dto) throws Exception {
       
        List<MedidaCautelarDto> lista = new ArrayList<MedidaCautelarDto>();

        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_MedidaCautelar_Listar");
            processStored.registerStoredProcedureParameter("idMedidaCautelar", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageNum", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("pageSize", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idMedidaCautelar",dto.getIdMedidaCautelar());
            processStored.setParameter("idPlanManejo",dto.getIdPlanManejo());
            processStored.setParameter("pageNum", dto.getPageNum());
            processStored.setParameter("pageSize", dto.getPageSize());

            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if(spResult!=null){
                MedidaCautelarDto temp = null;
                if (spResult.size() >= 1){
                    for (Object[] row : spResult) {
                        temp = new MedidaCautelarDto();
                        temp.setIdMedidaCautelar(row[0]==null?null:(Integer) row[0]);
                        temp.setIdPlanManejo(row[1]==null?null:(Integer) row[1]);
                        temp.setEstadoPau(row[2]==null?null:(String) row[2]);
                        BigDecimal area =(BigDecimal)row[3];
                        temp.setArea(row[3]==null?null:(Double) area.doubleValue());
                        temp.setTitular(row[4]==null?null:(String) row[4]);
                        temp.setProvincia(row[5]==null?null:(String) row[5]);
                        temp.setDepartamento(row[6]==null?null:(String) row[6]);
                        temp.setDistrito(row[7]==null?null:(String) row[7]);
                        temp.setNumeroInforme(row[8]==null?null:(String) row[8]);
                        temp.setCaducidad(row[9]==null?null:(String) row[9]);
                        temp.setSancion(row[10]==null?null:(String) row[10]);
                        temp.setMedidaCautelar(row[11]==null?null:(String) row[11]);
                        temp.setMedidaProvisoria(row[12]==null?null:(String) row[12]);
                        temp.setCodDocSiadoResolucion(row[13]==null?null:(String) row[13]);
                        temp.setResolucionAprobacionPoa(row[14]==null?null:(String) row[14]);
                        temp.setPlanManejo(row[15]==null?null:(String) row[15]);
                        temp.setModalidad(row[16]==null?null:(String) row[16]);
                        lista.add(temp);
                    }
                }
            }
 
            return lista;
        } catch (Exception e) {
            log.error("MedidaCautelarRepositoryImpl - listarMedidaCautelar"+"Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    public ResultClassEntity registrarMedidaCautelar(MedidaCautelarDto dto) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_MedidaCautelar_Registrar");
            processStored.registerStoredProcedureParameter("idMedidaCautelar", Integer.class, ParameterMode.INOUT);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("estadoPau", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("area", Double.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("titular", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("provincia", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("departamento", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("distrito", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("numeroInforme", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("caducidad", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("sancion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("medidaCautelar", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("medidaProvisoria", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codDocSiadoResolucion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("resolucionAprobacionPoa", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("planManejo", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("modalidad", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);

            processStored.setParameter("idMedidaCautelar", dto.getIdMedidaCautelar());
            processStored.setParameter("idPlanManejo", dto.getIdPlanManejo());
            processStored.setParameter("estadoPau", dto.getEstadoPau());
            processStored.setParameter("area", dto.getArea());
            processStored.setParameter("titular", dto.getTitular());
            processStored.setParameter("provincia", dto.getProvincia());
            processStored.setParameter("departamento", dto.getDepartamento());
            processStored.setParameter("distrito", dto.getDistrito());
            processStored.setParameter("numeroInforme", dto.getNumeroInforme());
            processStored.setParameter("caducidad", dto.getCaducidad());
            processStored.setParameter("sancion", dto.getSancion());
            processStored.setParameter("medidaCautelar", dto.getMedidaCautelar());
            processStored.setParameter("medidaProvisoria", dto.getMedidaProvisoria());
            processStored.setParameter("codDocSiadoResolucion", dto.getCodDocSiadoResolucion());
            processStored.setParameter("resolucionAprobacionPoa", dto.getResolucionAprobacionPoa());
            processStored.setParameter("planManejo", dto.getPlanManejo());
            processStored.setParameter("modalidad", dto.getModalidad());
            processStored.setParameter("idUsuarioRegistro", dto.getIdUsuarioRegistro());
            processStored.execute();

            Integer id = (Integer) processStored.getOutputParameterValue("idMedidaCautelar");
            dto.setIdMedidaCautelar(id);
            result.setSuccess(true);
            result.setMessage("Se registró la medida correctamente.");
            return  result;

        } catch (Exception e) {
            log.error("MedidaCautelarRepositoryImpl - registrarMedidaCautelar"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }

    @Override
    public ResultClassEntity eliminarMedidaCautelar(MedidaCautelarDto dto) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_MedidaCautelar_Eliminar");
            processStored.registerStoredProcedureParameter("idMedidaCautelar", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);

            processStored.setParameter("idMedidaCautelar", dto.getIdMedidaCautelar());
            processStored.setParameter("idUsuarioElimina", dto.getIdUsuarioElimina());
            processStored.execute();
            result.setSuccess(true);
            result.setMessage("Se eliminó medida correctamente.");
            return  result;

        } catch (Exception e) {
            log.error("MedidaCautelarRepositoryImpl - eliminarMedidaCautelar"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
            return  result;
        }
    }    
 
}

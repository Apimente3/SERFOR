package pe.gob.serfor.mcsniffs.repository.impl.aprovechamiento;

import java.util.ArrayList;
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
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.EvaluacionCondicionDto;
import pe.gob.serfor.mcsniffs.repository.aprovechamiento.EvaluacionCondicionRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

@Repository("EvalucionCondicionRepository")
@Qualifier("EvalucionCondicionRepository")
public class EvaluacionCondicionRepositoryImpl  extends JdbcDaoSupport implements EvaluacionCondicionRepository {

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(EvaluacionCondicionRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }

    @Override
    public ResultClassEntity registrar(EvaluacionCondicionDto param) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("Aprovechamiento.pa_EvaluacionCondicion_Registrar");
            processStored.registerStoredProcedureParameter("IdEvaluacion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("IdEvaluacionCondicion", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("CodigoCondicion", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("Cumple", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("IdUsuarioRegistro", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("IdEvaluacion", param.getIdEvaluacion());
            processStored.setParameter("IdEvaluacionCondicion", param.getIdEvaluacionCondicion());
            processStored.setParameter("CodigoCondicion", param.getCodigoCondicion());
            processStored.setParameter("Cumple", param.getCumple());
            processStored.setParameter("IdUsuarioRegistro", param.getIdUsuario());

            processStored.execute();

            result.setData(param);
            result.setSuccess(true);
            result.setMessage("Se registró correctamente.");
            return result;
        } catch (Exception e) {
            log.error("EvaluacionCondicionRepositoryImpl  - registrar"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
            return result;
        }
    }

    @Override
    public ResultClassEntity listar(Integer idPlanManejo){
        ResultClassEntity result = new ResultClassEntity();
        List<EvaluacionCondicionDto> lista = new ArrayList<EvaluacionCondicionDto>();

        try {
            StoredProcedureQuery processStored = entityManager
                    .createStoredProcedureQuery("Aprovechamiento.pa_EvaluacionCondicion_Listar");
            processStored.registerStoredProcedureParameter("IdPlanManejo", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("IdPlanManejo", idPlanManejo);


            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if (spResult != null) {
                if (spResult.size() >= 1) {
                    for (Object[] row : spResult) {
                        EvaluacionCondicionDto item = new EvaluacionCondicionDto();
                        item.setIdEvaluacionCondicion((Integer) row[0]);
                        item.setIdEvaluacion((Integer) row[1]);
                        item.setCodigoCondicion((String) row[2]);
                        item.setCondicion((String) row[3]);
                        item.setCumple((String) row[4]);
                        item.setConforme((String) row[5]);
                        lista.add(item);
                    }
                }
            }
            result.setData(lista);
            result.setSuccess(true);
            return result;
        } catch (Exception e) {
            log.error("EvaluacionCondicionRepositoryImpl - listar" + "Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }
}

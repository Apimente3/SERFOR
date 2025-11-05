package pe.gob.serfor.mcsniffs.repository.impl;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;

import pe.gob.serfor.mcsniffs.entity.PlanManejoArchivo;
import pe.gob.serfor.mcsniffs.entity.PlanManejoArchivoInput;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.TituloHabilitantePersona;
import pe.gob.serfor.mcsniffs.entity.TituloHabilitantePersonaInput;
import pe.gob.serfor.mcsniffs.repository.LogAuditoriaRepository;
import pe.gob.serfor.mcsniffs.repository.PlanManejoArchivoRepository;
import pe.gob.serfor.mcsniffs.repository.TituloHabilitantePersonaRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

@Repository
public class PlanManejoArchivoRepositoryImpl extends JdbcDaoSupport implements PlanManejoArchivoRepository {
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

   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(PlanManejoRepositoryImpl.class);

    @PersistenceContext
    private EntityManager em;

    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

    /**
     * @autor: Carlos Tang [14-02-2023]
     * @modificado:
     * @descripción: {Listar el proceso de unidad ofertable}
     * @param:consulta
     */
  
    @Override
    public ResultClassEntity<PlanManejoArchivo> listarPlanManejoArchivo(PlanManejoArchivoInput obj) {
        ResultClassEntity result = new ResultClassEntity();
        try {

            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_PlanManejoArchivo_Listar");
            processStored.registerStoredProcedureParameter("idPlanManejoArchivo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idArchivo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("codigoTipo", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPlanManejoArchivo", obj.getIdPlanManejoArchivo());
            processStored.setParameter("idPlanManejo", obj.getIdPlanManejo());
            processStored.setParameter("idArchivo", obj.getIdArchivo());
            processStored.setParameter("codigoTipo", null);
            processStored.execute();
            List<Object[]> spResult =processStored.getResultList();

            List<PlanManejoArchivo> listaPlanManejoArchivo =new ArrayList<>();
    
            if (spResult!= null && !spResult.isEmpty()){
                for (Object[] row : spResult) {
                    PlanManejoArchivo planManejoArchivo = new PlanManejoArchivo();
                    planManejoArchivo.setIdPlanManejoArchivo((Integer) row[0]);
                    planManejoArchivo.setIdPlanManejo((Integer) row[1]);
                    planManejoArchivo.setIdArchivo((Integer) row[2]);
                    planManejoArchivo.setCodigoTipoPGMF((String) row[3]);
                    planManejoArchivo.setCodigoSubTipoPGMF((String) row[4]);
                    planManejoArchivo.setNombre((String) row[5]);
                    planManejoArchivo.setExtension((String) row[6]);
                    planManejoArchivo.setTipoDocumento((String) row[7]);
                    planManejoArchivo.setDescTipoDocumento((String) row[8]);
                    planManejoArchivo.setDescripcion((String) row[9]);
                    planManejoArchivo.setObservacion((String) row[10]);
                    listaPlanManejoArchivo.add(planManejoArchivo);

            }
        }

            result.setData(listaPlanManejoArchivo);
            result.setSuccess(true);
            result.setMessage("Se listo correctamente el Plan Manejo Archivo.");
            return result;
        } catch (Exception e) {
            log.error("PlanManejoArchivoRepositoryImpl - listarPlanManejoArchivo"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
            return result;
        }
        

    }

}

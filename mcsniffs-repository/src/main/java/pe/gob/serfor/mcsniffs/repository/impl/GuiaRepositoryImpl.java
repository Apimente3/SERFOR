package pe.gob.serfor.mcsniffs.repository.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.dto.guia.GuiaRequest;
import pe.gob.serfor.mcsniffs.dto.guia.GuiaResponse;
import pe.gob.serfor.mcsniffs.repository.GuiaRepository;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

@Repository
public class GuiaRepositoryImpl extends JdbcDaoSupport implements GuiaRepository {

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(GuiaRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;
    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

    @Override
    public List<GuiaResponse> consultarGuias(GuiaRequest param) throws Exception {
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("Transporte.PA_GUIAS_CONSULTAR_LISTA");
            processStored.registerStoredProcedureParameter("txtRuc", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("txtGtf", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("RegistroNumero", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaInicio", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaFin", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tipoGtf", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idPlan", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idEstablecimiento", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("txtRuc", param.getRuc());
            processStored.setParameter("txtGtf", param.getGtf());
            processStored.setParameter("RegistroNumero", param.getRegistroNumero());
            processStored.setParameter("fechaInicio", param.getFechaInicio());
            processStored.setParameter("fechaFin", param.getFechaFin());
            processStored.setParameter("tipoGtf", param.getTipoGtf());
            processStored.setParameter("idPlan", param.getIdPlan());
            processStored.setParameter("idEstablecimiento", param.getIdEstablecimiento());

            processStored.execute();
            List<GuiaResponse> result = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();

            if (spResult.size() >= 1) {
                GuiaResponse th = null;
                for (Object[] row_ : spResult) {
                    th = new GuiaResponse();

                    th.setParentGuiaId(row_[0] == null ? null : (Integer) row_[0]);
                    th.setGuiaId(row_[1] == null ? null : (Integer) row_[1]);
                    th.setLocalKey(row_[2] == null ? null : (String) row_[2]);
                    th.setTitularRuc(row_[3] == null ? null : (String) row_[3]);
                    th.setTitularNombre(row_[4] == null ? null : (String) row_[4]);
                    th.setEmisorRuc(row_[5] == null ? null : (String) row_[5]);
                    th.setFechaExpedicion(row_[6] == null ?"": (String) row_[6]);
                    th.setFechaVencimiento(row_[7] == null ?"": (String) row_[7]);
                    th.setEstado(row_[8] == null ? null : (String) row_[8]);
                    th.setNumero(row_[9] == null ? null : (String) row_[9]);
                    th.setRegistroNumero(row_[10] == null ? null : (String) row_[10]);
                    th.setDocumentoTipo(row_[11] == null ? null : (String) row_[11]);
                    th.setDestinatarioNombre(row_[12] == null ? null : (String) row_[12]);
                    th.setEstado(row_[13] == null ? null : (String) row_[13]);
                    th.setEstadoAccion(row_[14] == null ? null : (String) row_[14]);
                    th.setDeQa(row_[15] == null ? null : (String) row_[15]);
                    th.setRecursoNumero(row_[16] == null ? null : (String) row_[16]);
                    th.setResolucionNumero(row_[17] == null ? null : (String) row_[17]);
                    th.setEmisorNombre(row_[18] == null ? null : (String) row_[18]);
                    //th.setFecha_expedicion(row_[16] == null ? null : (String) row_[16]);

                    result.add(th);
                }
            }
            return  result;

        } catch (Exception e) {
            log.error("public class GuiaRepositoryImpl extends JdbcDaoSupport implements GuiaRepository {\n - consultarGuias"+"Ocurrió un error :" + e);
            throw e;
        }

    }

}

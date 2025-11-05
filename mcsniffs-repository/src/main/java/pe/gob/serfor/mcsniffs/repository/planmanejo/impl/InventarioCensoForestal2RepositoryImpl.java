package pe.gob.serfor.mcsniffs.repository.planmanejo.impl;

import lombok.experimental.ExtensionMethod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioCensoForestalInvRptResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioCensoForestalRptResponse;
import pe.gob.serfor.mcsniffs.entity.ProteccionUmfEntity;
import pe.gob.serfor.mcsniffs.repository.planmanejo.InventarioCensoForestal2Repository;
import pe.gob.serfor.mcsniffs.repository.proteccionUmf.Impl.ProteccionUmfRepositoryImpl;
import pe.gob.serfor.mcsniffs.repository.proteccionUmf.ProteccionUmfRepository;
import pe.org.locationtech.jts.geom.Geometry.GeometryExtension;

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
public class InventarioCensoForestal2RepositoryImpl extends JdbcDaoSupport implements InventarioCensoForestal2Repository {

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(ProteccionUmfRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    @PostConstruct
    private void initialize() {
        setDataSource(dataSource);
    }


    @Override
    public List<InventarioCensoForestalRptResponse> listarcensoinventarioresultado(DataSource ds, Integer id_plan_manejo) throws Exception {
        List<InventarioCensoForestalRptResponse> lista = new ArrayList<>();

        try {
            StoredProcedureQuery query = entityManager
                    .createStoredProcedureQuery("[PlanManejo].[PA_REPORTE_CENSO_INVENTARIO]");

            // Registrar parámetros de entrada
            query.registerStoredProcedureParameter("ID_TIPO_REPORTE", Integer.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("NU_ID_PLAN_MANEJO", Integer.class, ParameterMode.IN);

            // Asignar valor al parámetro
            query.setParameter("ID_TIPO_REPORTE", 1);
            query.setParameter("NU_ID_PLAN_MANEJO", id_plan_manejo);



            // Ejecutar el procedimiento
            List<Object[]> resultados = query.getResultList();

            for (Object[] fila : resultados) {
                InventarioCensoForestalRptResponse entidad = new InventarioCensoForestalRptResponse();
                entidad.setPARCELA((String)fila[0]);
                entidad.setTOTAL_A((Integer) fila[1]);
                entidad.setTOTAL_S((Integer) fila[2]);
                entidad.setPRODUCTO((String) fila[3]);
                entidad.setUNIDAD_MEDIDA((String) fila[4]);
                entidad.setTOTAL((BigDecimal) fila[5]);
                entidad.setCANT_APROV((BigDecimal) fila[6]);
                entidad.setESPECIE((String)fila[7]);

                lista.add(entidad);
            }
        } catch (Exception ex) {
            throw new Exception("Error al consultar protección UMF: " + ex.getMessage(), ex);
        }

        return lista;
    }

    @Override
    public List<InventarioCensoForestalRptResponse> listarcensoinventarioresumen(DataSource ds, Integer id_plan_manejo) throws Exception {
        List<InventarioCensoForestalRptResponse> lista = new ArrayList<>();

        try {
            StoredProcedureQuery query = entityManager
                    .createStoredProcedureQuery("[PlanManejo].[PA_REPORTE_CENSO_INVENTARIO]");

            // Registrar parámetros de entrada
            query.registerStoredProcedureParameter("ID_TIPO_REPORTE", Integer.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("NU_ID_PLAN_MANEJO", Integer.class, ParameterMode.IN);

            // Asignar valor al parámetro
            query.setParameter("ID_TIPO_REPORTE", 2);
            query.setParameter("NU_ID_PLAN_MANEJO", id_plan_manejo);

            // Ejecutar el procedimiento
            List<Object[]> resultados = query.getResultList();

            for (Object[] fila : resultados) {
                InventarioCensoForestalRptResponse entidad = new InventarioCensoForestalRptResponse();
                entidad.setESPECIE((String)fila[0]);
                entidad.setPARCELA((String) fila[1]);
                entidad.setTOTAL_A((Integer) fila[2]);
                entidad.setTOTAL_S((Integer) fila[3]);
                entidad.setTOTAL_GENERAL((BigDecimal) fila[4]);
                entidad.setCANTIDAD((BigDecimal) fila[5]);
                entidad.setUNIDAD_MEDIDA((String) fila[6]);

                lista.add(entidad);
            }
        } catch (Exception ex) {
            throw new Exception("Error al consultar protección UMF: " + ex.getMessage(), ex);
        }

        return lista;
    }

    @Override
    public List<InventarioCensoForestalInvRptResponse> listarcensoinventarioespecie(DataSource ds, Integer id_plan_manejo) throws Exception {
        List<InventarioCensoForestalInvRptResponse> lista = new ArrayList<>();

        try {
            StoredProcedureQuery query = entityManager
                    .createStoredProcedureQuery("[PlanManejo].[PA_REPORTE_CENSO_INVENTARIO]");

            // Registrar parámetros de entrada
            query.registerStoredProcedureParameter("ID_TIPO_REPORTE", Integer.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("NU_ID_PLAN_MANEJO", Integer.class, ParameterMode.IN);

            // Asignar valor al parámetro
            query.setParameter("ID_TIPO_REPORTE", 3);
            query.setParameter("NU_ID_PLAN_MANEJO", id_plan_manejo);

            // Ejecutar el procedimiento
            List<Object[]> resultados = query.getResultList();

            for (Object[] fila : resultados) {
                InventarioCensoForestalInvRptResponse entidad = new InventarioCensoForestalInvRptResponse();
                entidad.setTX_NOMBRE_COMUN((String)fila[0]);
                entidad.setTX_NOMBRE_CIENTIFICO((String) fila[1]);
                entidad.setN_ARBOLES((Integer) fila[2]);
                entidad.setAPROVECHABLES((Integer) fila[3]);
                entidad.setVOLUMEN_APROVECHABLE((BigDecimal) fila[4]);
                entidad.setSEMILLEROS((Integer) fila[5]);

                lista.add(entidad);
            }
        } catch (Exception ex) {
            throw new Exception("Error al consultar protección UMF: " + ex.getMessage(), ex);
        }

        return lista;
    }
}

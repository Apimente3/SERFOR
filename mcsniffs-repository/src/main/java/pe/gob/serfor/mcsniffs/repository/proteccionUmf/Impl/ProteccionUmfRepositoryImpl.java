package pe.gob.serfor.mcsniffs.repository.proteccionUmf.Impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.entity.ActividadSilviculturalEntity;
import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionUmfEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.FeriadoRepository;
import pe.gob.serfor.mcsniffs.repository.impl.CensoForestalDetalleRepositoryImpl;
import pe.gob.serfor.mcsniffs.repository.proteccionUmf.ProteccionUmfRepository;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ProteccionUmfRepositoryImpl extends JdbcDaoSupport implements ProteccionUmfRepository {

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
    public DMLEntity insertarProteccionUfm(DataSource ds, List<ProteccionUmfEntity> item) throws Exception {
        DMLEntity result = new DMLEntity();
        try {

            for (ProteccionUmfEntity p : item) {

                if(p.getIdProteccionUmf() == null){
                    StoredProcedureQuery query = entityManager.createStoredProcedureQuery("PlanManejo.PA_PROTECCION_UMF_INSERTAR");

                    // Registrar parámetros de entrada
                    query.registerStoredProcedureParameter("NU_ID_PLAN_MANEJO", Integer.class, ParameterMode.IN);
                    query.registerStoredProcedureParameter("NU_ID_ACTIVIDAD", Integer.class, ParameterMode.IN);
                    query.registerStoredProcedureParameter("TX_ACTIVIDAD2", String.class, ParameterMode.IN);
                    query.registerStoredProcedureParameter("TX_DESCRIPCION", String.class, ParameterMode.IN);
                    query.registerStoredProcedureParameter("TX_ESTADO", String.class, ParameterMode.IN);
                    query.registerStoredProcedureParameter("NU_ID_USUARIO_REGISTRO", Integer.class, ParameterMode.IN);

                    // Registrar parámetro de salida (correcto)
                    query.registerStoredProcedureParameter("resultado", Integer.class, ParameterMode.OUT);

                    // Asignar valores
                    query.setParameter("NU_ID_PLAN_MANEJO", p.getIdPlanManejo());
                    query.setParameter("NU_ID_ACTIVIDAD", p.getIdActividad());
                    query.setParameter("TX_ACTIVIDAD2", p.getActividad2());
                    query.setParameter("TX_DESCRIPCION", p.getDescripcion());
                    query.setParameter("TX_ESTADO", p.getEstado());
                    query.setParameter("NU_ID_USUARIO_REGISTRO", p.getIdUsuarioRegistro());

                    // Ejecutar
                    query.execute();
                }else {
                    StoredProcedureQuery query = entityManager.createStoredProcedureQuery("PlanManejo.PA_PROTECCION_UMF_ACTUALIZAR");

                    // Registrar parámetros de entrada
                    query.registerStoredProcedureParameter("NU_ID", Integer.class, ParameterMode.IN);
                    query.registerStoredProcedureParameter("NU_ID_PLAN_MANEJO", Integer.class, ParameterMode.IN);
                    query.registerStoredProcedureParameter("NU_ID_ACTIVIDAD", Integer.class, ParameterMode.IN);
                    query.registerStoredProcedureParameter("TX_ACTIVIDAD2", String.class, ParameterMode.IN);
                    query.registerStoredProcedureParameter("TX_DESCRIPCION", String.class, ParameterMode.IN);
                    query.registerStoredProcedureParameter("TX_ESTADO", String.class, ParameterMode.IN);
                    query.registerStoredProcedureParameter("NU_ID_USUARIO_MODIFICA", Integer.class, ParameterMode.IN);

                    // Registrar parámetro de salida
                    query.registerStoredProcedureParameter("resultado", Integer.class, ParameterMode.OUT);

                    // Asignar valores a los parámetros de entrada
                    query.setParameter("NU_ID", p.getIdProteccionUmf());
                    query.setParameter("NU_ID_PLAN_MANEJO", p.getIdPlanManejo());
                    query.setParameter("NU_ID_ACTIVIDAD", p.getIdActividad());
                    query.setParameter("TX_ACTIVIDAD2", p.getActividad2());
                    query.setParameter("TX_DESCRIPCION", p.getDescripcion());
                    query.setParameter("TX_ESTADO", p.getEstado());
                    query.setParameter("NU_ID_USUARIO_MODIFICA", p.getIdUsuarioModifica());
                    // Ejecutar procedimiento
                    query.execute();
                }



            }



            // Obtener el resultado
          //  Integer resultadoSp = (Integer) query.getOutputParameterValue("resultado");

            //result.setSuccess(resultadoSp != null && resultadoSp == 1);
            //result.setRowsAffected(resultadoSp != null && resultadoSp == 1 ? 1 : 0);
            //result.setId(null); // aquí puedes asignar el ID si lo obtienes por otro medio

            result.setSuccess(true);
            //result.setMessage("Se registró la actividad silvicultural correctamente.");

            return result;

        } catch (Exception ex) {
            result.setSuccess(false);
            result.getError().setMessage("Error al ejecutar SP: " + ex.getMessage());
            return result;
        }
    }

    @Override
    public DMLEntity updateProteccionUfm(DataSource ds, ProteccionUmfEntity item) throws Exception {
        DMLEntity result = new DMLEntity();
        try {
            StoredProcedureQuery query = entityManager.createStoredProcedureQuery("PlanManejo.PA_PROTECCION_UMF_ACTUALIZAR");

            // Registrar parámetros de entrada
            query.registerStoredProcedureParameter("NU_ID", Integer.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("NU_ID_PLAN_MANEJO", Integer.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("NU_ID_ACTIVIDAD", Integer.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("TX_ACTIVIDAD2", String.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("TX_DESCRIPCION", String.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("TX_ESTADO", String.class, ParameterMode.IN);
            query.registerStoredProcedureParameter("NU_ID_USUARIO_MODIFICA", Integer.class, ParameterMode.IN);

            // Registrar parámetro de salida
            query.registerStoredProcedureParameter("resultado", Integer.class, ParameterMode.OUT);

            // Asignar valores a los parámetros de entrada
            query.setParameter("NU_ID", item.getIdProteccionUmf());
            query.setParameter("NU_ID_PLAN_MANEJO", item.getIdPlanManejo());
            query.setParameter("NU_ID_ACTIVIDAD", item.getIdActividad());
            query.setParameter("TX_ACTIVIDAD2", item.getActividad2());
            query.setParameter("TX_DESCRIPCION", item.getDescripcion());
            query.setParameter("TX_ESTADO", item.getEstado());
            query.setParameter("NU_ID_USUARIO_MODIFICA", item.getIdUsuarioModifica());

            // Ejecutar procedimiento
            query.execute();

            // Leer el valor del parámetro de salida
            Integer resultadoSP = (Integer) query.getOutputParameterValue("resultado");

            if (resultadoSP != null && resultadoSP == 1) {
                result.setId(item.getIdProteccionUmf());
                result.setSuccess(true);
                result.setRowsAffected(1);
            } else {
                result.setSuccess(false);
                result.setRowsAffected(0);
                result.getError().setMessage("El procedimiento no se ejecutó correctamente.");
            }

            return result;
        } catch (Exception ex) {
            result.setSuccess(false);
            result.getError().setMessage(ex.getMessage());
            return result;
        }
    }

    @Override
    public List<ProteccionUmfEntity> listarProteccionUfm(DataSource ds, Integer id) throws Exception {
        List<ProteccionUmfEntity> lista = new ArrayList<>();

        try {
            StoredProcedureQuery query = entityManager
                    .createStoredProcedureQuery("PlanManejo.PA_PROTECCION_UMF_CONSULTAR");

            // Registrar parámetros de entrada
            query.registerStoredProcedureParameter("NU_ID_PLAN_MANEJO", Integer.class, ParameterMode.IN);

            // Asignar valor al parámetro
            query.setParameter("NU_ID_PLAN_MANEJO", id);

            // Ejecutar el procedimiento
            List<Object[]> resultados = query.getResultList();

            for (Object[] fila : resultados) {
                String estado = String.valueOf(fila[3]);;

                ProteccionUmfEntity entidad = new ProteccionUmfEntity();
                entidad.setIdProteccionUmf((Integer) fila[0]);
                entidad.setActividad2((String) fila[1]);
                entidad.setDescripcion((String) fila[2]);
                entidad.setEstado(estado);
                entidad.setIdPlanManejo(id); // si tienes ese campo en la entidad

                lista.add(entidad);
            }
        } catch (Exception ex) {
            throw new Exception("Error al consultar protección UMF: " + ex.getMessage(), ex);
        }

        return lista;

    }
}

package pe.gob.serfor.mcsniffs.repository.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.dto.libroTH.*;
import pe.gob.serfor.mcsniffs.repository.LibroTHRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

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
public class LibroTHRepositoryImpl extends JdbcDaoSupport implements LibroTHRepository {

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(LibroTHRepositoryImpl.class);
    @PersistenceContext
    private EntityManager entityManager;
    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

    @Override
    public List<LibroTHDespachoTrozasResponse> consultarLibroTHDespachoTrozas(LibroTHRequest param) throws Exception {
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("LibroOperacionesTH.PA_LOTH_DESPACHO_TROZAS");
            processStored.registerStoredProcedureParameter("PlanId", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("PlanId", param.getIdPlanManejo());

            processStored.execute();
            List<LibroTHDespachoTrozasResponse> result = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();

            if (spResult.size() >= 1) {
                LibroTHDespachoTrozasResponse th = null;
                for (Object[] row_ : spResult) {
                    th = new LibroTHDespachoTrozasResponse();

                    th.setItem(row_[0] == null ? null : (Integer) row_[0]);
                    th.setGtfFecha(row_[1] == null ? null : (String) row_[1]);
                    th.setListaNumero(row_[2] == null ? null : (String) row_[2]);
                    th.setListaFecha(row_[3] == null ? null : (String) row_[3]);
                    th.setNombreComun(row_[4] == null ? null : (String) row_[4]);
                    th.setNombreCientifico(row_[5] == null ? null : (String) row_[5]);
                    th.setIdTroza(row_[6] == null ?null: (String) row_[6]);
                    th.setCodigoDespacho(row_[7] == null ?null: (String) row_[7]);
                    th.setGtfNumero(row_[8] == null ? null : (String) row_[8]);
                    th.setGtfRegistroId(row_[9] == null ? null : (Integer) row_[9]);
                    th.setObservaciones(row_[10] == null ? null : (String) row_[10]);
                    th.setIdPlanManejo(row_[11] == null ? null : (Integer) row_[11]);

                    result.add(th);
                }
            }
            return  result;

        } catch (Exception e) {
            log.error("public class LibroTHRepositoryImpl extends JdbcDaoSupport implements LibroTHRepository {\n - consultarLibroTHDespachoTrozas"+"Ocurrió un error :" + e);
            throw e;
        }
    }

    @Override
    public List<LibroTHFormatoConsumoTrozasResponse> consultarLibroTHFormatoConsumoTrozas(LibroTHRequest param) throws Exception {
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("LibroOperacionesTH.PA_LOTH_FORMATO_CONSUMO_TROZAS");
            processStored.registerStoredProcedureParameter("PlanId", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("PlanId", param.getIdPlanManejo());

            processStored.execute();
            List<LibroTHFormatoConsumoTrozasResponse> result = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();

            if (spResult.size() >= 1) {
                LibroTHFormatoConsumoTrozasResponse th = null;
                for (Object[] row_ : spResult) {
                    th = new LibroTHFormatoConsumoTrozasResponse();

                    th.setItem(row_[0] == null ? null : (Integer) row_[0]);
                    th.setFecha(row_[1] == null ? null : (String) row_[1]);
                    th.setTrozaCodigo(row_[2] == null ? null : (String) row_[2]);
                    th.setNombreComun(row_[3] == null ? null : (String) row_[3]);
                    th.setNombreCientifico(row_[4] == null ? null : (String) row_[4]);
                    th.setDiametroMayor(row_[5] == null ?null: (BigDecimal) row_[5]);
                    th.setDiametroMenor(row_[6] == null ?null: (BigDecimal) row_[6]);
                    th.setLargo(row_[7] == null ? null : (BigDecimal) row_[7]);
                    th.setVolumen(row_[8] == null ? null : (BigDecimal) row_[8]);
                    th.setObservaciones(row_[9] == null ? null : (String) row_[9]);
                    th.setIdPlanManejo(row_[10] == null ? null : (Integer) row_[10]);

                    result.add(th);
                }
            }
            return  result;

        } catch (Exception e) {
            log.error("public class LibroTHRepositoryImpl extends JdbcDaoSupport implements LibroTHRepository {\n - consultarLibroTHFormatoConsumoTrozasResponse"+"Ocurrió un error :" + e);
            throw e;
        }
    }

    @Override
    public List<LibroTHFormatoDespachoProductoResponse> consultarLibroTHFormatoDespachoProducto(LibroTHRequest param) throws Exception {
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("LibroOperacionesTH.PA_LOTH_FORMATO_DESPACHO_PRODUCTO");
            processStored.registerStoredProcedureParameter("PlanId", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("PlanId", param.getIdPlanManejo());

            processStored.execute();
            List<LibroTHFormatoDespachoProductoResponse> result = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();

            if (spResult.size() >= 1) {
                LibroTHFormatoDespachoProductoResponse th = null;
                for (Object[] row_ : spResult) {
                    th = new LibroTHFormatoDespachoProductoResponse();

                    th.setItem(row_[0] == null ? null : (Integer) row_[0]);
                    th.setFechaExpedicion(row_[1] == null ? null : (String) row_[1]);
                    th.setGtfNumero(row_[2] == null ? null : (String) row_[2]);
                    th.setProducto(row_[3] == null ? null : (String) row_[3]);
                    th.setNombreComun(row_[4] == null ? null : (String) row_[4]);
                    th.setNombreCientifico(row_[5] == null ?null: (String) row_[5]);
                    th.setEstado(row_[6] == null ?null: (String) row_[6]);
                    th.setCantidad(row_[7] == null ? null : (Integer) row_[7]);
                    th.setPresentacion(row_[8] == null ? null : (String) row_[8]);
                    th.setVolumen(row_[9] == null ? null : (BigDecimal) row_[9]);
                    th.setUnidadMedida(row_[10] == null ? null : (String) row_[10]);
                    th.setObservaciones(row_[11] == null ? null : (String) row_[11]);
                    th.setGtfRegistroId(row_[12] == null ? null : (Integer) row_[12]);
                    th.setIdPlanManejo(row_[13] == null ? null : (Integer) row_[13]);

                    result.add(th);
                }
            }
            return  result;

        } catch (Exception e) {
            log.error("public class LibroTHRepositoryImpl extends JdbcDaoSupport implements LibroTHRepository {\n - consultarLibroTHFormatoConsumoTrozasResponse"+"Ocurrió un error :" + e);
            throw e;
        }

    }

    @Override
    public List<LibroTHFormatoDespachoTrozasResponse> consultarLibroTHFormatoDespachoTrozas(LibroTHRequest param) throws Exception {
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("LibroOperacionesTH.PA_LOTH_FORMATO_DESPACHO_TROZAS");
            processStored.registerStoredProcedureParameter("PlanId", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("PlanId", param.getIdPlanManejo());

            processStored.execute();
            List<LibroTHFormatoDespachoTrozasResponse> result = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();

            if (spResult.size() >= 1) {
                LibroTHFormatoDespachoTrozasResponse th = null;
                for (Object[] row_ : spResult) {
                    th = new LibroTHFormatoDespachoTrozasResponse();

                    th.setItem(row_[0] == null ? null : (Integer) row_[0]);
                    th.setGtfFecha(row_[1] == null ? null : (String) row_[1]);
                    th.setListaNumero(row_[2] == null ? null : (String) row_[2]);
                    th.setListaFecha(row_[3] == null ? null : (String) row_[3]);
                    th.setNombreComun(row_[4] == null ? null : (String) row_[4]);
                    th.setNombreCientifico(row_[5] == null ? null : (String) row_[5]);
                    th.setIdTroza(row_[6] == null ?null: (String) row_[6]);
                    th.setCodigoDespacho(row_[7] == null ?null: (String) row_[7]);
                    th.setGtfNumero(row_[8] == null ? null : (String) row_[8]);
                    th.setGtfRegistroId(row_[9] == null ? null : (Integer) row_[9]);
                    th.setObservaciones(row_[10] == null ? null : (String) row_[10]);
                    th.setIdPlanManejo(row_[11] == null ? null : (Integer) row_[11]);

                    result.add(th);
                }
            }
            return  result;

        } catch (Exception e) {
            log.error("public class LibroTHRepositoryImpl extends JdbcDaoSupport implements LibroTHRepository {\n - consultarLibroTHFormatoDespachoTrozas"+"Ocurrió un error :" + e);
            throw e;
        }
    }

    @Override
    public List<LibroTHFormatoProductoTerminadoResponse> consultarLibroTHFormatoProductoTerminado(LibroTHRequest param) throws Exception {
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("LibroOperacionesTH.PA_LOTH_FORMATO_PRODUCTO_TERMINADO");
            processStored.registerStoredProcedureParameter("PlanId", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("PlanId", param.getIdPlanManejo());

            processStored.execute();
            List<LibroTHFormatoProductoTerminadoResponse> result = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();

            if (spResult.size() >= 1) {
                LibroTHFormatoProductoTerminadoResponse th = null;
                for (Object[] row_ : spResult) {
                    th = new LibroTHFormatoProductoTerminadoResponse();

                    th.setItem(row_[0] == null ? null : (Integer) row_[0]);
                    th.setProcesoFechaIni(row_[1] == null ? null : (String) row_[1]);
                    th.setOpNumero(row_[2] == null ? null : (String) row_[2]);
                    th.setProductoCodigo(row_[3] == null ? null : (String) row_[3]);
                    th.setProducto(row_[4] == null ? null : (String) row_[4]);
                    th.setIdCientifico(row_[5] == null ? null : (Integer) row_[5]);
                    th.setNombreComun(row_[6] == null ?null: (String) row_[6]);
                    th.setNombreCientifico(row_[7] == null ?null: (String) row_[7]);
                    th.setEstado(row_[8] == null ? null : (String) row_[8]);
                    th.setCantidad(row_[9] == null ? null : (Integer) row_[9]);
                    th.setVolumen(row_[10] == null ? null : (BigDecimal) row_[10]);
                    th.setCodigoUnidadMedida(row_[11] == null ? null : (String) row_[11]);
                    th.setUnidadMedida(row_[12] == null ? null : (String) row_[12]);
                    th.setObservaciones(row_[13] == null ? null : (String) row_[13]);
                    th.setIdPlanManejo(row_[14] == null ? null : (Integer) row_[14]);

                    result.add(th);
                }
            }
            return  result;

        } catch (Exception e) {
            log.error("public class LibroTHRepositoryImpl extends JdbcDaoSupport implements LibroTHRepository {\n - consultarLibroTHFormatoProductoTerminado"+"Ocurrió un error :" + e);
            throw e;
        }
    }

    @Override
    public List<LibroTHFormatoTalaResponse> consultarLibroTHFormatoTala(LibroTHRequest param) throws Exception {
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("LibroOperacionesTH.PA_LOTH_FORMATO_TALA");
            processStored.registerStoredProcedureParameter("PlanId", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("PlanId", param.getIdPlanManejo());

            processStored.execute();
            List<LibroTHFormatoTalaResponse> result = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();

            if (spResult.size() >= 1) {
                LibroTHFormatoTalaResponse th = null;
                for (Object[] row_ : spResult) {
                    th = new LibroTHFormatoTalaResponse();

                    th.setItem(row_[0] == null ? null : (Integer) row_[0]);
                    th.setFechaProcesoInicio(row_[1] == null ? null : (String) row_[1]);
                    th.setArbolCodigo(row_[2] == null ? null : (String) row_[2]);
                    th.setRamas(row_[3] == null ? null : (Integer) row_[3]);
                    th.setNombreComun(row_[4] == null ? null : (String) row_[4]);
                    th.setNombreCientifico(row_[5] == null ? null : (String) row_[5]);
                    th.setDiametroMayor(row_[6] == null ?null: (BigDecimal) row_[6]);
                    th.setDiametroMenor(row_[7] == null ?null: (BigDecimal) row_[7]);
                    th.setLargo(row_[8] == null ? null : (BigDecimal) row_[8]);
                    th.setVolumen(row_[9] == null ? null : (BigDecimal) row_[9]);
                    th.setObservaciones(row_[10] == null ? null : (String) row_[10]);
                    th.setEstado(row_[11] == null ? null : (String) row_[11]);
                    th.setIdPlanManejo(row_[12] == null ? null : (Integer) row_[12]);

                    result.add(th);
                }
            }
            return  result;

        } catch (Exception e) {
            log.error("public class LibroTHRepositoryImpl extends JdbcDaoSupport implements LibroTHRepository {\n - consultarLibroTHFormatoDespachoTrozas"+"Ocurrió un error :" + e);
            throw e;
        }
    }

    @Override
    public List<LibroTHFormatoTrozadoResponse> consultarLibroTHFormatoTrozado(LibroTHRequest param) throws Exception {
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("LibroOperacionesTH.PA_LOTH_FORMATO_TROZADO");
            processStored.registerStoredProcedureParameter("PlanId", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("PlanId", param.getIdPlanManejo());

            processStored.execute();
            List<LibroTHFormatoTrozadoResponse> result = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();

            if (spResult.size() >= 1) {
                LibroTHFormatoTrozadoResponse th = null;
                for (Object[] row_ : spResult) {
                    th = new LibroTHFormatoTrozadoResponse();

                    th.setItem(row_[0] == null ? null : (Integer) row_[0]);
                    th.setFechaProcesoInicio(row_[1] == null ? null : (String) row_[1]);
                    th.setTrozaCodigo(row_[2] == null ? null : (String) row_[2]);
                    th.setRamas(row_[3] == null ? null : (Short) row_[3]);
                    th.setNombreComun(row_[4] == null ? null : (String) row_[4]);
                    th.setNombreCientifico(row_[5] == null ? null : (String) row_[5]);
                    th.setDiametroMayor(row_[6] == null ?null: (BigDecimal) row_[6]);
                    th.setDiametroMenor(row_[7] == null ?null: (BigDecimal) row_[7]);
                    th.setLargo(row_[8] == null ? null : (BigDecimal) row_[8]);
                    th.setVolumen(row_[9] == null ? null : (BigDecimal) row_[9]);
                    th.setObservaciones(row_[10] == null ? null : (String) row_[10]);
                    th.setEstado(row_[11] == null ? null : (String) row_[11]);
                    th.setIdPlanManejo(row_[12] == null ? null : (Integer) row_[12]);

                    result.add(th);
                }
            }
            return  result;

        } catch (Exception e) {
            log.error("public class LibroTHRepositoryImpl extends JdbcDaoSupport implements LibroTHRepository {\n - consultarLibroTHFormatoTrozado"+"Ocurrió un error :" + e);
            throw e;
        }
    }



}

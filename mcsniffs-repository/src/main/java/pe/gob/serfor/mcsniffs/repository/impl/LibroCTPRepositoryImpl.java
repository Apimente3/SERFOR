package pe.gob.serfor.mcsniffs.repository.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.dto.libroCTP.*;
import pe.gob.serfor.mcsniffs.repository.LibroCTPRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Repository
public class LibroCTPRepositoryImpl extends JdbcDaoSupport implements LibroCTPRepository {

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(LibroCTPRepositoryImpl.class);
    @PersistenceContext
    private EntityManager entityManager;
    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

    @Override
    public List<LibroCTPFormatoConsumoResponse> consultarLibroCTPFormatoConsumo(LibroCTPRequest param) throws Exception {
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("LibroOperacionesCTP.PA_LOCTP_FORMATO_CONSUMOS");
            processStored.registerStoredProcedureParameter("EstablecimientoId", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaMenor", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("FechaMayor", String.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("EstablecimientoId", param.getEstablecimientoId());
            processStored.setParameter("fechaMenor", param.getFechaMenor());
            processStored.setParameter("FechaMayor", param.getFechaMayor());


            processStored.execute();
            List<LibroCTPFormatoConsumoResponse> result = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();

            if (spResult.size() >= 1) {
                LibroCTPFormatoConsumoResponse th = null;
                for (Object[] row_ : spResult) {
                    th = new LibroCTPFormatoConsumoResponse();

                    th.setFechaConsumo(row_[0] == null ? null : (String) row_[0]);
                    th.setProductoTipo(row_[1] == null ? null : (String) row_[1]);
                    th.setEspecieComun(row_[2] == null ? null : (String) row_[2]);
                    th.setEspecieCientifico(row_[3] == null ? null : (String) row_[3]);
                    th.setCodigoPlanta(row_[4] == null ? null : (String) row_[4]);
                    th.setNumeroProveedor(row_[5] == null ? null : (Integer) row_[5]);
                    th.setUnidadMedida(row_[6] == null ?null: (String) row_[6]);
                    th.setNuCantidad(row_[7] == null ?null: (BigDecimal) row_[7]);
                    th.setNuVolumen(row_[8] == null ? null : (BigDecimal) row_[8]);
                    th.setLoteNumero(row_[9] == null ? null : (String) row_[9]);
                    th.setObservaciones(row_[10] == null ? null : (String) row_[10]);

                    result.add(th);
                }
            }
            return  result;

        } catch (Exception e) {
            log.error("public class LibroCTPRepositoryImpl extends JdbcDaoSupport implements LibroCTPRepository {\n - consultarLibroCTPFormatoConsumo"+"Ocurrió un error :" + e);
            throw e;
        }

    }

    @Override
    public List<LibroCTPFormatoIngresoResponse> consultarLibroCTPFormatoIngreso(LibroCTPRequest param) throws Exception {
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("LibroOperacionesCTP.PA_LOCTP_FORMATO_INGRESOS");
            processStored.registerStoredProcedureParameter("establecimientoId", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fmenos", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fmayor", String.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("establecimientoId", param.getEstablecimientoId());
            processStored.setParameter("fmenos", param.getFechaMenor());
            processStored.setParameter("fmayor", param.getFechaMayor());

            System.out.println("DAO : "+param.getFechaMenor());
            System.out.println("DAO : "+param.getFechaMayor());
            System.out.println("DAO : "+param.getEstablecimientoId());
            processStored.execute();
            List<LibroCTPFormatoIngresoResponse> result = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();

            if (spResult.size() >= 1) {
                LibroCTPFormatoIngresoResponse th = null;
                for (Object[] row_ : spResult) {
                    th = new LibroCTPFormatoIngresoResponse();

                    th.setFecha(row_[0] == null ? null : (Timestamp) row_[0]);
                    th.setIdLopIngreso(row_[1] == null ? null : (Integer) row_[1]);
                    th.setIdEstablecimiento(row_[2] == null ? null : (Integer) row_[2]);
                    th.setIdGuia(row_[3] == null ? null : (Integer) row_[3]);
                    th.setRegistroNumero(row_[4] == null ? null : (String) row_[4]);
                    th.setIdGuiaDetalle(row_[5] == null ? null : (Integer) row_[5]);
                    th.setFechaRecepcion(row_[6] == null ?null: (String) row_[6]);
                    th.setTipoDocumento(row_[7] == null ?null: (String) row_[7]);
                    th.setNumDocumento(row_[8] == null ? null : (String) row_[8]);
                    th.setNumeroProveedor(row_[9] == null ? null : (Integer) row_[9]);
                    th.setProductoTipo(row_[10] == null ? null : (String) row_[10]);

                    th.setEspecieComun(row_[11] == null ? null : (String) row_[11]);
                    th.setEspecieCientifico(row_[12] == null ? null : (String) row_[12]);
                    th.setCodigoTroza(row_[13] == null ? null : (String) row_[13]);
                    th.setCodigoPlanta(row_[14] == null ? null : (String) row_[14]);
                    th.setUMedida(row_[15] == null ? null : (String) row_[15]);
                    th.setNuCantidad(row_[16] == null ? null : (Integer) row_[16]);
                    th.setObservacion(row_[17] == null ? null : (String) row_[17]);
                    th.setObservacionIngresoDetalle(row_[18] == null ? null : (String) row_[18]);
                    th.setNuVolumen(row_[19] == null ? null : (BigDecimal) row_[19]);
                    th.setEstadoIngreso(row_[20] == null ? null : (String) row_[20]);

                    th.setIdUsuarioRegistro(row_[21] == null ? null : (Integer) row_[21]);
                    th.setIdParentIngreso(row_[22] == null ? null : (Integer) row_[22]);
                    th.setDiametroMenor(row_[23] == null ? null : (BigDecimal) row_[23]);
                    th.setDiametroMayor(row_[24] == null ? null : (BigDecimal) row_[24]);
                    th.setLargo(row_[25] == null ? null : (BigDecimal) row_[25]);
                    th.setFechaConsumo(row_[26] == null ? null : (Timestamp) row_[26]);
                    th.setIdUsuarioComun(row_[27] == null ? null : (Integer) row_[27]);
                    th.setIdUsuarioRetrozado(row_[28] == null ? null : (Integer) row_[28]);
                    th.setFechaRetrozado(row_[29] == null ? null : (Timestamp) row_[29]);
                    th.setCodigoPadre(row_[30] == null ? null : (String) row_[30]);

                    result.add(th);
                }
            }
            return  result;

        } catch (Exception e) {
            log.error("public class LibroCTPRepositoryImpl extends JdbcDaoSupport implements LibroCTPRepository {\n - consultarLibroCTPFormatoIngreso"+"Ocurrió un error :" + e);
            throw e;
        }

    }


    @Override
    public List<LibroCTPFormatoProduccionResponse> consultarLibroCTPFormatoProduccion(LibroCTPRequest param) throws Exception {
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("LibroOperacionesCTP.PA_LOCTP_FORMATO_PRODUCCION");
            processStored.registerStoredProcedureParameter("EstablecimientoId", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaInicio", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaFin", String.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("EstablecimientoId", param.getEstablecimientoId());
            processStored.setParameter("fechaInicio", param.getFechaMenor());
            processStored.setParameter("fechaFin", param.getFechaMayor());


            processStored.execute();
            List<LibroCTPFormatoProduccionResponse> result = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();

            if (spResult.size() >= 1) {
                LibroCTPFormatoProduccionResponse th = null;
                for (Object[] row_ : spResult) {
                    th = new LibroCTPFormatoProduccionResponse();

                    th.setCorrelativo(row_[0] == null ? null : (Integer) row_[0]);
                    th.setProduccionFecha(row_[1] == null ? null : (String) row_[1]);
                    th.setIdTipoProducto(row_[2] == null ? null : (String) row_[2]);
                    th.setNumeroProveedor(row_[3] == null ? null : (Integer) row_[3]);
                    th.setCodigoPaquete(row_[4] == null ? null : (String) row_[4]);
                    th.setProductoTipo(row_[5] == null ? null : (String) row_[5]);
                    th.setEspecieCodigo(row_[6] == null ?null: (String) row_[6]);
                    th.setEspecieComun(row_[7] == null ?null: (String) row_[7]);
                    th.setEspecieCientifico(row_[8] == null ? null : (String) row_[8]);
                    th.setUnidadMedidaId(row_[9] == null ? null : (String) row_[9]);
                    th.setUnidadMedida(row_[10] == null ? null : (String) row_[10]);
                    th.setNuVolumen(row_[11] == null ? null : (BigDecimal) row_[11]);
                    th.setLoteNumero(row_[12] == null ? null : (String) row_[12]);
                    th.setObservacion(row_[13] == null ? null : (String) row_[13]);

                    result.add(th);
                }
            }
            return  result;

        } catch (Exception e) {
            log.error("public class LibroCTPRepositoryImpl extends JdbcDaoSupport implements LibroCTPRepository {\n - consultarLibroCTPFormatoProduccion"+"Ocurrió un error :" + e);
            throw e;
        }
    }


    @Override
    public List<LibroCTPFormatoSalidaResponse> consultarLibroCTPFormatoSalida(LibroCTPRequest param) throws Exception {
        try {
            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("LibroOperacionesCTP.PA_LOCTP_FORMATO_SALIDAS");
            processStored.registerStoredProcedureParameter("establecimientoId", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaInicio", String.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("fechaFin", String.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("establecimientoId", param.getEstablecimientoId());
            processStored.setParameter("fechaInicio", param.getFechaMenor());
            processStored.setParameter("fechaFin", param.getFechaMayor());

            processStored.execute();
            List<LibroCTPFormatoSalidaResponse> result = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();

            if (spResult.size() >= 1) {
                LibroCTPFormatoSalidaResponse th = null;
                for (Object[] row_ : spResult) {
                    th = new LibroCTPFormatoSalidaResponse();

                    th.setFechaExpedicion(row_[0] == null ? null : (String) row_[0]);
                    th.setTipoDocumento(row_[1] == null ? null : (String) row_[1]);
                    th.setNumeroDocumento(row_[2] == null ? null : (String) row_[2]);
                    th.setProductoTipo(row_[3] == null ? null : (String) row_[3]);
                    th.setEspecieComun(row_[4] == null ? null : (String) row_[4]);
                    th.setEspecieCientifico(row_[5] == null ? null : (String) row_[5]);
                    th.setCodificacion(row_[6] == null ?null: (String) row_[6]);
                    th.setEspecieCodigo(row_[7] == null ?null: (String) row_[7]);
                    th.setProductoCodigo(row_[8] == null ? null : (String) row_[8]);
                    th.setLoteNumero(row_[9] == null ? null : (String) row_[9]);
                    th.setUnidadMedida(row_[10] == null ? null : (String) row_[10]);
                    th.setTotal(row_[11] == null ? null : (BigDecimal) row_[11]);
                    th.setObservacion(row_[12] == null ? null : (String) row_[12]);

                    result.add(th);
                }
            }
            return  result;

        } catch (Exception e) {
            log.error("public class LibroCTPRepositoryImpl extends JdbcDaoSupport implements LibroCTPRepository {\n - consultarLibroCTPFormatoSalida"+"Ocurrió un error :" + e);
            throw e;
        }
    }

}

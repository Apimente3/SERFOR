package pe.gob.serfor.mcsniffs.repository.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.geotools.geometry.jts.JTSFactoryFinder;
import org.hibernate.procedure.ProcedureOutputs;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKBReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.InformacionTH.InformacionTHDto;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteDTO;
import pe.gob.serfor.mcsniffs.repository.MonitoreoRepository;
import pe.gob.serfor.mcsniffs.repository.TituloHabilitanteRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Time;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.sql.Timestamp;

@Repository
public class TituloHabilitanteRepositoryImpl extends JdbcDaoSupport implements TituloHabilitanteRepository {

    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    private static final Logger log = LogManager.getLogger(TituloHabilitanteRepositoryImpl.class);

    @PersistenceContext
    private EntityManager entityManager;
    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

    @Override
    public ResultClassEntity listarInformacionTH(InformacionTHDto param) throws Exception {

        try {
            ResultClassEntity result = new ResultClassEntity();

            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("Sincronizacion.pa_informacionTH_Listar");
            processStored.registerStoredProcedureParameter("idContrato", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioTitularTH", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("tituloHabilitante", String.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idContrato", param.getIdContrato());
            processStored.setParameter("idUsuarioTitularTH", param.getIdUsuarioTitularTH());
            processStored.setParameter("tituloHabilitante", param.getTituloHabilitante());


            processStored.execute();
            List<InformacionTHDto> lsInfo = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1){
                InformacionTHDto temp = null;
                for (Object[] row_: spResult){
                    temp = new InformacionTHDto();
                    temp.setIdContrato(row_[0]==null?null:(Integer) row_[0]);
                    temp.setTituloHabilitante(row_[1]==null?null:(String) row_[1]);
                    temp.setIdUsuarioTitularTH(row_[2]==null?null:(Integer) row_[2]);
                    temp.setNombreTitular(row_[3]==null?null:(String) row_[3]);
                    temp.setDireccion(row_[4]==null?null:(String) row_[4]);
                    temp.setUbigeo(row_[5]==null?null:(String) row_[5]);
                    temp.setNroPlan(row_[6]==null?null:(Integer) row_[6]);
                    temp.setNroResolucion(row_[7]==null?null:(String) row_[7]);
                    temp.setParcelas(row_[8]==null?null:(String) row_[8]);
                    temp.setFechaIniPlan(row_[9]==null?null:(Date) row_[9]);
                    temp.setFechaFinPlan(row_[10]==null?null:(Date) row_[10]);
                    temp.setDepartamento(row_[11]==null?null:(String) row_[11]);
                    temp.setProvincia(row_[12]==null?null:(String) row_[12]);
                    temp.setDistrito(row_[13]==null?null:(String) row_[13]);
                    temp.setRuc(row_[14]==null?null:(String) row_[14]);
                    temp.setTipoPlan(row_[15]==null?null:(String) row_[15]);
                    temp.setNroRegistroLO(row_[16]==null?null:(String) row_[16]);
                    temp.setCodigoRegente(row_[17]==null?null:(String) row_[17]);
                    temp.setNombreRegente(row_[18]==null?null:(String) row_[18]);
                    temp.setNroRegistroLO(row_[19]==null?null:(String) row_[19]);
                    temp.setRepresentanteLegal(row_[20]==null?null:(String) row_[20]);
                    temp.setTitular(row_[21]==null?null:(String) row_[21]);
                    temp.setDocumentoTitular(row_[22]==null?null:(String) row_[22]);
                    temp.setDocumentoRepresentanteLegal(row_[23]==null?null:(String) row_[23]);
                    temp.setDireccionTitular(row_[24]==null?null:(String) row_[24]);
                    temp.setTelefonoTitular(row_[25]==null?null:(String) row_[25]);
                    temp.setCorreoTitular(row_[26]==null?null:(String) row_[26]);
                    temp.setDocumentoGestionForestal(row_[27]==null?null:(String) row_[27]);
                    temp.setCodigoResolucion(row_[28]==null?null:(String) row_[28]);
                    temp.setIdTipoPlan(row_[29]==null?null:(Integer) row_[29]);
                    temp.setNombreTipoPlan(row_[30]==null?null:(String) row_[30]);
                    temp.setCodigoTipoPlan(row_[31]==null?null:(String) row_[31]);
                    lsInfo.add(temp);
                }
            }
            result.setData(lsInfo);
            result.setSuccess(true);
            result.setMessage("Se lista la información TH correctamente.");
            return result;

        } catch (Exception e) {
            log.error("TituloHabilitanteRepositoryImpl - listarInformacionTH"+"Ocurrió un error :" + e.getMessage());
            throw e;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public ResultClassEntity buscarPorFiltrosAutoridad(Integer idDependenciaAutoridad, String modalidad, String tituloHabilitante, String tipoDocumento, String numeroDocumento, String titular, String estado,String ubigeos) {
        ResultClassEntity result = new ResultClassEntity();
        List<TituloHabilitanteEntity> list = new ArrayList<>();
        StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("TituloHabilitante.pa_TituloHabilitante_Listar ");
        processStored.registerStoredProcedureParameter("idAutoridadForestalDependencia", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("modalidad", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("tituloHabilitante", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("tipoDocumento", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("numeroDocumento", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("titular", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("estado", String.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("ubigeos", String.class, ParameterMode.IN);

        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idAutoridadForestalDependencia", idDependenciaAutoridad);
        processStored.setParameter("modalidad", modalidad);
        processStored.setParameter("tituloHabilitante", tituloHabilitante);
        processStored.setParameter("tipoDocumento", tipoDocumento);
        processStored.setParameter("numeroDocumento", numeroDocumento);
        processStored.setParameter("titular", titular);
        processStored.setParameter("estado", estado);
        processStored.setParameter("ubigeos", ubigeos);
        
        try {
            // Execute query
            processStored.execute();
            list = processStored.getResultList();

            List<TituloHabilitanteDTO> lsTituloHabilitante = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1){
                TituloHabilitanteDTO th = null;
                for (Object[] row_: spResult){
                    th = new TituloHabilitanteDTO();
                    th.setIdTitulohabilitante(row_[0]==null?null:(Integer) row_[0]);
                    th.setTitulohabilitante(row_[1]==null?null:(String) row_[1]);
                    th.setDescripcion(row_[2]==null?null:(String) row_[2]);
                    th.setPartidaregistral(row_[3]==null?null:(String) row_[3]);
                    th.setFechaInicio(row_[4]==null?null:(Timestamp) row_[4]);
                    th.setFechaFin(row_[5]==null?null:(Timestamp) row_[5]);
                    th.setCodigoTipoth(row_[6]==null?null:(String) row_[6]);
                    th.setCodigoEstadoth(row_[7]==null?null:(String) row_[7]);
                    th.setCodigoSituacion(row_[8]==null?null:(String) row_[8]);
                    th.setCodigoProcedencia(row_[9]==null?null:(String) row_[9]);
                    th.setCodigoModalidad(row_[10]==null?null:(String) row_[10]);
                    th.setNumeroExpediente(row_[11]==null?null:(String) row_[11]);
                    th.setFechaPresentacion(row_[12]==null?null: (Timestamp) row_[12]);
                    th.setSuperficietotal(row_[13]==null?null:(BigDecimal) row_[13]);
                    th.setCodigoUnidadmedida(row_[14]==null?null:(String) row_[14]);
                    th.setUaAsociada(row_[15]==null?null:(String) row_[15]);
                    th.setIdUnidadofertada(row_[16]==null?null:(Integer) row_[16]);
                    th.setCodigoUbigeo(row_[17]==null?null:(String) row_[17]);
                    th.setRemitido(row_[18]==null?null:(Integer) row_[18]);
                    th.setTipodocumentogestion(row_[19]==null?null:(String) row_[19]);
                    th.setFechaFirmacontrato(row_[20]==null?null:(Timestamp) row_[20]);
                    th.setNumeroResolucion(row_[21]==null?null:(String) row_[21]);
                    th.setFechaResolucion(row_[22]==null?null:(Timestamp) row_[22]);
                    th.setIdAutoridadForestal(row_[23]==null?null:(Integer) row_[23]);
                    th.setIdAutoridadForestalDependencia(row_[24]==null?null:(Integer) row_[24]);
                    th.setEstado(row_[25]==null?null:(String) row_[25]);
                    th.setDeTitular(row_[26]==null?null:(String) row_[26]);
                    th.setDeTipoDocumento(row_[27]==null?null:(String) row_[27]);
                    th.setDeModalidad(row_[28]==null?null:(String) row_[28]);
                    th.setDeEstadoth(row_[29]==null?null:(String) row_[29]);
                    th.setNumeroDocumento(row_[30]==null?null:(String) row_[30]);
                    th.setCoTipoDocumento(row_[31]==null?null:(String) row_[31]);
                    lsTituloHabilitante.add(th);
                }
            }
            result.setData(lsTituloHabilitante);
            result.setSuccess(true);
            result.setMessage("Se lista la información TH correctamente.");
            return result;

        } finally {
            try {
                processStored.unwrap(ProcedureOutputs.class).release();
            } catch (Exception e) {
            }
        }

    }

    @Override
    public ResultClassEntity obtenerPorId(Integer id) {
        ResultClassEntity result = new ResultClassEntity();
        List<TituloHabilitanteEntity> list = new ArrayList<>();
        StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("TituloHabilitante.pa_TituloHabilitante_ConsultarById");
        processStored.registerStoredProcedureParameter("idTituloHabilitante", Integer.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idTituloHabilitante", id);
        try {
            // Execute query
            processStored.execute();
            list = processStored.getResultList();

            TituloHabilitanteDTO tituloHabilitante = new TituloHabilitanteDTO();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() == 1){
                TituloHabilitanteDTO th = null;
                for (Object[] row_: spResult){
                    th = new TituloHabilitanteDTO();
                    th.setIdTitulohabilitante(row_[0]==null?null:(Integer) row_[0]);
                    th.setTitulohabilitante(row_[1]==null?null:(String) row_[1]);
                    th.setDescripcion(row_[2]==null?null:(String) row_[2]);
                    th.setPartidaregistral(row_[3]==null?null:(String) row_[3]);
                    th.setFechaInicio(row_[4]==null?null:(Timestamp) row_[4]);
                    th.setFechaFin(row_[5]==null?null:(Timestamp) row_[5]);
                    th.setCodigoTipoth(row_[6]==null?null:(String) row_[6]);
                    th.setCodigoEstadoth(row_[7]==null?null:(String) row_[7]);
                    th.setCodigoSituacion(row_[8]==null?null:(String) row_[8]);
                    th.setCodigoProcedencia(row_[9]==null?null:(String) row_[9]);
                    th.setCodigoModalidad(row_[10]==null?null:(String) row_[10]);
                    th.setNumeroExpediente(row_[11]==null?null:(String) row_[11]);
                    th.setFechaPresentacion(row_[12]==null?null: (Timestamp) row_[12]);
                    th.setSuperficietotal(row_[13]==null?null:(BigDecimal) row_[13]);
                    th.setCodigoUnidadmedida(row_[14]==null?null:(String) row_[14]);
                    th.setUaAsociada(row_[15]==null?null:(String) row_[15]);
                    th.setIdUnidadofertada(row_[16]==null?null:(Integer) row_[16]);
                    th.setCodigoUbigeo(row_[17]==null?null:(String) row_[17]);
                    th.setRemitido(row_[18]==null?null:(Integer) row_[18]);
                    th.setTipodocumentogestion(row_[19]==null?null:(String) row_[19]);
                    th.setFechaFirmacontrato(row_[20]==null?null:(Timestamp) row_[20]);
                    th.setNumeroResolucion(row_[21]==null?null:(String) row_[21]);
                    th.setFechaResolucion(row_[22]==null?null:(Timestamp) row_[22]);
                    th.setIdAutoridadForestal(row_[23]==null?null:(Integer) row_[23]);
                    th.setIdAutoridadForestalDependencia(row_[24]==null?null:(Integer) row_[24]);
                    th.setEstado(row_[25]==null?null:(String) row_[25]);
                    th.setDeModalidad(row_[26]==null?null:(String) row_[26]);
                    

                    tituloHabilitante = th;
                    
                }
            }
            result.setData(tituloHabilitante);
            result.setSuccess(true);
            result.setMessage("Se lista la información TH correctamente.");
            return result;

        } finally {
            try {
                processStored.unwrap(ProcedureOutputs.class).release();
            } catch (Exception e) {
            }
        }
    }

    @Override
    public ResultClassEntity insertar(TituloHabilitanteDTO th) {
        ResultClassEntity result = new ResultClassEntity();
        //TituloHabilitanteEntity th = new TituloHabilitanteEntity();
        try {
            StoredProcedureQuery sp = entityManager.createStoredProcedureQuery("TituloHabilitante.pa_TituloHabilitante_Registrar");
            sp.registerStoredProcedureParameter("TX_TITULOHABILITANTE", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_DESCRIPCION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_PARTIDAREGISTRAL", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("FE_FECHA_INICIO", Timestamp.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("FE_FECHA_FIN", Timestamp.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_TIPOTH", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_ESTADOTH", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_SITUACION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_PROCEDENCIA", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_MODALIDAD", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_NUMERO_EXPEDIENTE", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("FE_FECHA_PRESENTACION", Timestamp.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_SUPERFICIETOTAL", BigDecimal.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_UNIDADMEDIDA", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_UA_ASOCIADA", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_UNIDADOFERTADA", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_UBIGEO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_REMITIDO", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_TIPODOCUMENTOGESTION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("FE_FECHA_FIRMACONTRATO", Timestamp.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_NUMERO_RESOLUCION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("FE_FECHA_RESOLUCION", Timestamp.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_AUTORIDAD_FORESTAL", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_AUTORIDAD_FORESTAL_DEPENDENCIA", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_USUARIO_REGISTRO", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("idTituloHabilitante", Integer.class, ParameterMode.INOUT);
            sp.registerStoredProcedureParameter("departamento", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("provincia", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("distrito", String.class, ParameterMode.IN);
            SpUtil.enableNullParams(sp);
            sp.setParameter("TX_TITULOHABILITANTE", th.getTitulohabilitante());
            sp.setParameter("TX_DESCRIPCION", th.getDescripcion());
            sp.setParameter("TX_PARTIDAREGISTRAL", th.getPartidaregistral());
            sp.setParameter("FE_FECHA_INICIO", th.getFechaInicio());
            sp.setParameter("FE_FECHA_FIN", th.getFechaFin());
            sp.setParameter("TX_CODIGO_TIPOTH", th.getCodigoTipoth());
            sp.setParameter("TX_CODIGO_ESTADOTH", th.getCodigoEstadoth());
            sp.setParameter("TX_CODIGO_SITUACION", th.getCodigoSituacion());
            sp.setParameter("TX_CODIGO_PROCEDENCIA", th.getCodigoProcedencia());
            sp.setParameter("TX_CODIGO_MODALIDAD", th.getCodigoModalidad());
            sp.setParameter("TX_NUMERO_EXPEDIENTE", th.getNumeroExpediente());
            sp.setParameter("FE_FECHA_PRESENTACION", th.getFechaPresentacion());
            sp.setParameter("NU_SUPERFICIETOTAL", th.getSuperficietotal());
            sp.setParameter("TX_CODIGO_UNIDADMEDIDA", th.getCodigoUnidadmedida());
            sp.setParameter("TX_UA_ASOCIADA", th.getUaAsociada());
            sp.setParameter("NU_ID_UNIDADOFERTADA", th.getIdUnidadofertada());
            sp.setParameter("TX_CODIGO_UBIGEO", th.getCodigoUbigeo());
            sp.setParameter("NU_REMITIDO", th.getRemitido());
            sp.setParameter("TX_TIPODOCUMENTOGESTION", th.getTipodocumentogestion());
            sp.setParameter("FE_FECHA_FIRMACONTRATO", th.getFechaFirmacontrato());
            sp.setParameter("TX_NUMERO_RESOLUCION", th.getNumeroResolucion());
            sp.setParameter("FE_FECHA_RESOLUCION", th.getFechaResolucion());
            sp.setParameter("NU_ID_AUTORIDAD_FORESTAL", th.getIdAutoridadForestal());
            sp.setParameter("NU_ID_AUTORIDAD_FORESTAL_DEPENDENCIA", th.getIdAutoridadForestalDependencia());
            sp.setParameter("NU_ID_USUARIO_REGISTRO", th.getIdUsuarioRegistro());
            sp.setParameter("departamento", th.getDepartamento());
            sp.setParameter("provincia", th.getProvincia());
            sp.setParameter("distrito", th.getDistrito());

            sp.execute();
            Integer idTituloHabilitante = (Integer) sp.getOutputParameterValue("idTituloHabilitante");
            th.setIdTitulohabilitante(idTituloHabilitante);
            result.setCodigo(idTituloHabilitante);
            result.setSuccess(true);
            result.setData(th);
            result.setMessage("Se registró el titulo habilitante correctamente.");
            return result;
        } catch (Exception e) {
            log.error("TituloHabilitanteRepositoryImpl - registrarTituloHabilitante"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage(e.getMessage());
            return result;
        }
    }

    @Override
    public ResultClassEntity actualizar(TituloHabilitanteDTO th) {
        ResultClassEntity result = new ResultClassEntity();
        //TituloHabilitanteEntity th = new TituloHabilitanteEntity();
        try {
            StoredProcedureQuery sp = entityManager.createStoredProcedureQuery("TituloHabilitante.pa_TituloHabilitante_Actualizar");
            sp.registerStoredProcedureParameter("NU_ID_TITULOHABILITANTE", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_TITULOHABILITANTE", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_DESCRIPCION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_PARTIDAREGISTRAL", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("FE_FECHA_INICIO", Timestamp.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("FE_FECHA_FIN", Timestamp.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_TIPOTH", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_ESTADOTH", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_SITUACION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_PROCEDENCIA", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_MODALIDAD", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_NUMERO_EXPEDIENTE", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("FE_FECHA_PRESENTACION", Timestamp.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_SUPERFICIETOTAL", BigDecimal.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_UNIDADMEDIDA", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_UA_ASOCIADA", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_UNIDADOFERTADA", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_UBIGEO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_REMITIDO", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_TIPODOCUMENTOGESTION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("FE_FECHA_FIRMACONTRATO", Timestamp.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_NUMERO_RESOLUCION", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("FE_FECHA_RESOLUCION", Timestamp.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_AUTORIDAD_FORESTAL", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_AUTORIDAD_FORESTAL_DEPENDENCIA", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_ESTADO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_USUARIO_MODIFICACION", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("departamento", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("provincia", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("distrito", String.class, ParameterMode.IN);

            SpUtil.enableNullParams(sp);
            sp.setParameter("NU_ID_TITULOHABILITANTE", th.getIdTitulohabilitante());
            sp.setParameter("TX_TITULOHABILITANTE", th.getTitulohabilitante());
            sp.setParameter("TX_DESCRIPCION", th.getDescripcion());
            sp.setParameter("TX_PARTIDAREGISTRAL", th.getPartidaregistral());
            sp.setParameter("FE_FECHA_INICIO", th.getFechaInicio());
            sp.setParameter("FE_FECHA_FIN", th.getFechaFin());
            sp.setParameter("TX_CODIGO_TIPOTH", th.getCodigoTipoth());
            sp.setParameter("TX_CODIGO_ESTADOTH", th.getCodigoEstadoth());
            sp.setParameter("TX_CODIGO_SITUACION", th.getCodigoSituacion());
            sp.setParameter("TX_CODIGO_PROCEDENCIA", th.getCodigoProcedencia());
            sp.setParameter("TX_CODIGO_MODALIDAD", th.getCodigoModalidad());
            sp.setParameter("TX_NUMERO_EXPEDIENTE", th.getNumeroExpediente());
            sp.setParameter("FE_FECHA_PRESENTACION", th.getFechaPresentacion());
            sp.setParameter("NU_SUPERFICIETOTAL", th.getSuperficietotal());
            sp.setParameter("TX_CODIGO_UNIDADMEDIDA", th.getCodigoUnidadmedida());
            sp.setParameter("TX_UA_ASOCIADA", th.getUaAsociada());
            sp.setParameter("NU_ID_UNIDADOFERTADA", th.getIdUnidadofertada());
            sp.setParameter("TX_CODIGO_UBIGEO", th.getCodigoUbigeo());
            sp.setParameter("NU_REMITIDO", th.getRemitido());
            sp.setParameter("TX_TIPODOCUMENTOGESTION", th.getTipodocumentogestion());
            sp.setParameter("FE_FECHA_FIRMACONTRATO", th.getFechaFirmacontrato());
            sp.setParameter("TX_NUMERO_RESOLUCION", th.getNumeroResolucion());
            sp.setParameter("FE_FECHA_RESOLUCION", th.getFechaResolucion());
            sp.setParameter("NU_ID_AUTORIDAD_FORESTAL", th.getIdAutoridadForestal());
            sp.setParameter("NU_ID_AUTORIDAD_FORESTAL_DEPENDENCIA", th.getIdAutoridadForestalDependencia());
            sp.setParameter("TX_ESTADO", th.getEstado());
            sp.setParameter("NU_ID_USUARIO_MODIFICACION", th.getIdUsuarioModificacion());
            sp.setParameter("departamento", th.getDepartamento());
            sp.setParameter("provincia", th.getProvincia());
            sp.setParameter("distrito", th.getDistrito());

            sp.execute();
            result.setSuccess(true);
            result.setData(th);
            result.setMessage("Se actualizó la evaluación de la solicitud de plantación forestal correctamente.");
            return result;
        } catch (Exception e) {
            log.error("TituloHabilitanteRepositoryImpl - registrarTituloHabilitante"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage(e.getMessage());
            return result;
        }
    }

    @Override
    public ResultClassEntity validarVigenciaTH(Integer id) {
        List<TituloHabilitanteDTO> list = new ArrayList<>();
        ResultClassEntity result = new ResultClassEntity();
        StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("TituloHabilitante.pa_TituloHabilitante_ValidarVigencia");
        try {
            processStored.registerStoredProcedureParameter("IdTituloHabilitante", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("IdTituloHabilitante", id);
            processStored.execute();

            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() > 0){
                TituloHabilitanteDTO th = null;
                for (Object[] row_: spResult){
                    th = new TituloHabilitanteDTO();
                    th.setIdTitulohabilitante(row_[0]==null?null:(Integer) row_[0]);
                    th.setTitulohabilitante(row_[1]==null?null:(String) row_[1]);
                    th.setFechaInicio(row_[2]==null?null:(Timestamp) row_[2]);
                    th.setFechaFin(row_[3]==null?null:(Timestamp) row_[3]);
                    list.add(th);
                }
            }
            result.setData(list);
            result.setSuccess(true);
            result.setMessage("Resultado de la vigencia.");
            return result;

        } finally {
            try {
                processStored.unwrap(ProcedureOutputs.class).release();
            } catch (Exception e) {
            }
        }
    }
}

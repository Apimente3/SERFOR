package pe.gob.serfor.mcsniffs.repository.impl;

import org.apache.logging.log4j.LogManager;
import org.hibernate.procedure.ProcedureOutputs;
import org.springframework.stereotype.Repository;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteArchivoDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitantePersonaDTO;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.TituloHabilitanteEntity;
import pe.gob.serfor.mcsniffs.repository.TituloHabilitanteArchivoRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Repository
public class TituloHabilitanteArchivoRepositoryImpl implements TituloHabilitanteArchivoRepository {

    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(TituloHabilitanteArchivoRepositoryImpl.class);
    @PersistenceContext
    private EntityManager em;
    @Override
    public ResultClassEntity listarPorTHID(Integer idth) {
        ResultClassEntity result = new ResultClassEntity();
        StoredProcedureQuery processStored = em.createStoredProcedureQuery("TituloHabilitante.pa_TituloHabilitanteArchivo_ListarByTHID ");
        processStored.registerStoredProcedureParameter("idTituloHabilitante", Integer.class, ParameterMode.IN);
        processStored.registerStoredProcedureParameter("estado", String.class, ParameterMode.IN);
        SpUtil.enableNullParams(processStored);
        processStored.setParameter("idTituloHabilitante", idth);
        processStored.setParameter("estado", "A");
        try {
            // Execute query
            processStored.execute();

            List<TituloHabilitanteArchivoDTO> lsTituloHabilitanteArchivos = new ArrayList<>();
            List<Object[]> spResult = processStored.getResultList();
            if (spResult.size() >= 1){
                TituloHabilitanteArchivoDTO th = null;
                for (Object[] row_: spResult){
                    th = new TituloHabilitanteArchivoDTO();
                    th.setIdTitulohabilitanteArchivo(row_[0]==null?null:(Integer) row_[0]);
                    th.setIdTitulohabilitante(row_[1]==null?null:(Integer) row_[1]);
                    th.setIdArchivo(row_[2]==null?null:(Integer) row_[2]);
                    th.setCodigoTipoarchivo(row_[3]==null?null:(String) row_[3]);
                    th.setCodigoTipodocumento(row_[4]==null?null:(String) row_[4]);
                    th.setNumeroDocumento(row_[5]==null?null:(String) row_[5]);
                    th.setFechaDocumento(row_[6]==null?null:(Timestamp) row_[6]);
                    th.setAsunto(row_[7]==null?null:(String) row_[7]);
                    th.setEstado(row_[8]==null?null:(String) row_[8]);
                    th.setDeTipodocumento(row_[9]==null?null:(String) row_[9]);
                    lsTituloHabilitanteArchivos.add(th);
                }
            }
            result.setData(lsTituloHabilitanteArchivos);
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
    public ResultClassEntity insertar(TituloHabilitanteArchivoDTO tha) {
        ResultClassEntity result = new ResultClassEntity();
        //TituloHabilitanteEntity th = new TituloHabilitanteEntity();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("TituloHabilitante.pa_TituloHabilitanteArchivo_Registrar");
            sp.registerStoredProcedureParameter("NU_ID_TITULOHABILITANTE", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_ARCHIVO", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_TIPOARCHIVO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_TIPODOCUMENTO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_NUMERO_DOCUMENTO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("FE_FECHA_DOCUMENTO", Timestamp.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_ASUNTO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_ESTADO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_USUARIO_REGISTRO", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("idTitulohabilitanteArchivo", Integer.class, ParameterMode.INOUT);
            SpUtil.enableNullParams(sp);
            sp.setParameter("NU_ID_TITULOHABILITANTE", tha.getIdTitulohabilitante());
            sp.setParameter("NU_ID_ARCHIVO", tha.getIdArchivo());
            sp.setParameter("TX_CODIGO_TIPOARCHIVO", tha.getCodigoTipoarchivo());
            sp.setParameter("TX_CODIGO_TIPODOCUMENTO", tha.getCodigoTipodocumento());
            sp.setParameter("TX_NUMERO_DOCUMENTO", tha.getNumeroDocumento());
            sp.setParameter("FE_FECHA_DOCUMENTO", tha.getFechaDocumento());
            sp.setParameter("TX_ASUNTO", tha.getAsunto());
            sp.setParameter("TX_ESTADO", tha.getEstado());
            sp.setParameter("NU_ID_USUARIO_REGISTRO", tha.getIdUsuarioRegistro());

            sp.execute();
            Integer idTitulohabilitanteArchivo = (Integer) sp.getOutputParameterValue("idTitulohabilitanteArchivo");
            tha.setIdTitulohabilitanteArchivo(idTitulohabilitanteArchivo);
            result.setCodigo(idTitulohabilitanteArchivo);
            result.setSuccess(true);
            result.setData(tha);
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
    public ResultClassEntity actualizar(TituloHabilitanteArchivoDTO tha) {
        ResultClassEntity result = new ResultClassEntity();
        //TituloHabilitanteEntity th = new TituloHabilitanteEntity();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("TituloHabilitante.pa_TituloHabilitanteArchivo_Actualizar");
            sp.registerStoredProcedureParameter("NU_ID_TITULOHABILITANTE_ARCHIVO", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_TITULOHABILITANTE", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_ARCHIVO", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_TIPOARCHIVO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_CODIGO_TIPODOCUMENTO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_NUMERO_DOCUMENTO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("FE_FECHA_DOCUMENTO", Timestamp.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_ASUNTO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("TX_ESTADO", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("NU_ID_USUARIO_MODIFICACION", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(sp);
            sp.setParameter("NU_ID_TITULOHABILITANTE_ARCHIVO", tha.getIdTitulohabilitanteArchivo());
            sp.setParameter("NU_ID_TITULOHABILITANTE", tha.getIdTitulohabilitante());
            sp.setParameter("NU_ID_ARCHIVO", tha.getIdArchivo());
            sp.setParameter("TX_CODIGO_TIPOARCHIVO", tha.getCodigoTipoarchivo());
            sp.setParameter("TX_CODIGO_TIPODOCUMENTO", tha.getCodigoTipodocumento());
            sp.setParameter("TX_NUMERO_DOCUMENTO", tha.getNumeroDocumento());
            sp.setParameter("FE_FECHA_DOCUMENTO", tha.getFechaDocumento());
            sp.setParameter("TX_ASUNTO", tha.getAsunto());
            sp.setParameter("TX_ESTADO", tha.getEstado());
            sp.setParameter("NU_ID_USUARIO_MODIFICACION", tha.getIdUsuarioModificacion());

            sp.execute();
            result.setSuccess(true);
            result.setData(tha);
            result.setMessage("Se actualizó la evaluación de la solicitud de plantación forestal correctamente.");
            return result;
        } catch (Exception e) {
            log.error("TituloHabilitanteRepositoryImpl - registrarTituloHabilitante"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage(e.getMessage());
            return result;
        }
    }
}

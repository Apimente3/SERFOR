package pe.gob.serfor.mcsniffs.repository.impl;

import org.apache.commons.io.FilenameUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.query.procedure.internal.ProcedureParameterImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.EvaluacionResultadoAprovechamientoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.EvaluacionResultadoDetalleAprovechamientoDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.EvaluacionResultadoDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ProteccionBosqueDetalleDto;
import pe.gob.serfor.mcsniffs.entity.PlanificacionBosque.PGMF.PotencialProdRecursoForestal.PotencialProduccionForestalDto;
import pe.gob.serfor.mcsniffs.entity.PlanificacionBosque.PGMF.PotencialProdRecursoForestal.PotencialProduccionForestalEntity;
import pe.gob.serfor.mcsniffs.repository.EvaluacionResultadoRepository;
import pe.gob.serfor.mcsniffs.repository.PotencialProduccionForestalRepository;
import pe.gob.serfor.mcsniffs.repository.util.FileServerConexion;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

import javax.annotation.PostConstruct;
import javax.persistence.*;
import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Repository
public class EvaluacionResultadoRepositoryImpl extends JdbcDaoSupport implements EvaluacionResultadoRepository {
	@Autowired
	@Qualifier("dataSourceBDMCSNIFFS")
	DataSource dataSource;
	private static final Logger log = LogManager.getLogger(EvaluacionResultadoRepositoryImpl.class);
	@Value("${smb.file.server.path}")
	private String fileServerPath;

	private static final String SEPARADOR_ARCHIVO = ".";

	@Autowired
	private FileServerConexion fileServerConexion;

	@PersistenceContext
	private EntityManager entityManager;

	@PostConstruct
	private void initialize() {
		setDataSource(dataSource);
	}

	@Override
	public List<EvaluacionResultadoDetalleDto> ListarEvaluacionResultado(Integer idPlanManejo, String codResultado,
			String subCodResultado) throws Exception {
		List<EvaluacionResultadoDetalleDto> lista = new ArrayList<EvaluacionResultadoDetalleDto>();
		try {
			StoredProcedureQuery processStored = entityManager
					.createStoredProcedureQuery("planmanejo.pa_EvaluacionResultadoDetalle_Listar");
			processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("codResultado", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("subCodResultado", String.class, ParameterMode.IN);

			processStored.setParameter("idPlanManejo", idPlanManejo);
			processStored.setParameter("codResultado", codResultado);
			processStored.setParameter("subCodResultado", subCodResultado);
			processStored.execute();

			List<Object[]> spResult = processStored.getResultList();
			if (spResult != null) {

				if (spResult.size() >= 1) {
					for (Object[] row : spResult) {

						EvaluacionResultadoDetalleDto temp = new EvaluacionResultadoDetalleDto();
						temp.setIdEvalResultado((Integer) row[0]);
						temp.setIdPlanManejo((Integer) row[1]);
						temp.setCodResultado((String) row[2]);
						temp.setSubCodResultado((String) row[3]);
						temp.setDescripcionCab((String) row[4]);
						temp.setCodInforme((String) row[5]);
						// DETALLE
						temp.setIdEvalResultadoDet((Integer) row[6]);
						temp.setCodResultadoDet((String) row[7]);
						temp.setTipoArchivo((String) row[8]);
						temp.setTipoDocumento((String) row[9]);
						temp.setNuDocumento((String) row[10]);
						temp.setNombreFirmante((String) row[11]);
						temp.setPaternoFirmante((String) row[12]);
						temp.setMaternoFirmante((String) row[13]);
						temp.setCargoFirmante((String) row[14]);
						temp.setFechaNotificacion((Timestamp) row[15]);
						temp.setAsunto((String) row[16]);
						temp.setPerfil((String) row[17]);
						temp.setObservacion((String) row[18]);
						temp.setDetalle((String) row[19]);
						temp.setDescripcion((String) row[20]);
						temp.setFechaResolucion((Timestamp) row[21]);
						temp.setNuDocumentoFirmante((Integer) row[22]);
						temp.setFechaConsentimiento(row[23] != null ? (Date) row[23] : null);
						temp.setDuracion((Integer) row[24]);
						temp.setFechaInicio(row[25] != null ? (Date) row[25] : null);
						temp.setFechaFin(row[26] != null ? (Date) row[26] : null);
						temp.setIdArchivo(row[27] != null ? (Integer) row[27] : null);
						temp.setTxDocumento((String) row[28]);
						temp.setCodResultado((String) row[29]);
						lista.add(temp);
					}
				}
			}
			return lista;
		} catch (Exception e) {
			log.error("EvaluacionResultadoRepository - listarEvaluacionResultado" + "Ocurrió un error :"
					+ e.getMessage());
			throw e;
		}
	}

	@Override
	public EvaluacionResultadoEntity registrarEvaluacionResultado(EvaluacionResultadoEntity p) throws Exception {
		EvaluacionResultadoEntity obj_ = new EvaluacionResultadoEntity();
		StoredProcedureQuery sp = entityManager
				.createStoredProcedureQuery("planmanejo.pa_EvaluacionResultado_Registrar");
		sp.registerStoredProcedureParameter("idEvalResultado", Integer.class, ParameterMode.IN);
		sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
		sp.registerStoredProcedureParameter("codResultado", String.class, ParameterMode.IN);
		sp.registerStoredProcedureParameter("subCodResultado", String.class, ParameterMode.IN);
		sp.registerStoredProcedureParameter("descripcionCab", String.class, ParameterMode.IN);
		sp.registerStoredProcedureParameter("codInforme", String.class, ParameterMode.IN);
		sp.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
		sp.registerStoredProcedureParameter("fechaConsentimiento", Date.class, ParameterMode.IN);

		SpUtil.enableNullParams(sp);
		sp.setParameter("idEvalResultado", p.getIdEvalResultado());
		sp.setParameter("idPlanManejo", p.getIdPlanManejo());
		sp.setParameter("codResultado", p.getCodResultado());
		sp.setParameter("subCodResultado", p.getSubCodResultado());
		sp.setParameter("descripcionCab", p.getDescripcionCab());
		sp.setParameter("codInforme", p.getCodInforme());
		sp.setParameter("idUsuarioRegistro", p.getIdUsuarioRegistro());
		sp.setParameter("fechaConsentimiento", p.getFechaConsentimiento());

		sp.execute();
		List<Object[]> spResult_ = sp.getResultList();
		if (!spResult_.isEmpty()) {
			Object[] row_ = spResult_.get(0);

			obj_.setIdEvalResultado((Integer) row_[0]);
			obj_.setIdPlanManejo((Integer) row_[1]);
			obj_.setCodResultado((String) row_[2]);
			obj_.setSubCodResultado((String) row_[3]);
			obj_.setDescripcionCab((String) row_[4]);
			obj_.setCodInforme((String) row_[5]);
		}
		return obj_;
	}

	@Override
	public EvaluacionResultadoEntity registrarReformulacionEvaluacionResultado(EvaluacionResultadoEntity p) throws Exception {
		EvaluacionResultadoEntity obj_ = new EvaluacionResultadoEntity();
		StoredProcedureQuery sp = entityManager
				.createStoredProcedureQuery("planmanejo.pa_EvaluacionReformulacionResultado_Registrar");
		sp.registerStoredProcedureParameter("idEvalResultado", Integer.class, ParameterMode.IN);
		sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
		sp.registerStoredProcedureParameter("codResultado", String.class, ParameterMode.IN);
		sp.registerStoredProcedureParameter("subCodResultado", String.class, ParameterMode.IN);
		sp.registerStoredProcedureParameter("descripcionCab", String.class, ParameterMode.IN);
		sp.registerStoredProcedureParameter("codInforme", String.class, ParameterMode.IN);
		sp.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
		sp.registerStoredProcedureParameter("fechaConsentimiento", Date.class, ParameterMode.IN);

		SpUtil.enableNullParams(sp);
		sp.setParameter("idEvalResultado", p.getIdEvalResultado());
		sp.setParameter("idPlanManejo", p.getIdPlanManejo());
		sp.setParameter("codResultado", p.getCodResultado());
		sp.setParameter("subCodResultado", p.getSubCodResultado());
		sp.setParameter("descripcionCab", p.getDescripcionCab());
		sp.setParameter("codInforme", p.getCodInforme());
		sp.setParameter("idUsuarioRegistro", p.getIdUsuarioRegistro());
		sp.setParameter("fechaConsentimiento", p.getFechaConsentimiento());

		sp.execute();
		List<Object[]> spResult_ = sp.getResultList();
		if (!spResult_.isEmpty()) {
			Object[] row_ = spResult_.get(0);

			obj_.setIdEvalResultado((Integer) row_[0]);
			obj_.setIdPlanManejo((Integer) row_[1]);
			obj_.setCodResultado((String) row_[2]);
			obj_.setSubCodResultado((String) row_[3]);
			obj_.setDescripcionCab((String) row_[4]);
			obj_.setCodInforme((String) row_[5]);
		}
		return obj_;
	}

	
	@Override
	public EvaluacionResultadoDetalleEntity registrarEvaluacionResultadoDetalle(EvaluacionResultadoDetalleEntity param,
			Integer idEvalResultado) {
		List<Object[]> spResult = new ArrayList<>();
		EvaluacionResultadoDetalleEntity obj = null;
		try {
		StoredProcedureQuery pa = entityManager
				.createStoredProcedureQuery("planmanejo.pa_EvaluacionResultadoDetalle_Registrar");
		pa.registerStoredProcedureParameter("idEvalResultadoDet", Integer.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("idEvalResultado", Integer.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("codResultadoDet", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("tipoArchivo", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("tipoDocumento", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("nuDocumento", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("nuDocumentoFirmante", Integer.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("nombreFirmante", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("paternoFirmante", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("maternoFirmante", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("cargoFirmante", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("fechaNotificacion", Timestamp.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("fechaResolucion", Timestamp.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("asunto", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("perfil", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("observacion", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("detalle", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("duracion", Integer.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("fechaInicio", Timestamp.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("fechaFin", Timestamp.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("idArchivo", Integer.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("txDocumento", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("codResultado", String.class, ParameterMode.IN);
		SpUtil.enableNullParams(pa);
		pa.setParameter("idEvalResultadoDet", param.getIdEvalResultadoDet());
		pa.setParameter("idEvalResultado", idEvalResultado);
		pa.setParameter("codResultadoDet", param.getCodResultadoDet());
		pa.setParameter("tipoArchivo", param.getTipoArchivo());
		pa.setParameter("tipoDocumento", param.getTipoDocumento());
		pa.setParameter("nuDocumento", param.getNuDocumento());
		pa.setParameter("nuDocumentoFirmante", param.getNuDocumentoFirmante());
		pa.setParameter("nombreFirmante", param.getNombreFirmante());
		pa.setParameter("paternoFirmante", param.getPaternoFirmante());
		pa.setParameter("maternoFirmante", param.getMaternoFirmante());
		pa.setParameter("cargoFirmante", param.getCargoFirmante());
		pa.setParameter("fechaNotificacion", param.getFechaNotificacion());
		pa.setParameter("fechaResolucion", param.getFechaResolucion());
		pa.setParameter("asunto", param.getAsunto());
		pa.setParameter("perfil", param.getPerfil());
		pa.setParameter("observacion", param.getObservacion());
		pa.setParameter("detalle", param.getDetalle());
		pa.setParameter("descripcion", param.getDescripcion());
		pa.setParameter("idUsuarioRegistro", param.getIdUsuarioRegistro());
		pa.setParameter("duracion", param.getDuracion());
		pa.setParameter("fechaInicio", param.getFechaInicio());
		pa.setParameter("fechaFin", param.getFechaFin());
		pa.setParameter("idArchivo", param.getIdArchivo());
		pa.setParameter("txDocumento", param.getTxDocumento());
		pa.setParameter("codResultado", param.getCodResultado());
		pa.execute();
		spResult = pa.getResultList();
		if (!spResult.isEmpty()) {
			Object[] row = spResult.get(0);
			obj = new EvaluacionResultadoDetalleEntity();
			obj.setIdEvalResultadoDet((Integer) row[0]);
			obj.setCodResultadoDet((String) row[1]);
			obj.setTipoArchivo((String) row[2]);
			obj.setTipoDocumento((String) row[3]);
			obj.setNuDocumento((String) row[4]);
			obj.setNombreFirmante((String) row[5]);
			obj.setPaternoFirmante((String) row[6]);
			obj.setMaternoFirmante((String) row[7]);
			obj.setCargoFirmante((String) row[8]);
			obj.setFechaNotificacion((Timestamp) row[9]);
			obj.setAsunto((String) row[10]);
			obj.setPerfil((String) row[11]);
			obj.setObservacion((String) row[12]);
			obj.setDetalle((String) row[13]);
			obj.setDescripcion((String) row[14]);
			obj.setFechaResolucion((Timestamp) row[15]);
			obj.setNuDocumentoFirmante((Integer) row[16]);
			obj.setTxDocumento((String) row[17]);
		}
		return obj;
		} catch (Exception e) {
			log.error("EvaluacionResultadoRepository - registrarEvaluacionResultadoDetalle" + "Ocurrió un error :"
					+ e.getMessage());

			return obj;
		}
	}

	@Override
	public ResultClassEntity EliminarEvaluacionResultado(EvaluacionResultadoDetalleDto param) throws Exception {
		ResultClassEntity result = new ResultClassEntity();
		try {
			StoredProcedureQuery processStored = entityManager
					.createStoredProcedureQuery("[planmanejo].[pa_EvaluacionResultado_Eliminar]");
			processStored.registerStoredProcedureParameter("idEvalResultado", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("idEvalResultadoDet", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);

			processStored.setParameter("idEvalResultado", param.getIdEvalResultado());
			processStored.setParameter("idEvalResultadoDet", param.getIdEvalResultadoDet());
			processStored.setParameter("idUsuarioElimina", param.getIdUsuarioElimina());

			processStored.execute();

			result.setData(param);
			result.setSuccess(true);
			result.setMessage("Se eliminó el registro correctamente.");
			return result;
		} catch (Exception e) {
			log.error("EvaluacionResultadoRepository - eliminarEvaluacionResultado" + "Ocurrió un error :"
					+ e.getMessage());
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
			return result;
		}

	}

	@Override
	public EvaluacionResultadoAprovechamientoDto registrarEvaluacionResultadoAprov(
			EvaluacionResultadoAprovechamientoDto request) throws Exception {
		StoredProcedureQuery sp = null;
		try {
			sp = entityManager
					.createStoredProcedureQuery("PlanManejo.pa_EvaluacionResultadoAprov_Registrar");
			sp.registerStoredProcedureParameter("IdEvaluacionResultado", Integer.class, ParameterMode.INOUT);
			sp.registerStoredProcedureParameter("IdPlanManejo", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("CodigoResultado", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("IdUsuarioRegistro", Integer.class, ParameterMode.IN);

			SpUtil.enableNullParams(sp);

			sp.setParameter("IdEvaluacionResultado", request.getIdEvaluacionResultado());
			sp.setParameter("IdPlanManejo", request.getIdPlanManejo());
			sp.setParameter("CodigoResultado", request.getCodigoEvaluacion());
			sp.setParameter("IdUsuarioRegistro", request.getIdUsuario());

			sp.execute();
			Integer id = (Integer) sp.getOutputParameterValue("IdEvaluacionResultado");
            request.setIdEvaluacionResultado(id);
		} catch (Exception e) {
			throw e;
		}
		return request;
	}

	@Override
	public EvaluacionResultadoDetalleAprovechamientoDto registrarEvaluacionResultadoDetalleAprov(EvaluacionResultadoDetalleAprovechamientoDto param) {
		StoredProcedureQuery pa = null;
		try {
			pa = entityManager
				.createStoredProcedureQuery("PlanManejo.pa_EvaluacionResultadoDetalleAprov_Registrar");
		pa.registerStoredProcedureParameter("IdEvaluacionResultadoDetalle", Integer.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("IdEvaluacionResultado", Integer.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("Detalle", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("TipoDocumento", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("NumeroDocumento", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("FechaResolucion", Timestamp.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("Asunto", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("IdArchivo", Integer.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("IdArchivoEvidencia", Integer.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("Descripcion", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("Observacion", String.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("FechaInicio", Timestamp.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("FechaFin", Timestamp.class, ParameterMode.IN);
		pa.registerStoredProcedureParameter("IdUsuarioRegistro", Integer.class, ParameterMode.IN);

		
		SpUtil.enableNullParams(pa);
		pa.setParameter("IdEvaluacionResultadoDetalle", param.getIdEvaluacionResultadoDetalle());
		pa.setParameter("IdEvaluacionResultado", param.getIdEvaluacionResultado());
		pa.setParameter("Detalle", param.getDetalle());
		pa.setParameter("TipoDocumento", param.getTipoDocumento());
		pa.setParameter("NumeroDocumento", param.getNumeroDocumento());
		pa.setParameter("FechaResolucion", param.getFechaResolucion());
		pa.setParameter("Asunto", param.getAsunto());
		pa.setParameter("IdArchivo", param.getIdArchivo());
		pa.setParameter("IdArchivoEvidencia", param.getIdArchivoEvidencia());
		pa.setParameter("Descripcion", param.getDescripcion());
		pa.setParameter("Observacion", param.getObservacion());
		pa.setParameter("FechaInicio", param.getFechaInicio());
		pa.setParameter("FechaFin", param.getFechaFin());
		pa.setParameter("IdUsuarioRegistro", param.getIdUsuario());
		pa.execute();
		} catch (Exception e) {
			throw(e);
		}
		
		return param;
	}

	@Override
	public List<EvaluacionResultadoDetalleAprovechamientoDto> listarEvaluacionResultadoAprov(Integer idPlanManejo, String tipoDocumento) throws Exception {
		List<EvaluacionResultadoDetalleAprovechamientoDto> lista = new ArrayList<EvaluacionResultadoDetalleAprovechamientoDto>();
		try {
			StoredProcedureQuery processStored = entityManager
					.createStoredProcedureQuery("PlanManejo.pa_EvaluacionResultadoDetalleAprov_Listar");
			processStored.registerStoredProcedureParameter("IdPlanManejo", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("TipoDocumento", String.class, ParameterMode.IN);

			processStored.setParameter("IdPlanManejo", idPlanManejo);
			processStored.setParameter("TipoDocumento", tipoDocumento);
			processStored.execute();

			List<Object[]> spResult = processStored.getResultList();
			if (spResult != null) {

				if (spResult.size() >= 1) {
					for (Object[] row : spResult) {

						EvaluacionResultadoDetalleAprovechamientoDto temp = new EvaluacionResultadoDetalleAprovechamientoDto();
						temp.setIdEvaluacionResultado((Integer) row[0]);
						// DETALLE
						temp.setIdEvaluacionResultadoDetalle((Integer) row[1]);
						temp.setDetalle((String) row[2]);
						temp.setTipoDocumento((String) row[3]);
						temp.setNumeroDocumento((String) row[4]);
						temp.setFechaResolucion((Timestamp) row[5]);
						temp.setAsunto((String) row[6]);
						temp.setIdArchivo(row[7] != null ? (Integer) row[7] : null);
						temp.setIdArchivoEvidencia(row[8] != null ? (Integer) row[8] : null);
						temp.setDescripcion((String) row[9]);
						temp.setFechaInicio(row[10] != null ? (Date) row[10] : null);
						temp.setFechaFin(row[11] != null ? (Date) row[11] : null);
						temp.setObservacion(row[12] != null ? (String) row[12] : null);
						lista.add(temp);
					}
				}
			}
			return lista;
		} catch (Exception e) {
			log.error("EvaluacionResultadoRepository - listarEvaluacionResultadoAprov" + "Ocurrió un error :"
					+ e.getMessage());
			throw e;
		}
	}

	@Override
    public ResultClassEntity obtenerIdEvaluacionResultado(Integer idPlanManejo) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {

            StoredProcedureQuery processStored = entityManager.createStoredProcedureQuery("PlanManejo.pa_EvaluacionResultado_Obtener");
            processStored.registerStoredProcedureParameter("IdEvaluacionResultado", Integer.class, ParameterMode.OUT);
            processStored.registerStoredProcedureParameter("IdPlanManejo", Integer.class, ParameterMode.IN);

            SpUtil.enableNullParams(processStored);

            processStored.setParameter("IdPlanManejo", idPlanManejo);
            processStored.execute();
            Integer id = (Integer) processStored.getOutputParameterValue("IdEvaluacionResultado");
            result.setSuccess(true);
            result.setCodigo(id);
            return  result;

        } catch (Exception e) {
            log.error("EvaluacionResultadoRepository- obtenerIdEvaluacionResultado "+ "Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error al obtener la Evaluación del Resultado");
            return  result;
        }
    }

}

package pe.gob.serfor.mcsniffs.repository.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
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
import org.springframework.transaction.annotation.Transactional;

import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoDivAdminDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.InformacionGeneralDto;
import pe.gob.serfor.mcsniffs.repository.InformacionGeneralRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

/**
 * @autor: Harry Coa [18-07-2021]
 * @modificado:
 * @descripción: {Repositorio registrar y obtener un Ordenamiento Proteccion}
 *
 */
@Repository
public class InformacionGeneralRepositoryImpl extends JdbcDaoSupport implements InformacionGeneralRepository {

	@Autowired
	@Qualifier("dataSourceBDMCSNIFFS")
	DataSource dataSource;

	private static final Logger log = LogManager
			.getLogger(pe.gob.serfor.mcsniffs.repository.impl.InformacionGeneralRepositoryImpl.class);

	@PersistenceContext
	private EntityManager em;

	@PostConstruct
	private void initialize() {
		setDataSource(dataSource);
	}
	/*
	@Override
	public ResultClassEntity RegistrarInformacionGeneral(InformacionGeneralEntity param) throws Exception {
		ResultClassEntity result = new ResultClassEntity();
		try {
			StoredProcedureQuery processStored = em.createStoredProcedureQuery("dbo.pa_InformacionGeneral_Registrar");
			processStored.registerStoredProcedureParameter("fechaPresentacion", Date.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("duracion", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("fechaInicio", Date.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("fechaFin", Date.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("potencial", Double.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("estado", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
			processStored.setParameter("fechaPresentacion", param.getFechaElaboracion().getFechaPresentacion());
			processStored.setParameter("duracion", param.getDuracion());
			processStored.setParameter("fechaInicio", param.getFechaInicio());
			processStored.setParameter("fechaFin", param.getFechaFin());
			processStored.setParameter("potencial", param.getPotencial());
			processStored.setParameter("estado", param.getEstado());
			processStored.setParameter("idPlanManejo", param.getPlanManejo().getIdPlanManejo());
			processStored.setParameter("idUsuarioRegistro", param.getIdUsuarioRegistro());
			List<Object[]> spResult = processStored.getResultList();
			if (spResult.size() >= 1) {
				for (Object[] row : spResult) {
					param.setIdInfGeneral((Integer) row[0]);
				}
			}

			result.setData(param);
			result.setSuccess(true);
			result.setMessage("Se registró la Información General del PO Anterior.");
			return result;

		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - registrarInformacionGeneral" + "Ocurrió un error :"
					+ e.getMessage());
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
			return result;
		}
	}
	*/
	/*
	@Override
	public ResultClassEntity ActualizarInformacionGeneral(InformacionGeneralEntity param) throws Exception {
		ResultClassEntity result = new ResultClassEntity();
		try {
			StoredProcedureQuery processStored = em
					.createStoredProcedureQuery("dbo.pa_InformacionGeneralPGMF_Registrar");
			processStored.registerStoredProcedureParameter("idInfGeneral", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("idPersona", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("fechaPresentacionPGMF", Date.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("duracion", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("areaConcesion", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("fechaInicio", Date.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("fechaFin", Date.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("areaBosqueHa", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("areaProteccion", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("potencialMaderable", Double.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("volumenCort", Double.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
			processStored.setParameter("idInfGeneral", param.getIdInfGeneral());
			processStored.setParameter("idPersona", param.getPersona().getIdPersona());
			processStored.setParameter("idPlanManejo", param.getPlanManejo().getIdPlanManejo());
			processStored.setParameter("fechaPresentacionPGMF", param.getFechaPresentacion());
			processStored.setParameter("duracion", param.getDuracion());
			processStored.setParameter("areaConcesion", param.getAreaTotal());
			processStored.setParameter("fechaInicio", param.getFechaInicio());
			processStored.setParameter("fechaFin", param.getFechaFin());
			processStored.setParameter("areaBosqueHa", param.getAreaBosque());
			processStored.setParameter("areaProteccion", param.getAreaProteccion());
			processStored.setParameter("potencialMaderable", param.getPotencial());
			processStored.setParameter("volumenCort", param.getVolumen());
			processStored.setParameter("idUsuarioRegistro", param.getIdUsuarioRegistro());
			result.setData(param);
			result.setSuccess(true);
			result.setMessage("Se registró la Información General.");
			return result;

		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - actualizarInformacionGeneral" + "Ocurrió un error :"
					+ e.getMessage());
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
			return result;
		}
	}
	*/
	/*
	@Override
	public ResultClassEntity EliminarInformacionGeneral(InformacionGeneralEntity informacionGeneralEntity)
			throws Exception {
		return null;
	}
	*/
	/*
	@Override
	public ResultClassEntity<InformacionGeneralDto> obtener(Integer idPlanManejo) throws Exception {
		ResultClassEntity<InformacionGeneralDto> result = new ResultClassEntity<>();
		try {

			StoredProcedureQuery sp = em.createStoredProcedureQuery("PlanManejo.pa_InformacionGeneral_Obtener_PGMF");
			sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
			sp.setParameter("idPlanManejo", idPlanManejo);
			sp.execute();

			InformacionGeneralDto data = setResultDataObtener((Object[]) sp.getSingleResult());
			data.setIdPlanManejo(idPlanManejo);
			data.setArchivos(listarArchivos(idPlanManejo));

			result.setData(data);
			result.setSuccess(true);
			return result;

		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - obtener" + "Ocurrió un error :" + e.getMessage());
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
			return result;
		}

	}*/
	/*
	private InformacionGeneralDto setResultDataObtener(Object[] row) throws Exception {
		InformacionGeneralDto data = new InformacionGeneralDto();

		data.setIdContrato((Integer) row[0]);
		data.setTipoPersonaTitularTH((String) row[1]);
		data.setTipoPersonaTitularTHDesc((String) row[2]);
		data.setTipoDocumentoTitularTH((String) row[3]);
		data.setTipoDocumentoTitularTHDesc((String) row[4]);
		data.setNumeroDocumentoTitularTH((String) row[5]);
		data.setNombreTitularTH((String) row[6]);
		data.setApellidoPaternoTitularTH((String) row[7]);
		data.setApellidoMaternoTitularTH((String) row[8]);
		data.setRazonSocialTitularTH((String) row[9]);
		data.setEmailTitularTH((String) row[10]);
		data.setDireccionTitularTH((String) row[11]);
		data.setNombreDepartamentoContrato((String) row[12]);
		data.setNombreProvinciaContrato((String) row[13]);
		data.setNombreDistritoContrato((String) row[14]);

		data.setTipoPersonaRepLegal((String) row[15]);
		data.setTipoPersonaRepLegalDesc((String) row[16]);
		data.setTipoDocumentoRepLegal((String) row[17]);
		data.setTipoDocumentoRepLegalDesc((String) row[18]);
		data.setNumeroDocumentoRepLegal((String) row[19]);
		data.setNombreRepresentanteLegal((String) row[20]);
		data.setApellidoPaternoRepLegal((String) row[21]);
		data.setApellidoMaternoRepLegal((String) row[22]);
		data.setEmailRepLegal((String) row[23]);

		data.setDistrito((String) row[24]);
		data.setDomicilioLegal((String) row[25]);
		data.setNroContratoConcesion((String) row[26]);
		data.setProvincia(((Integer) row[27]).toString());
		data.setDepartamento(((Integer) row[28]).toString());
		data.setFechaPresentacion((Date) row[29]);
		data.setDuracion((Integer) row[30]);
		data.setFechaInicio((Date) row[31]);
		data.setFechaFin((Date) row[32]);

		data.setAreaTotalConcesion((BigDecimal) row[33]);
		data.setAreaBosqueProduccionForestal((BigDecimal) row[34]);
		data.setAreaProteccion((BigDecimal) row[35]);
		data.setNumeroBloquesQuinquenales((String) row[36]);
		data.setPotencialMaderable((BigDecimal) row[37]);
		data.setVolumenCortaAnualPermisible((BigDecimal) row[38]);
		data.setIdRegenteForestal((Integer) row[39]);
		data.setDomicilioLegalRegente((String) row[40]);
		data.setContratoSuscritoTitularTituloHabilitante((String) row[41]);
		data.setCertificadoHabilitacionRegente((String) row[42]);
		data.setNumeroInscripcionRegistroRegente((String) row[43]);
		data.setIdInformacionGeneral((Integer) row[44]);
		data.setIdPersona(row[45] == null ? null : (Integer) row[45]);
		data.setPrincipal(row[46] == null ? null : (Boolean) row[46]);
		data.setNroContrato(row[47] == null ? null : (String) row[47]);
		// data.setIdPersona(row[41]==null?null:(Integer) row[41]);

		return data;
	}*/
	/*
	private List<PGMFArchivoEntity> listarArchivos(Integer idPlanManejo) throws Exception {
		try {

			StoredProcedureQuery sp = em.createStoredProcedureQuery("pa_PlanManejoArchivo_Listar");
			sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
			sp.setParameter("idPlanManejo", idPlanManejo);
			sp.execute();

			return setResultObtenerArchivos(sp.getResultList());
		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - listarArchivos" + "Ocurrió un error :" + e.getMessage());
			return null;
		}
	}*/

	private List<PGMFArchivoEntity> setResultObtenerArchivos(List<Object[]> dataDb) throws Exception {

		List<PGMFArchivoEntity> archivos = new ArrayList<>();

		for (Object[] row : dataDb) {
			PGMFArchivoEntity item = new PGMFArchivoEntity();
			item.setIdPGMFArchivo((Integer) row[0]);
			item.setIdPlanManejo((Integer) row[1]);
			item.setIdArchivo((Integer) row[2]);
			item.setCodigoTipoPGMF((String) row[3]);
			item.setCodigoSubTipoPGMF((String) row[4]);
			item.setDescripcion((String) row[5]);
			item.setObservacion((String) row[6]);
			item.setNombre((String) row[7]);
			item.setExtension((String) row[8]);
			item.setTipoDocumento((String) row[9]);

			archivos.add(item);
		}
		return archivos;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ResultClassEntity<InformacionGeneralDto> guardar(InformacionGeneralDto dto) throws Exception {
		ResultClassEntity<InformacionGeneralDto> result = new ResultClassEntity<>();
		try {
			dto.setIdInformacionGeneral(execGuardar(dto));
			if (dto.getLstUmf() != null) {
				for (InformacionGeneralDetalle deta : dto.getLstUmf()) {
					deta.setIdInforGeneral(dto.getIdInformacionGeneral());
					deta.setIdUsuarioRegistro(dto.getIdUsuarioRegistro());
					ResultClassEntity salida = actualizarInformacionGeneralDetalle(deta);
					if (!salida.getSuccess()) {
						result.setInformacion(salida.getMessage());
						break;
					}
				}
			}
			/*if (dto.getArchivos() != null) {
				for (PGMFArchivoEntity item : dto.getArchivos()) {
					Integer itemId = execGuardarArchivo(item);
					item.setIdPGMFArchivo(itemId);
				}
			}*/
			//Para los archivos del regente
			if (dto.getListaArchivos() != null) {
				for (PlanManejoArchivo item : dto.getListaArchivos()) {
					registrarPlanManejoArchivo(item);
				}
			}
			result.setData(dto);
			result.setSuccess(true);
			return result;

		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - guardar" + "Ocurrió un error :" + e.getMessage());
			result.setMessage(e.getMessage());
			result.setSuccess(false);
			return result;
		}

	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralAreaBosqueProd(InformacionGeneralDto dto) throws Exception {
		ResultClassEntity<InformacionGeneralDto> result = new ResultClassEntity<>();
		try {
			InformacionGeneralDto info = new InformacionGeneralDto();
			List<InformacionGeneralDto> listInfo = new ArrayList<>();

			InformacionGeneralDtoInput o = new InformacionGeneralDtoInput();
			o.setIdPlanManejo(dto.getIdPlanManejo());
			ResultClassEntity result2 = new ResultClassEntity<>();

			result2 = listarInformacionGeneral(o);
			if (result2 != null && result2.getSuccess() && result2.getData() != null) {
				listInfo = (List<InformacionGeneralDto>) result2.getData();
				if (listInfo != null && !listInfo.isEmpty()) {
					info = listInfo.get(0);
					//Para guardar la nueva fecha de presentación.
					info.setAreaBosqueProduccion(dto.getAreaBosqueProduccion());
					info.setAreaProteccion(info.getAreaTotal().subtract(info.getAreaBosqueProduccion()));
					info.setIdUsuarioRegistro(dto.getIdUsuarioRegistro());
					info.setIdInformacionGeneral(execGuardar(info));
				}
			}
			result.setData(info);
			result.setSuccess(true);
			return result;

		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - registrarInformacionGeneralAreaBosqueProd " + "Ocurrió un error :" + e.getMessage());
			result.setMessage(e.getMessage());
			result.setSuccess(false);
			return result;
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralAreaUMF(InformacionGeneralDto dto) throws Exception {
		ResultClassEntity<InformacionGeneralDto> result = new ResultClassEntity<>();
		try {
			InformacionGeneralDto info = new InformacionGeneralDto();
			List<InformacionGeneralDto> listInfo = new ArrayList<>();

			InformacionGeneralDtoInput o = new InformacionGeneralDtoInput();
			o.setIdPlanManejo(dto.getIdPlanManejo());
			ResultClassEntity result2 = new ResultClassEntity<>();

			result2 = listarInformacionGeneral(o);
			if (result2 != null && result2.getSuccess() && result2.getData() != null) {
				listInfo = (List<InformacionGeneralDto>) result2.getData();
				if (listInfo != null && !listInfo.isEmpty()) {
					info = listInfo.get(0);
					//Para guardar la nueva fecha de presentación.
					info.setAreaTotal(dto.getAreaTotal());
					info.setIdUsuarioRegistro(dto.getIdUsuarioRegistro());
					info.setIdInformacionGeneral(execGuardar(info));
				}
			}
			result.setData(info);
			result.setSuccess(true);
			return result;

		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - registrarInformacionGeneralAreaBosqueProd " + "Ocurrió un error :" + e.getMessage());
			result.setMessage(e.getMessage());
			result.setSuccess(false);
			return result;
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralDatosArbolesSuperficie(InformacionGeneralDto dto) throws Exception {
		ResultClassEntity<InformacionGeneralDto> result = new ResultClassEntity<>();
		try {
			InformacionGeneralDto info = new InformacionGeneralDto();
			List<InformacionGeneralDto> listInfo = new ArrayList<>();

			InformacionGeneralDtoInput o = new InformacionGeneralDtoInput();
			o.setIdPlanManejo(dto.getIdPlanManejo());
			ResultClassEntity result2 = new ResultClassEntity<>();

			result2 = listarInformacionGeneral(o);
			if (result2 != null && result2.getSuccess() && result2.getData() != null) {
				listInfo = (List<InformacionGeneralDto>) result2.getData();
				if (listInfo != null && !listInfo.isEmpty()) {
					info = listInfo.get(0);
					//Para guardar la nueva fecha de presentación.
					info.setNroArbolesMaderables(dto.getNroArbolesMaderables());
					info.setNroArboleMaderSemilleros(dto.getNroArboleMaderSemilleros());
					info.setVolumenMaderables(dto.getVolumenMaderables());
					info.setNroArbolesNoMaderables(dto.getNroArbolesNoMaderables());
					info.setNroArboleNoMaderSemilleros(dto.getNroArboleNoMaderSemilleros());
					info.setVolumenNoMaderables(dto.getVolumenNoMaderables());
					info.setSuperficieNoMaderables(dto.getSuperficieNoMaderables());
					info.setIdUsuarioRegistro(dto.getIdUsuarioRegistro());
					info.setIdInformacionGeneral(execGuardar(info));
				}
			}
			result.setData(info);
			result.setSuccess(true);
			return result;

		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - registrarInformacionGeneralDatosArbolesSuperficie " + "Ocurrió un error :" + e.getMessage());
			result.setMessage(e.getMessage());
			result.setSuccess(false);
			return result;
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralDuracion(InformacionGeneralDto dto) throws Exception {
		ResultClassEntity<InformacionGeneralDto> result = new ResultClassEntity<>();
		try {
			InformacionGeneralDto info = new InformacionGeneralDto();
			List<InformacionGeneralDto> listInfo = new ArrayList<>();

			InformacionGeneralDtoInput o = new InformacionGeneralDtoInput();
			o.setIdPlanManejo(dto.getIdPlanManejo());
			ResultClassEntity result2 = new ResultClassEntity<>();

			result2 = listarInformacionGeneral(o);
			if (result2 != null && result2.getSuccess() && result2.getData() != null) {
				listInfo = (List<InformacionGeneralDto>) result2.getData();
				if (listInfo != null && !listInfo.isEmpty()) {
					info = listInfo.get(0);
					//Para guardar la nueva fecha de presentación.
					info.setFechaInicio(dto.getFechaInicio());
					info.setFechaFin(dto.getFechaFin());
					info.setIdUsuarioRegistro(dto.getIdUsuarioRegistro());
					info.setIdInformacionGeneral(execGuardar(info));
				}
			}
			result.setData(info);
			result.setSuccess(true);
			return result;

		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - registrarInformacionGeneralDatosArbolesSuperficie " + "Ocurrió un error :" + e.getMessage());
			result.setMessage(e.getMessage());
			result.setSuccess(false);
			return result;
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneralComplementario(InformacionGeneralDto dto) throws Exception {
		ResultClassEntity<InformacionGeneralDto> result = new ResultClassEntity<>();
		try {
			InformacionGeneralDto info = new InformacionGeneralDto();
			List<InformacionGeneralDto> listInfo = new ArrayList<>();

			InformacionGeneralDtoInput o = new InformacionGeneralDtoInput();
			o.setIdPlanManejo(dto.getIdPlanManejo());
			ResultClassEntity result2 = new ResultClassEntity<>();

			result2 = listarInformacionGeneral(o);
			if (result2 != null && result2.getSuccess() && result2.getData() != null) {
				listInfo = (List<InformacionGeneralDto>) result2.getData();
				if (listInfo != null && !listInfo.isEmpty()) {
					info = listInfo.get(0);
					//Para guardar la nueva fecha de presentación.
					info.setDetalle(dto.getDetalle());
					info.setIdUsuarioRegistro(dto.getIdUsuarioRegistro());
					info.setIdInformacionGeneral(execGuardar(info));
				}
			}
			result.setData(info);
			result.setSuccess(true);
			return result;

		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - registrarInformacionGeneralDatosArbolesSuperficie " + "Ocurrió un error :" + e.getMessage());
			result.setMessage(e.getMessage());
			result.setSuccess(false);
			return result;
		}
	}

	@Override
	public ResultClassEntity actualizarInformacionGeneralDetalle(InformacionGeneralDetalle obj) {
		ResultClassEntity result = new ResultClassEntity();
		try {
			StoredProcedureQuery processStored = em
					.createStoredProcedureQuery("PlanManejo.pa_InformacionGeneralDetalle_actualizar");
			processStored.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("detalle", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("observacion", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("idUsuarioModificacion", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("codigoInformacionDet", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("tipoInformacionDet", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("vigenciaDet", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("vigenciaFinalDet", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("area", BigDecimal.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("idInformacionDetalle", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("idInformacionGeneral", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("codigo", String.class, ParameterMode.IN);

			SpUtil.enableNullParams(processStored);
			processStored.setParameter("descripcion", obj.getDescripcion());
			processStored.setParameter("detalle", obj.getDetalle());
			processStored.setParameter("observacion", obj.getObservacion());
			processStored.setParameter("idUsuarioModificacion", obj.getIdUsuarioModificacion());
			processStored.setParameter("codigoInformacionDet", obj.getCodigoInformacionDet());
			processStored.setParameter("tipoInformacionDet", obj.getTipoInformacionDet());
			processStored.setParameter("vigenciaDet", obj.getVigenciaDet());
			processStored.setParameter("vigenciaFinalDet", obj.getVigenciaFinalDet());
			processStored.setParameter("area", obj.getArea());
			processStored.setParameter("idInformacionDetalle", obj.getIdInforGeneDetalle());
			processStored.setParameter("idInformacionGeneral", obj.getIdInforGeneral());
			processStored.setParameter("idUsuarioRegistro", obj.getIdUsuarioRegistro());
			processStored.setParameter("codigo", obj.getCodigo());
			processStored.execute();
			result.setCodigo(obj.getIdInforGeneDetalle());
			result.setSuccess(true);
			result.setMessage("Se actualizó el detalle de la información general.");
			return result;
		} catch (Exception e) {
			log.error("InformacionGeneralDemaRepositoryImpl - actualizarInformacionGeneralDetalle"
					+ "Ocurrió un error :" + e.getMessage());
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
			return result;
		}
	}
	/*
	@Override
	public ResultEntity obtenerInformacionPlanOperativo(InformacionGeneralDEMAEntity param) {
		ResultEntity resul = new ResultEntity();
		try {
			StoredProcedureQuery processStored = em.createStoredProcedureQuery("dbo.pa_InformacionGneral_ObtenerPO");
			processStored.registerStoredProcedureParameter("nroDocumento", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("codigoTipo", String.class, ParameterMode.IN);
			SpUtil.enableNullParams(processStored);
			processStored.setParameter("nroDocumento", param.getDniElaboraDema());
			processStored.setParameter("codigoTipo", param.getCodigoProceso());

			processStored.execute();
			List<InformacionGeneralDEMAEntity> objList = new ArrayList<>();
			List<Object[]> spResult = processStored.getResultList();
			if (spResult.size() >= 1) {
				InformacionGeneralDEMAEntity objOrdPro = null;
				for (Object[] row : spResult) {
					objOrdPro = new InformacionGeneralDEMAEntity();
					objOrdPro.setCantidadProceso(row[0] == null ? null : (Integer) row[0]);
					objList.add(objOrdPro);
				}
			}
			resul.setData(objList);
			resul.setMessage((objList.size() != 0 ? "Información encontrada" : "Informacion no encontrada"));
			resul.setIsSuccess(true);
			resul.setTotalrecord(objList.size());
		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - obtenerInformacionPlanOperativo" + "Ocurrió un error :"
					+ e.getMessage());
			resul.setMessage(e.getMessage());
			resul.setIsSuccess(false);
		}
		return resul;
	}*/

	private Integer execGuardar(InformacionGeneralDto item) throws Exception {

		try {
			StoredProcedureQuery sp = em.createStoredProcedureQuery("PlanManejo.pa_InformacionGeneral_Guardar");
			sp.registerStoredProcedureParameter("codigoTipo", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("fechaPresentacion", Date.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("fechaInicio", Date.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("fechaFin", Date.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("cuenca", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("subCuenca", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("nroAnexos", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("nroResolucion", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("nroTituloPropiedad", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("nroTotalFamilias", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("nroPersonasInvolucradas", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("nroArbolesMaderables", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("nroArboleMaderSemilleros", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("superficieMaderable", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("volumenMaderables", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("nroArbolesNoMaderables", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("nroArboleNoMaderSemilleros", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("superficieNoMaderables", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("volumenNoMaderables", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("totalIngresoEstimado", BigDecimal.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("totalCostoEstimado", BigDecimal.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("totalUtilidadesEstimado", BigDecimal.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("aprovechamientoNoMaderable", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("idInformacionGeneral", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("federacionComunidad", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("duracion", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("detalle", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("observacion", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("codTipoActor", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("codTipoCncc", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("correoEmpresa", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("duracionFinal", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("nombreEmpresaContTercero", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("domicilioEmpresaContTercero", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("nombreRepLegalEmpresaContTercero", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("domicilioRepLegalEmpresaContTercero", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("dniRepLegalEmpresaContTercero", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("rucEmpresaContTercero", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("descripcionPredio", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("zona", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("datum", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("horizontal", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("potencialMaderable", BigDecimal.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("volumenAnual", BigDecimal.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("areaBosqueProduccion", BigDecimal.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("areaProteccion", BigDecimal.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("bloquesQuinquenales", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("contratoSuscritoTitularTituloHabilitante", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("numeroInscripcionRegistroRegente", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("idRegenteForestal", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("numeroDocumentoRegente", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("nombreRegenteForestal", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("certificadoHabilitacionRegente", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("domicilioLegalRegente", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("numeroCorrelativo",  Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("areaTotal", BigDecimal.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("documentoElaborador", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("nombreElaborador", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("apellidoPaternoElaborador", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("apellidoMaternoElaborador", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("domicilioLegal", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("domicilioLegalrepresentante", String.class, ParameterMode.IN);

			SpUtil.enableNullParams(sp);
			sp.setParameter("codigoTipo", item.getCodigoTipo());
			sp.setParameter("fechaPresentacion", item.getFechaPresentacion());
			sp.setParameter("fechaInicio", item.getFechaInicio());
			sp.setParameter("fechaFin", item.getFechaFin());
			sp.setParameter("cuenca", item.getCuenca());
			sp.setParameter("subCuenca", item.getSubCuenca());
			sp.setParameter("nroAnexos", item.getNroAnexos());
			sp.setParameter("nroResolucion", item.getNroResolucion());
			sp.setParameter("nroTituloPropiedad", item.getNroTituloPropiedad());
			sp.setParameter("nroTotalFamilias", item.getNroTotalFamilias());
			sp.setParameter("nroPersonasInvolucradas", item.getNroPersonasInvolucradas());
			sp.setParameter("nroArbolesMaderables", item.getNroArbolesMaderables());
			sp.setParameter("nroArboleMaderSemilleros", item.getNroArboleMaderSemilleros());
			sp.setParameter("superficieMaderable", item.getSuperficieMaderable());
			sp.setParameter("volumenMaderables", item.getVolumenMaderables());
			sp.setParameter("nroArbolesNoMaderables", item.getNroArbolesNoMaderables());
			sp.setParameter("nroArboleNoMaderSemilleros", item.getNroArboleNoMaderSemilleros());
			sp.setParameter("superficieNoMaderables", item.getSuperficieNoMaderables());
			sp.setParameter("volumenNoMaderables", item.getVolumenNoMaderables());
			sp.setParameter("totalIngresoEstimado", item.getTotalIngresoEstimado());
			sp.setParameter("totalCostoEstimado", item.getTotalCostoEstimado());
			sp.setParameter("totalUtilidadesEstimado", item.getTotalUtilidadesEstimado());
			sp.setParameter("idPlanManejo", item.getIdPlanManejo());
			sp.setParameter("aprovechamientoNoMaderable", item.getAprovechamientoNoMaderable());
			sp.setParameter("idUsuarioRegistro", item.getIdUsuarioRegistro());
			sp.setParameter("idInformacionGeneral", item.getIdInformacionGeneral());
			sp.setParameter("federacionComunidad", item.getFederacionComunidad());
			sp.setParameter("duracion", item.getDuracion());
			sp.setParameter("detalle", item.getDetalle());
			sp.setParameter("observacion", item.getObservacion());
			sp.setParameter("descripcion", item.getDescripcion());
			sp.setParameter("codTipoActor", item.getCodTipoActor());
			sp.setParameter("codTipoCncc", item.getCodTipoCncc());
			sp.setParameter("correoEmpresa", item.getCorreoEmpresa());
			sp.setParameter("duracionFinal", item.getDuracionFinal());
			sp.setParameter("nombreEmpresaContTercero", item.getNombreEmpresaContTercero());
			sp.setParameter("domicilioEmpresaContTercero", item.getDomicilioEmpresaContTercero());
			sp.setParameter("nombreRepLegalEmpresaContTercero", item.getNombreRepLegalEmpresaContTercero());
			sp.setParameter("domicilioRepLegalEmpresaContTercero", item.getDomicilioRepLegalEmpresaContTercero());
			sp.setParameter("dniRepLegalEmpresaContTercero", item.getDniRepLegalEmpresaContTercero());
			sp.setParameter("rucEmpresaContTercero", item.getRucEmpresaContTercero());
			sp.setParameter("descripcionPredio", item.getDescripcionPredio());
			sp.setParameter("zona", item.getZona());
			sp.setParameter("datum", item.getDatum());
			sp.setParameter("horizontal", item.getHorizontal());
			sp.setParameter("potencialMaderable", item.getPotencialMaderable());
			sp.setParameter("volumenAnual", item.getVolumenAnual());
			sp.setParameter("areaBosqueProduccion", item.getAreaBosqueProduccion());
			sp.setParameter("areaProteccion", item.getAreaProteccion());
			sp.setParameter("bloquesQuinquenales", item.getBloquesQuinquenales());
			sp.setParameter("contratoSuscritoTitularTituloHabilitante", item.getContratoSuscritoTitularTituloHabilitante());
			sp.setParameter("numeroInscripcionRegistroRegente", item.getNumeroInscripcionRegistroRegente());
			sp.setParameter("idRegenteForestal", item.getIdRegenteForestal());
			sp.setParameter("numeroDocumentoRegente", item.getNumeroDocumentoRegente());
			sp.setParameter("nombreRegenteForestal", item.getNombreRegenteForestal());
			sp.setParameter("certificadoHabilitacionRegente", item.getCertificadoHabilitacionRegente());
			sp.setParameter("domicilioLegalRegente", item.getDomicilioLegalRegente());
			sp.setParameter("numeroCorrelativo", item.getNumeroCorrelativo());
			sp.setParameter("areaTotal", item.getAreaTotal());
			sp.setParameter("documentoElaborador", item.getDocumentoElaborador());
			sp.setParameter("nombreElaborador", item.getNombreElaborador());
			sp.setParameter("apellidoPaternoElaborador", item.getApellidoPaternoElaborador());
			sp.setParameter("apellidoMaternoElaborador", item.getApellidoMaternoElaborador());
			sp.setParameter("domicilioLegal", item.getDomicilioLegal());
			sp.setParameter("domicilioLegalrepresentante", item.getDomicilioLegalRepresentante());

			sp.execute();
			return Integer.parseInt(sp.getSingleResult().toString());
		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - execGuardar" + "Ocurrió un error :" + e.getMessage());
			return 0;
		}

	}
	/*
	private Integer execGuardarArchivo(PGMFArchivoEntity item) throws Exception {

		try {
			StoredProcedureQuery sp = em.createStoredProcedureQuery("pa_PGMFArchivo_Guardar");
			sp.registerStoredProcedureParameter("idPGMFArchivo", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("idArchivo", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("codigoTipoPGMF", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("codigoSubTipoPGMF", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("observacion", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
			SpUtil.enableNullParams(sp);
			sp.setParameter("idPGMFArchivo", item.getIdPGMFArchivo());
			sp.setParameter("idPlanManejo", item.getIdPlanManejo());
			sp.setParameter("idArchivo", item.getIdArchivo());
			sp.setParameter("codigoTipoPGMF", item.getCodigoTipoPGMF());
			sp.setParameter("codigoSubTipoPGMF", item.getCodigoSubTipoPGMF());
			sp.setParameter("descripcion", item.getDescripcion());
			sp.setParameter("observacion", item.getObservacion());
			sp.setParameter("idUsuarioRegistro", item.getIdUsuarioRegistro());

			sp.execute();
			return Integer.parseInt(sp.getSingleResult().toString());
		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - execGuardarArchivo" + "Ocurrió un error :" + e.getMessage());
			return 0;
		}

	}*/
	/*
	@Override
	public ResultClassEntity actualizarInfGeneralResumido(List<InfGeneralEntity> list) throws Exception {
		ResultClassEntity result = new ResultClassEntity();
		List<InfGeneralEntity> list_ = new ArrayList<>();
		try {
			for (InfGeneralEntity p : list) {
				StoredProcedureQuery sp = em.createStoredProcedureQuery("dbo.pa_InformacionGeneral_ActualizarResumido");
				sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
				sp.registerStoredProcedureParameter("codigo", String.class, ParameterMode.IN);
				sp.registerStoredProcedureParameter("idUsuarioRegistro", String.class, ParameterMode.IN);
				SpUtil.enableNullParams(sp);

				sp.setParameter("idPlanManejo", p.getIdPlanManejo());
				sp.setParameter("codigo", p.getCodigo());
				sp.setParameter("idUsuarioRegistro", p.getIdUsuarioRegistro());

				sp.execute();
				List<Object[]> spResult_ = sp.getResultList();

				if (!spResult_.isEmpty()) {
					for (Object[] row_ : spResult_) {
						InfGeneralEntity obj_ = new InfGeneralEntity();
						obj_.setIdPlanManejo(row_[0] == null ? null : (Integer) row_[0]);
						obj_.setCodigo(row_[1] == null ? null : (String) row_[1]);

						list_.add(obj_);
					}
				}
			}
			result.setData(list_);
			result.setSuccess(true);
			result.setMessage("Se actualizó la información general correctamente.");
			return result;
		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - actualizarInfGeneralResumido" + "Ocurrió un error :"
					+ e.getMessage());
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
			return result;
		}
	}*/

	@Override
	public List<InfGeneralEntity> listarInfGeneralResumido(InfGeneralEntity param) throws Exception {

		try {
			StoredProcedureQuery processStored = em
					.createStoredProcedureQuery("PlanManejo.pa_InformacionGeneral_ListarResumido");
			processStored.registerStoredProcedureParameter("idPLanManejo", Integer.class, ParameterMode.IN);
			SpUtil.enableNullParams(processStored);
			processStored.setParameter("idPLanManejo", param.getIdPlanManejo());

			processStored.execute();
			List<InfGeneralEntity> result = new ArrayList<>();
			List<Object[]> spResult = processStored.getResultList();
			if (spResult.size() >= 1) {
				InfGeneralEntity temp = null;
				for (Object[] row_ : spResult) {
					temp = new InfGeneralEntity();
					temp.setIdPlanManejo(row_[0] == null ? null : (Integer) row_[0]);
					temp.setCodigo(row_[1] == null ? null : (String) row_[1]);
					temp.setCodigoEstado(row_[2] == null ? null : (String) row_[2]);
					result.add(temp);
				}
			}
			return result;

		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - listarInfGeneralResumido" + "Ocurrió un error :"
					+ e.getMessage());
			throw e;
		}
	}
	/*
	@Override
	public List<PlanManejoAppEntity> ListaPlanManejoPorContratoObtener(Integer idContrato, String tipoPlanManejo,
			String tipoCensoForestal) throws Exception {
		List<PlanManejoAppEntity> lista = new ArrayList<PlanManejoAppEntity>();
		try {
			StoredProcedureQuery processStored = em
					.createStoredProcedureQuery("dbo.pa_PlanManejo_FiltrarPorContrato");

			processStored.registerStoredProcedureParameter("idContrato", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("tipoPlanManejo", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("tipoCensoForestal", String.class, ParameterMode.IN);
			SpUtil.enableNullParams(processStored);
			processStored.setParameter("idContrato", idContrato);
			processStored.setParameter("tipoPlanManejo", tipoPlanManejo);
			processStored.setParameter("tipoCensoForestal", tipoCensoForestal);
			processStored.execute();
			List<Object[]> spResult = processStored.getResultList();
			if (spResult.size() >= 1) {
				for (Object[] row : spResult) {
					PlanManejoAppEntity temp = new PlanManejoAppEntity();
					temp.setCodigoTipoInfogeneral((String) "" + row[0]);
					temp.setIdContratoTH((String) "" + row[1]);
					temp.setIdPlanManejoTH((String) "" + row[2]);
					temp.setAreaTotalConcesion((String) "" + row[3]);
					temp.setAreaBosqueProduccionForestal((String) "" + row[4]);
					temp.setAreaProteccion((String) "" + row[5]);
					temp.setBloqueQuinquenales((String) "" + row[6]);
					temp.setSuperficieMaderable((String) "" + row[7]);
					temp.setSuperficieNoMaderable((String) "" + row[8]);
					temp.setNombreCompleto((String) "" + row[9]);
					temp.setUbigeoPlanManejo((String) "" + row[10]);
					temp.setIdCensoForestal((String) "" + row[11]);
					temp.setTipoCensoForestal((String) "" + row[12]);
					lista.add(temp);
				}
			}
			return lista;
		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - listaPlanManejoPorContratoObtener" + "Ocurrió un error :"
					+ e.getMessage());
			throw e;
		}
	}*/

	@Override
	public List<PlanManejoAppEntity> ListaPlanManejoPorContratoObtenerBody(InformacionGeneralContratoTH data)
			throws Exception {
		List<PlanManejoAppEntity> lista = new ArrayList<PlanManejoAppEntity>();
		try {
			StoredProcedureQuery processStored = em
					.createStoredProcedureQuery("PlanManejo.pa_PlanManejo_FiltrarPorContrato");

			processStored.registerStoredProcedureParameter("idContrato", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("tipoPlanManejo", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("tipoCensoForestal", String.class, ParameterMode.IN);
			SpUtil.enableNullParams(processStored);
			processStored.setParameter("idContrato", data.getIdContrato());
			processStored.setParameter("tipoPlanManejo", data.getTipoPlanManejo());
			processStored.setParameter("tipoCensoForestal", data.getTipoCensoForestal());
			processStored.execute();
			List<Object[]> spResult = processStored.getResultList();
			if (spResult.size() >= 1) {
				for (Object[] row : spResult) {
					PlanManejoAppEntity temp = new PlanManejoAppEntity();
					temp.setCodigoTipoInfogeneral((String) "" + row[0]);
					temp.setIdContratoTH((String) "" + row[1]);
					temp.setIdPlanManejoTH((String) "" + row[2]);
					temp.setAreaTotalConcesion((String) "" + row[3]);
					temp.setAreaBosqueProduccionForestal((String) "" + row[4]);
					temp.setAreaProteccion((String) "" + row[5]);
					temp.setBloqueQuinquenales((String) "" + row[6]);
					temp.setSuperficieMaderable((String) "" + row[7]);
					temp.setSuperficieNoMaderable((String) "" + row[8]);
					temp.setNombreCompleto((String) "" + row[9]);
					temp.setUbigeoPlanManejo((String) "" + row[10]);
					temp.setIdCensoForestal((String) "" + row[11]);
					temp.setTipoCensoForestal((String) "" + row[12]);
					lista.add(temp);
				}
			}
			return lista;
		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - listaPlanManejoPorContratoObtenerBody" + "Ocurrió un error :"
					+ e.getMessage());
			throw e;
		}
	}

	@Override
	public ResultClassEntity listarInformacionGeneral(InformacionGeneralDtoInput obj) {
		ResultClassEntity result = new ResultClassEntity();
		try {

			StoredProcedureQuery processStored = em
					.createStoredProcedureQuery("PlanManejo.pa_InformacionGeneral_Listar");
			processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
			//processStored.registerStoredProcedureParameter("idPlanManejoPadre", Integer.class, ParameterMode.IN);

			SpUtil.enableNullParams(processStored);
			processStored.setParameter("idPlanManejo", obj.getIdPlanManejo());
			//processStored.setParameter("idPlanManejoPadre", obj.getIdPlanManejoPadre());

			processStored.execute();
			List<Object[]> spResult = processStored.getResultList();

			List<InformacionGeneralDto> listaInformacionGeneral = new ArrayList<>();

			if (spResult != null && !spResult.isEmpty()) {
				for (Object[] row : spResult) {
					InformacionGeneralDto informacionGeneralDto = new InformacionGeneralDto();
					informacionGeneralDto.setIdInformacionGeneral((Integer) row[0]);
					informacionGeneralDto.setCodigoTipoGeneral((String) row[1]);
					informacionGeneralDto.setFechaPresentacion((Date) row[2]);
					informacionGeneralDto.setDuracion((Integer) row[3]);
					informacionGeneralDto.setFechaInicio((Date) row[4]);
					informacionGeneralDto.setFechaFin((Date) row[5]);
					informacionGeneralDto.setVolumenAnual((BigDecimal) row[6]);
					informacionGeneralDto.setPotencialMaderable((BigDecimal) row[7]);
					informacionGeneralDto.setAreaTotal((BigDecimal) row[8]);
					informacionGeneralDto.setAreaBosqueProduccion((BigDecimal) row[9]);
					informacionGeneralDto.setAreaProteccion((BigDecimal) row[10]);
					informacionGeneralDto.setDomicilioLegal((String) row[11]);
					informacionGeneralDto.setDomicilioLegalRegente((String) row[12]);
					informacionGeneralDto.setContratoSuscritoTitularTituloHabilitante((String) row[13]);
					informacionGeneralDto.setCertificadoHabilitacionRegente((String) row[14]);
					informacionGeneralDto.setNumeroInscripcionRegistroRegente((String) row[15]);
					informacionGeneralDto.setBloquesQuinquenales((String) row[16]);
					informacionGeneralDto.setCuenca((String) row[17]);
					informacionGeneralDto.setSubCuenca((String) row[18]);
					informacionGeneralDto.setNroAnexos((Integer) row[19]);
					informacionGeneralDto.setNroResolucion((String) row[20]);
					informacionGeneralDto.setNroTituloPropiedad((String) row[21]);
					informacionGeneralDto.setNroTotalFamilias((Integer) row[22]);
					informacionGeneralDto.setRucComunidad((String) row[23]);
					informacionGeneralDto.setNombreTitular((String) row[24]);
					informacionGeneralDto.setApellidoPaternoTitular((String) row[25]);
					informacionGeneralDto.setApellidoMaternoTitular((String) row[26]);
					informacionGeneralDto.setDocumentoTitular((String) row[27]);
					informacionGeneralDto.setNroPersonasInvolucradas((Integer) row[28]);
					informacionGeneralDto.setNroArbolesMaderables((Integer) row[29]);
					informacionGeneralDto.setNroArboleMaderSemilleros((Integer) row[30]);
					informacionGeneralDto.setSuperficieMaderable((String) row[31]);
					informacionGeneralDto.setVolumenMaderables((String) row[32]);
					informacionGeneralDto.setNroArbolesNoMaderables((Integer) row[33]);
					informacionGeneralDto.setNroArboleNoMaderSemilleros((Integer) row[34]);
					informacionGeneralDto.setSuperficieNoMaderables((String) row[35]);
					informacionGeneralDto.setVolumenNoMaderables((String) row[36]);
					informacionGeneralDto.setTotalIngresoEstimado((BigDecimal) row[37]);
					informacionGeneralDto.setTotalCostoEstimado((BigDecimal) row[38]);
					informacionGeneralDto.setTotalUtilidadesEstimado((BigDecimal) row[39]);
					informacionGeneralDto.setIdPlanManejo((Integer) row[40]);
					informacionGeneralDto.setAprovechamientoNoMaderable((Integer) row[41]);
					informacionGeneralDto.setFederacionComunidad((String) row[42]);
					informacionGeneralDto.setRepresentanteLegal((String) row[43]);
					informacionGeneralDto.setCorreoTitular((String) row[44]);
					informacionGeneralDto.setCelularTitular((String) row[45]);
					informacionGeneralDto.setDetalle((String) row[46]);
					informacionGeneralDto.setObservacion((String) row[47]);
					informacionGeneralDto.setDescripcion((String) row[48]);
					informacionGeneralDto.setCodigoTipoDocumentoTitular((String) row[49]);
					informacionGeneralDto.setDescTipoDocumentoTitular((String) row[50]);
					informacionGeneralDto.setCodigoTipoPersonaTitular((String) row[51]);
					informacionGeneralDto.setDescTipoPersonaTitular((String) row[52]);
					informacionGeneralDto.setCodigoTipoActor((String) row[53]);
					informacionGeneralDto.setCodigoTipoCnCc((String) row[54]);
					informacionGeneralDto.setEsReprLegal((String) row[55]);
					informacionGeneralDto.setCorreoEmpresa((String) row[56]);
					informacionGeneralDto.setDuracionFinal((Integer) row[57]);
					informacionGeneralDto.setTipoDocTitular((String) row[58]);
					informacionGeneralDto.setTipoDocRepresentante((String) row[59]);
					informacionGeneralDto.setDesctipoDocRepresentante((String) row[60]);
					informacionGeneralDto.setDocRepresentante((String) row[61]);
					informacionGeneralDto.setNombreRepresentante((String) row[62]);
					informacionGeneralDto.setApellidoPaternoRepresentante((String) row[63]);
					informacionGeneralDto.setApellidoMaternoRepresentante((String) row[64]);
					informacionGeneralDto.setDescripcionPredio((String) row[65]);
					informacionGeneralDto.setZona((String) row[66]);
					informacionGeneralDto.setDatum((String) row[67]);
					informacionGeneralDto.setHorizontal((String) row[68]);
					informacionGeneralDto.setTituloHabilitante((String) row[69]);
					informacionGeneralDto.setIdRegenteForestal((Integer) row[70]);
					informacionGeneralDto.setNombreEmpresaContTercero((String) row[71]);
					informacionGeneralDto.setDomicilioEmpresaContTercero((String) row[72]);
					informacionGeneralDto.setNombreRepLegalEmpresaContTercero((String) row[73]);
					informacionGeneralDto.setDomicilioRepLegalEmpresaContTercero((String) row[74]);
					informacionGeneralDto.setDniRepLegalEmpresaContTercero((String) row[75]);
					informacionGeneralDto.setRucEmpresaContTercero((String) row[76]);
					informacionGeneralDto.setNumeroDocumentoRegente((String) row[77]);
					informacionGeneralDto.setNombreRegenteForestal((String) row[78]);
					informacionGeneralDto.setUbigeoTitular((String) row[79]);
					informacionGeneralDto.setDepartamentoTitular((String) row[80]);
					informacionGeneralDto.setProvinciaTitular((String) row[81]);
					informacionGeneralDto.setDistritoTitular((String) row[82]);
					informacionGeneralDto.setUbigeoRepresentante((String) row[83]);
					informacionGeneralDto.setDepartamentoRepresentante((String) row[84]);
					informacionGeneralDto.setProvinciaRepresentante((String) row[85]);
					informacionGeneralDto.setDistritoRepresentante((String) row[86]);
					informacionGeneralDto.setUbigeoTH((String) row[87]);
					informacionGeneralDto.setDepartamentoTH((String) row[88]);
					informacionGeneralDto.setProvinciaTH((String) row[89]);
					informacionGeneralDto.setDistritoTH((String) row[90]);
					informacionGeneralDto.setDomicilioLegalRepresentante((String) row[91]);
					informacionGeneralDto.setCorreoRepresentante((String) row[92]);
					informacionGeneralDto.setNumeroCorrelativo((Integer) row[93]);
					informacionGeneralDto.setNumeroPc((String) row[94]);
					informacionGeneralDto.setAreaComunidadPredio((BigDecimal) row[95]);
					informacionGeneralDto.setNombreElaborador((String) row[96]);
					informacionGeneralDto.setApellidoPaternoElaborador((String) row[97]);
					informacionGeneralDto.setApellidoMaternoElaborador((String) row[98]);
					informacionGeneralDto.setDocumentoElaborador((String) row[99]);
					informacionGeneralDto.setIdPermisoForestal((Integer) row[100]);
					listaInformacionGeneral.add(informacionGeneralDto);

				}
			}

			result.setData(listaInformacionGeneral);
			result.setSuccess(true);
			result.setMessage("Se listo correctamente la información General.");
			return result;
		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - listarInformacionGeneral" + "Ocurrió un error :"
					+ e.getMessage());
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");

			return result;
		}

	}
	/*
	@Override
	@Transactional(rollbackFor = Exception.class)
	public ResultClassEntity<InformacionGeneralDto> registrarInformacionGeneral(InformacionGeneralDto dto)
			throws Exception {
		ResultClassEntity<InformacionGeneralDto> result = new ResultClassEntity<>();

		try {
			dto.setIdInformacionGeneral(execGuardar(dto));

			if (dto.getListaArchivos() != null) {
				for (PlanManejoArchivo item : dto.getListaArchivos()) {
					registrarPlanManejoArchivo(item);
				}
			}
			result.setData(dto);
			result.setSuccess(true);
			return result;

		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - guardar" + "Ocurrió un error :" + e.getMessage());
			result.setMessage(e.getMessage());
			result.setSuccess(false);
			return result;
		}

	}
	*/
	public ResultClassEntity registrarPlanManejoArchivo(PlanManejoArchivo item) throws Exception {

		ResultClassEntity result = new ResultClassEntity();

		try {
			StoredProcedureQuery sp = em.createStoredProcedureQuery("PlanManejo.pa_PlanManejoArchivo_Registrar");
			sp.registerStoredProcedureParameter("idPlanManejoArchivo", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("codigoTipoPGMF", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("codigoSubTipoPGMF", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("observacion", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("idArchivo", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("asunto", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("acapite", String.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("conforme", Integer.class, ParameterMode.IN);
			sp.registerStoredProcedureParameter("detalle", String.class, ParameterMode.IN);
			SpUtil.enableNullParams(sp);
			sp.setParameter("idPlanManejoArchivo", item.getIdPlanManejoArchivo());
			sp.setParameter("codigoTipoPGMF", item.getCodigoTipoPGMF());
			sp.setParameter("codigoSubTipoPGMF", item.getCodigoSubTipoPGMF());
			sp.setParameter("descripcion", item.getDescripcion());
			sp.setParameter("observacion", item.getObservacion());
			sp.setParameter("idPlanManejo", item.getIdPlanManejo());
			sp.setParameter("idArchivo", item.getIdArchivo());
			sp.setParameter("idUsuarioRegistro", item.getIdUsuarioRegistro());
			sp.setParameter("asunto", item.getAsunto());
			sp.setParameter("acapite", item.getAcapite());
			sp.setParameter("conforme", item.getConforme());
			sp.setParameter("detalle", item.getDetalle());

			sp.execute();
			result.setSuccess(true);
			result.setMessage("Se registró correctamente.");
			return result;

		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - registrarPlanManejoArchivo" + "Ocurrió un error :"
					+ e.getMessage());
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
			return result;
		}

	}
	/*
	@Override
	public ResultClassEntity obtenerDatosPO(Integer idPlanManejo) {
		ResultClassEntity result = new ResultClassEntity();
		try {

			StoredProcedureQuery processStored = em
					.createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometria_ObtenerDatosPO");
			processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);

			SpUtil.enableNullParams(processStored);
			processStored.setParameter("idPlanManejo", idPlanManejo);

			processStored.execute();
			List<Object[]> spResult = processStored.getResultList();

			PlanManejoGeometriaDatosDto datos = new PlanManejoGeometriaDatosDto();

			if (spResult != null && !spResult.isEmpty()) {
				for (Object[] row : spResult) {
					datos = new PlanManejoGeometriaDatosDto();
					datos.setAreaProteccion((BigDecimal) row[0]);
					datos.setAreaBosqueProduccion((BigDecimal) row[1]);
					datos.setAreaTotalPc((BigDecimal) row[2]);
					datos.setNumeroPc((String) row[3]);
					datos.setVolumenTotal((BigDecimal) row[4]);
					datos.setTotalProductoForestal((String) row[5]);
				}
			}

			result.setData(datos);
			result.setSuccess(true);
			result.setMessage("Se listo correctamente los datos del PO.");
			return result;
		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - obtenerDatosPO" + "Ocurrió un error :" + e.getMessage());
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");

			return result;
		}

	}*/
	/*
	@Override
	public ResultClassEntity obtenerDatosPGMF(Integer idPlanManejo) {
		ResultClassEntity result = new ResultClassEntity();
		try {

			StoredProcedureQuery processStored = em
					.createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometria_ObtenerDatosPGMF");
			processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);

			SpUtil.enableNullParams(processStored);
			processStored.setParameter("idPlanManejo", idPlanManejo);

			processStored.execute();
			List<Object[]> spResult = processStored.getResultList();

			PlanManejoGeometriaDatosDto datos = new PlanManejoGeometriaDatosDto();

			if (spResult != null && !spResult.isEmpty()) {
				for (Object[] row : spResult) {
					datos = new PlanManejoGeometriaDatosDto();
					datos.setAreaTotalConcesion((BigDecimal) row[0]);
					datos.setAreaBosqueProduccion((BigDecimal) row[1]);
					datos.setAreaProteccion((BigDecimal) row[2]);
					datos.setBloquesQuinquenales((BigDecimal) row[3]);
					datos.setPotencialMaderable((BigDecimal) row[4]);
					datos.setVolumenAnualPermisible((BigDecimal) row[5]);
				}
			}

			result.setData(datos);
			result.setSuccess(true);
			result.setMessage("Se listo correctamente los datos del PO.");
			return result;
		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - obtenerDatosPO" + "Ocurrió un error :" + e.getMessage());
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");

			return result;
		}

	}*/

	@Override
	public List<PlanManejoDivAdminDto> obtenerDatosPGMFDivAdmin(Integer idPlanManejo) {
		List<PlanManejoDivAdminDto> lista = new ArrayList<>();
		try {

			StoredProcedureQuery processStored = em
					.createStoredProcedureQuery("PlanManejo.pa_PlanManejoGeometria_ObtenerDatosPGMFOrd");
			processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);

			SpUtil.enableNullParams(processStored);
			processStored.setParameter("idPlanManejo", idPlanManejo);

			processStored.execute();
			List<Object[]> spResult = processStored.getResultList();

			PlanManejoDivAdminDto datos = new PlanManejoDivAdminDto();

			if (spResult != null && !spResult.isEmpty()) {
				for (Object[] row : spResult) {
					datos = new PlanManejoDivAdminDto();
					datos.setTipo((String) row[0]);
					datos.setArea(new BigDecimal((Double) row[1]));

					lista.add(datos);
				}
			}

			return lista;
		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - obtenerDatosPO" + "Ocurrió un error :" + e.getMessage());

			return lista;
		}

	}
	/*
	@Override
	public RegenteEntity obtenerRegente(Integer idPlanManejo) {

		RegenteEntity regente = new RegenteEntity();
		try {

			StoredProcedureQuery processStored = em
					.createStoredProcedureQuery("PlanManejo.pa_InformacionGeneral_ObtenerRegente");
			processStored.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);

			SpUtil.enableNullParams(processStored);
			processStored.setParameter("idPlanManejo", idPlanManejo);

			processStored.execute();
			List<Object[]> spResult = processStored.getResultList();

			if (spResult != null && !spResult.isEmpty()) {
				for (Object[] row : spResult) {
					regente.setDomicilioLegal((String) row[0]);
					regente.setContratoSuscrito((String) row[1]);
					regente.setNumeroInscripcion((String) row[2]);
					regente.setIdRegente((Integer) row[3]);
				}
			}
		} catch (Exception e) {
			log.error("InformacionGeneralRepositoryImpl - obtenerRegente" + "Ocurrió un error :" + e.getMessage());
		}
		return regente;
	}*/
}

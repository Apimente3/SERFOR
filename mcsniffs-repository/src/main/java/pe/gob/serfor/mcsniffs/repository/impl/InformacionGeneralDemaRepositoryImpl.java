package pe.gob.serfor.mcsniffs.repository.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.repository.InformacionGeneralDemaRepository;
import pe.gob.serfor.mcsniffs.repository.LogAuditoriaRepository;
import pe.gob.serfor.mcsniffs.repository.RegenteRepository;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

@Repository
public class InformacionGeneralDemaRepositoryImpl implements InformacionGeneralDemaRepository {

	/**
	 * @autor: JaquelineDB [09-09-2021]
	 * @modificado:
	 * @descripción: {Repository de la informacion general relacionada con el
	 *               proceso DEMA}
	 *
	 */
	private static final org.apache.logging.log4j.Logger log = LogManager
			.getLogger(InformacionGeneralDemaRepositoryImpl.class);

	@PersistenceContext
	private EntityManager em;

	@Autowired
	RegenteRepository regente;

	@Autowired
	LogAuditoriaRepository logAuditoriaRepository;

	@Autowired
	InformacionGeneralRepositoryImpl informacionGeneralRepositoryImpl;

	@Override
	public ResultClassEntity registrarInformacionGeneralDetalle(InformacionGeneralDetalle obj) {
		ResultClassEntity result = new ResultClassEntity();
		try {
			StoredProcedureQuery processStored = em
					.createStoredProcedureQuery("PlanManejo.pa_InformacionGeneralDetalle_Registrar");
			processStored.registerStoredProcedureParameter("idInformacionGeneral", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("codigo", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("detalle", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("observacion", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("codigoInformacionDet", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("tipoInformacionDet", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("vigenciaDet", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("vigenciaFinalDet", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("area", BigDecimal.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("idInformacionDetalle", Integer.class, ParameterMode.INOUT);
			SpUtil.enableNullParams(processStored);
			processStored.setParameter("idInformacionGeneral", obj.getIdInforGeneral());
			processStored.setParameter("codigo", obj.getCodigo());
			processStored.setParameter("descripcion", obj.getDescripcion());
			processStored.setParameter("detalle", obj.getDetalle());
			processStored.setParameter("observacion", obj.getObservacion());
			processStored.setParameter("idUsuarioRegistro", obj.getIdUsuarioRegistro());
			processStored.setParameter("codigoInformacionDet", obj.getCodigoInformacionDet());
			processStored.setParameter("tipoInformacionDet", obj.getTipoInformacionDet());
			processStored.setParameter("vigenciaDet", obj.getVigenciaDet());
			processStored.setParameter("vigenciaFinalDet", obj.getVigenciaFinalDet());
			processStored.setParameter("area", obj.getArea());
			processStored.setParameter("idInformacionDetalle", obj.getIdInforGeneDetalle());
			processStored.execute();
			Integer id = (Integer) processStored.getOutputParameterValue("idInformacionDetalle");
			result.setCodigo(id);
			result.setSuccess(true);
			result.setMessage("Se registró el detalle de la información general.");
			return result;
		} catch (Exception e) {
			log.error("InformacionGeneralDemaRepositoryImpl - registrarInformacionGeneralDetalle" + "Ocurrió un error :"
					+ e.getMessage());
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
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

	@Override
	public ResultEntity<InformacionGeneralDetalle> listarInformacionGeneralDetalle(Integer IdInformacionGeneral) {
		ResultEntity<InformacionGeneralDetalle> result = new ResultEntity<>();
		try {
			List<InformacionGeneralDetalle> list = new ArrayList<>();
			StoredProcedureQuery processStored = em
					.createStoredProcedureQuery("PlanManejo.pa_InformacionGeneralDetalle_listarDema");
			processStored.registerStoredProcedureParameter("idInformacionGeneral", Integer.class, ParameterMode.IN);
			SpUtil.enableNullParams(processStored);
			processStored.setParameter("idInformacionGeneral", IdInformacionGeneral);
			processStored.execute();
			List<Object[]> spResult = processStored.getResultList();
			if (spResult.size() >= 1) {
				for (Object[] row : spResult) {
					InformacionGeneralDetalle obj = new InformacionGeneralDetalle();
					obj.setIdInforGeneDetalle((Integer) row[0]);
					obj.setIdInforGeneral((Integer) row[1]);
					obj.setCodigo((String) row[2]);
					obj.setDescripcion((String) row[3]);
					obj.setDetalle((String) row[4]);
					obj.setObservacion((String) row[5]);
					obj.setCodigoInformacionDet(row[6] == null ? null : (String) row[6]);
					obj.setTipoInformacionDet(row[7] == null ? null : (String) row[7]);
					obj.setVigenciaDet(row[8] == null ? null : (Integer) row[8]);
					obj.setVigenciaFinalDet(row[9] == null ? null : (Integer) row[9]);
					obj.setArea(row[10] == null ? null : (BigDecimal) row[10]);
					list.add(obj);
				}
			}

			result.setData(list);
			result.setIsSuccess(true);
			result.setMessage("Se listo el detalle de la información general.");
			return result;
		} catch (Exception e) {
			log.error("InformacionGeneralDemaRepositoryImpl - listarInformacionGeneralDetalle" + "Ocurrió un error :"
					+ e.getMessage());
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error.");
			return result;
		}
	}

	@Override
	public Boolean registrarInformacionGeneralDetallePMFI(InformacionGeneralDetalle obj) {
		Boolean success = false;
		try {
			StoredProcedureQuery processStored = em
					.createStoredProcedureQuery("PlanManejo.pa_InformacionGeneralDetalle_RegistrarPMFI");
			processStored.registerStoredProcedureParameter("idInformacionGeneral", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("codigo", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("detalle", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("observacion", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("codigoInformacionDet", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("tipoInformacionDet", String.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("vigenciaDet", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("vigenciaFinalDet", Integer.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("area", BigDecimal.class, ParameterMode.IN);
			processStored.registerStoredProcedureParameter("idInformacionDetalle", Integer.class, ParameterMode.INOUT);
			SpUtil.enableNullParams(processStored);
			processStored.setParameter("idInformacionGeneral", obj.getIdInforGeneral());
			processStored.setParameter("codigo", obj.getCodigo());
			processStored.setParameter("descripcion", obj.getDescripcion());
			processStored.setParameter("detalle", obj.getDetalle());
			processStored.setParameter("observacion", obj.getObservacion());
			processStored.setParameter("idUsuarioRegistro", obj.getIdUsuarioRegistro());
			processStored.setParameter("codigoInformacionDet", obj.getCodigoInformacionDet());
			processStored.setParameter("tipoInformacionDet", obj.getTipoInformacionDet());
			processStored.setParameter("vigenciaDet", obj.getVigenciaDet());
			processStored.setParameter("vigenciaFinalDet", obj.getVigenciaFinalDet());
			processStored.setParameter("area", obj.getArea());
			processStored.setParameter("idInformacionDetalle", obj.getIdInforGeneDetalle());
			processStored.execute();
			Integer id = (Integer) processStored.getOutputParameterValue("idInformacionDetalle");
			if (id > 0) {
				success = true;
			}
		} catch (Exception e) {
			log.error("InformacionGeneralDemaRepositoryImpl - registrarInformacionGeneralDetallePMFI"
					+ "Ocurrió un error :"
					+ e.getMessage());
			success = false;
		}
		return success;
	}

	@Override
	public Boolean actualizarInformacionGeneralDetallePMFI(InformacionGeneralDetalle obj) {
		try {
			StoredProcedureQuery processStored = em
					.createStoredProcedureQuery("PlanManejo.pa_InformacionGeneralDetalle_actualizarPMFI");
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
			processStored.setParameter("idUsuarioRegistro", obj.getIdUsuarioModificacion());
			processStored.setParameter("codigo", obj.getCodigo());
			processStored.execute();
			return true;
		} catch (Exception e) {
			log.error("InformacionGeneralDemaRepositoryImpl - actualizarInformacionGeneralDetallePMFI"
					+ "Ocurrió un error :" + e.getMessage());
			return false;
		}
	}

	@Override
	public List<InformacionGeneralDetalle> listarInformacionGeneralDetallePMFI(Integer IdInformacionGeneral) {
		List<InformacionGeneralDetalle> list = new ArrayList<>();
		try {

			StoredProcedureQuery processStored = em
					.createStoredProcedureQuery("PlanManejo.pa_InformacionGeneralDetalle_listarPMFI");
			processStored.registerStoredProcedureParameter("idInformacionGeneral", Integer.class, ParameterMode.IN);
			SpUtil.enableNullParams(processStored);
			processStored.setParameter("idInformacionGeneral", IdInformacionGeneral);
			processStored.execute();
			List<Object[]> spResult = processStored.getResultList();
			if (spResult.size() >= 1) {
				for (Object[] row : spResult) {
					InformacionGeneralDetalle obj = new InformacionGeneralDetalle();
					obj.setIdInforGeneDetalle((Integer) row[0]);
					obj.setIdInforGeneral((Integer) row[1]);
					obj.setCodigo((String) row[2]);
					obj.setDescripcion((String) row[3]);
					obj.setDetalle((String) row[4]);
					obj.setObservacion((String) row[5]);
					obj.setCodigoInformacionDet(row[6] == null ? null : (String) row[6]);
					obj.setTipoInformacionDet(row[7] == null ? null : (String) row[7]);
					obj.setVigenciaDet(row[8] == null ? null : (Integer) row[8]);
					obj.setVigenciaFinalDet(row[9] == null ? null : (Integer) row[9]);
					obj.setArea(row[10] == null ? null : (BigDecimal) row[10]);
					list.add(obj);
				}
			}
		} catch (Exception e) {
			log.error("InformacionGeneralDemaRepositoryImpl - listarInformacionGeneralDetallePMFI" + "Ocurrió un error :"
					+ e.getMessage());
		}
		return list;
	}
}

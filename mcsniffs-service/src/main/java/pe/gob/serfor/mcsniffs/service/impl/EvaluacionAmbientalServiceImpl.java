package pe.gob.serfor.mcsniffs.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import pe.gob.serfor.mcsniffs.entity.EvaluacionAmbientalActividadEntity;
import pe.gob.serfor.mcsniffs.entity.EvaluacionAmbientalAprovechamientoEntity;
import pe.gob.serfor.mcsniffs.entity.EvaluacionAmbientalDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.EvaluacionAmbientalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.EvaluacionAmbientalDto;
import pe.gob.serfor.mcsniffs.repository.EvaluacionAmbientalRepository;
import pe.gob.serfor.mcsniffs.repository.util.File_Util;
import pe.gob.serfor.mcsniffs.service.EvaluacionAmbientalService;

/**
 * @autor: Harry Coa [18-07-2021]
 * @modificado:
 * @descripción: {Clase de servicio relacionada a la entidad de la base de datos
 *               mcsniffs}
 *
 */
@Service("EvaluacionAmbientalService")
public class EvaluacionAmbientalServiceImpl implements EvaluacionAmbientalService {

	private static final Logger log = LogManager.getLogger(EvaluacionAmbientalServiceImpl.class);

	@Autowired
	private EvaluacionAmbientalRepository evaluacionAmbientalRepository;

	@Override
	public ResultClassEntity RegistrarEvaluacionAmbiental(EvaluacionAmbientalEntity evaluacionAmbiental)
			throws Exception {
		return evaluacionAmbientalRepository.RegistrarEvaluacionAmbiental(evaluacionAmbiental);
	}

	@Override
	public ResultClassEntity ActualizarEvaluacionAmbiental(EvaluacionAmbientalEntity evaluacionAmbientalEntity)
			throws Exception {
		return null;
	}

	@Override
	public ResultClassEntity EliminarEvaluacionAmbiental(EvaluacionAmbientalEntity evaluacionAmbientalEntity)
			throws Exception {
		return null;
	}

	@Override
	public ResultClassEntity ObtenerEvaluacionAmbiental(EvaluacionAmbientalEntity evaluacionAmbientalEntity)
			throws Exception {
		return null;
	}

	@Override
	public ResultClassEntity RegistrarEvaluacionAmbientalDetalle(
			List<EvaluacionAmbientalDetalleEntity> evaluacionAmbientalDetalleList) throws Exception {
		return null;
	}

	@Override
	public ResultClassEntity ActualizarEvaluacionAmbientalDetalle(
			List<EvaluacionAmbientalDetalleEntity> evaluacionAmbientalDetalleList) throws Exception {
		return null;
	}

	@Override
	public ResultClassEntity EliminarEvaluacionAmbientalDetalle(
			EvaluacionAmbientalDetalleEntity evaluacionAmbientalDetalleEntity) throws Exception {
		return null;
	}

	@Override
	public ResultClassEntity ObtenerEvaluacionAmbientalDetalle(
			EvaluacionAmbientalDetalleEntity evaluacionAmbientalDetalleEntity) throws Exception {
		return null;
	}

	@Override
	public List<EvaluacionAmbientalAprovechamientoEntity> listarEvaluacionAprovechamientoFiltro(
			EvaluacionAmbientalAprovechamientoEntity param) throws Exception {
		return evaluacionAmbientalRepository.listarEvaluacionAprovechamientoFiltro(param);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public ResultClassEntity registrarAprovechamientoEvaluacionAmbiental(
			List<EvaluacionAmbientalAprovechamientoEntity> items) throws Exception {
		ResultClassEntity result = new ResultClassEntity();
		try {
			for (EvaluacionAmbientalAprovechamientoEntity item : items) {
				evaluacionAmbientalRepository.registrarAprovechamientoEvaluacionAmbiental(item);
			}
			result.setSuccess(true);
			result.setMessage("Se registraron los Planes de Acción Preventivo-Corrector correctamente.");
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
		}
		return result;

	}

	private boolean noAddDuplicate(List<EvaluacionAmbientalAprovechamientoEntity> listaEvamapr, EvaluacionAmbientalAprovechamientoEntity data){

		boolean b = true;
		for (EvaluacionAmbientalAprovechamientoEntity e : listaEvamapr) {
			if (e.getTipoAprovechamiento()!=null && data.getNombreAprovechamiento()!=null && 
				e.getTipoAprovechamiento().equals(data.getTipoAprovechamiento()) && e.getNombreAprovechamiento().equals(data.getNombreAprovechamiento()) ) {
				b = false;
			}
		}

		return b;
	}

    @Override
	public ResultClassEntity eliminarPlanGestionExcel(EvaluacionAmbientalAprovechamientoEntity evamapr) throws Exception {
		ResultClassEntity result = new ResultClassEntity();
		ResultClassEntity response;

		EvaluacionAmbientalActividadEntity evamact = new EvaluacionAmbientalActividadEntity();
		EvaluacionAmbientalEntity evam = new EvaluacionAmbientalEntity();
		try {

		
            evaluacionAmbientalRepository.eliminarListaEvaluacionAmbientalAprovechamiento(evamapr);
			evamact.setIdPlanManejo(evamapr.getIdPlanManejo());
			evamact.setIdUsuarioElimina(evamapr.getIdUsuarioRegistro());

			evaluacionAmbientalRepository.eliminarListaEvaluacionAmbientalActividad(evamact);

            evamact.setIdPlanManejo(evamapr.getIdPlanManejo());
		    evamact.setIdUsuarioElimina(evamapr.getIdUsuarioRegistro());
			
            evaluacionAmbientalRepository.registrarEvaluacionAmbientalDetalleSubXls(evam);
			
			
			result.setSuccess(true);
			result.setMessage("Se registraron los Planes de Acción Preventivo-Corrector correctamente.");
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
		}
		return result;
	}



	@Override
	public ResultClassEntity registrarPlanGestionExcel(MultipartFile file, String nombreHoja, int numeroFila,
			int numeroColumna, int idPlanManejo, String codTipoAprovechamiento, String tipoAprovechamiento,
			String tipoNombreAprovechamiento, int idUsuarioRegistro) throws Exception {
		ResultClassEntity result = new ResultClassEntity();
		ResultClassEntity response;
		EvaluacionAmbientalAprovechamientoEntity evamapr = new EvaluacionAmbientalAprovechamientoEntity();
		EvaluacionAmbientalActividadEntity evamact = new EvaluacionAmbientalActividadEntity();
		EvaluacionAmbientalEntity evam = new EvaluacionAmbientalEntity();
		try {
			File_Util fl = new File_Util();
			List<ArrayList<String>> listaExcelActividad = fl.getExcel(file, nombreHoja, numeroFila, numeroColumna);
			if (listaExcelActividad != null && !listaExcelActividad.isEmpty()) {

				evamapr.setIdPlanManejo(idPlanManejo);
				evamapr.setIdUsuarioElimina(idUsuarioRegistro);
				evamapr.setFlagCargaFile(true);
				evaluacionAmbientalRepository.eliminarListaEvaluacionAmbientalAprovechamiento(evamapr);

				evamapr = new EvaluacionAmbientalAprovechamientoEntity();
				List<EvaluacionAmbientalAprovechamientoEntity> listaEvamapr = new ArrayList<>();
				
				for (ArrayList obj : listaExcelActividad) {
					ArrayList<String> row = obj;
					if (obj.get(0)==null || obj.get(0).equals("")) {
						break;
					}
					evamapr = new EvaluacionAmbientalAprovechamientoEntity();
					evamapr.setCodTipoAprovechamiento(codTipoAprovechamiento);
					if (row.get(2).equals("Pre Aprovechamiento")) {
						tipoAprovechamiento = "PREAPR";
					} else if (row.get(2).equals("Aprovechamiento")) {
						tipoAprovechamiento = "APROVE";
					} else if (row.get(2).equals("Post Aprovechamiento")) {
						tipoAprovechamiento = "POSTAP";
					}
					evamapr.setTipoAprovechamiento(tipoAprovechamiento);
					 evamapr.setTipoNombreAprovechamiento(row.get(2));  
					evamapr.setNombreAprovechamiento(row.get(3));
					 evamapr.setIdPlanManejo(idPlanManejo);
					evamapr.setIdUsuarioRegistro(idUsuarioRegistro);
					evamapr.setSubCodTipoAprovechamiento("SUB" + tipoAprovechamiento);
					// System.out.println(row.get(1));
					/* evaluacionAmbientalRepository.registrarAprovechamientoEvaluacionAmbiental(evamapr); */

					if (noAddDuplicate(listaEvamapr, evamapr)) {
						listaEvamapr.add(evamapr);	
					}					
				}

				for (EvaluacionAmbientalAprovechamientoEntity e : listaEvamapr) {
					e.setFlagCargaFile(true);
					evaluacionAmbientalRepository.registrarAprovechamientoEvaluacionAmbiental(e);
				}


			}
			List<ArrayList<String>> listaExcelFactor = fl.getExcel(file, nombreHoja, numeroFila, numeroColumna);
			int idEvalActividad = 0;
			String tipoActividad = "FACTOR";
			String TipoNombreActividad = "Factores Ambientales";
			if (listaExcelFactor != null && !listaExcelFactor.isEmpty()) {

				evamact.setIdPlanManejo(idPlanManejo);
				evamact.setIdUsuarioElimina(idUsuarioRegistro);
				evamact.setFlagCargaFile(true);
				evaluacionAmbientalRepository.eliminarListaEvaluacionAmbientalActividad(evamact);

				evamact = new EvaluacionAmbientalActividadEntity();

				for (ArrayList obj : listaExcelFactor) {
					ArrayList<String> row = obj;
					if (obj.get(0)==null || obj.get(0).equals("")) {
						break;
					}					
					evamact = new EvaluacionAmbientalActividadEntity();
					evamact.setIdEvalActividad(idEvalActividad);
					evamact.setCodTipoActividad(codTipoAprovechamiento);
					evamact.setTipoActividad(tipoActividad);
					evamact.setTipoNombreActividad(TipoNombreActividad);
					evamact.setNombreActividad(row.get(0));
					evamact.setIdPlanManejo(idPlanManejo);
					evamact.setIdUsuarioRegistro(idUsuarioRegistro);
					evamact.setFlagCargaFile(true);
					var data=		evaluacionAmbientalRepository.registrarActividadEvaluacionAmbiental(evamact);

					if(data.getSuccess()){

						String medida = null;
						List<ArrayList<String>> listaExcelValorEvaluacion = fl.getExcel(file, nombreHoja, numeroFila,
								numeroColumna);

						for (ArrayList obj_ : listaExcelValorEvaluacion) {
							ArrayList<String> row_ = obj_;
							if (obj.get(0)==null || obj.get(0).equals("")) {
								break;
							}
							EvaluacionAmbientalActividadEntity data_=
									(EvaluacionAmbientalActividadEntity) data.getData();

							evam.setIdEvalActividad(data_.getIdEvalActividad());
							evam.setIdEvaluacionAmbiental(0);
							evam.setNombreAprovechamiento(row_.get(3));
							evam.setNombreActividad(row_.get(0));
							evam.setCaracterizacionImpacto(row_.get(1));
							if (row_.size() > 5) {
								medida = row_.get(5);
							} else {
								medida = null;
							}
							evam.setMedidasMonitoreo(medida);
							evam.setIdPlanManejo(idPlanManejo);
							evam.setValorEvaluacion(row_.get(4));
							evam.setIdUsuarioRegistro(idUsuarioRegistro);
							evam.setAuxiliar(row_.get(1));
							evam.setResponsableSecundario(row_.get(0));
							evam.setFlagCargaFile(true);
							// System.out.println();
							evaluacionAmbientalRepository.registrarEvaluacionAmbientalDetalleSubXls(evam);
						}




					}


				}
			}

			result.setSuccess(true);
			result.setMessage("Se registraron los Planes de Acción Preventivo-Corrector correctamente.");
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
		}
		return result;
	}


	@Override
	public ResultClassEntity eliminarPlanAccionExcel(EvaluacionAmbientalAprovechamientoEntity request) throws Exception {
		ResultClassEntity result = new ResultClassEntity();
		String mensajeVacio = "";
		String mensaje ="";
		try {			

			result=	evaluacionAmbientalRepository.eliminarPlanAccionExcel(request);
	
			result.setSuccess(true);
			result.setMessage(mensaje + mensajeVacio);
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
		}
		return result;
	}

	@Override
	public ResultClassEntity registrarPlanAccionExcel(MultipartFile file, String nombreHoja, int numeroFila,
			int numeroColumna, int idPlanManejo, String codTipoAprovechamiento, String tipoAprovechamiento,
			String tipoNombreAprovechamiento, int idUsuarioRegistro) throws Exception {
		ResultClassEntity result = new ResultClassEntity();
		EvaluacionAmbientalAprovechamientoEntity eval = new EvaluacionAmbientalAprovechamientoEntity();
		String mensajeVacio = "";
		String mensaje ="";
		try {			
			String medidasControl = "";
			String impacto = "";
			String nombreAprovechamiento = "";
			List<Integer> filasConFallas = new ArrayList<>();
			int i = 0;
			File_Util fl = new File_Util();
			List<ArrayList<String>> listaExcel = fl.getExcel(file, nombreHoja, numeroFila, numeroColumna);
			for (ArrayList<String> row : listaExcel) {
				i++;
				if (row.size() < 3) {
					filasConFallas.add(i);
					continue;
				}
				nombreAprovechamiento = row.get(0);
				impacto = row.get(1);
				medidasControl = row.get(2);
				if (nombreAprovechamiento == "" || impacto == "" || medidasControl == "") {
					filasConFallas.add(i);
					continue;
				}
				eval.setCodTipoAprovechamiento(codTipoAprovechamiento);
				eval.setTipoAprovechamiento(tipoAprovechamiento);
				eval.setTipoNombreAprovechamiento(tipoNombreAprovechamiento);

				eval.setNombreAprovechamiento(nombreAprovechamiento);
				eval.setImpacto(impacto);
				eval.setMedidasControl(medidasControl);
				eval.setIdPlanManejo(idPlanManejo);
				eval.setIdUsuarioRegistro(idUsuarioRegistro);			
				eval.setFlagCargaFile(true);
				
				evaluacionAmbientalRepository.registrarAprovechamientoEvaluacionAmbiental(eval);
			}
			mensaje = "Se registraron los Planes de Acción Preventivo-Corrector correctamente";
			if(filasConFallas.size()>0) {
				mensaje +=", pero ";
				if(filasConFallas.size()==listaExcel.size())
					mensaje="";
				String filas = filasConFallas.stream().map(String::valueOf).collect(Collectors.joining(","));
				mensajeVacio = String.format("no se han insertado las filas (%s) porque tienen celdas vacías", filas);
			}
			result.setSuccess(true);
			result.setMessage(mensaje + mensajeVacio);
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
		}
		return result;
	}

	@Override
	public ResultClassEntity eliminarEvaluacionAmbientalAprovechamiento(EvaluacionAmbientalAprovechamientoEntity valor)
			throws Exception {

		ResultClassEntity result = new ResultClassEntity();

		try {
			evaluacionAmbientalRepository.eliminarEvaluacionAmbientalAprovechamiento(valor);
			result.setSuccess(true);
			result.setMessage("Se eliminó el aprovechamiento de evaluación ambiental correctamente.");
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
		}
		return result;
	}

	@Override
	public ResultClassEntity eliminarEvaluacionAmbientalActividad(EvaluacionAmbientalActividadEntity param)
			throws Exception {
		return evaluacionAmbientalRepository.eliminarEvaluacionAmbientalActividad(param);
	}

	@Override
	public ResultClassEntity eliminarEvaluacionAmbientalAprovechamientoList(
			EvaluacionAmbientalAprovechamientoEntity param) throws Exception {
		return evaluacionAmbientalRepository.eliminarEvaluacionAmbientalAprovechamientoList(param);
	}

	@Override
	public ResultClassEntity eliminarEvaluacionAmbiental(EvaluacionAmbientalEntity param) throws Exception {
		return evaluacionAmbientalRepository.eliminarEvaluacionAmbiental(param);
	}

	@Override
	public ResultClassEntity RegistrarListAprovechamientoEvaluacionAmbiental(
			List<EvaluacionAmbientalAprovechamientoEntity> valor) throws Exception {
		ResultClassEntity result = new ResultClassEntity();

		try {
			for (EvaluacionAmbientalAprovechamientoEntity obj : valor) {
				evaluacionAmbientalRepository.registrarAprovechamientoEvaluacionAmbiental(obj);
			}
			result.setSuccess(true);
			result.setMessage("Se registró el aprovechamiento de evaluación ambiental correctamente.");
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
		}
		return result;
	}
	@Override
	public ResultClassEntity eliminarPlanVigilanciaExcel(EvaluacionAmbientalAprovechamientoEntity request) throws Exception{ 
   
		return evaluacionAmbientalRepository.eliminarPlanVigilanciaExcel(request);
	}

	@Override
	public ResultClassEntity registrarPlanVigilanciaExcel(MultipartFile file, String nombreHoja, int numeroFila,
			int numeroColumna, int idPlanManejo, String codTipoAprovechamiento, String tipoAprovechamiento,
			String tipoNombreAprovechamiento, int idUsuarioRegistro) throws Exception {
		ResultClassEntity result = new ResultClassEntity();
		EvaluacionAmbientalAprovechamientoEntity eval = new EvaluacionAmbientalAprovechamientoEntity();
		String mensajeVacio = "";
		String mensaje ="";
		try {
			List<Integer> filasConFallas = new ArrayList<>();
			int i = 0;
			String impacto;
			String medidasControl;
			String medidasMonitoreo;
			String frecuencia;
			String responsable;
			File_Util fl = new File_Util();
			List<ArrayList<String>> listaExcel = fl.getExcel(file, nombreHoja, numeroFila, numeroColumna);
			for (ArrayList<String> row : listaExcel) {
				i++;
				if (row.size() < 3) {
					filasConFallas.add(i);
					continue;
				}
				impacto = row.get(0);
				medidasControl = row.get(1);				
				medidasMonitoreo = row.get(2);
				frecuencia = row.get(3);
				responsable = row.get(4);
				if (impacto == "" || medidasControl == "" || medidasMonitoreo == "" || frecuencia=="" || responsable=="") {
					filasConFallas.add(i);
					continue;
				}
				eval.setCodTipoAprovechamiento(codTipoAprovechamiento);
				eval.setTipoAprovechamiento(tipoAprovechamiento);
				eval.setTipoNombreAprovechamiento(tipoNombreAprovechamiento);
				eval.setImpacto(impacto);
				eval.setMedidasControl(medidasControl);
				eval.setMedidasMonitoreo(medidasMonitoreo);
				eval.setFrecuencia(frecuencia);
				eval.setResponsable(responsable);
				eval.setIdPlanManejo(idPlanManejo);
				eval.setIdUsuarioRegistro(idUsuarioRegistro);
				eval.setFlagCargaFile(true);
				evaluacionAmbientalRepository.registrarAprovechamientoEvaluacionAmbiental(eval);
			}
			mensaje = "Se registraron los Planes de Vigilancia correctamente";
			if(filasConFallas.size()>0) {
				mensaje +=", pero ";
				if(filasConFallas.size()==listaExcel.size())
					mensaje="";
				String filas = filasConFallas.stream().map(String::valueOf).collect(Collectors.joining(","));
				mensajeVacio = String.format("no se han insertado las filas (%s) porque tienen celdas vacías", filas);
			}
			result.setSuccess(true);
			result.setMessage(mensaje);
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
		}
		return result;
	}
	

	@Override
	public ResultClassEntity eliminarPlanContingenciaExcel(EvaluacionAmbientalAprovechamientoEntity request) throws Exception{ 
   
		return evaluacionAmbientalRepository.eliminarPlanContingenciaExcel(request);
	}

	@Override
	public ResultClassEntity registrarPlanContingenciaExcel(MultipartFile file, String nombreHoja, int numeroFila,
			int numeroColumna, int idPlanManejo, String codTipoAprovechamiento, String tipoAprovechamiento,
			String tipoNombreAprovechamiento, int idUsuarioRegistro) throws Exception {
		ResultClassEntity result = new ResultClassEntity();
		EvaluacionAmbientalAprovechamientoEntity eval = new EvaluacionAmbientalAprovechamientoEntity();
		String mensajeVacio = "";
		String mensaje ="";
		try {
			List<Integer> filasConFallas = new ArrayList<>();
			int i = 0;
			String contingencia;
			String acciones;
			String responsableSecundario;
			File_Util fl = new File_Util();
			List<ArrayList<String>> listaExcel = fl.getExcel(file, nombreHoja, numeroFila, numeroColumna);
			for (ArrayList<String> row : listaExcel) {
				i++;
				if (row.size() < 3) {
					filasConFallas.add(i);
					continue;
				}
				contingencia = row.get(0);
				acciones = row.get(1);				
				responsableSecundario = row.get(2);
				if (contingencia == "" || acciones == "" || responsableSecundario == "") {
					filasConFallas.add(i);
					continue;
				}
				eval.setCodTipoAprovechamiento(codTipoAprovechamiento);
				eval.setTipoAprovechamiento(tipoAprovechamiento);
				eval.setTipoNombreAprovechamiento(tipoNombreAprovechamiento);
				eval.setContingencia(contingencia);
				eval.setAcciones(acciones);
				eval.setResponsableSecundario(responsableSecundario);
				eval.setIdPlanManejo(idPlanManejo);
				eval.setIdUsuarioRegistro(idUsuarioRegistro);
				eval.setFlagCargaFile(true);
				evaluacionAmbientalRepository.registrarAprovechamientoEvaluacionAmbiental(eval);
			}
			mensaje = "Se registraron los Planes de Contingencia Ambiental correctamente.";
			if(filasConFallas.size()>0) {
				mensaje +=", pero ";
				if(filasConFallas.size()==listaExcel.size())
					mensaje="";
				String filas = filasConFallas.stream().map(String::valueOf).collect(Collectors.joining(","));
				mensajeVacio = String.format("no se han insertado las filas (%s) porque tienen celdas vacías", filas);
			}
			result.setSuccess(true);
			result.setMessage(mensaje);
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			result.setSuccess(false);
			result.setMessage("Ocurrió un error.");
		}
		return result;
	}

	@Override
	public List<EvaluacionAmbientalActividadEntity> listarEvaluacionActividadFiltro(
			EvaluacionAmbientalActividadEntity param) throws Exception {
		return evaluacionAmbientalRepository.listarEvaluacionActividadFiltro(param);
	}

	@Override
	public ResultClassEntity registrarActividadEvaluacionAmbiental(EvaluacionAmbientalActividadEntity param)
			throws Exception {
		return evaluacionAmbientalRepository.registrarActividadEvaluacionAmbiental(param);
	}

	@Override
	public ResultClassEntity registrarEvaluacionAmbientalDetalleSub(List<EvaluacionAmbientalEntity> list)
			throws Exception {
		return evaluacionAmbientalRepository.registrarEvaluacionAmbientalDetalleSub(list);
	}

	@Override
	public ResultClassEntity registrarEvaluacionAmbientalDetalleSubXls(EvaluacionAmbientalEntity item) {
		return evaluacionAmbientalRepository.registrarEvaluacionAmbientalDetalleSubXls(item);
	}

	@Override
	public List<EvaluacionAmbientalDto> listarEvaluacionAmbiental(EvaluacionAmbientalDto list) throws Exception {
		return evaluacionAmbientalRepository.listarEvaluacionAmbiental(list);
	}
}

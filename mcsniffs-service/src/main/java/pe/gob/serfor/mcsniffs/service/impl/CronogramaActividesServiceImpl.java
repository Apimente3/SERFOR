package pe.gob.serfor.mcsniffs.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.web.multipart.MultipartFile;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.CronogramaActividad.CronogramaActividadDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.InformacionGeneralDto;
import pe.gob.serfor.mcsniffs.repository.*;
import pe.gob.serfor.mcsniffs.repository.util.File_Util;
import pe.gob.serfor.mcsniffs.service.CronogramaActividesService;

@Service
public class CronogramaActividesServiceImpl implements CronogramaActividesService {
	private static final org.apache.logging.log4j.Logger log = LogManager
			.getLogger(CronogramaActividesServiceImpl.class);
	@Autowired
	private CronogramaActividesRepository repCronAct;
	//@Autowired
	//private InformacionGeneralDemaService serviceDema;
	@Autowired
	InformacionGeneralRepository infoGeneralRepo;

//@Autowired
//CronogramaActividesSDReposittory repCronActSD;

	@Override
	public ResultEntity<CronogramaActividesEntity> listarCronogramaActividades(CronogramaActividesEntity request) {
		// TODO Auto-generated method stub
		return repCronAct.listarCronogramaActividades(request);
	}

	@Override
	public ResultEntity<CronogramaActividadEntity> registrarCronogramaActividades(
			List<CronogramaActividadEntity> items) {
		ResultEntity<CronogramaActividadEntity> resultado = new ResultEntity<>();
		try {
			for (CronogramaActividadEntity item : items) {
				resultado = repCronAct.registrarCronogramaActividad(item);
				int idCronogramaActividad = resultado.getCodigo();

				if (item.getDetalle() != null && item.getDetalle().isEmpty() == false)
					for (CronogramaActividadDetalleEntity itemDetalle : item.getDetalle()) {
						if (itemDetalle.getIdCronogramaActividad() == 0)
							itemDetalle.setIdCronogramaActividad(idCronogramaActividad);
						repCronAct.registrarMarcaCronogramaActividadDetalle(itemDetalle);
					}
			}
			resultado.setMessage("Se registró el Cronograma de actividades correctamente.");
			resultado.setIsSuccess(true);
		} catch (Exception e) {
			log.error("CronogramaActividesRepositoryImpl - registrarCronogramaActividad" + "Ocurrió un error :"
					+ e.getMessage());
			resultado.setMessage("Ocurrió un error.");
			resultado.setCodigo(0);
			resultado.setIsSuccess(false);
		}
		return resultado;

	}

	@Override
	public ResultEntity<CronogramaActividesEntity> eliminarCronogramaActividades(CronogramaActividesEntity request) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Object[]> ListarCronogramaActividadesPivot(CronogramaActividesEntity request) {
		// TODO Auto-generated method stub
		return null;// repCronActSD.ListarCronogramaActividadesPivot(request.getID_PLAN_MANEJO());
	}

	/***
	 * Métodos para el manejo de Cronograma Actividades usando tabla detalle
	 *******/
	@Override
	public ResultEntity<CronogramaActividadEntity> registrarCronogramaActividad(CronogramaActividadEntity request) {
		// TODO Auto-generated method stub
		int anio = 0;// pru: "1-1"
		int mes = 0;// pru: "2-13"

		// registramos la cabecera de cronograma
		ResultEntity<CronogramaActividadEntity> responseActividad = repCronAct.registrarCronogramaActividad(request);

		// Enviamos el listado de selección
		if (request.getListaMarca() != null) {
			if (request.getListaMarca().length != 0) {
				String[] arrayMarca = request.getListaMarca();
				for (int i = 0; i < arrayMarca.length; i++) {
					String[] prua = arrayMarca[i].split("-");
					anio = Integer.parseInt(prua[0]);
					mes = Integer.parseInt(prua[1]);
					request.setIdCronogramaActividad(responseActividad.getCodigo());
					request.setAnio(anio);
					request.setMes(mes);
					// repCronAct.registrarMarcaCronogramaActividadDetalle(request);
				}
			}
		}
		return responseActividad;
	}

	@Override
	public ResultEntity<CronogramaActividadEntity> eliminarCronogramaActividad(CronogramaActividadEntity request) {
		// TODO Auto-generated method stub
		return repCronAct.EliminarCronogramaActividad(request);
	}

	@Override
	public ResultEntity<CronogramaActividadEntity> listarCronogramaActividad(CronogramaActividadEntity request) {
		// TODO Auto-generated method stub
		return repCronAct.listarCronogramaActividad(request);
	}

	@Override
	public ResultEntity<CronogramaActividadEntity> ListarCronogramaActividadTitular(CronogramaActividadEntity request) {
		// TODO Auto-generated method stub
		return repCronAct.ListarCronogramaActividadTitular(request);
	}

	@Override
	public ResultEntity<CronogramaActividadEntity> RegistrarMarcaCronogramaActividadDetalle(
			CronogramaActividadEntity request) {
		// TODO Auto-generated method stub
		// return repCronAct.registrarMarcaCronogramaActividadDetalle(request);
		return null;
	}

	@Override
	public ResultEntity<CronogramaActividesEntity> ListarCronogramaActividadDetalle(CronogramaActividesEntity request) {
		// TODO Auto-generated method stub
		return null; // return repCronAct.ListarCronogramaActividadDetalle(request);
	}

	/**
	 * @autor: JaquelineDB [07-09-2021]
	 * @modificado:
	 * @descripción: {Elimina el detalle del cronograma}
	 * @param:
	 */
	@Override
	public ResultClassEntity EliminarCronogramaActividadDetalle(CronogramaActividadEntity filtro) {
		return repCronAct.EliminarCronogramaActividadDetalle(filtro);
	}

	@Override
	public ResultClassEntity RegistrarConfiguracionCronogramaActividad(CronogramaActividadDto request) {
		return repCronAct.RegistrarConfiguracionCronogramaActividad(request);
	}

	@Override
	public ResultClassEntity ListarPorFiltroCronogramaActividad(CronogramaActividadDto request) {
		return repCronAct.ListarPorFiltroCronogramaActividad(request);
	}

	/**
	 * @autor: Danny Nazario [29-07-2021]
	 * @modificado:
	 * @descripción: {Registra Cronograma Actividades Excel}
	 * @param: ParametroEntity
	 * @return: ResponseEntity<ResponseVO>
	 */
	@Override
	public ResultClassEntity registrarCronogramaActividadExcel(MultipartFile file, String nombreHoja, int numeroFila,
			int numeroColumna, String codigoProceso, String codigoActividad, int idPlanManejo, int idUsuarioRegistro, String token)
			throws Exception {
		ResultClassEntity result = new ResultClassEntity<>();
		try {
			File_Util fl = new File_Util();
			List<ArrayList<String>> listaExcel = fl.getExcel(file, nombreHoja, numeroFila, numeroColumna);
			//InformacionGeneralDEMAEntity filtro = new InformacionGeneralDEMAEntity();
			//filtro.setCodigoProceso(codigoProceso);
			//filtro.setIdInformacionGeneralDema(null);
			//filtro.setIdPlanManejo(idPlanManejo);
			//ResultEntity<InformacionGeneralDEMAEntity> dema = serviceDema.listarInformacionGeneralDema(filtro,token);
			//if(!dema.getData().isEmpty()){
			//	filtro = dema.getData().get(0);
			//}

			InformacionGeneralDto info = new InformacionGeneralDto();
			InformacionGeneralDtoInput oip = new InformacionGeneralDtoInput();
			oip.setIdPlanManejo(idPlanManejo);
			var listInfo = (List<InformacionGeneralDto>)infoGeneralRepo.listarInformacionGeneral(oip).getData();
			if(listInfo!=null && !listInfo.isEmpty()){
				info = listInfo.get(0);
			}

			int vigencia = info.getDuracion();

			if(vigencia==0){
				result.setMessage("La vigencia del plan es cero");
				result.setSuccess(false);
				return result;
			}else {
				CronogramaActividadEntity cab = new CronogramaActividadEntity();
				for (ArrayList obj : listaExcel) {
					ArrayList<String> row = obj;

					cab.setCodigoProceso(codigoProceso);
					cab.setActividad(row.get(1));
					cab.setCodigoActividad(row.get(0));
					cab.setIdPlanManejo(idPlanManejo);
					cab.setIdUsuarioRegistro(idUsuarioRegistro);
					ResultEntity<CronogramaActividadEntity> resAct = repCronAct.registrarCronogramaActividad(cab);

					CronogramaActividadDetalleEntity det = new CronogramaActividadDetalleEntity();
					det.setIdCronogramaActividad(resAct.getCodigo());
					det.setIdCronogramaActividadDetalle(0);
					det.setIdUsuarioRegistro(idUsuarioRegistro);
					det.setIdPlanManejo(idPlanManejo);
					det.setIdUsuarioRegistro(idUsuarioRegistro);
					String mesesAnios = "";
					if (codigoProceso.equals("PGMFA")) {
						for (int i = 1; i < 21; i++) {
							if (!row.get(i + 1).isEmpty()) {
								if (mesesAnios.equals("")) {
									mesesAnios = i + "-0";
								} else {
									mesesAnios += "," + i + "-0";
								}
							}
						}
					}
					if (codigoProceso.equals("POCC")) {
						int anio = 0;
						int totalMeses = vigencia * 12; // Total de meses a cubrir

						for (int d = 2, mesCount = 1; mesCount <= totalMeses; d++, mesCount++) {
							int mes = (mesCount - 1) % 12 + 1;

							if (mes == 1) {
								anio++;
							}

							det.setAnio(anio);
							det.setMes(mes);

							if (d < row.size() && !row.get(d).isEmpty()) {
								det.setMarcado(1);
							} else {
								det.setMarcado(0);
							}

							repCronAct.registrarMarcaCronogramaActividadDetalle(det);
						}

						//						for (int d = 2; d < row.size(); d++) {
						//							//int mes = (d > 12 && (d - 1) % 12 == 0) ? 1 : (d % 12 == 0 ? 12 : d % 12);
						//							int mes = (d - 1) % 12 == 0 ? 12 : (d - 1) % 12;
						//							if(mes==1){
						//								anio++;
						//								if(anio>vigencia){
						//									break;
						//								}
						//							}
						//							det.setAnio(anio);
						//							det.setMes(mes);
						//							det.setMarcado(!row.get(d).isEmpty() ? 1 : 0);
						//							repCronAct.registrarMarcaCronogramaActividadDetalle(det);
						//						}
					}
					if (codigoProceso.equals("POAC")) {
						for (int i = 1; i < 13; i++) {
							if (!row.get(i + 1).isEmpty()) {
								if (mesesAnios.equals("")) {
									mesesAnios = "1-" + i;
								} else {
									mesesAnios += ",1-" + i;
								}
							}
						}
					}
					// det.setMesesAnios(mesesAnios);
					if (!mesesAnios.equals("")) {
						repCronAct.registrarMarcaCronogramaActividadDetalle(det);
					}
				}
				result.setMessage("Se registró correctamente.");
				result.setSuccess(true);
				return result;
			}
		} catch (Exception e) {
			result.setSuccess(false);
			result.setMessage("Ocurrió un error");
			e.printStackTrace();
			return result;
		}
	}

}

package pe.gob.serfor.mcsniffs.rest.planmanejo;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.dto.planmanejo.GeometriaEspacialRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.PlanManejoGeometriaRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.PropiedadRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.VerticeRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.AreaRequest;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.ListarEvaluacionDto;
import pe.gob.serfor.mcsniffs.entity.PlanManejoGeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaActualizarCatastroDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaTipoBosqueDto;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.planmanejo.PlanManejoGeometriaService;

@RestController
@RequestMapping(Urls.planManejoGeometria.BASE)
public class PlanManejoGeometriaController {

	private static final org.apache.logging.log4j.Logger log = LogManager
			.getLogger(PlanManejoGeometriaController.class);
	@Autowired
	PlanManejoGeometriaService service;

	@PostMapping(path = "/registrarPlanManejoGeometria")
	@ApiOperation(value = "registrarPlanManejoGeometria", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity registrarPlanManejoGeometria(@RequestBody List<PlanManejoGeometriaEntity> request) {
		log.info("PlanManejoGeometriaController - registrarPlanManejoGeometria", request.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.registrarPlanManejoGeometria(request);

			if (result.getSuccess()) {
				log.info("PlanManejoGeometriaController - registrarPlanManejoGeometria",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - registrarPlanManejoGeometria",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Abner Valdez [15-12-2021]
	 * @modificado:
	 * @descripción: {Obtener planManejoGeometria por filtros}
	 * @param:planManejoGeometriaDto
	 */
	@PostMapping(path = "/listarPlanManejoGeometria")
	@ApiOperation(value = "listarPlanManejoGeometria", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity listarPlanManejoGeometria(@RequestBody PlanManejoGeometriaEntity item) {
		log.info("PlanManejoGeometriaController - listarPlanManejoGeometria", item.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.listarPlanManejoGeometria(item);

			if (result.getSuccess()) {
				log.info("PlanManejoGeometriaController - listarPlanManejoGeometria",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - listarPlanManejoGeometria",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Ramiro Luque [01-06-2023]
	 * @modificado:
	 * @descripción: {Obtener planManejoGeometria por filtros}
	 * @param:planManejoGeometriaDto
	 */
	@PostMapping(path = "/validarExistenciaPlanManejoGeometria")
	@ApiOperation(value = "validarExistenciaPlanManejoGeometria", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity validarExistenciaPlanManejoGeometria(@RequestBody PlanManejoGeometriaEntity item) {
		log.info("PlanManejoGeometriaController - validarExistenciaPlanManejoGeometria", item.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.validarExistenciaPlanManejoGeometria(item);

			if (result.getSuccess()) {
				log.info("PlanManejoGeometriaController - validarExistenciaPlanManejoGeometria",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - validarExistenciaPlanManejoGeometria",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Abner Valdez [07-06-2023]
	 * @modificado:
	 * @descripción: {Eliminar planManejoGeometria por idPlanGeometria}
	 * @param:planManejoGeometriaDto
	 */
	@PostMapping(path = "/eliminarPlanManejoGeometria")
	@ApiOperation(value = "eliminarPlanManejoGeometria", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity eliminarPlanManejoGeometria(@RequestBody List<PlanManejoGeometriaEntity> request) {
		log.info("PlanManejoGeometriaController - eliminarPlanManejoGeometria", request.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.eliminarPlanManejoGeometria(request);

			if (result.getSuccess()) {
				log.info("PlanManejoGeometriaController - eliminarPlanManejoGeometria",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - eliminarPlanManejoGeometria",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Abner Valdez [17-12-2021]
	 * @modificado:
	 * @descripción: {Eliminar PlanManejoGeometria archivo y/o capa}
	 * @param:idArchivo, idUsuario
	 */
	@GetMapping(path = "/eliminarPlanManejoGeometriaArchivo/{idArchivo}/{idUsuario}")
	@ApiOperation(value = "eliminarPlanManejoGeometriaArchivo", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity eliminarPlanManejoGeometriaArchivo(@PathVariable Integer idArchivo,
			@PathVariable Integer idUsuario) {
		log.info("PlanManejoGeometriaController - eliminarPlanManejoGeometriaArchivo", idArchivo);
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.eliminarPlanManejoGeometriaArchivo(idArchivo, idUsuario);

			if (result.getSuccess()) {
				log.info("PlanManejoGeometriaController - eliminarPlanManejoGeometriaArchivo",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - eliminarPlanManejoGeometriaArchivo",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/actualizarCatastroPlanManejoGeometria")
	@ApiOperation(value = "actualizarCatastroPlanManejoGeometria", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity actualizarCatastroPlanManejoGeometria(
			@RequestBody PlanManejoGeometriaActualizarCatastroDto request) {
		log.info("PlanManejoGeometriaController - actualizarCatastroPlanManejoGeometria", request.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.actualizarCatastroPlanManejoGeometria(request);

			if (result.getSuccess()) {
				log.info("PlanManejoGeometriaController - actualizarCatastroPlanManejoGeometria",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - actualizarCatastroPlanManejoGeometria",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/listarTipoBosquePorBQoPC")
	@ApiOperation(value = "listarTipoBosquePorBQoPC", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity listarTipoBosquePorBQoPC(@RequestBody PlanManejoGeometriaTipoBosqueDto request) {
		log.info("PlanManejoGeometriaController - listarTipoBosquePorBQoPC", request.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.listarTipoBosquePorBQoPC(request);

			if (result.getSuccess()) {
				log.info("PlanManejoGeometriaController - listarTipoBosquePorBQoPC", "Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - listarTipoBosquePorBQoPC",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/listarTipoBosquePorBQyCatOrden")
	@ApiOperation(value = "listarTipoBosquePorBQyCatOrden", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity listarTipoBosquePorBQyCatOrden(@RequestBody PlanManejoGeometriaTipoBosqueDto request) {
		log.info("PlanManejoGeometriaController - listarTipoBosquePorBQyCatOrden", request.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.listarTipoBosquePorBQyCatOrden(request);

			if (result.getSuccess()) {
				log.info("PlanManejoGeometriaController - listarTipoBosquePorBQyCatOrden", "Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - listarTipoBosquePorBQyCatOrden",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/listarTipoBosquePorBQParcelayCatOrden")
	@ApiOperation(value = "listarTipoBosquePorBQParcelayCatOrden", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity listarTipoBosquePorBQParcelayCatOrden(@RequestBody PlanManejoGeometriaTipoBosqueDto request) {
		log.info("PlanManejoGeometriaController - listarTipoBosquePorBQParcelayCatOrden", request.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.listarTipoBosquePorBQParcelayCatOrden(request);

			if (result.getSuccess()) {
				log.info("PlanManejoGeometriaController - listarTipoBosquePorBQParcelayCatOrden", "Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - listarTipoBosquePorBQParcelayCatOrden",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/listarTipoBosquePorBQyPC")
	@ApiOperation(value = "listarTipoBosquePorBQyPC", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity listarTipoBosquePorPC(@RequestBody PlanManejoGeometriaTipoBosqueDto request) {
		log.info("PlanManejoGeometriaController - listarTipoBosquePorBQyPC", request.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.listarTipoBosquePorBQyPC(request);

			if (result.getSuccess()) {
				log.info("PlanManejoGeometriaController - listarTipoBosquePorBQyPC", "Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - listarTipoBosquePorBQyPC",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping(path = "/listarParcelaCortabyContrato/{idContrato}/{idPlanManejo}/{idPlanManejoPO}")
	@ApiOperation(value = "Listar Parcela de Corta por Contrato y Plan de Manejo", authorizations = {
			@Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity listarParcelaCortabyContrato(@PathVariable Integer idContrato,
			@PathVariable Integer idPlanManejo, @PathVariable Integer idPlanManejoPO) {
		log.info("PlanManejoGeometriaController - listarParcelaCortabyContrato ", idContrato);
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.listarParcelaCortabyContrato(idContrato, idPlanManejo, idPlanManejoPO);

			if (result.getSuccess()) {
				log.info("PlanManejoGeometriaController - listarParcelaCortabyContrato",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - listarParcelaCortabyContrato",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/listarTipoBosqueByIdParcela")
	@ApiOperation(value = "Listar Tipo de Bosque por Id Parcela y Plan de Manejo Padre", authorizations = {
			@Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity listarTipoBosqueByIdParcela(@RequestBody List<PlanManejoGeometriaEntity> request) {
		log.info("PlanManejoGeometriaController - listarParcelaCortabyContrato ", request);
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.listarTipoBosqueByIdParcela(request);

			if (result.getSuccess()) {
				log.info("PlanManejoGeometriaController - listarParcelaCortabyContrato",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - listarParcelaCortabyContrato",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/listarFrenteCortaByIdParcela")
	@ApiOperation(value = "Listar Frente de Corta con sus tipos de bosques por Id Parcela y Id Plan de Manejo Padre", authorizations = {
			@Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity listarFrenteCortaByIdParcela(@RequestBody List<PlanManejoGeometriaEntity> request) {
		log.info("PlanManejoGeometriaController - listarFrenteCortaByIdParcela ", request);
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.listarFrenteCortaByIdParcela(request);

			if (result.getSuccess()) {
				log.info("PlanManejoGeometriaController - listarFrenteCortaByIdParcela",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - listarFrenteCortaByIdParcela",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	@PostMapping(path = "/intersectarGeometriaByIdParcela")
	@ApiOperation(value = "Listar geometria intersectadas por Id Parcela y Tipo de Geometria", authorizations = {
			@Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity intersectarGeometriaByIdParcela(@RequestBody List<PlanManejoGeometriaEntity> request) {
		log.info("PlanManejoGeometriaController - intersectarGeometriaByIdParcela ", request);
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.intersectarGeometriaByIdParcela(request);

			if (result.getSuccess()) {
				log.info("PlanManejoGeometriaController - intersectarGeometriaByIdParcela",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - intersectarGeometriaByIdParcela",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	/**
	 * @autor: Abner Valdez H. / 25-07-2023
	 * @modificado:
	 * @descripción: {registrar Plan Manejo Geometria Estandarizado}
	 * @param: PlanManejoGeometriaRequest
	 */
	@PostMapping(path = "/registrarPlanManejoGeometriaEspacial")
	@ApiOperation(value = "registrarPlanManejoGeometriaEspacial", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> registrarPlanManejoGeometriaEspacial(
			@RequestBody PlanManejoGeometriaRequest obj) {
		log.info("PlanManejoGeometriaController - registrarPlanManejoGeometriaEspacial", obj.toString());
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			resultado = service.registrarPlanManejoGeometriaEspacial(obj);
			log.info("PlanManejoGeometriaController - registrarPlanManejoGeometriaEspacial",
					"Proceso realizado correctamente");
			return new ResponseEntity<>(resultado, HttpStatus.OK);

		} catch (Exception Ex) {
			log.error("PlanManejoGeometriaController - registrarPlanManejoGeometriaEspacial",
					"Ocurrió un error registrar en : " + Ex.getMessage());

			return new ResponseEntity<>(resultado, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}

	@GetMapping(path = "/listarGeometriaPorArea")
	@ApiOperation(value = "listarGeometriaPorArea", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity listarGeometriaPorArea(
			@RequestParam(required = false, name = "idPlanManejo") Integer idPlanManejo,
			@RequestParam(required = false, name = "tipoGeografia") String tipoGeografia) {
		log.info("PlanManejoGeometriaController - listarGeometriaPorArea", idPlanManejo);
		pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
		ResultClassEntity response;
		try {
			response = service.listarGeometriaPorArea(idPlanManejo, tipoGeografia);
			if (!response.getSuccess()) {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			} else {
				log.info("EvaluacionController - listarEvaluacion", "Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			}
		} catch (Exception e) {
			log.error("EvaluacionController - listarEvaluacion" + "Ocurrió un error :" + e.getMessage());
			return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Abner Valdez H. / 01-08-2023
	 * @modificado:
	 * @descripción: {registrar Plan Manejo Geometria Estandarizado }
	 * @param: List<PlanManejoGeometriaRequest>
	 */
	@PostMapping(path = "/registrarGeometriaEspacial")
	@ApiOperation(value = "registrarGeometriaEspacial", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> registrarGeometriaEspacial(
			@RequestBody List<PlanManejoGeometriaRequest> obj) {
		log.info("PlanManejoGeometriaController - registrarGeometriaEspacial", obj.toString());
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			resultado = service.registrarGeometriaEspacial(obj);
			log.info("PlanManejoGeometriaController - registrarGeometriaEspacial", "Proceso realizado correctamente");
			return new ResponseEntity<>(resultado, HttpStatus.OK);

		} catch (Exception Ex) {
			log.error("PlanManejoGeometriaController - registrarGeometriaEspacial",
					"Ocurrió un error registrar en : " + Ex.getMessage());

			return new ResponseEntity<>(resultado, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}

	/**
	 * @autor: Abner Valdez [01-08-2023]
	 * @modificado:
	 * @descripción: {Obtener planManejoGeometria por filtros}
	 * @param:planManejoGeometriaDto
	 */
	@PostMapping(path = "/listarGeometriaEspacial")
	@ApiOperation(value = "listarGeometriaEspacial", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity listarGeometriaEspacial(@RequestBody GeometriaEspacialRequest item) {
		log.info("PlanManejoGeometriaController - listarGeometriaEspacial", item.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.listarGeometriaEspacial(item);

			if (result.getSuccess()) {
				log.info("PlanManejoGeometriaController - listarGeometriaEspacial", "Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - listarGeometriaEspacial", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Joguer Tacas Misaico [2023-09-01]
	 * @modificado:
	 * @descripción: {Obtener planManejoGeometria por filtros}
	 * @param:planManejoGeometriaDto
	 */
	@PostMapping(path = "/encontrargeometrias")
	@ApiOperation(value = "encontrargeometrias", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity encontrarGeometrias(@RequestBody GeometriaEspacialRequest item) {
		log.info("PlanManejoGeometriaController - encontrargeometrias", item.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.encontrarGeometrias(item);
			log.info("PlanManejoGeometriaController - encontrargeometrias", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - encontrargeometrias", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Joguer Tacas Misaico [2023-08-25]
	 * @modificado:
	 * @descripción: {Actualizar vértices por filtros}
	 * @param:List<VerticeRequest>
	 */
	@PostMapping(path = "/actualizarvertices")
	@ApiOperation(value = "actualizarvertices", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity actualizarVertices(@RequestBody List<VerticeRequest> dtos) {
		log.info("PlanManejoGeometriaController - actualizarVertices", dtos.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.actualizarVertices(dtos);

			if (result.getSuccess()) {
				log.info("PlanManejoGeometriaController - actualizarVertices", "Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - actualizarVertices", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Joguer Tacas Misaico [2023-08-25]
	 * @modificado:
	 * @descripción: {Obtener vértices por filtros}
	 * @param:idPlanManejo
	 * @param:tipoGeometria
	 */
	@GetMapping(path = "/encontrarverticespor")
	@ApiOperation(value = "encontrarverticespor", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity encontrarVerticesPor(Integer idPlanManejo, String tipoGeometria) {
		log.info("PlanManejoGeometriaController - encontrarVertices", idPlanManejo.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.encontrarVerticesPor(idPlanManejo, tipoGeometria);
			log.info("PlanManejoGeometriaController - encontrarVertices", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - encontrarVertices", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Joguer Tacas Misaico [2023-08-25]
	 * @modificado:
	 * @descripción: {Obtener vértices por filtros}
	 * @param:planManejoGeometriaDto
	 */
	@GetMapping(path = "/encontrarvertice")
	@ApiOperation(value = "encontrarvertice", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity encontrarVertice(Integer id) {
		log.info("PlanManejoGeometriaController - encontrarVertice", id.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.encontrarVertice(id);
			log.info("PlanManejoGeometriaController - encontrarVertice", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - encontrarVertice", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	 /**
     * @autor: Joguer Tacas Misaico [2023-09-01]
     * @modificado: 
     * @descripción: {Obtener geometrias por idcontratos}
     * @param:idsContrato
     */
    @GetMapping(path = "/encontrargeometriasth")
    @ApiOperation(value = "Listar Geometrias por Ids TituloHabilitante", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity encontrarGeometriasTH(@RequestParam("id") int id,  @RequestParam("independiente") Boolean independiente) {
        log.info("TituloHabilitanteAreaController - encontrarGeometriasTH", id);
        ResultClassEntity result = new ResultClassEntity();
        try {
            result =  service.encontrarGeometriasTH(id, independiente);
                log.info("PlanManejoGeometriaController - encontrarGeometriasTH", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

          } catch (Exception e) {
            log.error("PlanManejoGeometriaController - encontrarGeometriasTH", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    /**
	 * @autor: Joguer Tacas Misaico [2023-08-25]
	 * @modificado:
	 * @descripción: {Obtener vértices por filtros}
	 * @param:idPlanManejo
	 * @param:tipoGeometria
	 */
	@GetMapping(path = "/encontrarverticesporpropiedad")
	@ApiOperation(value = "encontrarverticesporpropiedad", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity encontrarVerticesPorPropiedad(Integer idPlanManejo, String tipoGeometria, String clavePropiedad, String valoresPropiedad) {
		log.info("PlanManejoGeometriaController - encontrarVertices", idPlanManejo.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.encontrarVerticesPorPropiedad(idPlanManejo, tipoGeometria, clavePropiedad, valoresPropiedad);
			log.info("PlanManejoGeometriaController - encontrarverticesporpropiedad", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - encontrarverticesporpropiedad", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	/**
	 * @autor: Joguer Tacas Misaico [2023-08-25]
	 * @modificado:
	 * @descripción: {Actualizar vértices por filtros}
	 * @param:List<VerticeRequest>
	 */
	@PostMapping(path = "/actualizarpropiedades")
	@ApiOperation(value = "actualizarpropiedades", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity actualizarPropiedades(@RequestBody List<PropiedadRequest> dtos) {
		log.info("PlanManejoGeometriaController - actualizarPropiedades", dtos.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.actualizarPropiedades(dtos);

			if (result.getSuccess()) {
				log.info("PlanManejoGeometriaController - actualizarPropiedades", "Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - actualizarPropiedades", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Victor Rivas [2024-06-25]
	 * @modificado:
	 * @descripción: {guardar datos de la zonificación UMF}
	 * @param:List<VerticeRequest>
	 */
	@PostMapping(path = "/guardarZonificacionUMF")
	@ApiOperation(value = "guardarZonificacionUMF", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity guardarZonificacionUMF(@RequestBody List<PropiedadRequest> dtos) {
		log.info("PlanManejoGeometriaController - guardarZonificacionUMF", dtos.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.guardarZonificacionUMF(dtos);

			if (result.getSuccess()) {
				log.info("PlanManejoGeometriaController - guardarZonificacionUMF", "Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - guardarZonificacionUMF", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Victor Rivas [2024-06-25]
	 * @modificado:
	 * @descripción: {Obtener planManejoZonificacionUMF}
	 * @param:GeometriaEspacialRequest
	 */
	@PostMapping(path = "/encontrarZonificacionUMF")
	@ApiOperation(value = "encontrarZonificacionUMF", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity encontrarZonificacionUMF(@RequestBody GeometriaEspacialRequest item) {
		log.info("PlanManejoGeometriaController - encontrarZonificacionUMF", item.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.encontrarZonificacionUMF(item);
			log.info("PlanManejoGeometriaController - encontrarZonificacionUMF", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - encontrarZonificacionUMF", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
}

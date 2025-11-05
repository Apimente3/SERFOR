package pe.gob.serfor.mcsniffs.rest;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import org.apache.logging.log4j.LogManager;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.N313_HU03.InfBasicaAereaDetalleDto;
import pe.gob.serfor.mcsniffs.entity.OrdenamientoProteccionUMF.OrdenProteccionCategoriaUMFEntity;
import pe.gob.serfor.mcsniffs.entity.OrdenamientoProteccionUMF.OrdenProteccionDivAdmUMFEntity;
import pe.gob.serfor.mcsniffs.entity.OrdenamientoProteccionUMF.OrdenProyecionVigilanciaUMFEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;

import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.gob.serfor.mcsniffs.service.OrdenamientoProteccionService;

@RestController
@RequestMapping(Urls.ordenamientoProteccion.BASE)
public class OrdenamientoProteccionController extends AbstractRestController {

	private static final org.apache.logging.log4j.Logger log = LogManager
			.getLogger(OrdenamientoProteccionController.class);

	@Autowired
	private OrdenamientoProteccionService serv;

	/**
	 * @autor: Harry Coa [18-07-2021]
	 * @modificado: Edwin M.
	 * @descripción: {Registrar Ordenamiento Proteccion}
	 * @param:OrdenamientoProteccionEntity
	 */

	@PostMapping(path = "/registrarOrdenamientoProteccionCategoria")
	@ApiOperation(value = "registrar Categoria", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultEntity> registrarOrdenamientoProteccionCategoria(
			@RequestBody List<OrdenProteccionCategoriaUMFEntity> request) {
		log.info("OrdenamientoProteccionController - registrarOrdenamientoProteccionCategoria", request.toString());
		// ResponseEntity<String> result = null;
		ResultEntity res = new ResultEntity();
		try {
			res = serv.RegistrarOrdenamientoProteccionCategoria(request);
			if (res.getIsSuccess()) {
				log.info("OrdenamientoProteccionController - registrarOrdenamientoProteccionCategoria",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}

		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - registrarOrdenamientoProteccionCategoria"
					+ "Ocurrió un error :" + e.getMessage());
			// result = buildResponse(Constantes.STATUS_ERROR, null,
			// Constantes.MESSAGE_ERROR_500, e);
			res.setMessage(e.getMessage());
			return new org.springframework.http.ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/EliminarOrdenamientoProteccionCategoria")
	@ApiOperation(value = "Eliminar Categoria", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultEntity> EliminarOrdenamientoProteccionCategoria(
			@RequestBody OrdenProteccionCategoriaUMFEntity request) {
		log.info("OrdenamientoProteccionController - EliminarOrdenamientoProteccionCategoria", request.toString());
		// ResponseEntity<String> result = null;
		ResultEntity res = new ResultEntity();
		try {
			res = serv.EliminarOrdenamientoProteccionCategoria(request);
			if (res.getIsSuccess()) {
				log.info("OrdenamientoProteccionController - EliminarOrdenamientoProteccionCategoria",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}

		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - EliminarOrdenamientoProteccionCategoria"
					+ "Ocurrió un error :" + e.getMessage());
			// result = buildResponse(Constantes.STATUS_ERROR, null,
			// Constantes.MESSAGE_ERROR_500, e);
			res.setMessage(e.getMessage());
			return new org.springframework.http.ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/ObtenerOrdenamientoProteccionCategoria")
	@ApiOperation(value = "Obtener Categoria", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultEntity> ObtenerOrdenamientoProteccionCategoria(
			@RequestBody OrdenProteccionCategoriaUMFEntity request) {
		log.info("OrdenamientoProteccionController - ObtenerOrdenamientoProteccionCategoria", request.toString());
		// ResponseEntity<String> result = null;
		ResultEntity res = new ResultEntity();
		try {
			res = serv.ObtenerOrdenamientoProteccionCategoria(request);
			if (res.getIsSuccess()) {
				log.info("OrdenamientoProteccionController - EliminarOrdenamientoProteccionCategoria",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}

		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - ObtenerOrdenamientoProteccionCategoria" + "Ocurrió un error :"
					+ e.getMessage());
			// result = buildResponse(Constantes.STATUS_ERROR, null,
			// Constantes.MESSAGE_ERROR_500, e);
			res.setMessage(e.getMessage());
			return new org.springframework.http.ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/RegistrarOrdenamientoProteccionDivAdm")
	@ApiOperation(value = "registrar divicion Administracion", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultEntity> RegistrarOrdenamientoProteccionDivAdm(
			@RequestBody List<OrdenProteccionDivAdmUMFEntity> request) {
		log.info("OrdenamientoProteccionController - RegistrarOrdenamientoProteccionDivAdm", request.toString());
		// ResponseEntity<String> result = null;
		ResultEntity res = new ResultEntity();
		try {
			res = serv.RegistrarOrdenamientoProteccionDivAdm(request);
			if (res.getIsSuccess()) {
				log.info("OrdenamientoProteccionController - EliminarOrdenamientoProteccionCategoria",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}

		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - RegistrarOrdenamientoProteccionDivAdm" + "Ocurrió un error :"
					+ e.getMessage());
			// result = buildResponse(Constantes.STATUS_ERROR, null,
			// Constantes.MESSAGE_ERROR_500, e);
			res.setMessage(e.getMessage());
			return new org.springframework.http.ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/EliminarOrdenamientoProteccionDivAdm")
	@ApiOperation(value = "registrar divicion Administracion", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultEntity> EliminarOrdenamientoProteccionDivAdm(
			@RequestBody OrdenProteccionDivAdmUMFEntity request) {
		log.info("OrdenamientoProteccionController - EliminarOrdenamientoProteccionDivAdm", request.toString());
		// ResponseEntity<String> result = null;
		ResultEntity res = new ResultEntity();
		try {
			res = serv.EliminarOrdenamientoProteccionDivAdm(request);
			if (res.getIsSuccess()) {
				log.info("OrdenamientoProteccionController - EliminarOrdenamientoProteccionDivAdm",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}

		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - EliminarOrdenamientoProteccionDivAdm" + "Ocurrió un error :"
					+ e.getMessage());
			// result = buildResponse(Constantes.STATUS_ERROR, null,
			// Constantes.MESSAGE_ERROR_500, e);
			res.setMessage(e.getMessage());
			return new org.springframework.http.ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/ObtenerOrdenamientoProteccionDivAdm")
	@ApiOperation(value = "registrar divicion Administracion", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultEntity> ObtenerOrdenamientoProteccionDivAdm(
			@RequestBody OrdenProteccionDivAdmUMFEntity request) {
		log.info("OrdenamientoProteccionController - ObtenerOrdenamientoProteccionDivAdm", request.toString());
		// ResponseEntity<String> result = null;
		ResultEntity res = new ResultEntity();
		try {
			res = serv.ObtenerOrdenamientoProteccionDivAdm(request);
			if (res.getIsSuccess()) {
				log.info("OrdenamientoProteccionController - ObtenerOrdenamientoProteccionDivAdm",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}

		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - ObtenerOrdenamientoProteccionDivAdm" + "Ocurrió un error :"
					+ e.getMessage());
			// result = buildResponse(Constantes.STATUS_ERROR, null,
			// Constantes.MESSAGE_ERROR_500, e);
			res.setMessage(e.getMessage());
			return new org.springframework.http.ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/RegistrarOrdenamientoProteccionVigilancia")
	@ApiOperation(value = "registrar Vigilancia", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultEntity> RegistrarOrdenamientoProteccionVigilancia(
			@RequestBody List<OrdenProyecionVigilanciaUMFEntity> request) {
		log.info("OrdenamientoProteccionController - RegistrarOrdenamientoProteccionVigilancia", request.toString());
		// ResponseEntity<String> result = null;
		ResultEntity res = new ResultEntity();
		try {
			res = serv.RegistrarOrdenamientoProteccionVigilancia(request);
			if (res.getIsSuccess()) {
				log.info("OrdenamientoProteccionController - RegistrarOrdenamientoProteccionVigilancia",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}

		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - RegistrarOrdenamientoProteccionVigilancia"
					+ "Ocurrió un error :" + e.getMessage());
			// result = buildResponse(Constantes.STATUS_ERROR, null,
			// Constantes.MESSAGE_ERROR_500, e);
			res.setMessage(e.getMessage());
			return new org.springframework.http.ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/EliminarOrdenamientoProteccionVigilancia")
	@ApiOperation(value = "Eliminar Vigilancia", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultEntity> EliminarOrdenamientoProteccionVigilancia(
			@RequestBody OrdenProyecionVigilanciaUMFEntity request) {
		log.info("OrdenamientoProteccionController - EliminarOrdenamientoProteccionVigilancia", request.toString());
		// ResponseEntity<String> result = null;
		ResultEntity res = new ResultEntity();
		try {
			res = serv.EliminarOrdenamientoProteccionVigilancia(request);
			if (res.getIsSuccess()) {
				log.info("OrdenamientoProteccionController - EliminarOrdenamientoProteccionVigilancia",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}

		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - EliminarOrdenamientoProteccionVigilancia"
					+ "Ocurrió un error :" + e.getMessage());
			// result = buildResponse(Constantes.STATUS_ERROR, null,
			// Constantes.MESSAGE_ERROR_500, e);
			res.setMessage(e.getMessage());
			return new org.springframework.http.ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/ObtenerOrdenamientoProteccionVigilancia")
	@ApiOperation(value = "Obtener Vigilancia", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultEntity> ObtenerOrdenamientoProteccionVigilancia(
			@RequestBody OrdenProyecionVigilanciaUMFEntity request) {
		log.info("OrdenamientoProteccionController - ObtenerOrdenamientoProteccionVigilancia", request.toString());
		// ResponseEntity<String> result = null;
		ResultEntity res = new ResultEntity();
		try {
			res = serv.ObtenerOrdenamientoProteccionVigilancia(request);
			if (res.getIsSuccess()) {
				log.info("OrdenamientoProteccionController - ObtenerOrdenamientoProteccionVigilancia",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}

		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - ObtenerOrdenamientoProteccionVigilancia"
					+ "Ocurrió un error :" + e.getMessage());
			// result = buildResponse(Constantes.STATUS_ERROR, null,
			// Constantes.MESSAGE_ERROR_500, e);
			res.setMessage(e.getMessage());
			return new org.springframework.http.ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/ListarOrdenamientoProteccion")
	@ApiOperation(value = "Listar Ordenamiento Proteccion", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultEntity> ListarOrdenamientoProteccion(
			@RequestBody OrdenamientoProteccionEntity request) {
		log.info("OrdenamientoProteccionController - ListarOrdenamientoProteccion", request.toString());
		// ResponseEntity<String> result = null;
		ResultEntity res = new ResultEntity();
		try {
			res = serv.ListarOrdenamientoProteccion(request);

			if (res.getIsSuccess()) {
				log.info("OrdenamientoProteccionController - ListarOrdenamientoProteccion",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			}
		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - ListarOrdenamientoProteccion" + "Ocurrió un error :"
					+ e.getMessage());
			res.setIsSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			res.setStackTrace(Arrays.toString(e.getStackTrace()));
			res.setMessageExeption(e.getMessage());
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}

	@PostMapping(path = "/ListarOrdenamientoInterno")
	@ApiOperation(value = "Listar Ordenamiento Interno", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultEntity> ListarOrdenamientoInterno(@RequestBody OrdenamientoProteccionEntity request) {
		log.info("OrdenamientoProteccionController - ListarOrdenamientoInterno", request.toString());
		// ResponseEntity<String> result = null;
		ResultEntity res = new ResultEntity();
		try {
			res = serv.ListarOrdenamientoInterno(request);

			if (res.getIsSuccess()) {
				log.info("OrdenamientoProteccionController - ListarOrdenamientoInterno",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - ListarOrdenamientoInterno" + "Ocurrió un error :"
					+ e.getMessage());
			res.setIsSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			res.setStackTrace(Arrays.toString(e.getStackTrace()));
			res.setMessageExeption(e.getMessage());
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}

	@PostMapping(path = "/ListarOrdenamientoInternoDetalle")
	@ApiOperation(value = "Listar Ordenamiento Interno Detalle", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultEntity> ListarOrdenamientoInternoDetalle(
			@RequestBody OrdenamientoProteccionEntity request) {
		log.info("OrdenamientoProteccionController - ListarOrdenamientoInternoDetalle", request.toString());
		// ResponseEntity<String> result = null;
		ResultEntity res = new ResultEntity();
		try {
			res = serv.ListarOrdenamientoInternoDetalle(request);

			if (res.getIsSuccess()) {
				log.info("OrdenamientoProteccionController - ListarOrdenamientoInternoDetalle",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			}
		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - ListarOrdenamientoInternoDetalle",
					"Ocurrio un error :" + e.getMessage());
			res.setIsSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			res.setStackTrace(Arrays.toString(e.getStackTrace()));
			res.setMessageExeption(e.getMessage());
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}

	@PostMapping(path = "/ListarOrdenamientoInternoDetalleTitular")
	@ApiOperation(value = "Listar Ordenamiento Interno Detalle Titular", authorizations = {
			@Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultEntity> ListarOrdenamientoInternoDetalleTitular(
			@RequestBody OrdenamientoProteccionEntity request) {
		log.info("OrdenamientoProteccionController - ListarOrdenamientoInternoDetalleTitular", request.toString());
		// ResponseEntity<String> result = null;
		ResultEntity res = new ResultEntity();
		try {
			res = serv.ListarOrdenamientoInternoDetalleTitular(request);

			if (res.getIsSuccess()) {
				log.info("OrdenamientoProteccionController - ListarOrdenamientoInternoDetalleTitular",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - ListarOrdenamientoInternoDetalleTitular",
					"Ocurrio un error :" + e.getMessage());
			res.setIsSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			res.setStackTrace(Arrays.toString(e.getStackTrace()));
			res.setMessageExeption(e.getMessage());
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}

	@PostMapping(path = "/RegistrarOrdenamientoProteccion")
	@ApiOperation(value = "Registrar Ordenamiento Proteccion", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> RegistrarOrdenamientoProteccion(
			@RequestBody List<OrdenamientoProteccionEntity> request) {
		log.info("OrdenamientoProteccionController - RegistrarOrdenamientoProteccion", request.toString());

		ResultClassEntity res = new ResultClassEntity();
		try {
			res = serv.RegistrarOrdenamientoProteccion(request);

			if (res.getSuccess()) {
				log.info("OrdenamientoProteccionController - RegistrarOrdenamientoProteccion",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - RegistrarOrdenamientoProteccion" + "Ocurrió un error :"
					+ e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			res.setStackTrace(Arrays.toString(e.getStackTrace()));
			res.setMessageExeption(e.getMessage());
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}

	@PostMapping(path = "/ActualizarOrdenamientoProteccion")
	@ApiOperation(value = "Actualizar Ordenamiento Proteccion", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> ActualizarOrdenamientoProteccion(
			@RequestBody List<OrdenamientoProteccionEntity> request) {
		log.info("OrdenamientoProteccionController - ActualizarOrdenamientoProteccion", request.toString());

		ResultClassEntity res = new ResultClassEntity();
		try {
			res = serv.ActualizarOrdenamientoProteccion(request);

			if (res.getSuccess()) {
				log.info("OrdenamientoProteccionController - ActualizarOrdenamientoProteccion",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - ActualizarOrdenamientoProteccion" + "Ocurrió un error :"
					+ e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			res.setStackTrace(Arrays.toString(e.getStackTrace()));
			res.setMessageExeption(e.getMessage());
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping(path = "/ListarOrdenamientoProteccionPorFiltro")
	@ApiOperation(value = "Listar Ordenamiento Proteccion por filtro", authorizations = {
			@Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> ListarOrdenamientoProteccionPorFiltro(
			@RequestParam(required = false) Integer idPlanManejo,
			@RequestParam(required = false) String codTipoOrdenamiento) {
		log.info("OrdenamientoProteccionController - ListarOrdenamientoProteccionPorFiltro" + idPlanManejo + " "
				+ codTipoOrdenamiento);

		ResultClassEntity res = new ResultClassEntity();
		try {
			res = serv.ListarOrdenamientoProteccionPorFiltro(idPlanManejo, codTipoOrdenamiento);

			if (res.getSuccess()) {
				log.info("OrdenamientoProteccionController - ListarOrdenamientoProteccionPorFiltro",
						"listado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			}
		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - ListarOrdenamientoProteccionPorFiltro" + "Ocurrió un error :"
					+ e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			res.setStackTrace(Arrays.toString(e.getStackTrace()));
			res.setMessageExeption(e.getMessage());
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}

	@PostMapping(path = "/listarOrdenamientoProteccionDetalle")
	@ApiOperation(value = "Listar Ordenamiento Proteccion detalle", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> listarOrdenamientoProteccionDetalle(
			@RequestParam(required = false) Integer idOrdenamientoProteccion,
			@RequestParam(required = false) Integer idOrdenamientoProteccionDet) {
		log.info("OrdenamientoProteccionController - ListarOrdenamientoProteccionPorFiltro" + idOrdenamientoProteccion
				+ " " + idOrdenamientoProteccionDet);

		ResultClassEntity res = new ResultClassEntity();
		try {
			res = serv.listarOrdenamientoProteccionDetalle(idOrdenamientoProteccion, idOrdenamientoProteccionDet);

			if (res.getSuccess()) {
				log.info("OrdenamientoProteccionController - ListarOrdenamientoProteccionPorFiltro",
						"listado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			}
		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - ListarOrdenamientoProteccionPorFiltro" + "Ocurrió un error :"
					+ e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			res.setStackTrace(Arrays.toString(e.getStackTrace()));
			res.setMessageExeption(e.getMessage());
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}

	@PostMapping(path = "/ActualizarOrdenamientoProteccionDetalle")
	@ApiOperation(value = "Actualizar Ordenamiento Proteccion Detalle", authorizations = {
			@Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> ActualizarOrdenamientoProteccionDetalle(
			@RequestBody List<OrdenamientoProteccionEntity> request) {
		log.info("OrdenamientoProteccionController - ActualizarOrdenamientoProteccionDetalle", request.toString());

		ResultClassEntity res = new ResultClassEntity();
		try {
			res = serv.ActualizarOrdenamientoProteccionDetalle(request);

			if (res.getSuccess()) {
				log.info("OrdenamientoProteccionController - ActualizarOrdenamientoProteccionDetalle",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - ActualizarOrdenamientoProteccionDetalle"
					+ "Ocurrió un error :" + e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			res.setStackTrace(Arrays.toString(e.getStackTrace()));
			res.setMessageExeption(e.getMessage());
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	@PostMapping(path = "/actualizarOrdenamientoProteccionDescripcionFrenteCorta")
	@ApiOperation(value = "actualizarOrdenamientoProteccionDescripcionFrenteCorta", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity actualizarOrdenamientoProteccionDescripcionFrenteCorta(
			@RequestBody OrdenamientoProteccionEntity item) {
		log.info("OrdenamientoProteccionController - actualizarOrdenamientoProteccionDescripcionFrenteCorta", item.toString());
		pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
		ResultClassEntity response;
		try {
			response = serv.actualizarOrdenamientoProteccionDescripcionFrenteCorta(item);
			if (!response.getSuccess()) {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			} else {
				log.info("OrdenamientoProteccionController - actualizarOrdenamientoProteccionDescripcionFrenteCorta",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			}

		} catch (Exception e) {
			log.error("Ordenamiento - registrarOrdenamientoInterno", "Ocurrió un error :" + e.getMessage());
			result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	@PostMapping(path = "/registrarOrdenamientoInternoDetalle")
	@ApiOperation(value = "registrarOrdenamientoInternoDetalle", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity registrarOrdenamientoInternoDetalle(
			@RequestBody List<OrdenamientoProteccionDetalleEntity> list) {
		log.info("OrdenamientoProteccionController - registrarOrdenamientoInternoDetalle", list.toString());
		pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
		ResultClassEntity response;
		try {
			response = serv.registrarOrdenamientoInternoDetalle(list);
			if (!response.getSuccess()) {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			} else {
				log.info("OrdenamientoProteccionController - registrarOrdenamientoInternoDetalle",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			}

		} catch (Exception e) {
			log.error("Ordenamiento - registrarOrdenamientoInterno", "Ocurrió un error :" + e.getMessage());
			result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	@PostMapping(path = "/registrarOrdenamientoInterno")
	@ApiOperation(value = "registrarOrdenamientoInterno", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity registrarOrdenamientoInterno(
			@RequestBody List<OrdenamientoProteccionEntity> list) {
		log.info("OrdenamientoProteccionController - registrarOrdenamientoInterno", list.toString());
		pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
		ResultClassEntity response;
		try {
			response = serv.registrarOrdenamientoInterno(list);
			if (!response.getSuccess()) {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			} else {
				log.info("OrdenamientoProteccionController - registrarOrdenamientoInterno",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			}

		} catch (Exception e) {
			log.error("Ordenamiento - registrarOrdenamientoInterno", "Ocurrió un error :" + e.getMessage());
			result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/registrarOrdenamientoInternov2")
	@ApiOperation(value = "registrarOrdenamientoInternov2", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity registrarOrdenamientoInternov2(
			@RequestBody OrdenamientoProteccionEntity list) {
		log.info("OrdenamientoProteccionController - registrarOrdenamientoInternov2", list.toString());
		pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
		ResultClassEntity response;
		try {
			response = serv.registrarOrdenamientoInternov2(list);
			if (!response.getSuccess()) {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			} else {
				log.info("OrdenamientoProteccionController - registrarOrdenamientoInternov2",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			}

		} catch (Exception e) {
			log.error("Ordenamiento - registrarOrdenamientoInternov2", "Ocurrió un error :" + e.getMessage());
			result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/proteccionVigilancia/cargarExcel")
	@ApiOperation(value = "proteccionVigilanciaCargarExcel", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity proteccionVigilanciaCargarExcel(
			@RequestParam("file") MultipartFile file, @RequestParam("nombreHoja") String nombreHoja,
			@RequestParam("numeroFila") Integer numeroFila, @RequestParam("numeroColumna") Integer numeroColumna,
			@RequestParam("codTipoOrdenamiento") String codTipoOrdenamiento,
			@RequestParam("subCodTipoOrdenamiento") String subCodTipoOrdenamiento,
			@RequestParam("codigoTipoOrdenamientoDet") String codigoTipoOrdenamientoDet,
			@RequestParam("idPlanManejo") Integer idPlanManejo,
			@RequestParam("idUsuarioRegistro") Integer idUsuarioRegistro) {
		log.info("OrdenamientoProteccionController - proteccionVigilanciaCargarExcel");
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = serv.proteccionVigilanciaCargarExcel(file, nombreHoja, numeroFila, numeroColumna,
					codTipoOrdenamiento, subCodTipoOrdenamiento, codigoTipoOrdenamientoDet, idPlanManejo,
					idUsuarioRegistro);
			if (result.getSuccess()) {
				log.info("OrdenamientoProteccionController - proteccionVigilanciaCargarExcel",
						"Proceso realizado correctamente.");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("OrdenamientoProteccionController  -  proteccionVigilanciaCargarExcel",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/eliminarOrdenamientoInterno")
	@ApiOperation(value = "eliminar OrdenamientoInterno", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity eliminarOrdenamientoInterno(
			@RequestBody OrdenamientoProteccionDetalleEntity ordenamientoProteccionDetalleEntity) {
		log.info("OrdenamientoProteccionController - eliminarOrdenamientoInterno",
				ordenamientoProteccionDetalleEntity.toString());
		pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
		ResultClassEntity response;
		try {
			response = serv.eliminarOrdenamientoInterno(ordenamientoProteccionDetalleEntity);
			if (response.getSuccess()) {
				log.info("OrdenamientoProteccionController - proteccionVigilanciaCargarExcel",
						"Proceso realizado correctamente.");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - eliminarOrdenamientoInterno" + "Ocurrió un error :"
					+ e.getMessage());
			result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/eliminarOrdenamientoInternoPorPlanManejo")
	@ApiOperation(value = "eliminar OrdenamientoInterno por Plan Manejo", authorizations = {
			@Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity eliminarOrdenamientoInternoPorPlanManejo(
			@RequestParam Integer idPlanManejo, @RequestParam Integer idUsuario) {
		log.info("OrdenamientoProteccionController - eliminarOrdenamientoInternoPorPlanManejo",
				idPlanManejo.toString());
		pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
		ResultClassEntity response;
		try {
			response = serv.eliminarOrdenamientoInternoPorPlanManejo(idPlanManejo, idUsuario);
			if (response.getSuccess()) {
				log.info("OrdenamientoProteccionController - eliminarOrdenamientoInternoPorPlanManejo",
						"Proceso realizado correctamente.");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - eliminarOrdenamientoInternoPorPlanManejo"
					+ "Ocurrió un error :" + e.getMessage());
			result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/guardarOrdenamientoProteccion")
	@ApiOperation(value = "registrarProcesoOferta", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> guardarOrdenamientoProteccion(
			@RequestBody OrdenamientoProteccionEntity ordenamientoProteccionEntity) {
		log.info("OrdenamientoProteccionController - registrarOrdenamientoProteccion",
				ordenamientoProteccionEntity.toString());
		ResultClassEntity lst_po = new ResultClassEntity();
		try {
			lst_po = serv.GuardarOrdenamientoProteccion(ordenamientoProteccionEntity);
			if (lst_po.getSuccess()) {
				log.info("OrdenamientoProteccionController - registrarOrdenamientoProteccion",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception Ex) {
			log.error("OrdenamientoProteccionController - registrarOrdenamientoProteccion" + "Ocurrió un error : "
					+ Ex.getMessage());
			lst_po.setInnerException(Ex.getMessage());
			return new ResponseEntity<>(lst_po, HttpStatus.FORBIDDEN);
		}
	}

	@PostMapping(path = "/deleteOrdenamientoProteccionDetalle")
	@ApiOperation(value = "eliminar OrdenamientoProteccionDetalle", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity DeleteOrdenamientoProteccion(
			@RequestBody List<OrdenamientoProteccionDetalleEntity> ordenamientoProteccionDetalleEntity) {
		log.info("OrdenamientoProteccionController - eliminarOrdenamientoIProteccionDetalle",
				ordenamientoProteccionDetalleEntity.toString());
		pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
		ResultClassEntity response;
		try {
			response = serv.DeleteOrdenamientoProteccionDetalle(ordenamientoProteccionDetalleEntity);
			if (response.getSuccess()) {
				log.info("OrdenamientoProteccionController - OrdenamientoProteccionDetalle",
						"Proceso realizado correctamente.");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - eliminarOrdenamientoProteccionDetalle" + "Ocurrió un error :"
					+ e.getMessage());
			result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/obtenerOrdenamientoInterno")
	@ApiOperation(value = "Obtener Ordenamiento Proteccion", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity obtenerOrdenamientoInterno(@RequestParam Integer idPlanManejo,
			@RequestParam String codTipoOrdenamiento) {
		log.info("OrdenamientoProteccionController - obtenerOrdenamientoInterno", idPlanManejo.toString());
		pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
		ResultClassEntity response;
		try {
			response = serv.obtenerOrdenamientoInterno(idPlanManejo, codTipoOrdenamiento);

			if (response.getSuccess()) {
				log.info("OrdenamientoProteccionController - obtenerOrdenamientoInterno",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("OrdenamientoProteccionController - obtenerOrdenamientoInterno" + "Ocurrió un error :"
					+ e.getMessage());
			result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}
}

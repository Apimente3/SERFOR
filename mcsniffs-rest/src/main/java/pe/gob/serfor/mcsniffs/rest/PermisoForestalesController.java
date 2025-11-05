package pe.gob.serfor.mcsniffs.rest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.AreaRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.DocumentoRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.SolicitadoRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.SolicitanteRequest;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.EvaluacionPermisoForestalDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;
import pe.gob.serfor.mcsniffs.repository.EvaluacionRepository;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.EmailService;
import pe.gob.serfor.mcsniffs.service.PermisoForestalService;
import pe.gob.serfor.mcsniffs.service.TituloHabilitanteService;

@RestController
@RequestMapping(Urls.permisoForestal.BASE)
public class PermisoForestalesController extends AbstractRestController {

	private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(PermisoForestalesController.class);

	@Autowired
	private PermisoForestalService permisoForestalService;

	@Autowired
	private EmailService service;

	@Autowired
	private EvaluacionRepository evaluacionRepository;

	@GetMapping(path = "/obtenerPersonaPorUsuario/{idUsuario}")
	@ApiOperation(value = "obtenerPersonaPorUsuario", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> obtenerPersonaPorUsuario(@PathVariable Integer idUsuario) {
		log.info("PermisoForestalesController - obtenerPersonaPorUsuario", idUsuario);

		ResultClassEntity response = null;
		try {
			response = permisoForestalService.ObtenerPersonaPorUsuario(idUsuario);
			if (response.getSuccess()) {
				log.info("PermisoForestalesController - ObtenerPersonaPorUsuario", "Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - ObtenerPersonaPorUsuario", "Ocurrió un error :" + e.getMessage());
			return new ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	// guardarSolictud
	@PostMapping(path = "/registrarSolicitudPorAccesoSolicitud")
	@ApiOperation(value = "registrarSolicitudPorAccesoSolicitud", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity<ArchivoEntity>> registrarSolicitudPorAccesoSolicitud(
			@RequestBody SolicitudRequestEntity entity) {
		log.info("PermisoForestalesController - registrarSolicitudPorAccesoSolicitud", entity);
		ResultClassEntity<ArchivoEntity> response = null;
		try {
			response = permisoForestalService.registrarSolicitudPorAccesoSolicitud(entity);
			if (response.getSuccess()) {
				log.info("PermisoForestalesController - registrarSolicitudPorAccesoSolicitud",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - registrarSolicitudPorAccesoSolicitud",
					"Ocurrió un error :" + e.getMessage());
			return new ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	// editarSolictud
	@PostMapping(path = "/editarSolicitudPorAccesoSolicitud")
	@ApiOperation(value = "editarSolicitudPorAccesoSolicitud", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity<ArchivoEntity>> editarSolicitudPorAccesoSolicitud(
			@RequestBody SolicitudRequestEntity entity) {
		log.info("PermisoForestalesController - editarSolicitudPorAccesoSolicitud", entity);
		ResultClassEntity<ArchivoEntity> response = null;
		try {
			response = permisoForestalService.editarSolicitudPorAccesoSolicitud(entity);
			if (response.getSuccess()) {
				log.info("PermisoForestalesController - editarSolicitudPorAccesoSolicitud",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - editarSolicitudPorAccesoSolicitud",
					"Ocurrió un error :" + e.getMessage());
			return new ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	// obtenerSolicitud
	@GetMapping(path = "/obtenerSolicitudPorAccesoSolicitud/{idSolicitud}/{idSolicitudAcceso}")
	@ApiOperation(value = "obtenerSolicitudPorAccesoSolicitud", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> obtenerSolicitudPorAccesoSolicitud(@PathVariable Integer idSolicitud,
			@PathVariable Integer idSolicitudAcceso) {
		log.info("PermisoForestalesController - obtenerSolicitudPorAccesoSolicitud", idSolicitud, idSolicitudAcceso);
		ResultClassEntity response = null;
		try {
			response = permisoForestalService.obtenerSolicitudPorAccesoSolicitud(idSolicitud, idSolicitudAcceso);
			if (response.getSuccess()) {
				log.info("PermisoForestalesController - obtenerSolicitudPorAccesoSolicitud",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - obtenerSolicitudPorAccesoSolicitud",
					"Ocurrió un error :" + e.getMessage());
			return new ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/RegistrarPermisosForestales")
	@ApiOperation(value = "Registrar Permisos Forestales", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Registro correctamente"),
			@ApiResponse(code = 400, message = "No encontrado") })
	public ResponseEntity<ResultEntity> RegistrarPermisosForestales(@RequestBody SolicitudEntity entity) {
		log.info("PermisoForestalesController - RegistrarPermisosForestales", "Inicio descargarArchivo");
		ResultEntity res = new ResultEntity();
		try {
			res = permisoForestalService.RegistrarPermisosForestales(entity);
			if (res.getIsSuccess()) {
				log.info("PermisoForestalesController - RegistrarPermisosForestales",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - RegistrarPermisosForestales",
					"Ocurrió un error :" + e.getMessage());
			return new ResponseEntity(res, HttpStatus.BAD_REQUEST);
		}
	}

	@PostMapping(path = "/ObtenerPermisosForestales")
	@ApiOperation(value = "Registrar Permisos Forestales", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Permisos Forestales Obtenidos"),
			@ApiResponse(code = 400, message = "No encontrado") })
	public ResponseEntity<ResultEntity> ObtenerPermisosForestales(@RequestBody SolicitudEntity entity) {
		log.info("PermisoForestalesController - ObtenerPermisosForestales", "Inicio descargarArchivo");
		ResultEntity res = new ResultEntity();
		try {
			res = permisoForestalService.ObtenerPermisosForestales(entity);
			if (res.getIsSuccess()) {
				log.info("PermisoForestalesController - ObtenerPermisosForestales", "Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - ObtenerPermisosForestales",
					"Ocurrió un error al descargar archivo en :" + e.getMessage());
			return new ResponseEntity(res, HttpStatus.BAD_REQUEST);
		}
	}

	@PostMapping(path = "/validarRequisito")
	@ApiOperation(value = "validarRequisito", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 400, message = "No encontrado") })
	public ResponseEntity<ValidacionRequisitoEntity> validarRequisito(@RequestBody ValidacionRequisitoEntity entity) {
		log.info("PermisoForestalesController - ValidarRequisito", "Inicio ValidarRequisito");
		ResultClassEntity<ValidacionRequisitoEntity> res = new ResultClassEntity();
		try {
			res = permisoForestalService.validarRequisitoSolicitud(entity);
			if (res.getSuccess()) {
				log.info("PermisoForestalesController - validarRequisito", "Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - ValidarRequisito", "Ocurrió un error :" + e.getMessage());
			return new ResponseEntity(res, HttpStatus.BAD_REQUEST);
		}
	}

	@PostMapping(path = "/evaluarRequisito")
	@ApiOperation(value = "evaluarRequisito", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 400, message = "No encontrado") })
	public ResponseEntity<ValidacionRequisitoEntity> evaluarRequisito(@RequestBody ValidacionRequisitoEntity entity) {
		log.info("PermisoForestalesController - evaluarRequisito", "Inicio evaluarRequisito");
		ResultClassEntity<ValidacionRequisitoEntity> res = new ResultClassEntity();
		try {
			res = permisoForestalService.evaluarRequisitoSolicitud(entity);
			if (res.getSuccess()) {
				log.info("PermisoForestalesController - evaluarRequisito", "Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - evaluarRequisito", "Ocurrió un error :" + e.getMessage());
			return new ResponseEntity(res, HttpStatus.BAD_REQUEST);
		}
	}

	@PostMapping(path = "/filtrarSolicitudValidacionPorSeccion")
	@ApiOperation(value = "filtrarSolicitudValidacionPorSeccion", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 400, message = "No encontrado") })
	public ResponseEntity<ValidacionRequisitoEntity> obtenerSolicitudValidacionPorSeccion(
			@RequestBody ValidacionRequisitoEntity entity) {
		log.info("PermisoForestalesController - obtenerSolicitudValidacionPorSeccion",
				"obtenerSolicitudValidacionPorSeccion ValidarRequisito");
		ResultClassEntity<ValidacionRequisitoEntity> res = new ResultClassEntity();
		try {
			res = permisoForestalService.obtenerSolicitudValidacionPorSeccion(entity);
			if (res.getSuccess()) {
				log.info("PermisoForestalesController - obtenerSolicitudValidacionPorSeccion",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - obtenerSolicitudValidacionPorSeccion",
					"Ocurrió un error :" + e.getMessage());
			return new ResponseEntity(res, HttpStatus.BAD_REQUEST);
		}
	}

	@PostMapping(path = "/filtrarSolicitudValidacionPorSolicitud")
	@ApiOperation(value = "filtrarSolicitudValidacionPorSolicitud", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 400, message = "No encontrado") })
	public ResponseEntity<List<ValidacionRequisitoEntity>> obtenerSolicitudValidacionPorSolicitud(
			@RequestBody ValidacionRequisitoEntity entity) {
		log.info("PermisoForestalesController - obtenerSolicitudValidacionPorSolicitud",
				"Inicio obtenerSolicitudValidacionPorSolicitud");
		ResultClassEntity<List<ValidacionRequisitoEntity>> res = new ResultClassEntity();
		try {
			res = permisoForestalService.obtenerSolicitudValidacionPorSolicitud(entity);
			if (res.getSuccess()) {
				log.info("PermisoForestalesController - obtenerSolicitudValidacionPorSolicitud",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - obtenerSolicitudValidacionPorSolicitud",
					"Ocurrió un error :" + e.getMessage());
			return new ResponseEntity(res, HttpStatus.BAD_REQUEST);
		}
	}

	@PostMapping(path = "/filtrarSolicitudEvaluacionPorSolicitud")
	@ApiOperation(value = "filtrarSolicitudEvaluacionPorSolicitud", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 400, message = "No encontrado") })
	public ResponseEntity<List<ValidacionRequisitoEntity>> obtenerSolicitudEvaluacionPorSolicitud(
			@RequestBody ValidacionRequisitoEntity entity) {
		log.info("PermisoForestalesController - filtrarSolicitudEvaluacionPorSolicitud",
				"Inicio filtrarSolicitudEvaluacionPorSolicitud");
		ResultClassEntity<List<ValidacionRequisitoEntity>> res = new ResultClassEntity();
		try {
			res = permisoForestalService.obtenerSolicitudEvaluacionPorSolicitud(entity);
			if (res.getSuccess()) {
				log.info("PermisoForestalesController - obtenerSolicitudEvaluacionPorSolicitud",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - filtrarSolicitudEvaluacionPorSolicitud",
					"Ocurrió un error :" + e.getMessage());
			return new ResponseEntity(res, HttpStatus.BAD_REQUEST);
		}
	}

	@PostMapping(path = "/enviarCorreoSolicitudEvaluacion")
	@ApiOperation(value = "enviarCorreoSolicitudEvaluacion", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 400, message = "No encontrado") })
	public ResponseEntity<ValidacionRequisitoEntity> enviarCorreoSolicitudEvaluacion(
			@RequestBody ValidacionRequisitoEntity entity) {
		log.info("PermisoForestalesController - enviarCorreoSolicitudEvaluacion",
				"Inicio enviarCorreoSolicitudEvaluacion");
		ResultClassEntity<Boolean> res = new ResultClassEntity();
		try {
			res = permisoForestalService.envioSolicitudEvaluacion(entity);
			if (res.getSuccess()) {
				log.info("PermisoForestalesController - enviarCorreoSolicitudEvaluacion",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - enviarCorreoSolicitudEvaluacion",
					"Ocurrió un error :" + e.getMessage());
			return new ResponseEntity(res, HttpStatus.BAD_REQUEST);
		}
	}

	/**
	 * @autor: Danny Nazario [06-12-2021]
	 * @modificado:
	 * @descripción: {Listar/Filtrar Permiso Forestal}
	 * @param: Integer idPermisoForestal
	 * @param: Integer idTipoProceso
	 * @param: Integer idTipoPermiso
	 * @param: String  codEstado
	 * @param: String  codTipoPersona
	 * @param: String  codTipoActor
	 * @param: String  codTipoCncc
	 * @param: String  numeroDocumento
	 * @param: String  nombrePersona
	 * @param: String  razonSocial
	 */
	@GetMapping(path = "/listarPermisoForestal")
	@ApiOperation(value = "Listar y/o Buscar(Filtrar) PermisoForestal", authorizations = {
			@Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public Pageable<List<PermisoForestalEntity>> filtrar(@RequestParam(required = false) Integer idPermisoForestal,
			@RequestParam(required = false) Integer idTipoProceso,
			@RequestParam(required = false) Integer idTipoPermiso, @RequestParam(required = false) String codEstado,
			@RequestParam(required = false) String codTipoPersona, @RequestParam(required = false) String codTipoActor,
			@RequestParam(required = false) String codTipoCncc, @RequestParam(required = false) String numeroDocumento,
			@RequestParam(required = false) String nombrePersona, @RequestParam(required = false) String razonSocial,
			@RequestParam(required = false, defaultValue = "1") Long pageNumber, //
			@RequestParam(required = false, defaultValue = "10") Long pageSize,
			@RequestParam(required = false) String sortField,
			@RequestParam(required = false, defaultValue = "DESC") String sortType,
			@RequestParam(required = false) Integer idUsuarioRegistro, @RequestParam(required = false) String perfil)
			throws Exception {
		Page p = new Page(pageNumber, pageSize, sortField, sortType);
		log.info("PermisoForestalesController - filtrar", idPermisoForestal, idTipoProceso, idTipoPermiso, codEstado,
				codTipoPersona, codTipoActor, codTipoCncc, numeroDocumento, nombrePersona, razonSocial,
				idUsuarioRegistro, p, perfil);
		try {
			Pageable<List<PermisoForestalEntity>> response = permisoForestalService.filtrar(idPermisoForestal,
					idTipoProceso, idTipoPermiso, codEstado, codTipoPersona, codTipoActor, codTipoCncc, numeroDocumento,
					nombrePersona, razonSocial, idUsuarioRegistro, p, perfil);
			log.info("PermisoForestalesController - filtrar", "Proceso realizado correctamente");
			return response;
		} catch (Exception e) {
			log.error("PermisoForestalesController - filtrar", "Ocurrió un error :" + e.getMessage());
			throw new Exception(e);
		}
	}

	/**
	 * @autor: Danny Nazario [09-12-2021]
	 * @modificado:
	 * @descripción: {Registrar Permiso Forestal}
	 * @param: List<PermisoForestalEntity>
	 * @return: ResponseEntity<ResponseVO>
	 */
	@PostMapping(path = "/registrarPermisoForestal")
	@ApiOperation(value = "registrarPermisoForestal", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity registrarPermisoForestal(@RequestBody PermisoForestalEntity obj) {
		log.info("PermisoForestalesController - registrarPermisoForestal", obj.toString());
		pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
		ResultClassEntity response;
		try {
			response = permisoForestalService.registrarPermisoForestal(obj);
			if (!response.getSuccess()) {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			} else {
				log.info("PermisoForestalesController - registrarPermisoForestal", "Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController -registrarPermisoForestal" + "Ocurrió un error :" + e.getMessage());
			result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Rafael Azaña [17-12-2021]
	 * @modificado:
	 * @descripción: {Actualizar estado Permiso Forestal}
	 * @param: List<PermisoForestalEntity>
	 * @return: ResponseEntity<ResponseVO>
	 */
	@PostMapping(path = "/actualizarEstadoPermisoForestal")
	@ApiOperation(value = "actualizarEstadoPermisoForestal", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity actualizarEstadoPermisoForestal(
			@RequestBody PermisoForestalEntity obj) {
		log.info("PermisoForestalesController - actualizarEstadoPermisoForestal", obj.toString());
		pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
		ResultClassEntity response;
		try {
			response = permisoForestalService.actualizarEstadoPermisoForestal(obj);
			if (obj.getCodigoEstado().equals("EPSFFAV") || obj.getCodigoEstado().equals("EPSFDESF")) {
				String estado = "";
				if (obj.getCodigoEstado().equals("EPSFFAV")) {
					estado = "FAVORABLE";
				} else if (obj.getCodigoEstado().equals("EPSFDESF")) {
					estado = "DESFAVORABLE";
				}
				String[] emailCC = new String[3];
				emailCC[0] = "rharrycoa@gmail.com";
				emailCC[1] = "rcoal@valtx.pe";
				emailCC[2] = "kpaucard@valtx.pe";
				String[] email = new String[1];
				EvaluacionPermisoForestalDto d2 = new EvaluacionPermisoForestalDto();
				d2.setIdPermisoForestal(obj.getIdPermisoForestal());
				List<EvaluacionPermisoForestalDto> listaUsuario = evaluacionRepository
						.listarEvaluacionPermisoForestalUsuario(d2);
				for (EvaluacionPermisoForestalDto elementUsuario : listaUsuario) {
					email[0] = elementUsuario.getResponsable();
				}
				EmailEntity emailModel = new EmailEntity();
				emailModel.setContent(
						"La evaluación del permiso forestal N° " + obj.getIdPermisoForestal() + ", es " + estado);
				emailModel.setEmail(email);
				emailModel.setSubject("Evaluación de la solicitud de permiso forestal");
				emailModel.setEmailCc(emailCC);
				service.sendEmail(emailModel);
			}

			if (!response.getSuccess()) {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			} else {
				log.info("PermisoForestalesController - actualizarEstadoPermisoForestal",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - actualizarEstadoPermisoForestal" + "Ocurrió un error :"
					+ e.getMessage());
			result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Rafael Azaña [01-02-2022]
	 * @modificado:
	 * @descripción: {Cifrado Rot}
	 * @return: ResponseEntity<ResponseVO>
	 */
	@PostMapping(path = "/codigoCifrado")
	@ApiOperation(value = "codigoCifrado", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity<ResultClassEntity<CodigoCifradoEntity>> codigoCifrado(
			@RequestBody CodigoCifradoEntity obj) {
		log.info("PermisoForestalesController - codigoCifrado", obj.toString());
		ResultClassEntity<CodigoCifradoEntity> response = new ResultClassEntity<>();
		try {
			response = permisoForestalService.codigoCifrado(obj);
			if (!response.getSuccess()) {
				return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
			} else {
				log.info("PermisoForestalesController - codigoCifrado", "Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - codigoCifrado", "Ocurrió un error : " + e.getMessage());
			response.setSuccess(Constantes.STATUS_ERROR);
			response.setMessage(Constantes.MESSAGE_ERROR_500);
			response.setStackTrace(Arrays.toString(e.getStackTrace()));
			response.setMessageExeption(e.getMessage());
			return new org.springframework.http.ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/registrarArchivo")
	@ApiOperation(value = "registrarArchivo", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity registrarArchivo(@RequestBody List<SolicitudSANArchivoEntity> list) {
		log.info("PermisoForestalesController - registrarArchivo", list.toString());
		pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
		ResultClassEntity response;
		try {
			response = permisoForestalService.RegistrarArchivo(list);
			if (!response.getSuccess()) {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			} else {
				log.info("PermisoForestalesController - registrarArchivo", "Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			}

		} catch (Exception e) {
			log.error("PermisoForestalesController - registrarArchivo", "Ocurrió un error :" + e.getMessage());
			result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/listarArchivo")
	@ApiOperation(value = "listarArchivo", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public pe.gob.serfor.mcsniffs.entity.ResponseEntity listarArchivo(@RequestBody SolicitudSANArchivoEntity param) {
		log.info("PermisoForestalesController - listarArchivo", param.toString());
		try {
			log.info("PermisoForestalesController - listarArchivo", "Proceso realizado correctamente");
			return new pe.gob.serfor.mcsniffs.entity.ResponseEntity(true, "ok",
					permisoForestalService.ListarArchivo(param));
		} catch (Exception e) {
			log.error("PermisoForestalesController - listarArchivo", "Ocurrió un error :" + e.getMessage());
			return new pe.gob.serfor.mcsniffs.entity.ResponseEntity(false, e.getMessage(), null);
		}
	}

	@PostMapping(path = "/eliminarArchivoPermisoForestal")
	@ApiOperation(value = "eliminarArchivoPermisoForestal", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity eliminarArchivoPermisoForestal(
			@RequestBody SolicitudSANArchivoEntity solicitudSANArchivoEntity) {
		log.info("PermisoForestalesController - eliminarArchivoPermisoForestal", solicitudSANArchivoEntity.toString());
		pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
		ResultClassEntity response;
		try {
			response = permisoForestalService.EliminarArchivo(solicitudSANArchivoEntity);
			if (!response.getSuccess()) {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			} else {
				log.info("PermisoForestalesController - eliminarArchivoPermisoForestal",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - eliminarArchivoPermisoForestal" + "Ocurrió un error :"
					+ e.getMessage());
			result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Danny Nazario [03-01-2022]
	 * @modificado:
	 * @descripción: { Lista Plan Manejo por filtro }
	 * @param: ParametroEntity
	 * @return: ResponseEntity<ResponseVO>
	 */
	@PostMapping(path = "/listarPorFiltroPlanManejo")
	@ApiOperation(value = "listarPorFiltroPlanManejo", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity registrarCronogramaActividadExcel(
			@RequestParam("nroDocumento") String nroDocumento, @RequestParam("codTipoPlan") String codTipoPlan) {
		log.info("PermisoForestalesController - registrarCronogramaActividadExcel");
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = permisoForestalService.listarPorFiltroPlanManejo(nroDocumento, codTipoPlan);
			if (result.getSuccess()) {
				log.info("PermisoForestalesController - registrarCronogramaActividadExcel",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - registrarCronogramaActividadExcel",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Danny Nazario [03-01-2022]
	 * @modificado:
	 * @descripción: { Registrar Permiso Forestal - Plan Manejo }
	 * @param: PermisoForestalPlanManejoEntity
	 */
	@PostMapping(path = "/registrarPermisoForestalPlanManejo")
	@ApiOperation(value = "registrarPermisoForestalPlanManejo", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity registrarPermisoForestalPlanManejo(@RequestBody List<PermisoForestalPlanManejoEntity> items) {
		log.info("PermisoForestalesController - registrarPermisoForestalPlanManejo", items.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = permisoForestalService.registrarPermisoForestalPlanManejo(items);

			if (result.getSuccess()) {
				log.info("PermisoForestalesController - registrarPermisoForestalPlanManejo",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - registrarPermisoForestalPlanManejo",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Danny Nazario [03-01-2022]
	 * @modificado:
	 * @descripción: { Listar Permiso Forestal - Plan Manejo }
	 * @param: PermisoForestalPlanManejoEntity
	 */
	@PostMapping(path = "/listarPermisoForestalPlanManejo")
	@ApiOperation(value = "listarPermisoForestalPlanManejo", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity listarPermisoForestalPlanManejo(@RequestBody PermisoForestalPlanManejoEntity item) {
		log.info("PermisoForestalesController - listarPermisoForestalPlanManejo", item.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = permisoForestalService.listarPermisoForestalPlanManejo(item);

			if (result.getSuccess()) {
				log.info("PermisoForestalesController - listarPermisoForestalPlanManejo",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - listarPermisoForestalPlanManejo",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Danny Nazario [03-01-2022]
	 * @modificado:
	 * @descripción: { Eliminar Permiso Forestal - Plan Manejo }
	 * @param: PermisoForestalPlanManejoEntity
	 */
	@PostMapping(path = "/eliminarPermisoForestalPlanManejo")
	@ApiOperation(value = "eliminarPermisoForestalPlanManejo", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity eliminarPlanManejoGeometriaPlanManejo(@RequestBody PermisoForestalPlanManejoEntity item) {
		log.info("PermisoForestalesController - eliminarPlanManejoGeometriaPlanManejo", item.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = permisoForestalService.eliminarPermisoForestalPlanManejo(item);

			if (result.getSuccess()) {
				log.info("PermisoForestalesController - eliminarPlanManejoGeometriaPlanManejo",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - eliminarPlanManejoGeometriaPlanManejo",
					"Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping(path = "/descargarPlantillaFormatoPermiso")
	@ApiOperation(value = "descargarPlantillaFormatoPermiso", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultArchivoEntity> descargarPlantillaFormatoPermiso() {
		log.info("PermisoForestalesController - descargarPlantillaFormatoPermiso");
		ResultArchivoEntity result = new ResultArchivoEntity();
		try {
			result = permisoForestalService.descargarPlantillaFormatoPermiso();
			if (result.getSuccess()) {
				log.info("PermisoForestalesController - descargarPlantillaFormatoPermiso",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception Ex) {
			log.error("PermisoForestalesController - descargarPlantillaFormatoPermiso",
					"Ocurrió un error al obtener en: " + Ex.getMessage());

			return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
		}
	}

	@GetMapping(path = "/descargarPlantillaResolAprobacion")
	@ApiOperation(value = "descargarPlantillaResolAprobacion", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultArchivoEntity> descargarPlantillaResolAprobacion() {
		log.info("PermisoForestalesController - descargarPlantillaResolAprobacion");
		ResultArchivoEntity result = new ResultArchivoEntity();
		try {
			result = permisoForestalService.descargarPlantillaResolAprobacion();
			if (result.getSuccess()) {
				log.info("PermisoForestalesController - descargarPlantillaResolAprobacion",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception Ex) {
			log.error("PermisoForestalesController - descargarPlantillaResolAprobacion",
					"Ocurrió un error al obtener en: " + Ex.getMessage());

			return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
		}
	}

	@GetMapping(path = "/descargarPlantillaResolDesAprobacion")
	@ApiOperation(value = "descargarPlantillaResolDesAprobacion", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultArchivoEntity> descargarPlantillaResolDesAprobacion() {
		log.info("PermisoForestalesController - descargarPlantillaResolDesAprobacion");
		ResultArchivoEntity result = new ResultArchivoEntity();
		try {
			result = permisoForestalService.descargarPlantillaResolDesAprobacion();
			if (result.getSuccess()) {
				log.info("PermisoForestalesController - descargarPlantillaResolDesAprobacion",
						"Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception Ex) {
			log.error("PermisoForestalesController - descargarPlantillaResolDesAprobacion",
					"Ocurrió un error al obtener en : " + Ex.getMessage());

			return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
		}
	}

	@PostMapping(path = "/permisoForestalActualizarRemitido")
	@ApiOperation(value = "permisoForestalActualizarRemitido", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> permisoForestalActualizarRemitido(
			@RequestBody PermisoForestalPlanManejoEntity obj) {
		log.info("PermisoForestalesController - permisoForestalActualizarRemitido", obj.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = permisoForestalService.permisoForestalActualizarRemitido(obj);
			if (!result.getSuccess()) {
				return new ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
			} else {
				log.info("PermisoForestalesController - permisoForestalActualizarRemitido",
						"Proceso realizado correctamente");
				return new ResponseEntity<>(result, HttpStatus.OK);
			}

		} catch (Exception Ex) {
			log.error("PermisoForestalesController - permisoForestalActualizarRemitido",
					"Ocurrió un error al obtener en : " + Ex.getMessage());

			return new ResponseEntity<>(result, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}


	@PostMapping(path = "/actualizarPermisoForestal")
	@ApiOperation(value = "actualizarPermisoForestal", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultArchivoEntity> actualizarPermisoForestal(@RequestBody PermisoForestalEntity request) {
		log.info("PermisoForestalesController - actualizarPermisoForestal", request.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = permisoForestalService.actualizarPermisoForestal(request);
			if (!result.getSuccess()) {
				return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
			} else {
				log.info("PermisoForestalesController - actualizarPermisoForestal", "Proceso realizado correctamente");
				return new ResponseEntity(result, HttpStatus.OK);
			}

		} catch (Exception Ex) {
			log.error("PermisoForestalesController - actualizarPermisoForestal",
					"Ocurrió un error al obtener en : " + Ex.getMessage());

			return new ResponseEntity(result, HttpStatus.FORBIDDEN);
		}
	}

	/**
	 * @autor: Wilfredo Elias [16-08-2022]
	 * @modificado:
	 * @descripción: {Actualizar Trámite PermisoForestal}
	 * @param:PermisoForestalEntity
	 */
	@PostMapping(path = "/actualizarTramitePermisoForestal")
	@ApiOperation(value = "actualizarTramitePermisoForestal", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity actualizarTramitePermisoForestal(@RequestBody PermisoForestalEntity request) {
		log.info("PermisoForestalesController - actualizarTramitePermisoForestal", request.toString());
		ResultClassEntity response = new ResultClassEntity();
		try {
			response = permisoForestalService.actualizarTramitePermisoForestal(request);
			if (response.getSuccess()) {
				log.info("PermisoForestalesController - actualizarTramitePermisoForestal",
						"Proceso realizado correctamente");
				return new ResponseEntity<>(response, HttpStatus.OK);
			} else {
				return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
			}

		} catch (Exception e) {
			log.error("PermisoForestalesController - actualizarTramitePermisoForestal" + "Ocurrió un error :"
					+ e.getMessage());
			response.setSuccess(Constantes.STATUS_ERROR);
			response.setMessage(Constantes.MESSAGE_ERROR_500);
			response.setStackTrace(Arrays.toString(e.getStackTrace()));
			response.setMessageExeption(e.getMessage());
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}

	@PostMapping(path = "/eliminarPermisoForestal")
	@ApiOperation(value = "eliminarPermisoForestal", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity eliminarPermisoForestal(@RequestBody PermisoForestalDto item) {
		log.info("PermisoForestalesController - eliminarPermisoForestal", item.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = permisoForestalService.eliminarPermisoForestal(item);

			if (result.getSuccess()) {
				log.info("PermisoForestalesController - eliminarPermisoForestal", "Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("PermisoForestalesController - eliminarPermisoForestal", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	


	@GetMapping(path = "/listarPermisoForestalTh")
	@ApiOperation(value = "Listar y/o Buscar(Filtrar) PermisoForestal", authorizations = {
			@Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public Pageable<List<PermisoForestalDto>> filtrar(
			@RequestParam(required = false) Integer idtTituloHabilitante,
			@RequestParam(required = false) String tipoPermiso,
			@RequestParam(required = false) String tipoPersona, 
			@RequestParam(required = false) String razonSocial,
			@RequestParam(required = false) String nombres, 
			@RequestParam(required = false) String codEstado,
			@RequestParam(required = false, defaultValue = "1") Long pageNumber, //
			@RequestParam(required = false, defaultValue = "10") Long pageSize,
			@RequestParam(required = false) String sortField,
			@RequestParam(required = false, defaultValue = "DESC") String sortType,
			@RequestParam(required = false) Integer idUsuarioRegistro, @RequestParam(required = false) String perfil)
			throws Exception {
		Page p = new Page(pageNumber, pageSize, sortField, sortType);
		log.info("PermisoForestalesController - listarPermisoForestalTh", idtTituloHabilitante, tipoPermiso, tipoPersona, razonSocial,
				nombres, codEstado, idUsuarioRegistro, p, perfil);
		try {
			Pageable<List<PermisoForestalDto>> response = permisoForestalService.filtrarPermiso(idtTituloHabilitante, tipoPermiso,
			tipoPersona, razonSocial, nombres, codEstado, idUsuarioRegistro, p,
			perfil);
			log.info("PermisoForestalesController - filtrar", "Proceso realizado correctamente");
			return response;
		} catch (Exception e) {
			log.error("PermisoForestalesController - filtrar", "Ocurrió un error :" + e.getMessage());
			throw new Exception(e);
		}
	}	
}

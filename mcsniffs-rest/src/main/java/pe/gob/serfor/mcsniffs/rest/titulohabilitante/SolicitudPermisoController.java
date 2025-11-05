package pe.gob.serfor.mcsniffs.rest.titulohabilitante;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.AreaRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.DocumentoRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.EliminarRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.SolicitadoRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.SolicitanteRequest;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.PermisoForestalService;
import pe.gob.serfor.mcsniffs.service.titulohabilitante.SolicitudPermisoService;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(Urls.solicitudPermiso.BASE)
public class SolicitudPermisoController {
	private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(SolicitudPermisoController.class);

	@Autowired
	private SolicitudPermisoService servicio;
	/**
	 * @autor: Joguer Tacas Misaico 2023-07-04
	 * @modificado:
	 * @descripción: {Insertar}
	 * @param: SolicitudPermisoRequest dto
	 */
	@PostMapping(path = "/guardar")
	@ApiOperation(value = "guardar", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> guardar(@RequestBody SolicitanteRequest dto, HttpServletRequest request) {
		log.info("SolicitudPermisoController - insertar", dto.toString());
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			String token =  request.getHeader("Authorization");
			resultado = servicio.guardar(dto,token);
			log.info("SolicitudPermisoController - insertar", "Proceso realizado correctamente");
			return new ResponseEntity<>(resultado, HttpStatus.OK);

		} catch (Exception Ex) {
			log.error("SolicitudPermisoController - insertar",
					"Ocurrió un error al guardar en : " + Ex.getMessage());

			return new ResponseEntity<>(resultado, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}

	/**
	 * @autor: Joguer Tacas Misaico 2023-07-04
	 * @modificado:
	 * @descripción: {Actualizar datos de solicitado}
	 * @param: Integer idPermisoForestal
	 */
	@PostMapping(path = "/actualizarsolicitado")
	@ApiOperation(value = "actualizarsolicitado", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> actualizarSolicitado(@RequestBody SolicitadoRequest obj) {
		log.info("PermisoForestalesController - actualizarsolicitado", obj.toString());
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			resultado = servicio.actualizarSolicitado(obj);
			log.info("PermisoForestalesController - actualizarsolicitado", "Proceso realizado correctamente");
			return new ResponseEntity<>(resultado, HttpStatus.OK);

		} catch (Exception Ex) {
			log.error("PermisoForestalesController - actualizarsolicitado",
					"Ocurrió un error al obtener en : " + Ex.getMessage());

			return new ResponseEntity<>(resultado, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}
	/**
	 * @autor: Joguer Tacas Misaico 2023-07-04
	 * @modificado:
	 * @descripción: {Actualizar area}
	 * @param: Integer idPermisoForestal
	 */
	@PostMapping(path = "/actualizararea")
	@ApiOperation(value = "actualizararea", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> actualizarArea(@RequestBody AreaRequest obj, HttpServletRequest request) {
		log.info("PermisoForestalesController - actualizararea", obj.toString());
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			String token =  request.getHeader("Authorization");
			resultado = servicio.actualizarArea(obj,token);
			log.info("PermisoForestalesController - actualizararea", "Proceso realizado correctamente");
			return new ResponseEntity<>(resultado, HttpStatus.OK);

		} catch (Exception Ex) {
			log.error("PermisoForestalesController - actualizararea",
					"Ocurrió un error al obtener en : " + Ex.getMessage());

			return new ResponseEntity<>(resultado, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}
	/**
	 * @autor: Joguer Tacas Misaico 2023-07-04
	 * @modificado:
	 * @descripción: {Insertar documento}
	 * @param: Integer idPermisoForestal
	 */
	@GetMapping(path = "/eliminar")
	@ApiOperation(value = "eliminar", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> eliminar(@RequestBody(required = true) EliminarRequest item) {
		log.info("PermisoForestalesController - eliminar", item.toString());
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			resultado = servicio.eliminar(item);
			log.info("PermisoForestalesController - eliminar", "Proceso realizado correctamente");
			return new ResponseEntity<>(resultado, HttpStatus.OK);

		} catch (Exception Ex) {
			log.error("PermisoForestalesController - eliminar",
					"Ocurrió un error al obtener en : " + Ex.getMessage());

			return new ResponseEntity<>(resultado, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}
	/**
	 * @autor: Joguer Tacas Misaico 2023-07-04
	 * @modificado:
	 * @descripción: {Insertar documento}
	 * @param: Integer idPermisoForestal
	 */
	@GetMapping(path = "/eliminargeometrias/{id}")
	@ApiOperation(value = "eliminargeometrias", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> eliminarGeometrias(@PathVariable(required = true) Integer id) {
		log.info("PermisoForestalesController - eliminarGeometrias", id.toString());
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			resultado = servicio.eliminarGeometrias(id);
			log.info("PermisoForestalesController - eliminarGeometrias", "Proceso realizado correctamente");
			return new ResponseEntity<>(resultado, HttpStatus.OK);

		} catch (Exception Ex) {
			log.error("PermisoForestalesController - eliminarGeometrias",
					"Ocurrió un error al obtener en : " + Ex.getMessage());

			return new ResponseEntity<>(resultado, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}
	/**
	 * @autor: Joguer Tacas Misaico 2023-07-04
	 * @modificado:
	 * @descripción: {Insertar documento}
	 * @param: Integer idPermisoForestal
	 */
	@PostMapping(path = "/insertardocumento")
	@ApiOperation(value = "insertardocumento", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> insertarDocumento(@RequestBody DocumentoRequest obj) {
		log.info("PermisoForestalesController - insertardocumento", obj.toString());
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			resultado = servicio.insertarDocumento(obj);
			log.info("PermisoForestalesController - insertardocumento", "Proceso realizado correctamente");
			return new ResponseEntity<>(resultado, HttpStatus.OK);

		} catch (Exception Ex) {
			log.error("PermisoForestalesController - insertardocumento",
					"Ocurrió un error al obtener en : " + Ex.getMessage());

			return new ResponseEntity<>(resultado, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}
	/**
	 * @autor: Joguer Tacas Misaico 2023-07-04
	 * @modificado:
	 * @descripción: {Insertar documento}
	 * @param: Integer idPermisoForestal
	 */
	@GetMapping(path = "/eliminardocumento/{id}")
	@ApiOperation(value = "eliminardocumento", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> eliminarDocumento(@PathVariable(required = true) Integer id) {
		log.info("PermisoForestalesController - insertardocumento", id.toString());
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			resultado = servicio.eliminarDocumento(id);
			log.info("PermisoForestalesController - eliminarDocumento", "Proceso realizado correctamente");
			return new ResponseEntity<>(resultado, HttpStatus.OK);

		} catch (Exception Ex) {
			log.error("PermisoForestalesController - eliminarDocumento",
					"Ocurrió un error al obtener en : " + Ex.getMessage());

			return new ResponseEntity<>(resultado, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}
	/**
	 * @autor: Joguer Tacas Misaico 2023-07-04
	 * @modificado:
	 * @descripción: {Obtener solicitud de permiso}
	 * @param: Integer idPermisoForestal
	 */
	@GetMapping(path = "/obtener/{id}")
	@ApiOperation(value = "obtener", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> obtener(@PathVariable(required = true) Integer id) {
		log.info("PermisoForestalesController - insertardocumento", id.toString());
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			resultado = servicio.obtener(id);
			log.info("PermisoForestalesController - obtener", "Proceso realizado correctamente");
			return new ResponseEntity<>(resultado, HttpStatus.OK);

		} catch (Exception Ex) {
			log.error("PermisoForestalesController - obtener",
					"Ocurrió un error al obtener en : " + Ex.getMessage());

			return new ResponseEntity<>(resultado, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}
	/**
	 * @autor: Joguer Tacas Misaico 2023-07-04
	 * @modificado:
	 * @descripción: {Buscar solicitudes de permiso}
	 * @param: Integer idPermisoForestal
	 */
	@GetMapping(path = "/buscar")
	@ApiOperation(value = "buscar", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> buscar(
			@RequestParam Integer tamanioPagina,
			@RequestParam Integer pagina,
			@RequestParam  String tipoPermiso,
			@RequestParam  String tipoPersona,
			@RequestParam  String nombres,
			@RequestParam  Integer id,
			@RequestParam  String estadoSolicitud
			) {
		log.info("PermisoForestalesController - insertardocumento", id.toString());
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			resultado = servicio.buscar(tamanioPagina, pagina, tipoPermiso, tipoPersona, nombres, id, estadoSolicitud);
			log.info("PermisoForestalesController - buscar", "Proceso realizado correctamente");
			return new ResponseEntity<>(resultado, HttpStatus.OK);

		} catch (Exception Ex) {
			log.error("PermisoForestalesController - buscar",
					"Ocurrió un error al obtener en : " + Ex.getMessage());

			return new ResponseEntity<>(resultado, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}
	/**
	 * @autor: Abner Valdez Huaraca 2024-12-06
	 * @modificado:
	 * @descripción: {eliminar persona por número de documento}
	 * @param: String documentnumber
	 */
	@GetMapping(path = "/eliminarpersona/{numerodocumento}")
	@ApiOperation(value = "eliminarpersona por número documento", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity<ResultClassEntity> eliminarPersona(@PathVariable(required = true) String numerodocumento) {
		log.info("SolicitudPermisoController - eliminarPersona", numerodocumento);
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			resultado = servicio.eliminarPersona(numerodocumento);
			log.info("SolicitudPermisoController - eliminarPersona", "Proceso realizado correctamente");
			return new ResponseEntity<>(resultado, HttpStatus.OK);

		} catch (Exception Ex) {
			log.error("SolicitudPermisoController - eliminarPersona",
					"Ocurrió un error al eliminar en : " + Ex.getMessage());

			return new ResponseEntity<>(resultado, HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}
}

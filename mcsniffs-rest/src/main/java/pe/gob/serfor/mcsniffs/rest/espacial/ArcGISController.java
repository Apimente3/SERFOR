package pe.gob.serfor.mcsniffs.rest.espacial;

import java.io.IOException;

import org.apache.logging.log4j.LogManager;
import org.locationtech.jts.geom.Geometry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.espacial.ArcGISService;
import pe.gob.serfor.mcsniffs.service.espacial.GeometriaService;
@RestController
@RequestMapping(Urls.arcgisserver.BASE)
public class ArcGISController {
	private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ArcGISController.class);
	@Autowired
	private ArcGISService servicio;
	/**
	 * @autor: Joguer Tacas Misaico [2023-07-31]
	 * @modificado:
	 * @descripción: {Permite Encontrar Geometrias de tipos de bosque}
	 * @param:String
	 */
	/*@PostMapping(
			  path = "/encontrartiposbosquepor",
			  consumes = {MediaType.APPLICATION_FORM_URLENCODED_VALUE})
	@ApiOperation(value = "Encontrar Geometrias de tipos de bosque", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity encontrarTiposBosquePor(@RequestParam("geometria") Geometry geometria, Integer srid) throws IOException {

		ResultClassEntity res = new ResultClassEntity<>();
		try {
			res = servicio.encontrarTiposBosquePor(geometria, srid);
			if (res.getSuccess() == true)
				return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(res);
			else
				return new ResponseEntity<>(res, HttpStatus.OK);
		} catch (Exception e) {
			log.error("ArcGISController - encontrarTiposBosquePor", "Ocurrió un error :" + e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}*/
	/**
	 * @autor: Joguer Tacas Misaico [2023-08-16]
	 * @modificado:
	 * @descripción: {Permite Encontrar Geometrias de tipos de bosque}
	 * @param:String
	 */
	@PostMapping(
			  path = "/encontrartiposbosquepor",
			  consumes = {MediaType.APPLICATION_FORM_URLENCODED_VALUE})
	@ApiOperation(value = "Encontrar Geometrias de tipos de bosque", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity encontrarTiposBosquePor(@RequestParam("geometrias") Geometry[] geometrias, Integer srid) throws IOException {

		ResultClassEntity res = new ResultClassEntity<>();
		try {
			res = servicio.encontrarTiposBosquePor(geometrias, srid);
			if (res.getSuccess() == true)
				return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(res);
			else
				return new ResponseEntity<>(res, HttpStatus.OK);
		} catch (Exception e) {
			log.error("ArcGISController - encontrarTiposBosquePor", "Ocurrió un error :" + e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	/**
	 * @autor: Joguer Tacas Misaico [2023-08-16]
	 * @modificado:
	 * @descripción: {Permite Encontrar Geometrias de tipos de bosque}
	 * @param:String
	 */
	@PostMapping(
			  path = "/encontrartiposbosquepor2",
			  consumes = {MediaType.APPLICATION_FORM_URLENCODED_VALUE})
	@ApiOperation(value = "Encontrar Geometrias de tipos de bosque", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity encontrarTiposBosquePor2(@RequestParam("geometrias") Geometry[] geometrias, Integer srid,Integer sridOriginal) throws IOException {

		ResultClassEntity res = new ResultClassEntity<>();
		try {
			res = servicio.encontrarTiposBosquePor2(geometrias, srid,sridOriginal);
			if (res.getSuccess() == true)
				return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(res);
			else
				return new ResponseEntity<>(res, HttpStatus.OK);
		} catch (Exception e) {
			log.error("ArcGISController - encontrarTiposBosquePor", "Ocurrió un error :" + e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	/**
	 * @autor: Joguer Tacas Misaico [2023-08-16]
	 * @modificado:
	 * @descripción: {Permite Encontrar Geometrias de tipos de bosque}
	 * @param:String
	 */
	@PostMapping(path = "/econtrarcontratopor", consumes = { MediaType.APPLICATION_FORM_URLENCODED_VALUE })
	@ApiOperation(value = "Encontrar contratos", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity encontrarContratoPor(@RequestParam("contrato") String contrato, @RequestParam("tipo") String tipo)
			throws IOException {

		ResultClassEntity res = new ResultClassEntity<>();
		try {
			res = servicio.econtrarContratoPor(contrato, tipo);
			if (res.getSuccess() == true)
				return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(res);
			else
				return new ResponseEntity<>(res, HttpStatus.OK);
		} catch (Exception e) {
			log.error("ArcGISController - econtrarcontratopor", "Ocurrió un error :" + e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
}

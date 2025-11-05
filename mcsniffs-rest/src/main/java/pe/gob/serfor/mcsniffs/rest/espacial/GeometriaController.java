package pe.gob.serfor.mcsniffs.rest.espacial;

import java.io.IOException;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.geotools.feature.FeatureCollection;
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
import org.springframework.web.multipart.MultipartFile;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.dto.espacial.FeatureRequest;
import pe.gob.serfor.mcsniffs.dto.espacial.TopologiaRquest;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.espacial.GeometriaService;
import pe.gob.serfor.mcsniffs.service.types.SpatialRelationshipType;
import pe.gob.serfor.mcsniffs.service.types.TipoFormato;
import pe.gob.serfor.mcsniffs.service.types.ValidGeometryType;
import pe.gob.serfor.mcsniffs.service.types.ValidSpatialReferenceType;

@RestController
@RequestMapping(Urls.geometria.BASE)
public class GeometriaController {
	private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(GeometriaController.class);
	@Autowired
	private GeometriaService servicio;

	/**
	 * @autor: Joguer Tacas Misaico [2023-07-12]
	 * @modificado:
	 * @descripción: {Permite procesar archivos que contienen datos espaciales}
	 * @param:MultiPartFile
	 * @param: TipoFormato
	 */
	@PostMapping("/procesararchivoespacialcomplejo")
	@ApiOperation(value = "Procesar Archivo Shapefile", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity procesaArchivoEspacial(@RequestParam("file") MultipartFile archivo, TipoFormato tipoFormato,
			ValidSpatialReferenceType tipoSistemaReferencial, ValidGeometryType tipoValido, Integer sridSalida,
			Boolean validarContenido) throws IOException {

		ResultClassEntity<Object> res = new ResultClassEntity<>();
		try {
			res = servicio.procesarArchivoEspacial(archivo, tipoFormato, tipoSistemaReferencial, tipoValido, sridSalida,
					validarContenido);
			if (res.getSuccess())
				return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(res.getData());
			else
				return new ResponseEntity<>(res, HttpStatus.OK);
		} catch (Exception e) {
			log.error("GeometriaController - procesaArchivoEspacial", "Ocurrió un error :" + e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Joguer Tacas Misaico [2023-07-12]
	 * @modificado:
	 * @descripción: {Permite procesar archivos que contienen datos espaciales}
	 * @param:MultiPartFile
	 * @param: TipoFormato
	 */
	@PostMapping("/procesararchivo2")
	@ApiOperation(value = "Procesar Archivo", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity procesaArchivo2(@RequestParam("file") MultipartFile archivo, TipoFormato tipoFormato,
			Integer sridSalida) throws IOException {

		ResultClassEntity<Object> res = new ResultClassEntity<>();
		try {
			res = servicio.procesarArchivo2(archivo, tipoFormato, sridSalida);
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(res);
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - procesaArchivo", "Ocurrió un error :" + e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

		/**
	 * @autor: Abner Valde Huaraca [05-09-2024]
	 * @modificado:
	 * @descripción: {Permite procesar archivos .zip más de una capa, que contienen datos espaciales }
	 * @param:MultiPartFile
	 * @param: TipoFormato
	 */
	@PostMapping("/procesarArchivoMultiple")
	@ApiOperation(value = "Procesar Archivo", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity procesarArchivoMultiple(@RequestParam("file") MultipartFile archivo, TipoFormato tipoFormato,
			Integer sridSalida) throws IOException {

		ResultClassEntity<Object> res = new ResultClassEntity<>();
		try {
			res = servicio.procesarArchivoMultiple(archivo, tipoFormato, sridSalida);
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(res);
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - procesaArchivo", "Ocurrió un error :" + e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Joguer Tacas Misaico [2023-07-12]
	 * @modificado:
	 * @descripción: {Permite procesar archivos que contienen datos espaciales}
	 * @param:MultiPartFile
	 * @param: TipoFormato
	 */
	@PostMapping("/procesararchivo")
	@ApiOperation(value = "Procesar Archivo", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity procesaArchivo(@RequestParam("file") MultipartFile archivo, TipoFormato tipoFormato,
			Integer sridSalida) throws IOException {

		ResultClassEntity<Object> res = new ResultClassEntity<>();
		try {
			res = servicio.procesarArchivo(archivo, tipoFormato, sridSalida);
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(res);
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - procesaArchivo", "Ocurrió un error :" + e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Joguer Tacas Misaico [2023-07-31]
	 * @modificado:
	 * @descripción: {Permite procesar archivos que contienen datos espaciales}
	 * @param:String
	 */
	@PostMapping(path = "/proyectargeojson", consumes = { MediaType.APPLICATION_FORM_URLENCODED_VALUE })
	@ApiOperation(value = "Proyectar featurecollection", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity proyectarGeojson(@RequestParam("data") FeatureCollection data, Integer sridSalida)
			throws IOException {

		ResultClassEntity<Object> res = new ResultClassEntity<>();
		try {
			res = servicio.proyectarGeojson(data, sridSalida);
			if (res.getSuccess())
				return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(res.getData());
			else
				return new ResponseEntity<>(res, HttpStatus.OK);
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - proyectarGeojson", "Ocurrió un error :" + e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Joguer Tacas Misaico [2023-07-31]
	 * @modificado:
	 * @descripción: {Permite exportar geojson a shapefile}
	 * @param:String
	 */
	@PostMapping(path = "/geojson2shapefile", consumes = { MediaType.APPLICATION_FORM_URLENCODED_VALUE })
	@ApiOperation(value = "Permite exportar geojson a shapefile", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity geoJson2Shapefile(@RequestParam("data") FeatureCollection data) throws IOException {

		ResultClassEntity<byte[]> res = new ResultClassEntity<>();
		try {
			res = servicio.geoJson2Shapefile(data);
			if (res.getSuccess())
				return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(res.getData());
			else
				return new ResponseEntity<>(res, HttpStatus.OK);
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - geoJson2Shapefile", "Ocurrió un error :" + e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			return new ResponseEntity<>(res, HttpStatus.OK);
		}
	}

	/**
	 * @autor: Joguer Tacas Misaico [2023-07-12]
	 * @modificado:
	 * @descripción: {Permite calcular el área de una geometría}
	 * @param:MultiPartFile
	 * @param: TipoFormato
	 */
	@PostMapping(path = "/calculararea", consumes = { MediaType.APPLICATION_FORM_URLENCODED_VALUE })
	@ApiOperation(value = "Procesar Archivo Shapefile", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity calcularArea(@RequestParam("geometria") Geometry geometria, int srid) throws IOException {

		ResultClassEntity<Double> res = new ResultClassEntity<>();
		try {
			res = servicio.calcularArea(geometria, srid);
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(res);
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - calculararea", "Ocurrió un error :" + e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Joguer Tacas Misaico [2023-07-12]
	 * @modificado:
	 * @descripción: {Permite calculaar el área de una geometría}
	 * @param:MultiPartFile
	 * @param: TipoFormato
	 */
	@PostMapping(path = "/proyectargeometria", consumes = { MediaType.APPLICATION_FORM_URLENCODED_VALUE })
	@ApiOperation(value = "Proyectar", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity proyectarGeometria(@RequestParam("geometria") Geometry geometria, int srid, int sridSalida)
			throws IOException {

		ResultClassEntity<Geometry> res = new ResultClassEntity<>();
		try {
			res = servicio.proyectarGeometria(geometria, srid, sridSalida);
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(res);
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - proyectarGeometria", "Ocurrió un error :" + e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Joguer Tacas Misaico [2023-07-12]
	 * @modificado:
	 * @descripción: {Permite calculaar el área de una geometría}
	 * @param:MultiPartFile
	 * @param: TipoFormato
	 */
	@PostMapping(path = "/proyectargeometrias", consumes = { MediaType.APPLICATION_FORM_URLENCODED_VALUE })
	@ApiOperation(value = "Proyectar", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity proyectarGeometrias(@RequestParam("geometrias") Geometry[] geometrias, int srid,
			int sridSalida) throws IOException {

		ResultClassEntity<Geometry[]> res = new ResultClassEntity<>();
		try {
			res = servicio.proyectarGeometrias(geometrias, srid, sridSalida);
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(res);
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - proyectarGeometrias", "Ocurrió un error :" + e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Abner Valdez H. [2023-08-07]
	 * @modificado:
	 * @descripción: {Permite realizar validaciones topológicas}
	 * @param:MultiPartFile
	 * @param: Geometry
	 */
	@PostMapping(path = "/validaciontopologica", consumes = { MediaType.APPLICATION_FORM_URLENCODED_VALUE })
	@ApiOperation(value = "validacionTopologica", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity validacionTopologica(@RequestParam("geometrias1") Geometry geometrias1[],
			@RequestParam("geometrias2") Geometry[] geometrias2, int srid, SpatialRelationshipType tipo)
			throws IOException {

		ResultClassEntity<Boolean[]> res = new ResultClassEntity<>();
		try {
			res = servicio.validacionTopologicas(geometrias1, geometrias2, srid, tipo);
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(res);
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - validacionTopologica", "Ocurrió un error :" + e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Joguer Tacas Misaico. [2023-08-07]
	 * @modificado:
	 * @descripción: {Permite realizar validaciones topológicas}
	 * @param:MultiPartFile
	 * @param: Geometry
	 */
	@PostMapping(path = "/topologia")
	@ApiOperation(value = "topologia", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity topologia(@RequestBody TopologiaRquest topologia)
			throws IOException {

		ResultClassEntity res = new ResultClassEntity<>();
		try {
			res = servicio.topologia(topologia.getFeatures1(), topologia.getFeatures2(), topologia.getSRID(), SpatialRelationshipType.INTERSECT);
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(res);
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - topología", "Ocurrió un error :" + e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
	 * @autor: Joguer Tacas Misaico [2023-07-12]
	 * @modificado:
	 * @descripción: {Permite procesar archivos que contienen datos espaciales}
	 * @param:MultiPartFile
	 * @param: TipoFormato
	 */
	@PostMapping("/procesargdb")
	@ApiOperation(value = "Procesar Archivo", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity procesarGdb(@RequestParam("file") MultipartFile archivo, TipoFormato tipoFormato,
			String[] capas, Integer sridSalida) throws IOException {

		ResultClassEntity<Object> res = new ResultClassEntity<>();
		try {
			res = servicio.procesarGdb(archivo, tipoFormato, capas, sridSalida);
			return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(res);
		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - procesarGdb", "Ocurrió un error :" + e.getMessage());
			res.setSuccess(Constantes.STATUS_ERROR);
			res.setMessage(Constantes.MESSAGE_ERROR_500);
			return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
}

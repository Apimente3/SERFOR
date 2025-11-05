package pe.gob.serfor.mcsniffs.rest.titulohabilitante;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pe.gob.serfor.mcsniffs.dto.planmanejo.PropiedadRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.VerticeRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.TituloHabilitanteAreaDTO;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Contrato.ContratoArchivoDto;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.rest.AbstractRestController;
import pe.gob.serfor.mcsniffs.service.titulohabilitante.TituloHabilitanteService;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping(Urls.tituloHabilitanteArea.BASE)
public class TituloHabilitanteAreaController  extends AbstractRestController {
    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(TituloHabilitanteAreaController.class);
    @Autowired
    TituloHabilitanteService service;
    @GetMapping(path = "/encontrardetallegeometrias/{id}")
    @ApiOperation(value = "listar area por ID de Titulo Habilitante", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity encontrarDetalleGeometrias(@PathVariable(name = "id") Integer id) {
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = service.encontrarDetalleGeometrias(id);
            log.info("tituloHabilitante- listarInformacionTH", "Proceso realizado correctamente");

            return new org.springframework.http.ResponseEntity(response, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("tituloHabilitante- listarInformacionTH"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity(response,HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/guardargeometria")
    @ApiOperation(value = "Insertar area de Titulo Habilitante", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity guardarGeometria(@Valid @RequestBody TituloHabilitanteAreaDTO tituloHabilitanteAreaDTO, HttpServletRequest request) {
		String token =  request.getHeader("Authorization");
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = service.guardarGeometria(tituloHabilitanteAreaDTO, token);
            log.info("tituloHabilitante- guardargeometria", "Proceso realizado correctamente");

            return new org.springframework.http.ResponseEntity(response, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("tituloHabilitante- guardargeometria"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity(response,HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }


    /**
     * @autor: Abner Valdez [03-08-2023]
     * @modificado: 
     * @descripción: {Obtener geometrias por idcontratos}
     * @param:idsContrato
     */
    @PostMapping(path = "/listarGeometria")
    @ApiOperation(value = "Listar Geometrias por Ids TituloHabilitante", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarGeometria(@RequestBody ContratoArchivoDto dto) {
        log.info("TituloHabilitanteAreaController - listarGeometria", dto.getPrefijo());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result =  service.listarGeometria(dto.getPrefijo());

            if (result.getSuccess()) {
                log.info("TituloHabilitanteAreaController - listarGeometria", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("TituloHabilitanteAreaController - listarGeometria", "Ocurrió un error :" + e.getMessage());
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
    @GetMapping(path = "/encontrargeometrias2")
    @ApiOperation(value = "Listar Geometrias por Ids TituloHabilitante", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity encontrarGeometrias2(@RequestParam("ids") int[] ids,  @RequestParam("independiente") Boolean independiente) {
        log.info("TituloHabilitanteAreaController - encontrarGeometrias2", ids);
        ResultClassEntity result = new ResultClassEntity();
        try {
            result =  service.encontrarGeometrias(ids, independiente);
                log.info("TituloHabilitanteAreaController - encontrarGeometrias2", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

          } catch (Exception e) {
            log.error("TituloHabilitanteAreaController - encontrarGeometrias2", "Ocurrió un error :" + e.getMessage());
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
	public ResponseEntity encontrarVerticesPor(Integer id, String tipoGeometria) {
		log.info("PlanManejoGeometriaController - encontrarVertices", id.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.encontrarVerticesPor(id, tipoGeometria);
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
	 * @autor: Joguer Tacas Misaico [2023-08-25]
	 * @modificado:
	 * @descripción: {Obtener vértices por filtros}
	 * @param:idPlanManejo
	 * @param:tipoGeometria
	 */
	@GetMapping(path = "/encontrarverticesporplanmanejo")
	@ApiOperation(value = "encontrarverticesporplanmanejo", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity encontrarVerticesPorPlanManejo(Integer id, String tipoGeometria) {
		log.info("PlanManejoGeometriaController - encontrarverticesporplanmanejo", id.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.encontrarVerticesPorPlanManejo(id, tipoGeometria);
			log.info("PlanManejoGeometriaController - encontrarverticesporplanmanejo", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			log.error("PlanManejoGeometriaController - encontrarverticesporplanmanejo", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
     * @autor: Abner Valdez H. [2024-02-28]
     * @modificado: 
     * @descripción: {Obtener titulo habilitante para remitir a Serfor por idPlanManejo}
     * @param:idPlanManejo
     */
    @GetMapping(path = "/obtenerTHparaGeoforestal")
    @ApiOperation(value = "Obtener titulo habilitante para remitir a Serfor por idPlanManejo", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity obtenerTHparaGeoforestal(@RequestParam("idPlanManejo") int idPlanManejo) {
        log.info("TituloHabilitanteAreaController - obtenerTHparaGeoforestal", idPlanManejo);
        ResultClassEntity result = new ResultClassEntity();
        try {
            result =  service.obtenerTHparaGeoforestal(idPlanManejo);
                log.info("TituloHabilitanteAreaController - obtenerTHparaGeoforestal", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

          } catch (Exception e) {
            log.error("TituloHabilitanteAreaController - encontrarGeometrias2", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
	 * @autor: Abner Valdez Huaraca [08-12-2024]
	 * @modificado:
	 * @descripción: {Actualizar propiedades por filtros }
	 * @param:List<VerticeRequest>
	 */
	@PostMapping(path = "/actualizarpropiedades")
	@ApiOperation(value = "actualizarpropiedades", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity actualizarPropiedades(@RequestBody List<PropiedadRequest> dtos) {
		log.info("TituloHabilitanteAreaController - actualizarPropiedades", dtos.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.actualizarPropiedades(dtos);

			if (result.getSuccess()) {
				log.info("TituloHabilitanteAreaController - actualizarPropiedades", "Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

			} else {
				return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception e) {
			log.error("TituloHabilitanteAreaController - actualizarPropiedades", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
}

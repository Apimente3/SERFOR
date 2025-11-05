package pe.gob.serfor.mcsniffs.rest;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import org.apache.logging.log4j.LogManager;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.ProcesoPostulacion.ProcesoPostulacionDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.InformacionGeneralDto;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.gob.serfor.mcsniffs.service.InformacionGeneralService;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping(Urls.informacionGeneral.BASE)
public class InformacionGeneralController extends AbstractRestController {
	private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(InformacionGeneralController.class);

	@Autowired
	private InformacionGeneralService informacionGeneralService;

	@PostMapping(path = "/listarInfGeneralResumido")
	@ApiOperation(value = "listarInfGeneralResumido" , authorizations = {@Authorization(value="JWT")})
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity listarInfGeneralResumido(@RequestBody InfGeneralEntity param){
		log.info("InformacionGeneralController - listarInfGeneralResumido", param.toString());
		try{
			log.info("InformacionGeneralController - listarInfGeneralResumido", "Proceso realizado correctamente");
			return  new ResponseEntity (true, "ok", informacionGeneralService.listarInfGeneralResumido(param));
		}catch (Exception e){
			log.error("InformacionGeneralController -listarInfGeneralResumido", "Ocurrió un error :" + e.getMessage());
			return new ResponseEntity(false,e.getMessage(),null);
		}
	}

	@PostMapping(path = "/ListaPlanManejoPorContratoObtenerList")
	@ApiOperation(value = "Obtener Listado Plan Manejo por Contrato", authorizations = @Authorization(value = "JWT"))
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
	public ResultClassEntity<List<PlanManejoAppEntity>> ListaPlanManejoPorContratoObtenerList(
			@RequestBody InformacionGeneralContratoTH data) {
				log.info("InformacionGeneralController - ListaPlanManejoPorContratoObtenerList", data.toString());
		try {
			log.info("InformacionGeneralController - ListaPlanManejoPorContratoObtenerList", "Proceso realizado correctamente");
			return informacionGeneralService.ListaPlanManejoPorContratoObtenerBody(data);
		} catch (Exception ex) {
			ResultClassEntity<List<PlanManejoAppEntity>> result = new ResultClassEntity<>();
			log.error("InformacionGeneralController -ListaPlanManejoPorContratoObtenerList", "Ocurrió un error :" + ex.getMessage());
			
			result.setSuccess(false);
			result.setData(null);
			return result;
		}
	}

	 /**
     * @autor: Carlos Tang [15-03-2023]
     * @modificado:
     * @descripción: {Lista de la informacion general}
     * @param:ProcesoOfertaRequestEntity
     */

	@PostMapping(path = "/listarInformacionGeneral")
    @ApiOperation(value = "Cargar Archivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> listarInformacionGeneral(@RequestBody InformacionGeneralDtoInput informacionGeneralDtoInput){
        log.info("InformacionGeneralController - listaInformacionGeneral",informacionGeneralDtoInput.toString());
        ResultClassEntity lst_po = new ResultClassEntity();
        try {
                log.info("InformacionGeneralController - listaInformacionGeneral", "Proceso realizado correctamente");
                return  new ResponseEntity (true, "ok", informacionGeneralService.listarInformacionGeneral(informacionGeneralDtoInput));

        } catch (Exception e){
            log.error("InformacionGeneralController -listaInformacionGeneral", "Ocurrió un error :" + e.getMessage());
			return new ResponseEntity(false,e.getMessage(),null);
        }
    }
	
	@PostMapping(path = "/registrarInformacionGeneralArchivo")
	@ApiOperation(value = "Registrar Información General", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity<ResultClassEntity<InformacionGeneralDto>> registrarPlanManejoArchivo(
			@RequestBody InformacionGeneralDto dto) {
		log.info("InformacionGeneralController - registrarInformacionGeneral",dto.toString());
        ResultClassEntity<InformacionGeneralDto> response = new ResultClassEntity<>();
		try {
			response = informacionGeneralService.guardar(dto);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("InformacionGeneralController - registrarInformacionGeneral","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("InformacionGeneralController - registrarInformacionGeneral "+"Ocurrió un error :"+ e.getMessage());
            response.setError(Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
	}

	@PostMapping(path = "/registrarInformacionGeneralAreaBosqueProd")
	@ApiOperation(value = "Registrar Información General", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity<ResultClassEntity<InformacionGeneralDto>> registrarInformacionGeneralAreaBosqueProd(
			@RequestBody InformacionGeneralDto dto) {
		log.info("InformacionGeneralController - registrarInformacionGeneralAreaBosqueProd",dto.toString());
		ResultClassEntity<InformacionGeneralDto> response = new ResultClassEntity<>();
		try {
			response = informacionGeneralService.registrarInformacionGeneralAreaBosqueProd(dto);
			if (!response.getSuccess()) {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			} else {
				log.info("InformacionGeneralController - registrarInformacionGeneralAreaBosqueProd","Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			}
		}catch (Exception e){
			log.error("InformacionGeneralController - registrarInformacionGeneralAreaBosqueProd "+"Ocurrió un error :"+ e.getMessage());
			response.setError(Constantes.MESSAGE_ERROR_500, e);
			return new org.springframework.http.ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/registrarInformacionGeneralAreaUMF")
	@ApiOperation(value = "Registrar Información General", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity<ResultClassEntity<InformacionGeneralDto>> registrarInformacionGeneralAreaUMF(
			@RequestBody InformacionGeneralDto dto) {
		log.info("InformacionGeneralController - registrarInformacionGeneralAreaUMF",dto.toString());
		ResultClassEntity<InformacionGeneralDto> response = new ResultClassEntity<>();
		try {
			response = informacionGeneralService.registrarInformacionGeneralAreaUMF(dto);
			if (!response.getSuccess()) {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			} else {
				log.info("InformacionGeneralController - registrarInformacionGeneralAreaUMF","Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			}
		}catch (Exception e){
			log.error("InformacionGeneralController - registrarInformacionGeneralAreaUMF "+"Ocurrió un error :"+ e.getMessage());
			response.setError(Constantes.MESSAGE_ERROR_500, e);
			return new org.springframework.http.ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/registrarInformacionGeneralDatosArbolesSuperficie")
	@ApiOperation(value = "Registrar Información General", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity<ResultClassEntity<InformacionGeneralDto>> registrarInformacionGeneralDatosArbolesSuperficie(
			@RequestBody InformacionGeneralDto dto) {
		log.info("InformacionGeneralController - registrarInformacionGeneralDatosArbolesSuperficie",dto.toString());
		ResultClassEntity<InformacionGeneralDto> response = new ResultClassEntity<>();
		try {
			response = informacionGeneralService.registrarInformacionGeneralDatosArbolesSuperficie(dto);
			if (!response.getSuccess()) {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			} else {
				log.info("InformacionGeneralController - registrarInformacionGeneralDatosArbolesSuperficie","Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			}
		}catch (Exception e){
			log.error("InformacionGeneralController - registrarInformacionGeneralDatosArbolesSuperficie "+"Ocurrió un error :"+ e.getMessage());
			response.setError(Constantes.MESSAGE_ERROR_500, e);
			return new org.springframework.http.ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/registrarInformacionGeneralDuracion")
	@ApiOperation(value = "Registrar Información General", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity<ResultClassEntity<InformacionGeneralDto>> registrarInformacionGeneralDuracion(
			@RequestBody InformacionGeneralDto dto) {
		log.info("InformacionGeneralController - registrarInformacionGeneralDuracion",dto.toString());
		ResultClassEntity<InformacionGeneralDto> response = new ResultClassEntity<>();
		try {
			response = informacionGeneralService.registrarInformacionGeneralDuracion(dto);
			if (!response.getSuccess()) {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			} else {
				log.info("InformacionGeneralController - registrarInformacionGeneralDuracion","Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			}
		}catch (Exception e){
			log.error("InformacionGeneralController - registrarInformacionGeneralDuracion "+"Ocurrió un error :"+ e.getMessage());
			response.setError(Constantes.MESSAGE_ERROR_500, e);
			return new org.springframework.http.ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	@PostMapping(path = "/registrarInformacionGeneralComplementario")
	@ApiOperation(value = "Registrar Información General", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public org.springframework.http.ResponseEntity<ResultClassEntity<InformacionGeneralDto>> registrarInformacionGeneralComplementario(
			@RequestBody InformacionGeneralDto dto) {
		log.info("InformacionGeneralController - registrarInformacionGeneralComplementario",dto.toString());
		ResultClassEntity<InformacionGeneralDto> response = new ResultClassEntity<>();
		try {
			response = informacionGeneralService.registrarInformacionGeneralComplementario(dto);
			if (!response.getSuccess()) {
				return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
			} else {
				log.info("InformacionGeneralController - registrarInformacionGeneralComplementario","Proceso realizado correctamente");
				return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
			}
		}catch (Exception e){
			log.error("InformacionGeneralController - registrarInformacionGeneralComplementario "+"Ocurrió un error :"+ e.getMessage());
			response.setError(Constantes.MESSAGE_ERROR_500, e);
			return new org.springframework.http.ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

}

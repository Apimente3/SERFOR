package pe.gob.serfor.mcsniffs.rest.planmanejo;

import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.dto.BaseDTO;
import pe.gob.serfor.mcsniffs.dto.planmanejo.*;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.rest.BaseController;
import pe.gob.serfor.mcsniffs.service.planmanejo.InventarioCensoForestalService;

import javax.servlet.http.HttpServletRequest;

import static pe.gob.serfor.mcsniffs.dto.BaseDTO.fromString;

@RestController("NuevoInventarioCensoForestalController")
@RequestMapping(Urls.inventarioCensoForestal2.BASE)
public class InventarioCensoForestalController extends BaseController {
	private static final org.apache.logging.log4j.Logger log = LogManager
			.getLogger(InventarioCensoForestalController.class);
	@Autowired
	InventarioCensoForestalService service;

	@PostMapping(path = "/validardata")
	@ApiOperation(value = "validardata", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	@Transactional(timeout = 120)
	public ResponseEntity validarData(@RequestBody InventarioCensoForestalValidarRequest dto) {
		log.info("InventarioCensoForestalController - validarData", dto.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.validarData(dto);
			log.info("InventarioCensoForestalController - validarData", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			log.error("InventarioCensoForestalController - validarData", " uOcurrión error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/importar")
	@ApiOperation(value = "importar", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity importar(@RequestParam("file") MultipartFile file, @RequestParam("item") String item) {

		log.info("InventarioCensoForestalController - importar", item.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			EspacialRequest dto = EspacialRequest.<EspacialRequest>fromString(item);
			result = service.importar(file, dto);
			log.info("InventarioCensoForestalController - importar", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			log.error("InventarioCensoForestalController - importar", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/importardema")
	@ApiOperation(value = "importardema", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity importardema(
			@RequestParam("file") MultipartFile file,
			@RequestParam("item") String item,
			@RequestParam("tipodocumento") String tipodocumento,
			@RequestParam("codigoruta") String codigoruta,
			@RequestParam("codigotipo") String codigotipo) {

		log.info("InventarioCensoForestalController - importardema", item.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			EspacialRequest dto = EspacialRequest.<EspacialRequest>fromString(item);
			result = service.importarDema(file, dto, tipodocumento, codigoruta, codigotipo);
			log.info("InventarioCensoForestalController - importardema", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			log.error("InventarioCensoForestalController - importardema", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/cargaCensoExcel")
	@ApiOperation(value = "importardema", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity cargaCensoExcel(
			@RequestParam("file") MultipartFile file,
			@RequestParam("item") String item,
			@RequestParam("tipodocumento") String tipodocumento,
			@RequestParam("codigoruta") String codigoruta,
			@RequestParam("codigotipo") String codigotipo,
			@RequestParam("tipoPlan") String tipoPlan,
			HttpServletRequest request) {

		log.info("InventarioCensoForestalController - importardema", item.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			String token= request.getHeader("Authorization");
			EspacialRequest dto = EspacialRequest.<EspacialRequest>fromString(item);
			result = service.cargaCensoExcel(file, dto, tipodocumento, codigoruta, codigotipo,tipoPlan,token);
			log.info("InventarioCensoForestalController - importardema", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			log.error("InventarioCensoForestalController - importardema", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/cargaCensoExcelNOMAD")
	@ApiOperation(value = "cargaCensoExcelNOMAD", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity cargaCensoExcelNOMAD(
			@RequestParam("file") MultipartFile file,
			@RequestParam("item") String item,
			@RequestParam("tipodocumento") String tipodocumento,
			@RequestParam("codigoruta") String codigoruta,
			@RequestParam("codigotipo") String codigotipo,
			@RequestParam("tipoPlan") String tipoPlan) {

		log.info("InventarioCensoForestalController - cargaCensoExcelNOMAD", item.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			EspacialRequest dto = EspacialRequest.<EspacialRequest>fromString(item);
			result = service.cargaCensoExcelNOMAD(file, dto, tipodocumento, codigoruta, codigotipo,tipoPlan);
			log.info("InventarioCensoForestalController - cargaCensoExcelNOMAD", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			log.error("InventarioCensoForestalController - cargaCensoExcelNOMAD", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/validarImportar")
	@ApiOperation(value = "validarImportar", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity validarImportar(@RequestParam("file") MultipartFile file, @RequestParam("item") String item,
			@RequestPart("validar") String validar) {

		log.info("InventarioCensoForestalController - importar item", item.toString());
		log.info("InventarioCensoForestalController - importar validarDto", validar.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			EspacialRequest dto = EspacialRequest.<EspacialRequest>fromString(item);
			InventarioCensoForestalValidarRequest validaciones = new ObjectMapper().readValue(validar,
					InventarioCensoForestalValidarRequest.class);
			result = service.validarImportar(file, dto, validaciones);
			log.info("InventarioCensoForestalController - importar 1", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			System.out.println(e);
			log.error("InventarioCensoForestalController - importar 2", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/validarImportarPmfi")
	@ApiOperation(value = "validarImportarPmfi", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity validarImportarPmfi(@RequestParam("file") MultipartFile file, @RequestParam("item") String item,
										  @RequestPart("validar") String validar) {

		log.info("InventarioCensoForestalController - importar item", item.toString());
		log.info("InventarioCensoForestalController - importar validarDto", validar.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			EspacialRequest dto = EspacialRequest.<EspacialRequest>fromString(item);
			InventarioCensoForestalValidarRequest validaciones = new ObjectMapper().readValue(validar,
					InventarioCensoForestalValidarRequest.class);
			result = service.validarImportarPMFI(file, dto, validaciones);
			log.info("InventarioCensoForestalController - importar 1", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			System.out.println(e);
			log.error("InventarioCensoForestalController - importar 2", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}



	@PostMapping(path = "/encontrarpor")
	@ApiOperation(value = "encontrarpor", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity encontrarPor(@RequestBody InventarioCensoForestalQueryRequest dto) {
		log.info("InventarioCensoForestalController - encontrarpor", dto.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.encontrarPor(dto);
			log.info("InventarioCensoForestalController - encontrarpor", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			log.error("InventarioCensoForestalController - encontrarpor", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/encontrardatapor")
	@ApiOperation(value = "encontrardatapor", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity encontrarDataPor(@RequestBody InventarioCensoForestalQueryRequest dto) {
		log.info("InventarioCensoForestalController - encontrarDataPor", dto.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.encontrarDataPor(dto);
			log.info("InventarioCensoForestalController - encontrarDataPor", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			log.error("InventarioCensoForestalController - encontrarDataPor", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/validardatadema")
	@ApiOperation(value = "validardataDEMA", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	@Transactional(timeout = 120)
	public ResponseEntity validarDataDema(@RequestBody InventarioCensoForestalValidarRequest dto) {
		log.info("InventarioCensoForestalController - validarDataDEMA", dto.toString());

		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.validarDataDema(dto);
			log.info("InventarioCensoForestalController - validarDataDEMA", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			log.error("InventarioCensoForestalController - validarDataDEMA", " uOcurrión error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping(path = "/listarAprovechamientoForestal")
	@ApiOperation(value = "listarAprovechamientoForestal", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity listarAprovechamientoForestal(
			@RequestParam("idPlanManejo") Integer idPlanManejo) {

		log.info("InventarioCensoForestalController - listarAprovechamientoForestal", idPlanManejo);
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.listarAprovechamientoForestal(idPlanManejo);
			log.info("InventarioCensoForestalController - listarAprovechamientoForestal", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			log.error("InventarioCensoForestalController - listarAprovechamientoForestal", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/importarExcelDema")
	@ApiOperation(value = "importarExcelDema", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity importarExcelDema(
			@RequestParam("file") MultipartFile file,
			@RequestParam("item") String item,
			@RequestParam("tipodocumento") String tipodocumento,
			@RequestParam("codigoruta") String codigoruta,
			@RequestParam("codigotipo") String codigotipo,
			@RequestParam("tipoPlan") String tipoPlan,
			HttpServletRequest request) {

		log.info("InventarioCensoForestalController - importarExcelDema", item.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			String token= request.getHeader("Authorization");
			EspacialRequest dto = EspacialRequest.<EspacialRequest>fromString(item);
			result = service.importarExcelDema(file, dto, tipodocumento, codigoruta, codigotipo,tipoPlan,token);
			log.info("InventarioCensoForestalController - importarExcelDema", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			log.error("InventarioCensoForestalController - importarExcelDema", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping(path = "/importarCensoExcelPMFIP")
	@ApiOperation(value = "importarCensoExcelPMFIP", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity importarCensoExcelPMFI(
			@RequestParam("file") MultipartFile file,
			@RequestParam("item") String item,
			@RequestParam("tipodocumento") String tipodocumento,
			@RequestParam("codigoruta") String codigoruta,
			@RequestParam("codigotipo") String codigotipo,
			@RequestParam("tipoPlan") String tipoPlan,
			HttpServletRequest request) {

		log.info("InventarioCensoForestalController - importarCensoExcelPMFI", item.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			String token= request.getHeader("Authorization");
			EspacialRequest dto = EspacialRequest.<EspacialRequest>fromString(item);
			result = service.importarCensoExcelPMFI(file, dto, tipodocumento, codigoruta, codigotipo,tipoPlan,token);
			log.info("InventarioCensoForestalController - importarCensoExcelPMFI", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			log.error("InventarioCensoForestalController - importarCensoExcelPMFI", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	/**
     * @autor: Abner Valdez Huaraca [04-09-2024]
     * @modificado: 
     * @descripción: {actualizar el campo observacion del arbol aprovechable}
     * @param: 
     */
	@PostMapping(path = "/actualizarObservacion")
	@ApiOperation(value = "actualizar el campo observacion del arbol aprovechable", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity actualizarObservacion(@RequestBody List<InventarioCensoForestalObervacionRequest> dtos) {
		log.info("InventarioCensoForestalController - actualizarObservacion", dtos.toString());
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			resultado = service.actualizarObservacion(dtos);
			return new org.springframework.http.ResponseEntity(resultado, HttpStatus.OK);
		} catch (Exception e) {
			log.error("InventarioCensoForestalController - actualizarObservacion","Ocurrió un error :" + e.getMessage());
			resultado.setSuccess(Constantes.STATUS_ERROR);
			resultado.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(resultado, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}


	@GetMapping(path = "/listarcensoinventarioresultado")
	@ApiOperation(value = "listarcensoinventarioresultado", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity listarcensoinventarioresultado(@RequestParam("idPlanManejo") int idPlanManejo) {
		log.info("InventarioCensoForestalController - listar", idPlanManejo);
		ResultClassEntity<List<EspecieAgrupadaResponse>> resultado = new ResultClassEntity<>();
		try {
			resultado = service.listarcensoinventarioresultado(idPlanManejo);
			log.info("InventarioCensoForestalController - listar", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(resultado, HttpStatus.OK);

		} catch (Exception e) {
			log.error("InventarioCensoForestalController - listar", "Ocurrió un error :" + e.getMessage());
			resultado.setSuccess(Constantes.STATUS_ERROR);
			resultado.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(resultado, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping(path = "/listarcensoinventarioresumen")
	@ApiOperation(value = "listarcensoinventarioresumen", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity listarcensoinventarioresumen(@RequestParam("idPlanManejo") int idPlanManejo) {
		log.info("InventarioCensoForestalController - listar", idPlanManejo);
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			resultado = service.listarcensoinventarioresumen(idPlanManejo);
			log.info("InventarioCensoForestalController - listar", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(resultado, HttpStatus.OK);

		} catch (Exception e) {
			log.error("InventarioCensoForestalController - listar", "Ocurrió un error :" + e.getMessage());
			resultado.setSuccess(Constantes.STATUS_ERROR);
			resultado.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(resultado, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}


	@GetMapping(path = "/listarcensoinventarioespecie")
	@ApiOperation(value = "listarcensoinventarioespecie", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity listarcensoinventarioespecie(@RequestParam("idPlanManejo") int idPlanManejo) {
		log.info("InventarioCensoForestalController - listar", idPlanManejo);
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			resultado = service.listarcensoinventarioespecie(idPlanManejo);
			log.info("InventarioCensoForestalController - listar", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(resultado, HttpStatus.OK);

		} catch (Exception e) {
			log.error("InventarioCensoForestalController - listar", "Ocurrió un error :" + e.getMessage());
			resultado.setSuccess(Constantes.STATUS_ERROR);
			resultado.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(resultado, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

}

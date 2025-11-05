package pe.gob.serfor.mcsniffs.rest.planmanejo;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.dto.planmanejo.CaracterizacionRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.EliminarRequest;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.rest.BaseController;
import pe.gob.serfor.mcsniffs.service.planmanejo.CaracterizacionService;

@RestController
@RequestMapping(Urls.Caracterizacion.BASE)
public class CaracterizacionController extends BaseController{
	private static final Logger log = LogManager.getLogger(CaracterizacionController.class);

	@Autowired
	private CaracterizacionService servicio;
	/**
     * @autor: Joguer Tacas Misaico [2023-11-28]
     * @modificado: 
     * @descripción: {Guardar}
     * @param:idsContrato
     */
	@PostMapping(path = "/guardar")
	@ApiOperation(value = "guardar", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity guardar(@RequestBody List<CaracterizacionRequest> dtos) {
		log.info("CaracterizacionController - guardar", dtos.toString());
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			resultado = servicio.guardar(dtos);
			return new org.springframework.http.ResponseEntity(resultado, HttpStatus.OK);
		} catch (Exception e) {
			log.error("CaracterizacionController - guardar","Ocurrió un error :" + e.getMessage());
			resultado.setSuccess(Constantes.STATUS_ERROR);
			resultado.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(resultado, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	/**
     * @autor: Joguer Tacas Misaico [2023-11-28]
     * @modificado: 
     * @descripción: {Eliminar antecedentes}
     * @param:idsContrato
     */
    @GetMapping(path = "/eliminar")
    @ApiOperation(value = "eliminar", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity eliminar(@RequestParam("id") int id, @RequestParam("idUsuario") int idUsuario) {
        log.info("CaracterizacionController - eliminar", id);
        ResultClassEntity resultado = new ResultClassEntity();
        try {
        	EliminarRequest dto = new EliminarRequest();
        	dto.setId(id);
        	dto.setIdUsuario(idUsuario);
        	resultado = servicio.eliminar(dto);
                log.info("CaracterizacionController - eliminar", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(resultado, HttpStatus.OK);

          } catch (Exception e) {
            log.error("CaracterizacionController - eliminar", "Ocurrió un error :" + e.getMessage());
            resultado.setSuccess(Constantes.STATUS_ERROR);
            resultado.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(resultado, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    /**
     * @autor: Joguer Tacas Misaico [2023-11-28]
     * @modificado: 
     * @descripción: {Encontrar por}
     * @param:idsContrato
     */
    @GetMapping(path = "/encontrarpor")
    @ApiOperation(value = "encontrarpor", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity encontrarPor(@RequestParam("idPlanManejo") int idPlanManejo, @RequestParam("codigo") String codigo) {
        log.info("CaracterizacionController - encontrarpor", idPlanManejo);
        ResultClassEntity resultado = new ResultClassEntity();
        try {
        	resultado = servicio.encontrarPor(idPlanManejo, codigo);
                log.info("CaracterizacionController - encontrarpor", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(resultado, HttpStatus.OK);

          } catch (Exception e) {
            log.error("CaracterizacionController - encontrarpor", "Ocurrió un error :" + e.getMessage());
            resultado.setSuccess(Constantes.STATUS_ERROR);
            resultado.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(resultado, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

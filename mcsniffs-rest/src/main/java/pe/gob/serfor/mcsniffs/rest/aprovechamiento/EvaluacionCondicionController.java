package pe.gob.serfor.mcsniffs.rest.aprovechamiento;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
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
import pe.gob.serfor.mcsniffs.entity.ResultArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.EvaluacionCondicionDto;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.rest.AbstractRestController;
import pe.gob.serfor.mcsniffs.service.aprovechamiento.EvaluacionCondicionService;
import pe.gob.serfor.mcsniffs.repository.util.Urls;


@RestController
@RequestMapping(Urls.evaluacionCondicion.BASE)
public class EvaluacionCondicionController extends AbstractRestController {
    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(EvaluacionCondicionController.class);

    @Autowired
    private EvaluacionCondicionService servicio;

    /**
	 * @autor:   Abner Valdez H. / 20-09-2024
	 * @descripción: {Registrar la informacion de la evaluación de condición}
	 * @param: EvaluacionCondicionDto
	 */
    @PostMapping(path = "/registrar")
    @ApiOperation(value = "registrar la evaluación de condición", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrar(@RequestBody List<EvaluacionCondicionDto> dto) {
        log.info("EvaluacionCondicionController - registrar", dto.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity<String> result = null;
        ResultClassEntity response;
        try {
            response = servicio.registrar(dto);
            log.info("EvaluacionCondicionController - registrar", "Proceso realizado correctamente");
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("EvaluacionCondicionController - registrar" + "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
	 * @autor:   Abner Valdez H. / 23-09-2024
	 * @descripción: {Listar  la informacion de la evaluación de condición}
	 * @param: idPlanManejo
	 */

    @GetMapping(path = "/listar")
    @ApiOperation(value = "listar", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listar(@RequestParam(required = true)  Integer idPlanManejo){

        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();
        try{
            response = servicio.listar(idPlanManejo);
            if (!response.getSuccess()) {
                return new ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionCondicionController - listar","Proceso realizado correctamente");
                return new ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("EvaluacionCondicionController - listar"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    
    /**
     * @autor: Abner Valdez Huaraca / 25-09-2024
     * @modificado:
     * @descripción: { Generar Reporte de Evaluacion de Condición en PDF}
     * @param:idPlanManejo
     */
    @GetMapping(path = "/generarReporteEvaluacionCondicion")
    @ApiOperation(value = "Generar Reporte de la Evaluacion de condiciones", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> generarReporteEvaluacionCondicion(@RequestParam(required = true) Integer idPlanManejo)
            throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("EvaluacionCondicionController - generarReporteEvaluacionCondicion", idPlanManejo);
        try {

            ByteArrayResource bytes = servicio.generarReporteEvaluacionCondicion(idPlanManejo);
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("reporteEvaluacionCondicion.pdf");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el reporte correctamente.");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionCondicionController - generarReporteEvaluacionCondicion", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("EvaluacionCondicionController - generarReporteEvaluacionCondicion", "Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }

        /**
     * @autor: Abner Valdez Huaraca / 25-09-2024
     * @modificado:
     * @descripción: { Generar Reporte de Evaluacion de Requisito en PDF}
     * @param:idPlanManejo
     */
    @GetMapping(path = "/generarReporteEvaluacionRequisito")
    @ApiOperation(value = "Generar Reporte de la Evaluacion de condiciones", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> generarReporteEvaluacionRequisito(@RequestParam(required = true) Integer idPlanManejo)
            throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("EvaluacionCondicionController - generarReporteEvaluacionRequisito", idPlanManejo);
        try {

            ByteArrayResource bytes = servicio.generarReporteEvaluacionRequisito(idPlanManejo);
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("reporteEvaluacionRequisitos.pdf");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el reporte correctamente.");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionCondicionController - generarReporteEvaluacionRequisito", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("EvaluacionCondicionController - generarReporteEvaluacionRequisito", "Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }
}

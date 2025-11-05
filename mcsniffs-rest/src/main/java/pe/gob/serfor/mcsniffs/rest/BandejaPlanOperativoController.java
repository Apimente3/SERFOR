package pe.gob.serfor.mcsniffs.rest;


import java.util.Arrays;

import org.apache.logging.log4j.LogManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.entity.PlanManejoEntity;
import pe.gob.serfor.mcsniffs.entity.ResponseEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoPODto;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.PlanManejoService;


@RestController 
@RequestMapping(Urls.bandejaPlanOperativo.BASE)
public class BandejaPlanOperativoController extends AbstractRestController {

   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(BandejaPlanOperativoController.class);

    @Autowired
    private PlanManejoService planManejoService;

 

    @PostMapping(path = "/listarPlanManejo")
    @ApiOperation(value = "listarPlanManejo por idContrato", authorizations = {@Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),@ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity<PlanManejoEntity>> ListarPlanManejo(
            @RequestBody PlanManejoEntity planManejoEntity) {   
        log.info("BandejaPlanOperativoController - ListarPlanManejo", planManejoEntity);
        ResponseEntity result = null;
        ResultClassEntity<PlanManejoEntity> response = new ResultClassEntity<>();
        try {
            response = planManejoService.ListarPlanManejo(planManejoEntity);
            if (response.getSuccess()) {
                log.info("BandejaPlanOperativoController - ListarPlanManejo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("BandejaPlanOperativoController -ListarPlanManejo", "Ocurrió un error :" + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /*
    * EPB
    * Para PGMF, PGMFA
    *
    * */
    @PostMapping(path = "/registrarPlanManejo")
    @ApiOperation(value = "registrarPlanManejo" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarPlanManejo(@RequestBody PlanManejoEntity planManejoEntity){
       log.info("BandejaPlanOperativoController - registrarPlanManejo", planManejoEntity);
        ResponseEntity result = null;
        ResultClassEntity response ;
        try {
            response = planManejoService.RegistrarPlanManejo(planManejoEntity);
            if (response.getSuccess()) {
                log.info("BandejaPlanOperativoController - registrarPlanManejo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("BandejaPlanOperativoController - registrarPlanManejo", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }


    @PostMapping(path = "/actualizarPlanManejo")
    @ApiOperation(value = "actualizarPlanManejo" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity actualizarPlanManejo(@RequestBody PlanManejoEntity planManejoEntity){
        log.info("BandejaPlanOperativoController - actualizarPlanManejo", planManejoEntity);
        ResponseEntity result = null;
        ResultClassEntity response ;
        try {
            response = planManejoService.ActualizarPlanManejo(planManejoEntity);
            if (response.getSuccess()) {
                log.info("BandejaPlanOperativoController - actualizarPlanManejo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("BandejaPlanOperativoController - actualizarPlanManejo", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    @PostMapping(path = "/eliminarPlanManejo")
    @ApiOperation(value = "eliminarPlanManejo" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarPlanManejo(@RequestBody PlanManejoEntity planManejoEntity){
      log.info("BandejaPlanOperativoController - eliminarPlanManejo", planManejoEntity);
        ResponseEntity result = null;
        ResultClassEntity response ;
        try {
            response = planManejoService.EliminarPlanManejo(planManejoEntity);
            if (response.getSuccess()) {
                log.info("BandejaPlanOperativoController - eliminarPlanManejo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("BandejaPlanOperativoController - eliminarPlanManejo", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }


    @PostMapping(path = "/registrarPlanManejoPO")
    @ApiOperation(value = "Registra plan de manejo, con detalle del Titulo habilitante y geometrias de las parcelas" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarPlanManejoPO(@RequestBody PlanManejoPODto request){
       log.info("BandejaPlanOperativoController - registrarPlanManejo", request);
        ResponseEntity result = null;
        ResultClassEntity response ;
        try {
            response = planManejoService.registrarPlanManejoPO(request);
            if (response.getSuccess()) {
                log.info("BandejaPlanOperativoController - registrarPlanManejo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("BandejaPlanOperativoController - registrarPlanManejo", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/actualizarPlanManejoPO")
    @ApiOperation(value = "actualizarPlanManejoPO" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity actualizarPlanManejoPO(@RequestBody PlanManejoPODto request){
       log.info("BandejaPlanOperativoController - actualizarPlanManejoPO", request);
        ResponseEntity result = null;
        ResultClassEntity response ;
        try {
            response = planManejoService.actualizarPlanManejoPO(request);
            if (response.getSuccess()) {
                log.info("BandejaPlanOperativoController - actualizarPlanManejoPO", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("BandejaPlanOperativoController - actualizarPlanOperativo", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    @PostMapping(path = "/actualizarPlanManejoAprobadoPO")
    @ApiOperation(value = "actualizarPlanManejoAprobadoPO" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity actualizarPlanManejoAprobadoPO(@RequestBody PlanManejoPODto request){
       log.info("BandejaPlanOperativoController - actualizarPlanManejoAprobadoPO", request);
        ResponseEntity result = null;
        ResultClassEntity response ;
        try {
            response = planManejoService.actualizarPlanManejoAprobadoPO(request);
            if (response.getSuccess()) {
                log.info("BandejaPlanOperativoController - actualizarPlanManejoAprobadoPO", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("BandejaPlanOperativoController - actualizarPlanOperativo", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

}

package pe.gob.serfor.mcsniffs.rest;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.MesaPartes.MesaPartesDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MesaPartes.MesaPartesDto;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.MesaPartesDetalleService;
import pe.gob.serfor.mcsniffs.service.MesaPartesService;

/**
 * @autor: Renzo Gabriel Meneses Gamarra [24-09-2021]
 * @modificado:
 * @descripción: { Controlador para el Plan Manejo Evaluación }
 */
@RestController
@RequestMapping(Urls.mesaPartes.BASE)
public class MesaPartesController extends AbstractRestController {
   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(MesaPartesController.class);

    @Autowired
    private MesaPartesService mesaPartesService;

    @Autowired
    private MesaPartesDetalleService mesaPartesDetalleService;

    /**
     * @autor: Jason Retamozo [15-03-2022]
     * @creado:
     * @descripción: { listar mesa de partes PMFI-DEMA }
     */
    /*@PostMapping(path = "/listarMesaPartesPMFIDEMA")
    @ApiOperation(value = "listarMesaPartesPMFIDEMA" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarMesaPartesPMFIDEMA(@RequestBody MesaPartesDto param){
        log.info("MesaPartesController - listarMesaPartes PMFI-DEMA",param.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = mesaPartesService.listarMesaPartesPMFIDEMA(param);
            
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("MesaPartesController - listarMesaPartes PMFI-DEMA","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("MesaPartesController - listarMesaPartes PMFI-DEMA"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }*/

    @PostMapping(path = "/listarMesaPartes")
    @ApiOperation(value = "listarMesaPartes" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarMesaPartes(@RequestBody MesaPartesDto dto){
        log.info("MesaPartesController - listarMesaPartes",dto.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = mesaPartesService.listarMesaPartes(dto);
            
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("MesaPartesController - listarMesaPartes","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("MesaPartesController - listarMesaPartes"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(path = "/listarMesaParte")
    @ApiOperation(value = "listarMesaParte" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarMesaParte(@RequestParam(name="idMesaPartes", required = false) Integer idMesaPartes,
                                           @RequestParam(name="idPlanManejo", required = false) Integer idPlanManejo){
        log.info("MesaPartesController - listarMesaPartes",idMesaPartes + " "+idPlanManejo);
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = mesaPartesService.listarMesaParte(idMesaPartes,idPlanManejo);

            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("MesaPartesController - listarMesaPartes","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("MesaPartesController - listarMesaPartes"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    /**
     * @autor: Jason Retamozo [15-03-2022]
     * @creado:
     * @descripción: { listar mesa de partes PMFI-DEMA }
     */
    /*@PostMapping(path = "/registrarMesaPartesPMFIDEMA")
    @ApiOperation(value = "registrarMesaPartesPMFIDEMA" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity registrarMesaPartesPMFIDEMA(@RequestBody MesaPartesDto param){
        log.info("MesaPartesController - registrarMesaPartes",param.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = mesaPartesService.registrarMesaPartesPMFIDEMA(param);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("MesaPartesController - registrarMesaPartes PMFI-DEMA","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("MesaPartesController - registrarMesaPartes PMFI-DEMA"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }*/

    @PostMapping(path = "/registrarMesaPartes")
    @ApiOperation(value = "registrarMesaPartes" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity registrarMesaPartes(@RequestBody MesaPartesDto param){
        log.info("MesaPartesController - registrarMesaPartes",param.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = mesaPartesService.registrarMesaPartes(param);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("MesaPartesController - registrarMesaPartes","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("MesaPartesController - registrarMesaPartes"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @DeleteMapping (path = "/eliminarMesaPartes")
    @ApiOperation(value = "eliminarMesaPartes" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity eliminarMesaPartes(@RequestBody MesaPartesDto param){
        log.info("MesaPartesController - eliminarMesaPartes",param.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = mesaPartesService.eliminarMesaPartes(param);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("MesaPartesController - eliminarMesaPartes","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("MesaPartesController - eliminarMesaPartes"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/listarMesaPartesDetalle")
    @ApiOperation(value = "listarMesaPartesDetalle" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarMesaPartesDetalle(@RequestBody MesaPartesDetalleDto dto){
        log.info("MesaPartesController - listarMesaPartesDetalle",dto.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = mesaPartesDetalleService.listarMesaPartesDetalle(dto);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("MesaPartesController - listarMesaPartesDetalle","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("MesaPartesController - listarMesaPartesDetalle"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }   

        @DeleteMapping (path = "/eliminarMesaPartesDetalle")
    @ApiOperation(value = "eliminarMesaPartesDetalle" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity eliminarMesaPartesDetalle(@RequestBody List<MesaPartesDetalleDto> dto){
        log.info("MesaPartesController - eliminarMesaPartesDetalle",dto.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = mesaPartesDetalleService.eliminarMesaPartesDetalle(dto);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("MesaPartesController - eliminarMesaPartesDetalle","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("MesaPartesController - eliminarMesaPartesDetalle"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }    
}

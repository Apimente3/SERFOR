package pe.gob.serfor.mcsniffs.rest;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.InventarioCensoAprovechamientoDetalleDto;
import pe.gob.serfor.mcsniffs.entity.InventarioCensoForestalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.InventarioCensoForestalDetalleService;

import java.util.Arrays;

@RestController
@RequestMapping(Urls.inventarioCensoForestalDetalle.BASE)
public class InventarioCensoForestalDetalleController  extends AbstractRestController {
    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(InventarioCensoForestalDetalleController.class);

    @Autowired
    private InventarioCensoForestalDetalleService inventarioCensoForestalDetalleService;

    @GetMapping(path = "/listarEspeciesPorPlanManejo/{idPlanManejo}/{tipoRegistro}/{tipo}")
    @ApiOperation(value = "listar Inventario o Censo de Plan manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity listarEspeciesPorPlanManejo(@PathVariable(name = "idPlanManejo") Integer idPlanManejo,@PathVariable(name = "tipoRegistro") String tipoRegistro,@PathVariable(name = "tipo") String tipo) {
        ResultClassEntity response = new ResultClassEntity<>();
        if(tipo.equals("null")){
            System.out.println("CENSO_NULO: "+tipo);
            tipo=null;
        }
        try {
            response = inventarioCensoForestalDetalleService.listarEspeciesPorPlanManejo(idPlanManejo,tipoRegistro,tipo);
            log.info("especies- listarEspeciesPorPlanManejo", "Proceso realizado correctamente");

            return new org.springframework.http.ResponseEntity(response, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("especies- listarEspeciesPorPlanManejo"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity(response,HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(path = "/listarEspeciesProtegerPorPlanManejo/{idPlanManejo}/{tipoRegistro}")
    @ApiOperation(value = "listar Inventario o Censo de Plan manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity listarEspeciesProtegerPorPlanManejo(@PathVariable(name = "idPlanManejo") Integer idPlanManejo,@PathVariable(name = "tipoRegistro") String tipoRegistro) {
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = inventarioCensoForestalDetalleService.listarEspeciesProtegerPorPlanManejo(idPlanManejo,tipoRegistro);
            log.info("especies- listarEspeciesPorPlanManejo", "Proceso realizado correctamente");

            return new org.springframework.http.ResponseEntity(response, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("especies- listarEspeciesPorPlanManejo"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity(response,HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(path = "/listarEspeciesManejarPorPlanManejo/{idPlanManejo}/{tipoRegistro}")
    @ApiOperation(value = "listar Inventario o Censo de Plan manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity listarEspeciesManejarPorPlanManejo(@PathVariable(name = "idPlanManejo") Integer idPlanManejo,@PathVariable(name = "tipoRegistro") String tipoRegistro) {
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = inventarioCensoForestalDetalleService.listarEspeciesManejarPorPlanManejo(idPlanManejo,tipoRegistro);
            log.info("especies- listarEspeciesPorPlanManejo", "Proceso realizado correctamente");

            return new org.springframework.http.ResponseEntity(response, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("especies- listarEspeciesPorPlanManejo"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity(response,HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(path = "/listarIventarioCensoAprovechamientoDetalle/{idPlanManejo}/{tipoRegistro}")
    @ApiOperation(value = "listar Inventario o Censo de Plan manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity listarIventarioCensoAprovechamientoDetalle(@PathVariable(name = "idPlanManejo") Integer idPlanManejo,@PathVariable(name = "tipoRegistro") String tipoRegistro) {
        ResultEntity response = new ResultEntity<>();
        try {
            response = inventarioCensoForestalDetalleService.listarIventarioCensoAprovechamientoDetalle(idPlanManejo,tipoRegistro);
            log.info("especies- listarIventarioCensoAprovechamientoDetalle", "Proceso realizado correctamente");

            return new org.springframework.http.ResponseEntity(response, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("especies- listarIventarioCensoAprovechamientoDetalle"+"Ocurrió un error : " + e.getMessage());
            response.setIsSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity(response,HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/guardarIventarioCensoAprovechamientoDetalle")
    @ApiOperation(value = "Guardar InvenCensoAprovechamientoDetalle", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultEntity> GuardarIventarioCensoAprovechamientoDetalle(@RequestBody InventarioCensoAprovechamientoDetalleDto inventario) {
        log.info("CensoForestalDetalleController - GuardarIventarioCensoAprovechamientoDetalle", inventario);
        ResultEntity response = new ResultEntity<>();
        try {
            response = inventarioCensoForestalDetalleService.guardarIventarioCensoAprovechamientoDetalle(inventario);
            if (response.getIsSuccess()) {
                log.info("CensoForestalDetalleController - GuardarIventarioCensoAprovechamientoDetalle", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController - GuardarIventarioCensoAprovechamientoDetalle", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(false);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

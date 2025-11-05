package pe.gob.serfor.mcsniffs.rest;

import io.swagger.annotations.*;
import org.apache.logging.log4j.LogManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Parametro.ZonificacionDTO;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.*;

import java.util.List;

@RestController
@RequestMapping(Urls.zonificacionDema.BASE)
public class ZonificacionController extends AbstractRestController{
   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ZonificacionController.class);

    @Autowired
    private ZonificacionService zonificacionService;

    @PostMapping(path = "/listarZonificacion")
    @ApiOperation(value = "listarZonificacion" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarZonificacion(@RequestBody ZonificacionEntity zonificacionEntity){
        log.info("ZonificacionController - listarZonificacion", zonificacionEntity);
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = zonificacionService.ListarZonificacion(zonificacionEntity);
            if (response.getSuccess()) {
                log.info("ZonificacionController - listarZonificacion","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("ZonificacionController - listarZonificacion"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/listarZona")
    @ApiOperation(value = "listarZona" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarZona(@RequestBody ZonaEntity item){
        log.info("ZonificacionController - listarZona", item);
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = zonificacionService.listarZona(item);
            if (response.getSuccess()) {
                log.info("ZonificacionController - listarZona","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("ZonificacionController - listarZona"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/registrarZona")
    @ApiOperation(value = "registrarZona" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarZona(@RequestBody List<ZonaEntity> item){
        log.info("ZonificacionController - registrarZona", item);
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = zonificacionService.registrarZona(item);
            if (response.getSuccess()) {
                log.info("ZonificacionController - registrarZona","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("ZonificacionController - registrarZona "+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/eliminarZona")
    @ApiOperation(value = "eliminarZona" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarZona(@RequestBody ZonaEntity item){
        log.info("ZonificacionController - eliminarZona", item);
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = zonificacionService.eliminarZona(item);
            if (response.getSuccess()) {
            log.info("ZonificacionController - eliminarZona","Proceso realizado correctamente");
            return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("ZonificacionController - eliminarZona"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/registrarZonificacion")
    @ApiOperation(value = "registrarZonificacion" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarZonificacion(@RequestBody List<ZonificacionDTO> zonificacionDTOList){
        log.info("ZonificacionController - registrarZonificacion", zonificacionDTOList);
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = zonificacionService.RegistrarZonificacion(zonificacionDTOList);
            if (response.getSuccess()) {
            log.info("ZonificacionController - registrarZonificacion","Proceso realizado correctamente");
            return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("ZonificacionController - registrarZonificacion"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/eliminarZonificacion")
    @ApiOperation(value = "eliminarZonificacion" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarZonificacion(@RequestBody ZonificacionEntity zonificacionEntity){
        log.info("ZonificacionController - eliminarZonificacion", zonificacionEntity);
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = zonificacionService.EliminarZonificacion(zonificacionEntity);
            if (response.getSuccess()) {

                log.info("ZonificacionController - eliminarZonificacion","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("ZonificacionController - eliminarZonificacion"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}

package pe.gob.serfor.mcsniffs.rest;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.gob.serfor.mcsniffs.entity.ListaTrozaEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.ListaTrozaService;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping(Urls.listaTroza.BASE)
public class ListaTrozaController extends AbstractRestController {

   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ListaTrozaController.class);
    @Autowired
    private ListaTrozaService listaTrozaService;

    /**
     * @autor: Wilfredo Elias [29-01-2022]
     * @modificado:
     * @descripción: {Obtener Listado Lista de Trozas por  filtros}
     * @param:ListaTrozaEntity
     */
    @PostMapping(path = "/listarlistaTroza")
    @ApiOperation(value = "listarlistaTroza", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarlistaTroza(@RequestBody ListaTrozaEntity request) {

        log.info("ListaTrozaController - listarlistaTroza",request.toString());
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = listaTrozaService.listarListaTroza(request);
            if (response.getSuccess()) {
                log.info("ListaTrozaController - listarlistaTroza", "Proceso realizado correctamente");
                return new ResponseEntity<>(response, HttpStatus.OK);

            } else {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("ListaTrozaController - listarlistaTroza"+"Ocurrió un error :" + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/listarTrozaConsumida")
    @ApiOperation(value = "listarTrozaConsumida", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarTrozaConsumida(@RequestBody ListaTrozaEntity request) {

        log.info("ListaTrozaController - listarlistaTroza",request.toString());
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = listaTrozaService.listarTrozaConsumida(request);
            if (response.getSuccess()) {
                log.info("ListaTrozaController - listarTrozaConsumida", "Proceso realizado correctamente");
                return new ResponseEntity<>(response, HttpStatus.OK);

            } else {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("ListaTrozaController - listarTrozaConsumida"+"Ocurrió un error :" + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/registralistaTroza")
    @ApiOperation(value = "registralistaTroza", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity registralistaTroza(@RequestBody List<ListaTrozaEntity> request) {

        log.info("ListaTrozaController - registralistaTroza",request.toString());
        ResultClassEntity result = new ResultClassEntity<>();
        try {
            result = listaTrozaService.registrarListaTroza(request);
            if (result.getSuccess()) {
                log.info("ListaTrozaController - registralistaTroza",
                        "Proceso realizado correctamente");
                return new ResponseEntity(result, HttpStatus.OK);

            } else {
                return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("ListaTrozaController - registralistaTroza"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    @PostMapping(path = "/listarListaTrozaDetalle")
    @ApiOperation(value = "listarListaTrozaDetalle", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarListaTrozaDetalle(@RequestBody ListaTrozaEntity request) {

        log.info("ListaTrozaController - listarListaTrozaDetalle",request.toString());
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = listaTrozaService.listarListaTrozaDetalle(request);
            if (response.getSuccess()) {
                log.info("ListaTrozaController - listarListaTrozaDetalle", "Proceso realizado correctamente");
                return new ResponseEntity<>(response, HttpStatus.OK);

            } else {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("ListaTrozaController - listarListaTrozaDetalle"+"Ocurrió un error :" + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

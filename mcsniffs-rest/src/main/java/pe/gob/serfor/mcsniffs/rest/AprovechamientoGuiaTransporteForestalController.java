package pe.gob.serfor.mcsniffs.rest;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.entity.AprovechamientoGuiaTransporteForestalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.AprovechamientoGuiaTransporteForestalService;
@RestController
@RequestMapping(Urls.aprovechamientoGuiaTransporteForestal.BASE)
public class AprovechamientoGuiaTransporteForestalController extends AbstractRestController {

   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(AprovechamientoGuiaTransporteForestalController.class);
    @Autowired
    private AprovechamientoGuiaTransporteForestalService guiaTransporteForestalService;
 
    


    @PostMapping(path = "/listarGuiaTransporteForestal")
    @ApiOperation(value = "listarGuiaTransporteForestal", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),@ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarGuiaTransporteForestal(@RequestBody AprovechamientoGuiaTransporteForestalEntity guiaTransporteForestalEntity) {
        log.info("SincronizacionController - listarGuiaTransporteForestal", guiaTransporteForestalEntity.toString());
        ResultClassEntity result = new ResultClassEntity();

        try {
            result = guiaTransporteForestalService.listarGuiaTransporteForestal(guiaTransporteForestalEntity);
            if (result.getSuccess()) {
                log.info("SincronizacionController -   registrarActualizarGuiaTransporte ", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }

        } catch (Exception e) {
            log.error("SincronizacionController - registrarActualizarGuiaTransporte  ", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

}

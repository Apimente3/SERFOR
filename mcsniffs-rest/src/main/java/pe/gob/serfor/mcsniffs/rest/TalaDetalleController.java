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
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.TalaDetalleEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.TalaDetalleService;

import java.util.Arrays;

@RestController
@RequestMapping(Urls.talaDetalle.BASE)
public class TalaDetalleController extends AbstractRestController{

    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ListaTrozaController.class);

    @Autowired
    private TalaDetalleService serviceTalaDetalle;

    /**
     * @autor: Wilfredo Elias [29-01-2022]
     * @modificado:
     * @descripción: {Obtener Lista Tala Detalle por  filtros}
     * @param:ListaTrozaEntity
     */
    @PostMapping(path = "/listarTalaDetalle")
    @ApiOperation(value = "listarTalaDetalle", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarTalaDetalle(@RequestBody TalaDetalleEntity request) {

        log.info("TalaDetalleController - listarTalaDetalle",request.toString());
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = serviceTalaDetalle.listarTalaDetalle(request);
            if (response.getSuccess()) {
                log.info("TalaDetalleController - listarTalaDetalle", "Proceso realizado correctamente");
                return new ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("TalaDetalleController - listarTalaDetalle"+"Ocurrió un error :" + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}

package pe.gob.serfor.mcsniffs.rest;

import java.util.Arrays;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.SolicitudConcesion.TipoParametroDto;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.TipoParametroService;

@RestController
@RequestMapping(Urls.tipoParametro.BASE)
public class TipoParametroController extends AbstractRestController {
    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(TipoParametroController.class);

    @Autowired
    private TipoParametroService tipoParametroService;

    @PostMapping(path = "/tipoParametroListar")
    @ApiOperation(value = "listar tipo parametro", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarTipoParametro(@RequestBody TipoParametroDto request) {
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = tipoParametroService.listarTipoParametro(request);
            if (!response.getSuccess()) {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("TipoParametroController - tipoParametroListar", "Proceso realizado correctamente");
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("TipoParametroController - tipoParametroListar"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/parametroActualizar")
    @ApiOperation(value = "Actualizar parametro", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity actualizarParametro(@RequestBody TipoParametroDto request) {
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = tipoParametroService.actualizarParametro(request);
            log.info("TipoParametroActividad - ActualizarParametro", "Proceso realizado correctamente");
            if (!response.getSuccess()) {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            } else {
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("TipoParametroActividad - ActualizarParametro"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
}

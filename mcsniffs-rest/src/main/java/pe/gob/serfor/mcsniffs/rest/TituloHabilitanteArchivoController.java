package pe.gob.serfor.mcsniffs.rest;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteArchivoDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteDTO;
import pe.gob.serfor.mcsniffs.entity.ResponseEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.TituloHabilitanteArchivoService;

import javax.validation.Valid;
import java.util.Arrays;

@RestController
@RequestMapping(Urls.tituloHabilitanteArchivo.BASE)
public class TituloHabilitanteArchivoController extends AbstractRestController {

    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(TituloHabilitanteController.class);
    @Autowired
    TituloHabilitanteArchivoService tituloHabilitanteArchivoService;
    @GetMapping(path = "/listarPorTHID/{idth}")
    @ApiOperation(value = "listar archivos por ID de Titulo Habilitante", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity listarPorTHID(@PathVariable(name = "idth") Integer idth) {
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = tituloHabilitanteArchivoService.listarPorTHID(idth);
            log.info("tituloHabilitante- listarInformacionTH", "Proceso realizado correctamente");

            return new org.springframework.http.ResponseEntity(response,HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("tituloHabilitante- listarInformacionTH"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity(response,HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/insertar")
    @ApiOperation(value = "Insertar archivos de Titulo Habilitante", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity insertar(
            @Valid @RequestBody TituloHabilitanteArchivoDTO tituloHabilitanteArchivoDTO) {
        ResultClassEntity response = new ResultClassEntity<>();
        return new org.springframework.http.ResponseEntity(tituloHabilitanteArchivoService.insertar(tituloHabilitanteArchivoDTO), HttpStatus.CREATED);
    }

    @PutMapping(path = "/actualizar")
    @ApiOperation(value = "Actualizar archivos de Titulo Habilitante", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity actualizar(
            @Valid @RequestBody TituloHabilitanteArchivoDTO tituloHabilitanteArchivoDTO) {
        ResultClassEntity response = new ResultClassEntity<>();
        return new org.springframework.http.ResponseEntity<>(tituloHabilitanteArchivoService.actualizar(tituloHabilitanteArchivoDTO), HttpStatus.OK);
    }

}

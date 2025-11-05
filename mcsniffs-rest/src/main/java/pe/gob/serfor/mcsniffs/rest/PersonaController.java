package pe.gob.serfor.mcsniffs.rest;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.gob.serfor.mcsniffs.entity.Dto.Persona.PersonaDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteDTO;
import pe.gob.serfor.mcsniffs.entity.ResponseEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.PersonaService;
import pe.gob.serfor.mcsniffs.service.TituloHabilitanteArchivoService;

import javax.validation.Valid;
import java.util.Arrays;

@RestController
@RequestMapping(Urls.persona.BASE)
public class PersonaController {
    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(PersonaController.class);
    @Autowired
    PersonaService personaService;
    @GetMapping(path = "/obtenerPorDocumento/{tipoDocumento}/{numeroDocumento}")
    @ApiOperation(value = "obtener por documento", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResponseEntity obtenerPorDocumento(@PathVariable(name = "tipoDocumento") String tipoDocumento, @PathVariable(name = "numeroDocumento") String numeroDocumento) {
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = personaService.obtenerPorDocumento(tipoDocumento,numeroDocumento);
            log.info("Persona- obtener por documento", "Proceso realizado correctamente");

            return new ResponseEntity(true, "ok", response);
        } catch (Exception e) {
            log.error("Persona- obtener por documento"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new ResponseEntity(false, e.getMessage(), response);
        }
    }

    @GetMapping(path = "/obtenerPorId/{id}")
    @ApiOperation(value = "obtener por id", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResponseEntity obtenerPorId(@PathVariable(name = "id") Integer id) {
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            log.info("PERSONA A OBTENER: "+id);
            response = personaService.obtenerPorId(id);
            log.info("Persona- obtener por id", "Proceso realizado correctamente");

            return new ResponseEntity(true, "ok", response);
        } catch (Exception e) {
            log.error("Persona- obtener por id "+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new ResponseEntity(false, e.getMessage(), response);
        }
    }

    @PostMapping(path = "/insertar")
    @ApiOperation(value = "Insertar Persona", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity insertar(
            @Valid @RequestBody PersonaDTO personaDTO) {
        ResultClassEntity response = new ResultClassEntity<>();
        return new org.springframework.http.ResponseEntity(personaService.insertar(personaDTO), HttpStatus.CREATED);
    }
}

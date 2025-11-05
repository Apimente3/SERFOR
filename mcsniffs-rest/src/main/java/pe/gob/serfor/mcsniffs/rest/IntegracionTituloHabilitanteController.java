package pe.gob.serfor.mcsniffs.rest;


import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.gob.serfor.mcsniffs.dto.integracion.FiltroPlanManejo;
import pe.gob.serfor.mcsniffs.dto.integracion.FiltroTituloHabilitante;
import pe.gob.serfor.mcsniffs.entity.ResponseEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.TituloHabilitanteEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.IntegracionTituloHabilitanteService;

import java.util.List;

@RestController
@RequestMapping(Urls.integracionTituloHabilitante.BASE)
public class IntegracionTituloHabilitanteController extends AbstractRestController {
    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(IntegracionTituloHabilitanteController.class);

    @Autowired
    IntegracionTituloHabilitanteService integracionTituloHabilitanteService;

    @PostMapping(path = "/consultarTituloHabilitante")
    @ApiOperation(value = "consultarTituloHabilitante", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity consultarTituloHabilitante(
            @RequestBody FiltroTituloHabilitante filtroTituloHabilitante ) {
        log.info("IntegracionTituloHabilitanteController - consultarTituloHabilitante", filtroTituloHabilitante.toString());
        ResponseEntity result = null;
        ResultClassEntity response;
        try {

            response = integracionTituloHabilitanteService.listarTituloHabilitante(filtroTituloHabilitante);

            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("IntegracionTituloHabilitanteController - consultarTituloHabilitante", "Proceso realizado correctamente th");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("IntegracionTituloHabilitanteController - consultarTituloHabilitante", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/consultarPlanManejo")
    @ApiOperation(value = "consultarPlanManejo", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity consultarPlanManejo(
            @RequestBody FiltroPlanManejo filtroPlanManejo ) {
        log.info("IntegracionTituloHabilitanteController - filtroPlanManejo", filtroPlanManejo.toString());
        ResponseEntity result = null;
        ResultClassEntity response;
        try {

            response = integracionTituloHabilitanteService.listarPlanManejo(filtroPlanManejo);

            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("IntegracionTituloHabilitanteController - consultarPlanManejo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("IntegracionTituloHabilitanteController - consultarPlanManejo", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/consultarPlanManejoCensoForestal")
    @ApiOperation(value = "consultarPlanManejoCensoForestal", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity consultarPlanManejoCensoForestal(
            @RequestBody FiltroPlanManejo filtroPlanManejo ) {
        log.info("IntegracionTituloHabilitanteController - consultarPlanManejoCensoForestal", filtroPlanManejo.toString());
        ResponseEntity result = null;
        ResultClassEntity response;
        try {

            response = integracionTituloHabilitanteService.listarPlanManejoCensoForestal(filtroPlanManejo);

            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("IntegracionTituloHabilitanteController - consultarPlanManejoCenso", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("IntegracionTituloHabilitanteController - consultarPlanManejoCenso", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}

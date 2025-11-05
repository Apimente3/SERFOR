package pe.gob.serfor.mcsniffs.rest;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.entity.ActividadSilviculturalDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.ActividadSilviculturalEntity;
import pe.gob.serfor.mcsniffs.entity.ResponseEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDetallePgmfDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDto;
import pe.gob.serfor.mcsniffs.entity.PlanificacionBosque.PGMF.SistemaManejoAprovechamientoLaboresSilviculturales.SistemaManejoDto;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.ActividadSilviculturalService;

@RestController
@RequestMapping(Urls.actividadSilvicultural.BASE)
public class ActividadSilviculturalController extends AbstractRestController {
   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ActividadSilviculturalController.class);

    @Autowired
    private ActividadSilviculturalService actividadSilviculturalService;

    @GetMapping(path = "/listarActividadSilviculturalTipo")
    @ApiOperation(value = "listarActividadSilviculturalTipo por idPlanManejo", authorizations = {
            @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity<ActividadSilviculturalDto>> listarActividadSilviculturalFiltroTipo(
            @RequestParam(defaultValue = "0") Integer idPlanManejo, @RequestParam(defaultValue = "") String idTipo) {
        log.info("ActividadSilviculturalController - listarActividadSilvicultural", idPlanManejo, idTipo);
        ResponseEntity result = null;
        ResultClassEntity<ActividadSilviculturalDto> response = new ResultClassEntity<>();
        try {
            response = actividadSilviculturalService.ListarActividadSilviculturalFiltroTipo(idPlanManejo, idTipo);
            if (response.getSuccess()) {
                log.info("ActividadSilviculturalController - listarActividadSilvicultural", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }           
        } catch (Exception e) {
            log.error("ActividadSilviculturalController - listarActividadSilvicultural", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/registrarActividadSilvicultural")
    @ApiOperation(value = "registrarActividadSilvicultural", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarActividadSilvicultural(
            @RequestBody List<ActividadSilviculturalEntity> list) {
        log.info("ActividadSilviculturalController - registrarActividadSilvicultural", list.toString());
        ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = actividadSilviculturalService.RegistrarActividadSilvicultural(list);
            if (response.getSuccess()) {
                log.info("ActividadSilviculturalController - registrarActividadSilvicultural", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }

        } catch (Exception e) {
            log.error("ActividadSilviculturalController -registrarActividadSilvicultural", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/eliminarActividadSilviculturalPgmf")
    @ApiOperation(value = "eliminarActividadSilviculturalPgmf", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarActividadSilviculturalPgmf(
            @RequestBody List<ActividadSilviculturalDetalleEntity> lista) {

        log.info("ActividadSilviculturalController - eliminarActividadSilviculturalPgmf", lista);
        ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = actividadSilviculturalService.EliminarActividadSilviculturalPgmf(lista);
            if (response.getSuccess()) {
                log.info("ActividadSilviculturalController - eliminarActividadSilviculturalPgmf","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("ActividadSilviculturalController - eliminarActividadSilviculturalPgmf", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @GetMapping(path = "/listarActividadSilvicultural")
    @ApiOperation(value = "listarActividadSilvicultural por idPlanManejo", authorizations = {
            @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<List<ActividadSilviculturalDetalleDto>> listarActividadSilviculturalDetalle(
            @RequestParam(required = false) Integer idPlanManejo,
            @RequestParam(required = false) String codigoPlan) {
       
        try {
            log.info("ActividadSilviculturalController - listarActividadSilviculturalDetalle","Proceso realizado correctamente");
            return new ResponseEntity(true, "ok",
                    actividadSilviculturalService.ListarActividadSilvicultural(idPlanManejo,codigoPlan));
        } catch (Exception e) {
            log.error("ActividadSilviculturalController - listarActividadSilviculturalDetalle"+"Ocurrió un error : " + e.getMessage());
            return new ResponseEntity(false, e.getMessage(), null);
        }
            
            
    }

    @PostMapping(path = "/registrarLaborSilvicultural")
    @ApiOperation(value = "registrarActividadSilvicultural", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarLaborSilvicultural(
            @RequestBody List<ActividadSilviculturalEntity> list) {
        log.info("ActividadSilviculturalController - registrarActividadSilvicultural", list.toString());
        ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = actividadSilviculturalService.RegistrarLaborSilvicultural(list);
            log.info("ActividadSilviculturalController - registrarActividadSilvicultural", "Proceso realizado correctamente");
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("ActividadSilviculturalController - registrarActividadSilvicultural", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Roberto M. [15-09-2021]
     * @modificado:
     * @descripción: {eliminar labores silvicturales}
     *
     */
    @PostMapping(path = "/eliminarActividadSilviculturalDema")
    @ApiOperation(value = "eliminarActividadSilviculturalDema", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarActividadSilviculturalDema(
            @RequestBody List<ActividadSilviculturalDetalleEntity> lista) {        
        log.info("ActividadSilviculturalController - eliminarActividadSilviculturalDema", lista);
        ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = actividadSilviculturalService.EliminarActividadSilviculturalDema(lista);
            log.info("ActividadSilviculturalController - eliminarActividadSilviculturalDema", "Proceso realizado correctamente");
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("ActividadSilviculturalController - eliminarActividadSilviculturalDema", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    //region PFDM
    @GetMapping(path = "/listarActividadSilviculturalPFDM")
    @ApiOperation(value = "ListarActividadSilviculturalPFDM por IdPlanManejo", authorizations = {
            @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity<ActividadSilviculturalDto>> ListarActividadSilviculturalPFDM(
            @RequestParam(defaultValue = "0") Integer idPlanManejo,
            @RequestParam(defaultValue = "0") String idTipo
            ) {    
        log.info("ActividadSilviculturalController - ListarActividadSilviculturalPFDM", idPlanManejo);
        ResponseEntity result = null;
        ResultClassEntity<ActividadSilviculturalDto> response = new ResultClassEntity<>();
        try {
            response = actividadSilviculturalService.ListarActividadSilviculturalPFDM(idPlanManejo, idTipo);
            log.info("ActividadSilviculturalController - ListarActividadSilviculturalPFDM", "Proceso realizado correctamente");
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("ActividadSilviculturalController - ListarActividadSilviculturalPFDM", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/eliminarActividadSilviculturalPFDM")
    @ApiOperation(value = "eliminarActividadSilviculturalPFDM", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarActividadSilviculturalPFDM(
            @RequestBody List<ActividadSilviculturalDetalleEntity> lista) {
        log.info("ActividadSilviculturalController - eliminarActividadSilviculturalPFDM", lista);
        ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = actividadSilviculturalService.EliminarActividadSilviculturalDema(lista);
            log.info("ActividadSilviculturalController - eliminarActividadSilviculturalPFDM",
                    "Proceso realizado correctamente");
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("ActividadSilviculturalController - eliminarActividadSilviculturalPFDM"+"Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/guardarSistemaManejoPFDM")
    @ApiOperation(value = "guardarSistemaManejoPFDM", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity GuardarSistemaManejoPFDM(
            @RequestBody SistemaManejoDto param) {
        log.info("ActividadSilviculturalController - GuardarSistemaManejoPFDM", param);
        ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = actividadSilviculturalService.GuardarSistemaManejoPFDM(param);
            log.info("ActividadSilviculturalController - GuardarSistemaManejoPFDM",
                    "Proceso realizado correctamente");
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("ActividadSilviculturalController - GuardarSistemaManejoPFDM"+"Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(path = "/listarActividadSilviculturalCabecera")
    @ApiOperation(value = "listarActividadSilviculturalCabecera por IdPlanManejo", authorizations = {
            @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity<List<ActividadSilviculturalDto>>> ListarActividadSilviculturalCabecera(
            @RequestParam(defaultValue = "0") Integer idPlanManejo) {
        log.info("ActividadSilviculturalController - ListarActividadSilviculturalCabecera", idPlanManejo);
        ResponseEntity result = null;
        ResultClassEntity<List<ActividadSilviculturalDto>> response = new ResultClassEntity<>();
        try {
            response = actividadSilviculturalService.ListarActividadSilviculturalCabecera(idPlanManejo);
            log.info("ActividadSilviculturalController - ListarActividadSilviculturalCabecera",
                    "Proceso realizado correctamente");
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("ActividadSilviculturalController - ListarActividadSilviculturalCabecera"+"Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/listarActividadSilvicultural")
    @ApiOperation(value = "listarActividadSilvicultural", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarActividadSilvicultural(
            @RequestBody ActividadSilviculturalDto dto) {
        log.info("ActividadSilviculturalController - listarActividadSilvicultural", dto.toString());
        ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = actividadSilviculturalService.listarActividadSilvicultural(dto);
            if (response.getSuccess()) {
                log.info("ActividadSilviculturalController - listarActividadSilvicultural", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }

        } catch (Exception e) {
            log.error("ActividadSilviculturalController -listarActividadSilvicultural", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    

    @PostMapping(path = "/eliminarActividadSilvicultural")
    @ApiOperation(value = "eliminarActividadSilvicultural", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarActividadSilvicultural(@RequestBody List<ActividadSilviculturalDto> list) {
        log.info("ActividadSilviculturalController - eliminarActividadSilvicultural", list.toString());
        ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = actividadSilviculturalService.eliminarActividadSilvicultural(list);
            if (response.getSuccess()) {
                log.info("ActividadSilviculturalController - eliminarActividadSilvicultural", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }

        } catch (Exception e) {
            log.error("ActividadSilviculturalController -eliminarActividadSilvicultural", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

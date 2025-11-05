package pe.gob.serfor.mcsniffs.rest;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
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
import pe.gob.serfor.mcsniffs.entity.EvaluacionResultadoEntity;
import pe.gob.serfor.mcsniffs.entity.PlanManejoEntity;
import pe.gob.serfor.mcsniffs.entity.ResponseEntity;
import pe.gob.serfor.mcsniffs.entity.ResultArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.EvaluacionResultadoAprovechamientoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.EvaluacionResultadoDetalleAprovechamientoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.EvaluacionResultadoInformeDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoEvaluacion.CompiladoPgmfDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.EvaluacionResultadoDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.EvaluacionResultadoInforme;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.EvaluacionResultadoService;

@RestController
@RequestMapping(Urls.evaluacionResultado.BASE)
public class EvaluacionResultadoController extends AbstractRestController {
    private static final org.apache.logging.log4j.Logger log = LogManager
            .getLogger(EvaluacionResultadoController.class);

    @Autowired
    private EvaluacionResultadoService service;

    /**
     * @autor: Rafael Azaña [27/10-2021]
     * @modificado:
     * @descripción: {REGISTRAR Y ACTUALIZAR EL RESULTADO DE LA EVALUACION}
     * @param:EvaluacionResultadoEntity
     */

    @PostMapping(path = "/registrarEvaluacionResultado")
    @ApiOperation(value = "registrar EvaluacionResultado", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarEvaluacionResultado(
            @RequestBody List<EvaluacionResultadoEntity> list) {
        log.info("EvaluacionResultadoController - registrarEvaluacionResultado", list.toString());
        ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = service.RegistrarEvaluacionResultado(list);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionResultadoController - registrarEvaluacionResultado",
                        "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("EvaluacionResultadoController -registrarEvaluacionResultado",
                    "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/registrarReformulacionEvaluacionResultado")
    @ApiOperation(value = "registrar EvaluacionResultado", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarReformulacionEvaluacionResultado(
            @RequestBody List<EvaluacionResultadoEntity> list) {
        log.info("EvaluacionResultadoController - registrarReformulacionEvaluacionResultado", list.toString());
        ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = service.registrarReformulacionEvaluacionResultado(list);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionResultadoController - registrarReformulacionEvaluacionResultado",
                        "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("EvaluacionResultadoController -registrarReformulacionEvaluacionResultado",
                    "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    /**
     * @autor: Rafael Azaña [27-10-2021]
     * @descripción: {Listar Evaluacionesultado}
     * @param: EvaluacionResultadoDetalleDto
     * @return: ResponseEntity<ResponseVO>
     */

    @PostMapping(path = "/listarEvaluacionesultado")
    @ApiOperation(value = "Listar Evaluacionesultado", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<EvaluacionResultadoDetalleDto>> listarEvaluacionesultado(
            @RequestParam(required = false) Integer idPlanManejo,
            @RequestParam(required = false) String codResultado,
            @RequestParam(required = false) String subCodResultado) {

        log.info("EvaluacionResultadoController - listarEvaluacionesultado", idPlanManejo.toString(),
                codResultado.toString(), subCodResultado.toString());
        try {
            log.info("EvaluacionResultadoController - listarEvaluacionesultado", "Proceso realizado correctamente");
            return service.ListarEvaluacionResultado(idPlanManejo, codResultado, subCodResultado);
        } catch (Exception ex) {

            ResultClassEntity<List<EvaluacionResultadoDetalleDto>> result = new ResultClassEntity<>();
            log.error("EvaluacionesultadoController - listarEvaluacionesultado",
                    "Ocurrió un error en: " + ex.getMessage());

            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Rafael Azaña [18/10-2021]
     * @modificado:
     * @descripción: {ELIMINAR POTENCIAL FORESTAL}
     * @param:PotencialProduccionForestalDto
     */

    @PostMapping(path = "/eliminarEvaluacionesultado")
    @ApiOperation(value = "eliminarEvaluacionesultado", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarEvaluacionesultado(
            @RequestBody EvaluacionResultadoDetalleDto evaluacionResultadoDetalleDto) {
        log.info("EvaluacionesultadoController - eliminarEvaluacionesultado", evaluacionResultadoDetalleDto.toString());
        ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = service.EliminarEvaluacionResultado(evaluacionResultadoDetalleDto);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionResultadoController - eliminarEvaluacionesultado",
                        "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("EvaluacionesultadoController - eliminarEvaluacionesultado" + "Ocurrió un error :"
                    + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/evaluacionesultadoNotificar")
    @ApiOperation(value = "evaluacionesultadoNotificar", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity evaluacionesultadoNotificar(
            @RequestBody PlanManejoEntity planManejo) {
        log.info("EvaluacionesultadoController - evaluacionesultadoNotificar", planManejo.toString());
        ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = service.evaluacionesultadoNotificar(planManejo);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionResultadoController - evaluacionesultadoNotificar",
                        "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("EvaluacionesultadoController - evaluacionesultadoNotificar" + "Ocurrió un error :"
                    + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/evaluacionPlantillaInforme")
    @ApiOperation(value = "evaluacionPlantillaInforme", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultArchivoEntity> evaluacionPlantillaInforme(
            @RequestBody EvaluacionResultadoInforme data)
            throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("EvaluacionResultadoController - evaluacionPlantillaInforme", data.toString());

        try {
            result = service.evaluacionPlantillaInforme(data);
            log.info("Service - consolidado: Proceso realizado correctamente");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            log.error("Service - Se descargo la dema correctamente");
            log.info("EvaluacionResultadoController - evaluacionPlantillaInforme", "Proceso realizado correctamente");
            return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);

        } catch (Exception e) {
            log.error("EvaluacionResultadoController - evaluacionPlantillaInforme" + "Ocurrió un error :"
                    + e.getMessage());
            result.setMessage(Constantes.MESSAGE_ERROR_500);

            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/evaluacionPlantillaResolucion")
    @ApiOperation(value = "evaluacionPlantillaResolucion", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultArchivoEntity> evaluacionPlantillaResolucion(
            @RequestBody EvaluacionResultadoInforme data)
            throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("EvaluacionResultadoController - evaluacionPlantillaResolucion", data.toString());

        try {
            result = service.evaluacionPlantillaResolucion(data);
            log.info("Service - consolidado: Proceso realizado correctamente");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            log.error("Service - Se descargo la dema correctamente");
            log.info("EvaluacionResultadoController - evaluacionPlantillaResolucion",
                    "Proceso realizado correctamente");
            return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);

        } catch (Exception e) {
            log.error("EvaluacionResultadoController - evaluacionPlantillaResolucion" + "Ocurrió un error :"
                    + e.getMessage());
            result.setMessage(Constantes.MESSAGE_ERROR_500);

            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Abner Valdez Huaraca / 23-09-2024
     * @descripción: {REGISTRAR Y ACTUALIZAR EL RESULTADO DE LA EVALUACION DEL
     *               ESQUEMA DE APROVECHAMIENTO}
     * @param:EvaluacionResultadoAprovechamientoDto
     */

    @PostMapping(path = "/registrarEvaluacionResultadoAprov")
    @ApiOperation(value = "registrar EvaluacionResultado para esquema de aprovechamiento", authorizations = {
            @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarEvaluacionResultadoAprov(
            @RequestBody EvaluacionResultadoAprovechamientoDto item) {
        log.info("EvaluacionResultadoController - registrarEvaluacionResultadoAprov", item.toString());
        ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = service.registrarEvaluacionResultadoAprov(item);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionResultadoController - registrarEvaluacionResultadoAprov",
                        "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("EvaluacionResultadoController - registrarEvaluacionResultadoAprov",
                    "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Abner Valdez Huaraca [24-09-2024]
     * @descripción: {Listar Evaluacionesultado del esquema aprovechamiento}
     * @param: idPlanManejo,tipoDocumento
     * @return: ResultClassEntity<EvaluacionResultadoDetalleAprovechamientoDto>
     */

    @PostMapping(path = "/listarEvaluacionResultadoAprov")
    @ApiOperation(value = "Listar Evaluacionesultado de esquema aprovechamiento", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<EvaluacionResultadoDetalleAprovechamientoDto>> listarEvaluacionesultadoAprov(
            @RequestParam(required = true) Integer idPlanManejo,
            @RequestParam(required = false) String tipoDocumento) {
        ResultClassEntity<List<EvaluacionResultadoDetalleAprovechamientoDto>> result = new ResultClassEntity<>();
        log.info("EvaluacionResultadoController - listarEvaluacionesultadoAprov", idPlanManejo.toString());
        try {
            log.info("EvaluacionResultadoController - listarEvaluacionesultadoAprov",
                    "Proceso realizado correctamente");
            result = service.listarEvaluacionResultadoAprov(idPlanManejo, tipoDocumento);
        } catch (Exception ex) {
            log.error("EvaluacionesultadoController - listarEvaluacionesultadoAprov",
                    "Ocurrió un error en: " + ex.getMessage());

            result.setSuccess(false);
            result.setData(null);
        }
        return result;
    }

    @PostMapping(path = "/plantillaInformeEvaluacionAprovechamiento")
    @ApiOperation(value = "Descagar plantila de informe de registro para esquema aprovechamiento", authorizations = {
            @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultArchivoEntity> plantillaInformeEvaluacionAprovechamiento(
            @RequestBody EvaluacionResultadoInformeDto data)
            throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("EvaluacionResultadoController - plantillaInformeEvaluacionAprovechamiento", data.toString());

        try {
            result = service.plantillaInformeEvaluacionAprovechamiento(data);
            log.info("Service - consolidado: Proceso realizado correctamente");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            log.error("Service - Se descargo la dema correctamente");
            log.info("EvaluacionResultadoController - plantillaInformeEvaluacionAprovechamiento",
                    "Proceso realizado correctamente");
            return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);

        } catch (Exception e) {
            log.error("EvaluacionResultadoController - plantillaInformeEvaluacionAprovechamiento" + "Ocurrió un error :"
                    + e.getMessage());
            result.setMessage(Constantes.MESSAGE_ERROR_500);

            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

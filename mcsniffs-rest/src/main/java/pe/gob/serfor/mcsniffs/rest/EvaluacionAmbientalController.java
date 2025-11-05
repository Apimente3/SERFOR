package pe.gob.serfor.mcsniffs.rest;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import org.apache.logging.log4j.LogManager;
import org.springframework.http.HttpStatus;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.MultipartFile;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Parametro.EvaluacionAmbientalDto;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.gob.serfor.mcsniffs.service.EvaluacionAmbientalService;

import java.util.List;

/**
 * @autor: Harry Coa [18-07-2021]
 * @modificado:
 * @descripción: {Controller Evaluacion Ambiental}
 * @param:OrdenamientoProteccionEntity
 */
@RestController
@RequestMapping(Urls.evaluacionAmbiental.BASE)
public class EvaluacionAmbientalController extends AbstractRestController{
   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(EvaluacionAmbientalController.class);

    @Autowired
    private EvaluacionAmbientalService evaluacionAmbientalService;

    /**
     * @autor: Harry Coa [18-07-2021]
     * @modificado:
     * @descripción: {Registrar Evaluacion Ambiental}
     * @param:OrdenamientoProteccionEntity
     */

    @PostMapping(path = "/registrarEvaluacionAmbiental")
    @ApiOperation(value = "registrarEvaluacionAmbiental" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarEvaluacionAmbiental(@RequestBody List<EvaluacionAmbientalEntity> list){
        log.info("EvaluacionAmbientalController - RegistrarEvaluacionAmbiental", list.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity<String> result = null;
        ResultClassEntity response ;
        try {
            response = evaluacionAmbientalService.registrarEvaluacionAmbientalDetalleSub(list);
            log.info("EvaluacionAmbientalController - RegistrarEvaluacionAmbiental","Proceso realizado correctamente");
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e){
            log.error("EvaluacionAmbientalController - RegistrarEvaluacionAmbiental"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/registrarEvaluacionAmbientalXls")
    @ApiOperation(value = "registrarEvaluacionAmbientalXls" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarEvaluacionAmbientalDetalleSubXls(@RequestBody EvaluacionAmbientalEntity entidad){
        log.info("EvaluacionAmbientalController - registrarEvaluacionAmbientalDetalleSubXls", entidad.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity<String> result = null;
        ResultClassEntity response ;
        try {
            response = evaluacionAmbientalService.registrarEvaluacionAmbientalDetalleSubXls(entidad);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionAmbientalController - registrarEvaluacionAmbientalDetalleSubXls","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e){
            log.error("EvaluacionAmbientalController - registrarEvaluacionAmbientalDetalleSubXls"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Harry Coa [24-07-2021]
     * @modificado:
     * @descripción: {listar por filtros}
     * @param:OrdenamientoProteccionEntity
     */

    @PostMapping(path = "/listarFiltrosEvalAmbientalAprovechamiento")
    @ApiOperation(value = "listarFiltrosEvalAmbientalAprovechamiento" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarFiltrosEvaluacionAmbiental(@RequestBody EvaluacionAmbientalAprovechamientoEntity entidad){
        log.info("EvaluacionAmbientalController - listarFiltrosEvaluacionAmbiental", entidad.toString());
        try{
            log.info("EvaluacionAmbientalController - listarFiltrosEvaluacionAmbiental","Proceso realizado correctamente");
            return  new ResponseEntity (true, "ok", evaluacionAmbientalService.listarEvaluacionAprovechamientoFiltro(entidad));
        }catch (Exception e){
            log.error("EvaluacionAmbientalController - listarFiltrosEvaluacionAmbiental"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(false,e.getMessage(),null);
        }
    }

    /**
     * @autor: Harry Coa [24-07-2021]
     * @modificado:
     * @descripción: {registrar por filtros}
     * @param:OrdenamientoProteccionEntity
     */
    @PostMapping(path = "/registrarAprovechamientoEvalAmbiental")
    @ApiOperation(value = "registrarAprovechamientoEvalAmbiental" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarAprovechamientoEvalAmbiental(@RequestBody List<EvaluacionAmbientalAprovechamientoEntity> entidades){
        log.info("EvaluacionAmbientalController - RegistrarEvaluacionAmbiental", entidades.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity<String> result = null;
        ResultClassEntity response ;
        try {
            response = evaluacionAmbientalService.registrarAprovechamientoEvaluacionAmbiental(entidades);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionAmbientalController - RegistrarEvaluacionAmbiental","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e){
            log.error("EvaluacionAmbientalController - RegistrarEvaluacionAmbiental"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    

    @PostMapping(path = "/eliminarPlanGestionExcel")
    @ApiOperation(value = "eliminarPlanGestionExcel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarPlanGestionExcel(@RequestBody EvaluacionAmbientalAprovechamientoEntity request) {
                                                                                
        log.info("EvaluacionAmbientalController - eliminarPlanGestionExcel");
        ResponseEntity result = null;
        ResultClassEntity response ;
        try {
            response = evaluacionAmbientalService.eliminarPlanGestionExcel(request);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionAmbientalController - eliminarPlanGestionExcel","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("EvaluacionAmbientalController - eliminarPlanGestionExcel"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/registrarPlanGestionExcel")
    @ApiOperation(value = "registrarPlanGestionExcel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarPlanGestionExcel(@RequestParam("file") MultipartFile file,
                                                                            @RequestParam("nombreHoja") String nombreHoja,
                                                                            @RequestParam("numeroFila") Integer numeroFila,
                                                                            @RequestParam("numeroColumna") Integer numeroColumna,
                                                                            @RequestParam("idPlanManejo") Integer idPlanManejo,
                                                                            @RequestParam("codTipoAprovechamiento") String codTipoAprovechamiento,
                                                                            @RequestParam("tipoAprovechamiento") String tipoAprovechamiento,
                                                                            @RequestParam("tipoNombreAprovechamiento") String tipoNombreAprovechamiento,
                                                                            @RequestParam("idUsuarioRegistro") Integer idUsuarioRegistro) {
                                                                                
        log.info("EvaluacionAmbientalController - registrarPlanGestionExcel");
        ResponseEntity result = null;
        ResultClassEntity response ;
        try {
            response = evaluacionAmbientalService.registrarPlanGestionExcel(file, nombreHoja, numeroFila, numeroColumna, idPlanManejo, codTipoAprovechamiento, tipoAprovechamiento, tipoNombreAprovechamiento, idUsuarioRegistro);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionAmbientalController - registrarPlanGestionExcel","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("EvaluacionAmbientalController - registrarPlanGestionExcel"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/eliminarPlanAccionExcel")
    @ApiOperation(value = "eliminarPlanAccionExcel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarPlanAccionExcel(@RequestBody EvaluacionAmbientalAprovechamientoEntity request) {
                                                                                
        log.info("EvaluacionAmbientalController - eliminarPlanAccionExcel");
        ResponseEntity result = null;
        ResultClassEntity response ;
        try {
            response = evaluacionAmbientalService.eliminarPlanAccionExcel(request);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionAmbientalController - eliminarPlanAccionExcel","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("EvaluacionAmbientalController - eliminarPlanAccionExcel"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }




    @PostMapping(path = "/registrarPlanAccionExcel")
    @ApiOperation(value = "registrarPlanAccionExcel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarPlanAccionExcel(@RequestParam("file") MultipartFile file,
                                                                  @RequestParam("nombreHoja") String nombreHoja,
                                                                  @RequestParam("numeroFila") Integer numeroFila,
                                                                  @RequestParam("numeroColumna") Integer numeroColumna,
                                                                  @RequestParam("idPlanManejo") Integer idPlanManejo,
                                                                  @RequestParam("codTipoAprovechamiento") String codTipoAprovechamiento,
                                                                  @RequestParam("tipoAprovechamiento") String tipoAprovechamiento,
                                                                  @RequestParam("tipoNombreAprovechamiento") String tipoNombreAprovechamiento,
                                                                  @RequestParam("idUsuarioRegistro") Integer idUsuarioRegistro) {
        
        log.info("EvaluacionAmbientalController - registrarPlanAccionExcel", file.toString(), nombreHoja.toString(), numeroFila.toString(), numeroColumna.toString(), idPlanManejo.toString(), codTipoAprovechamiento.toString(), tipoAprovechamiento.toString(), tipoNombreAprovechamiento.toString(), idUsuarioRegistro.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try {
            response = evaluacionAmbientalService.registrarPlanAccionExcel(file, nombreHoja, numeroFila, numeroColumna, idPlanManejo, codTipoAprovechamiento, tipoAprovechamiento, tipoNombreAprovechamiento, idUsuarioRegistro);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionAmbientalController - registrarPlanAccionExcel","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("EvaluacionAmbientalController - registrarPlanAccionExcel"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/eliminarPlanVigilanciaExcel")
    @ApiOperation(value = "eliminarPlanVigilanciaExcel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarPlanVigilanciaExcel(@RequestBody EvaluacionAmbientalAprovechamientoEntity request) {
                                                                                
        log.info("EvaluacionAmbientalController - eliminarPlanVigilanciaExcel");
        ResponseEntity result = null;
        ResultClassEntity response ;
        try {
            response = evaluacionAmbientalService.eliminarPlanVigilanciaExcel(request);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionAmbientalController - eliminarPlanVigilanciaExcel","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("EvaluacionAmbientalController - eliminarPlanVigilanciaExcel"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }





    @PostMapping(path = "/registrarPlanVigilanciaExcel")
    @ApiOperation(value = "registrarPlanVigilanciaExcel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarPlanVigilanciaExcel(@RequestParam("file") MultipartFile file,
                                                                            @RequestParam("nombreHoja") String nombreHoja,
                                                                            @RequestParam("numeroFila") Integer numeroFila,
                                                                            @RequestParam("numeroColumna") Integer numeroColumna,
                                                                            @RequestParam("idPlanManejo") Integer idPlanManejo,
                                                                            @RequestParam("codTipoAprovechamiento") String codTipoAprovechamiento,
                                                                            @RequestParam("tipoAprovechamiento") String tipoAprovechamiento,
                                                                            @RequestParam("tipoNombreAprovechamiento") String tipoNombreAprovechamiento,
                                                                            @RequestParam("idUsuarioRegistro") Integer idUsuarioRegistro) {
        
        log.info("EvaluacionAmbientalController - registrarPlanAccionExcel");
        ResponseEntity result = null;
        ResultClassEntity response ;
        try {
            response = evaluacionAmbientalService.registrarPlanVigilanciaExcel(file, nombreHoja, numeroFila, numeroColumna, idPlanManejo, codTipoAprovechamiento, tipoAprovechamiento, tipoNombreAprovechamiento, idUsuarioRegistro);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionAmbientalController - registrarPlanVigilanciaExcel","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("EvaluacionAmbientalController - registrarPlanVigilanciaExcel"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/eliminarPlanContingenciaExcel")
    @ApiOperation(value = "eliminarPlanContingenciaExcel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminaPlanContingenciaExcel(@RequestBody EvaluacionAmbientalAprovechamientoEntity request) {
                                                                                
        log.info("EvaluacionAmbientalController - eliminarPlanContingenciaExcel");
        ResponseEntity result = null;
        ResultClassEntity response ;
        try {
            response = evaluacionAmbientalService.eliminarPlanContingenciaExcel(request);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionAmbientalController - eliminarPlanContingenciaExcel","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("EvaluacionAmbientalController - eliminarPlanContingenciaExcel"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }




    @PostMapping(path = "/registrarPlanContingenciaExcel")
    @ApiOperation(value = "registrarPlanContingenciaExcel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarPlanContingenciaExcel(@RequestParam("file") MultipartFile file,
                                                                                @RequestParam("nombreHoja") String nombreHoja,
                                                                                @RequestParam("numeroFila") Integer numeroFila,
                                                                                @RequestParam("numeroColumna") Integer numeroColumna,
                                                                                @RequestParam("idPlanManejo") Integer idPlanManejo,
                                                                                @RequestParam("codTipoAprovechamiento") String codTipoAprovechamiento,
                                                                                @RequestParam("tipoAprovechamiento") String tipoAprovechamiento,
                                                                                @RequestParam("tipoNombreAprovechamiento") String tipoNombreAprovechamiento,
                                                                                @RequestParam("idUsuarioRegistro") Integer idUsuarioRegistro) {
        log.info("EvaluacionAmbientalController - registrarPlanAccionExcel");
        ResponseEntity result = null;
        ResultClassEntity response ;
        try {
            response = evaluacionAmbientalService.registrarPlanContingenciaExcel(file, nombreHoja, numeroFila, numeroColumna, idPlanManejo, codTipoAprovechamiento, tipoAprovechamiento, tipoNombreAprovechamiento, idUsuarioRegistro);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionAmbientalController - registrarPlanContingenciaExcel","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("EvaluacionAmbientalController - registrarPlanContingenciaExcel"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Harry Coa [24-07-2021]
     * @modificado:
     * @descripción: {listar por filtros}
     * @param:OrdenamientoProteccionEntity
     */
    @PostMapping(path = "/listarFiltrosEvalAmbientalActividad")
    @ApiOperation(value = "listarFiltrosEvalAmbientalActividad" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarFiltrosEvalAmbientalActividad(@RequestBody EvaluacionAmbientalActividadEntity entidad){
        log.info("EvaluacionAmbientalController - listarFiltrosEvalAmbientalActividad", entidad.toString());
        try{
            log.info("EvaluacionAmbientalController - listarFiltrosEvalAmbientalActividad","Proceso realizado correctamente");
            return  new ResponseEntity (true, "ok", evaluacionAmbientalService.listarEvaluacionActividadFiltro(entidad));
        }catch (Exception e){
            log.error("EvaluacionAmbientalController - listarFiltrosEvalAmbientalActividad"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(false,e.getMessage(),null);
        }
    }


    /**
     * @autor: Harry Coa [25-07-2021]
     * @modificado:
     * @descripción: {registrar por filtros}
     * @param:OrdenamientoProteccionEntity
     */
    @PostMapping(path = "/registrarActividadEvalAmbiental")
    @ApiOperation(value = "registrarActividadEvalAmbiental" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarActividadEvalAmbiental(@RequestBody EvaluacionAmbientalActividadEntity entidad){
        log.info("EvaluacionAmbientalController - registrarActividadEvalAmbiental", entidad.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity<String> result = null;
        ResultClassEntity response ;
        try {
            response = evaluacionAmbientalService.registrarActividadEvaluacionAmbiental(entidad);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionAmbientalController - registrarActividadEvalAmbiental","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e){
            log.error("EvaluacionAmbientalController - RegistrarEvaluacionAmbiental"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    /**
     * @autor: Harry Coa [26-07-2021]
     * @modificado:
     * @descripción: {listar Evaluacion ambiental tabla intermedia que relaciona la activad con el aprovechamiento}
     * @param:OrdenamientoProteccionEntity
     */

    @PostMapping(path = "/listarEvaluacionAmbiental")
    @ApiOperation(value = "listarEvaluacionAmbiental" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarEvaluacionAmbiental(@RequestBody EvaluacionAmbientalDto param){
        log.info("EvaluacionAmbientalController - listarEvaluacionAmbiental", param.toString());
        try{
            log.info("EvaluacionAmbientalController - listarEvaluacionAmbiental","Proceso realizado correctamente");
            return  new ResponseEntity (true, "ok", evaluacionAmbientalService.listarEvaluacionAmbiental(param));
        }catch (Exception e){
            log.error("EvaluacionAmbientalController - listarEvaluacionAmbiental"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(false,e.getMessage(),null);
        }
    }

    /**
     * @autor: Roberto Meiggs [07-02-2022]
     * @modificado:
     * @descripción: {listar Evaluacion ambiental tabla intermedia que relaciona la activad con el aprovechamiento}
     * @param:OrdenamientoProteccionEntity
     */

    @PostMapping(path = "/eliminarEvaluacionAmbientalAprovechamiento")
    @ApiOperation(value = "eliminarEvaluacionAmbientalAprovechamiento" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity eliminarEvaluacionAmbientalAprovechamiento(@RequestBody EvaluacionAmbientalAprovechamientoEntity param){
        log.info("EvaluacionAmbientalController - eliminarEvaluacionAmbientalAprovechamiento", param.toString());
        try{
            log.info("EvaluacionAmbientalController - eliminarEvaluacionAmbientalAprovechamiento","Proceso realizado correctamente");
            return new ResponseEntity (true, "ok", evaluacionAmbientalService.eliminarEvaluacionAmbientalAprovechamiento(param));
        }catch (Exception e){
            log.error("EvaluacionAmbientalController - eliminarEvaluacionAmbientalAprovechamiento"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(false,e.getMessage(),null);
        }
    }

    /**
     * @autor: Roberto Meiggs [07-02-2022]
     * @modificado:
     * @descripción: {Registrar Aprovechamiento Evaluacion Ambiental}
     * @param:List<EvaluacionAmbientalAprovechamientoEntity>
     */

    @PostMapping(path = "/registrarListEvaluacionAmbiental")
    @ApiOperation(value = "registrarListEvaluacionAmbiental" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity RegistrarListAprovechamientoEvaluacionAmbiental(@RequestBody List<EvaluacionAmbientalAprovechamientoEntity> list){
        log.info("EvaluacionAmbientalController - RegistrarListAprovechamientoEvaluacionAmbiental", list.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity<String> result = null;
        ResultClassEntity response ;
        try {
            response = evaluacionAmbientalService.RegistrarListAprovechamientoEvaluacionAmbiental(list);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionAmbientalController - RegistrarListAprovechamientoEvaluacionAmbiental","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e){
            log.error("EvaluacionAmbientalController - RegistrarListAprovechamientoEvaluacionAmbiental"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/eliminarEvaluacionAmbientalActividad")
    @ApiOperation(value = "eliminarEvaluacionAmbientalActividad" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarEvaluacionAmbientalActividad(@RequestBody EvaluacionAmbientalActividadEntity evaluacionAmbientalActividadEntity){
        log.info("EvaluacionAmbientalController - eliminarEvaluacionAmbientalActividad",evaluacionAmbientalActividadEntity.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = evaluacionAmbientalService.eliminarEvaluacionAmbientalActividad(evaluacionAmbientalActividadEntity);
            if (response.getSuccess()) {
                log.info("EvaluacionAmbientalController - eliminarEvaluacionAmbientalActividad", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("EvaluacionAmbientalController - eliminarEvaluacionAmbientalActividad"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/eliminarEvaluacionAmbientalAprovechamientoList")
    @ApiOperation(value = "eliminarEvaluacionAmbientalAprovechamientoList" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarEvaluacionAmbientalAprovechamientoList(@RequestBody EvaluacionAmbientalAprovechamientoEntity evaluacionAmbientalAprovechamientoEntity){
        log.info("EvaluacionAmbientalController - eliminarEvaluacionAmbientalAprovechamientoList",evaluacionAmbientalAprovechamientoEntity.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = evaluacionAmbientalService.eliminarEvaluacionAmbientalAprovechamientoList(evaluacionAmbientalAprovechamientoEntity);
            if (response.getSuccess()) {
                log.info("EvaluacionAmbientalController - eliminarEvaluacionAmbientalAprovechamientoList", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("EvaluacionAmbientalController - eliminarEvaluacionAmbientalAprovechamientoList"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/eliminarEvaluacionAmbiental")
    @ApiOperation(value = "eliminarEvaluacionAmbiental" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarEvaluacionAmbiental(@RequestBody EvaluacionAmbientalEntity evaluacionAmbientalEntity){
        log.info("EvaluacionAmbientalController - eliminarEvaluacionAmbiental",evaluacionAmbientalEntity.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = evaluacionAmbientalService.eliminarEvaluacionAmbiental(evaluacionAmbientalEntity);
            if (response.getSuccess()) {
                log.info("EvaluacionAmbientalController - eliminarEvaluacionAmbiental", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("EvaluacionAmbientalController - eliminarEvaluacionAmbiental"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


}

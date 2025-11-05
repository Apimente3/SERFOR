package pe.gob.serfor.mcsniffs.rest;

import java.util.Arrays;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import org.springframework.web.multipart.MultipartFile;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.*;
import pe.gob.serfor.mcsniffs.entity.PlanManejoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.entity.TipoDocumentoEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Evaluacion.EvaluacionGeneralDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoEvaluacion.CompiladoPgmfDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;
import pe.gob.serfor.mcsniffs.entity.Parametro.PlanManejoDto;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.EvaluacionDetalleService;
import pe.gob.serfor.mcsniffs.service.EvaluacionService;
import pe.gob.serfor.mcsniffs.service.PlanManejoService;

/**
 * @autor: Renzo Gabriel Meneses Gamarra [24-09-2021]
 * @modificado:
 * @descripción: { Controlador para el Plan Manejo Evaluación }
 */
@RestController
@RequestMapping(Urls.evaluacion.BASE)
public class EvaluacionController extends AbstractRestController {
   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(EvaluacionController.class);

    @Autowired
    private EvaluacionService evaluacionService;

    @Autowired
    private EvaluacionDetalleService evaluacionDetalleService;

    @Autowired
    private PlanManejoService planManejoService;

    //@Autowired
    //private EvaluacionArchivoService evaluacionArchivoService;

    @PostMapping(path = "/listarEvaluacion")
    @ApiOperation(value = "listarEvaluacion" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarEvaluacion(@RequestBody ListarEvaluacionDto param){
        log.info("EvaluacionController - listarEvaluacion",param.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = evaluacionService.listarEvaluacion(param);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionController - listarEvaluacion","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("EvaluacionController - listarEvaluacion"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/listarEvaluacionResumido")
    @ApiOperation(value = "listarEvaluacionResumido" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarEvaluacionResumido(@RequestBody EvaluacionResumidoDto param){
        log.info("EvaluacionController - listarEvaluacion",param.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = evaluacionService.listarEvaluacionResumido(param);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionController - listarEvaluacion","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("EvaluacionController - listarEvaluacion"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/listarEvaluacionPermisoForestal")
    @ApiOperation(value = "listarEvaluacionPermisoForestal" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarEvaluacionPermisoForestal(@RequestBody EvaluacionPermisoForestalDto param){
        log.info("EvaluacionController - listarEvaluacionPermisoForestal",param.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = evaluacionService.listarEvaluacionPermisoForestal(param);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionController - listarEvaluacionPermisoForestal","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("EvaluacionController - listarEvaluacionPermisoForestal"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/listarEvaluacionDetalle")
    @ApiOperation(value = "listarEvaluacionDetalle" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarEvaluacionDetalle(@RequestBody EvaluacionDetalleDto dto){
        log.info("EvaluacionController - listarEvaluacionDetalle",dto.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = evaluacionDetalleService.listarEvaluacionDetalle(dto);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("evaluacionDetalleService - listarEvaluacionDetalle","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("evaluacionDetalleService - listarEvaluacionDetalle"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @PostMapping(path = "/registrarEvaluacion")
    @ApiOperation(value = "registrarEvaluacion" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity registrarEvaluacion(@RequestBody EvaluacionDto param){
        log.info("EvaluacionController - registrarEvaluacion",param.toString());

        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = evaluacionService.registrarEvaluacion(param);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionController - registrarEvaluacion","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("EvaluacionController - registrarEvaluacion"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/registrarEvaluacionPermisoForestal")
    @ApiOperation(value = "registrarEvaluacionPermisoForestal" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity registrarEvaluacionPermisoForestal(@RequestBody EvaluacionPermisoForestalDto param){
        log.info("EvaluacionPermisoForestal - registrarEvaluacionPermisoForestal",param.toString());

        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = evaluacionService.registrarEvaluacionPermisoForestal(param);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionController - registrarEvaluacionPermisoForestal","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("EvaluacionController - registrarEvaluacionPermisoForestal"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/eliminarEvaluacion")
    @ApiOperation(value = "eliminarEvaluacion" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity eliminarEvaluacion(@RequestBody EvaluacionDto param){
        log.info("EvaluacionController - eliminarEvaluacion",param.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = evaluacionService.eliminarEvaluacion(param);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionController - eliminarEvaluacion","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("EvaluacionController - eliminarEvaluacion"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/eliminarEvaluacionPermisoForestal")
    @ApiOperation(value = "eliminarEvaluacionPermisoForestal" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity eliminarEvaluacionPermisoForestal(@RequestBody EvaluacionPermisoForestalDto param){
        log.info("EvaluacionController - eliminarEvaluacionPermisoForestal",param.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = evaluacionService.eliminarEvaluacionPermisoForestal(param);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionController - eliminarEvaluacionPermisoForestal","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("EvaluacionController - eliminarEvaluacionPermisoForestal"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/eliminarEvaluacionDetalle")
    @ApiOperation(value = "eliminarEvaluacionDetalle" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity eliminarEvaluacionDetalle(@RequestBody List<EvaluacionDetalleDto> dto){
        log.info("EvaluacionController - eliminarEvaluacionDetalle",dto.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = evaluacionDetalleService.eliminarEvaluacionDetalle(dto);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionController - eliminarEvaluacionDetalle","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("EvaluacionController - eliminarEvaluacionDetalle"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/listarInspeccionTipoDocumento")
    @ApiOperation(value = "listarInspeccionTipoDocumento" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarInspeccionTipoDocumento(@RequestBody TipoDocumentoEntity param){
        log.info("EvaluacionController - listarInspeccionTipoDocumento",param.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = evaluacionService.listarInspeccionTipoDocumento(param);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionController - listarInspeccionTipoDocumento","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("EvaluacionController - listarInspeccionTipoDocumento"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor:  Rafael Azaña [31-10-2021]
     * @descripción: {Listado de tab para la evaluacion}
     * @param: EvaluacionDto
     * @return: ResponseEntity<ResponseVO>
     */

    @PostMapping(path = "/listarEvaluacionTab")
    @ApiOperation(value = "Listar Evaluacion", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<EvaluacionDetalleDto>> listarEvaluacionTab(
            @RequestParam(required = false) Integer idPlanManejo,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String codigoEvaluacionDet,
            @RequestParam(required = false) String conforme,
            @RequestParam(required = false) String codigoEvaluacionDetSub) {
        log.info("EvaluacionController - listarInspeccionTipoDocumento");
        try {
            log.info("EvaluacionController - listarInspeccionTipoDocumento", "Proceso realizado correctamente");
            return evaluacionService.listarEvaluacionTab(idPlanManejo, codigo, codigoEvaluacionDet, conforme,
                    codigoEvaluacionDetSub);
        } catch (Exception ex) {

            ResultClassEntity<List<EvaluacionDetalleDto>> result = new ResultClassEntity<>();
            log.error("EvaluacionController - listarInspeccionTipoDocumento", "Ocurrió un error :" + ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }



    @PostMapping(path = "/listarEvaluacionGeneral")
    @ApiOperation(value = "Listar Evaluacion General" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultEntity> listarEvaluacionGeneral(@RequestBody EvaluacionGeneralDto request){
        log.info("EvaluacionController - listarEvaluacionGeneral", request.toString());
        //ResponseEntity<String> result = null;
        ResultEntity res = new ResultEntity() ;
        try {
            res = evaluacionService.listarEvaluacionGeneral(request);
            
            if (res.getIsSuccess()) {
                log.info("EvaluacionController - listarEvaluacionGeneral","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(res, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(res, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e){
            log.error("EvaluacionController - listarEvaluacionGeneral"+"Ocurrió un error :"+ e.getMessage());
            res.setIsSuccess(Constantes.STATUS_ERROR);
            res.setMessage(Constantes.MESSAGE_ERROR_500);
            res.setStackTrace(Arrays.toString(e.getStackTrace()));
            res.setMessageExeption(e.getMessage());
            return new ResponseEntity<>(res,HttpStatus.INTERNAL_SERVER_ERROR);

        }
    }
    /**
	 * @autor: Jaqueline Diaz Barrientos 28-09-2021
	 * @modificado:
	 * @descripción: {Obtener Archivo Consolidado PMFI}
	 * @param: Integer idPlanManejo	 
	 */
    @PostMapping(path = "/generarInformacionEvaluacion")
    @ApiOperation(value = "generar Informacion Evaluacion", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> consolidadoPMFI(@RequestBody CompiladoPgmfDto compiladoPgmfDto)
            throws Exception {
                ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("EvaluacionController - consolidadoPMFI",compiladoPgmfDto.toString());

        
        
        try {
            result = evaluacionService.generarInformacionEvaluacion(compiladoPgmfDto);
            log.info("Service - consolidado: Proceso realizado correctamente");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            log.error("Service - Se descargo la dema correctamente");
            log.info("EvaluacionController - consolidadoPMFI","Proceso realizado correctamente");
            return new ResponseEntity<>(result, HttpStatus.OK);
             /*ByteArrayResource bytes = new ByteArrayResource(result.getArchivo());
            HttpHeaders header = new HttpHeaders();
            header.setContentType(new MediaType("application", "force-download"));
            String fileName = String.format("consolidado-%s-%s.docx", compiladoPgmfDto.getIdPlanManejo(),new Date());
            header.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName);
            return new ResponseEntity<>(bytes, header, HttpStatus.CREATED);*/
        } catch (Exception e) {
            log.error("EvaluacionController - consolidadoPMFI"+"Ocurrió un error :"+ e.getMessage());
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(path = "/obtenerRegente")
    @ApiOperation(value = "obtenerRegente" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity obtenerRegente(@RequestParam(required = false) String numeroDocumento, HttpServletRequest request1){
        log.info("EvaluacionController - obtenerRegente", numeroDocumento);
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            String token= request1.getHeader("Authorization");
            response = evaluacionService.obtenerRegente(numeroDocumento, token);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionController - obtenerRegente","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("EvaluacionController - obtenerRegente"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    /**
	 * @autor:   11-09-2021
	 * @modificado:   20-09-2021
	 * @descripción: {Listar/Filtrar Plan Manejo}
	 * @param: Integer idPlanManejo
	 * @param: Integer idTipoProceso
	 * @param: Integer idTipoPlan
	 * @param: Integer idContrato
	 * @param: String dniElaborador
	 * @param: String rucComunidad
	 * @param: String rucComunidad
	 * @param: String rucComunidad
	 */
    @GetMapping(path = "/filtrarEval")
    @ApiOperation(value = "Listar y/o Buscar(Filtrar) PlanManejo", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public Pageable<List<PlanManejoEntity>> filrarEval(@RequestParam(required = false) Integer idPlanManejo, //
            @RequestParam(required = false) Integer idTipoPlan, //
            @RequestParam(required = false) String dniElaborador, //
            @RequestParam(required = false) String nombreTitular, //
            @RequestParam(required = false) String codigoEstado,
            @RequestParam(required = false) String codigoUnico,
            @RequestParam(required = false) String fechaPresentacion,
            @RequestParam(required = false) Integer idAutoridadDependencia, //
            @RequestParam(required = false, defaultValue = "1") Long pageNumber, //
            @RequestParam(required = false, defaultValue = "10") Long pageSize,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false, defaultValue = "DESC") String sortType,
            @RequestParam(required = false) String ubigeos,
            @RequestParam(required = false) String fechaRecepcion,
            HttpServletRequest request
            ) throws Exception {
        Page p = new Page(pageNumber, pageSize, sortField, sortType);
        log.info("EvaluacionController - filrarEval", idPlanManejo,
                    idTipoPlan, dniElaborador, nombreTitular, codigoEstado,codigoUnico,fechaPresentacion,idAutoridadDependencia, p, ubigeos, fechaRecepcion);
        try {
            String token =  request.getHeader("Authorization");
            Pageable<List<PlanManejoEntity>> response = evaluacionService.filrarEval(idPlanManejo,
                    idTipoPlan,  dniElaborador, nombreTitular, codigoEstado,codigoUnico,fechaPresentacion, p,idAutoridadDependencia, ubigeos,  fechaRecepcion,token);
                    log.info("EvaluacionController - filrarEval","Proceso realizado correctamente");
            return response;

        } catch (Exception e) {
            log.error("EvaluacionController - filrarEval"+"Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }

    @PostMapping(path = "/diasHabiles")
    @ApiOperation(value = "diasHabiles", authorizations = {@Authorization(value = "JWT")})
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity diasHabiles(@RequestBody DiasHabilesDto param) {
        log.info("Evaluación - diasHabiles", param.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = evaluacionService.diasHabiles(param);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("Evaluación - diasHabiles", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("EvaluacionController - diasHabiles"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @PostMapping(path = "/evaluacionActualizarPlan")
    @ApiOperation(value = "evaluacionActualizarPlan" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity evaluacionActualizarPlan(@RequestBody EvaluacionActualizarPlan param){
        log.info("EvaluacionController - evaluacionActualizarPlan",param.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = evaluacionService.evaluacionActualizarPlan(param);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionController - evaluacionActualizarPlan","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("EvaluacionController - evaluacionActualizarPlan"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    /*
    @PostMapping(path = "/evaluacionActualizarPlanManejo")
    @ApiOperation(value = "evaluacionActualizarPlanManejo" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity evaluacionActualizarPlanManejo(@RequestBody PlanManejoDto param){
        log.info("EvaluacionController - evaluacionActualizarPlanManejo",param.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            //response = evaluacionService.evaluacionActualizarPlanManejo(param);
            response = planManejoService.cambiarEstadoPlanManejo(param.getIdPlanManejo(),param.getIdUsuarioRegistro());
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionController - evaluacionActualizarPlanManejo","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("EvaluacionController - evaluacionActualizarPlanManejo"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }*/

    /**
     * @autor: Jason Retamozo [22-03-2022]
     * @modificado:
     * @descripción: { Plantilla de Informe docx}
     */
    /*
    @GetMapping(path = "/plantillaInformeEvaluacion")
    @ApiOperation(value = "Obtener Archivo plantillaInformeEvaluacion", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> plantillaInformeEvaluacion(@RequestParam(required = true) Integer idPlanManejo,
                                                                          @RequestParam(required = true) String tipoProceso)
            throws Exception{
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("EvaluacionController - plantillaInformeEvaluacion", idPlanManejo, tipoProceso);
        try {

            ByteArrayResource bytes = evaluacionService.plantillaInformeEvaluacion(idPlanManejo,tipoProceso);
            log.info("Service - consolidado: Proceso realizado correctamente");
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("plantillaInformeEvaluacion.docx");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el Informe de Evaluacion.");
            log.info("Service - Se descargo el Informe de Evaluacion correctamente");
            return new ResponseEntity<>(result, HttpStatus.OK);
        } catch (Exception e) {
            log.error("EvaluacionController - plantillaInformeEvaluacion"+"Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }*/

    /*
    @GetMapping(path = "/plantillaInformeEvaluacion2")
    @ApiOperation(value = "Obtener Archivo plantillaInformeEvaluacion2", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> plantillaInformeEvaluacion2(@RequestParam(required = true) Integer idPlanManejo,
                                                                          @RequestParam(required = true) String tipoProceso)
            throws Exception{
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("EvaluacionController - plantillaInformeEvaluacion2", idPlanManejo, tipoProceso);
        try {

            ByteArrayResource bytes = evaluacionService.plantillaInformeEvaluacion2(idPlanManejo,tipoProceso);
            log.info("Service - consolidado: Proceso realizado correctamente");
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("plantillaInformeEvaluacion.docx");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el Informe de Evaluacion.");
            log.info("Service - Se descargo el Informe de Evaluacion correctamente");
            return new ResponseEntity<>(result, HttpStatus.OK);
        } catch (Exception e) {
            log.error("EvaluacionController - plantillaInformeEvaluacion2"+"Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }*/


    /**
     * @autor: Rafael Azaña 22-03-2022
     * @modificado:
     * @descripción: {Obtener Archivo plantilla de RESOLUCION}
     * @param: Integer idPlanManejo
     */
    /*
    @GetMapping(path = "/plantillaResolucion/{idPlanManejo}")
    @ApiOperation(value = "plantillaResolucion", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> plantillaResolucion(
            @PathVariable(required = true) Integer idPlanManejo,
            @RequestParam(required = false)  String  tipoPlan
    ){
        log.info("EvaluacionController - plantillaResolucion", idPlanManejo, tipoPlan);
        ResultArchivoEntity result = new ResultArchivoEntity();
        try {
            result = evaluacionService.plantillaResolucion(idPlanManejo,tipoPlan);
            if (result.getSuccess()) {
                log.info("EvaluacionController - plantillaResolucion", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex){
            log.error("EvaluacionController - plantillaResolucion"+"Ocurrió un error : "+Ex.getMessage());
            
            return new ResponseEntity<>(result,HttpStatus.FORBIDDEN);
        }
    }*/


    @PostMapping(path = "/registrarEvaluacionArchivos")
    @ApiOperation(value = "registrar Evaluacion Archivo" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity registrarEvaluacionArchivos(
            @RequestParam(name="file", required = false) MultipartFile file,
            @RequestParam(required = false) Integer idPlanManejoEvaluacion,
            @RequestParam(required = false) Integer idPlanManejoEvalDet,
            @RequestParam(required = false) String conforme,
            @RequestParam(required = false) String codigoTipo,
            @RequestParam(required = false) String observacion,
            @RequestParam(required = false) Integer idUsuario,
            @RequestParam(required = false) String idTipoDocumento,
            @RequestParam(required = false) Integer idArchivo,
            @RequestParam(required = false) String codigoTipoSub
    ){
        log.info("Bandeja Plan pgmf - registrarEvaluacionArchivo");
        ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();
        try{
            EvaluacionDetalleDto eval = new EvaluacionDetalleDto();
            eval.setIdEvaluacion(idPlanManejoEvaluacion);
            eval.setIdEvaluacionDet(idPlanManejoEvalDet);
            eval.setConforme(conforme);
            eval.setCodigoEvaluacionDet(codigoTipo);
            eval.setCodigoEvaluacionDetSub(codigoTipoSub);
            eval.setObservacion(observacion);
            eval.setIdUsuarioRegistro(idUsuario);
            eval.setIdUsuarioModificacion(idUsuario);
            eval.setIdArchivo(idArchivo);

            response = evaluacionService.registrarEvaluacionArchivo(eval, file, idTipoDocumento);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionController - registrarEvaluacionArchivo","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("EvaluacionController - registrarEvaluacion"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
	 * @autor: Abner Valdez Huaraca / 17-09-2024
	 * @modificado:
	 * @descripción: {Registrar datos cabecera y detalle de la Evaluación}
	 * @param: EvaluacionAprovechamientoDto
	 */

    @PostMapping(path = "/registrarEvaluacionAprovechamiento")
    @ApiOperation(value = "registrarEvaluacionAprovechamiento" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity registrarEvaluacionAprovechamiento(@RequestBody EvaluacionAprovechamientoDto param){
        log.info("EvaluacionController - registrarEvaluacionAprovechamiento",param.toString());

        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = this.evaluacionService.registrarEvaluacionAprovechamiento(param);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionController - registrarEvaluacionAprovechamiento","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("EvaluacionController - registrarEvaluacionAprovechamiento"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/listarEvaluacionAprovechamiento")
    @ApiOperation(value = "listarEvaluacionAprovechamiento" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarEvaluacionAprovechamiento(@RequestBody ListarEvaluacionDto param){
        log.info("EvaluacionController - listarEvaluacionAprovechamiento",param.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = evaluacionService.listarEvaluacionAprovechamiento(param);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("EvaluacionController - listarEvaluacionAprovechamiento","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("EvaluacionController - listarEvaluacionAprovechamiento"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
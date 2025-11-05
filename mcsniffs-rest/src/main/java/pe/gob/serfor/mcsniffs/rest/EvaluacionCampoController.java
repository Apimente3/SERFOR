package pe.gob.serfor.mcsniffs.rest;

import com.google.gson.Gson;
import com.google.gson.internal.LinkedTreeMap;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.entity.ArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Usuario.UsuarioDto;
import pe.gob.serfor.mcsniffs.entity.EmailEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.EvaluacionCampoInfraccion.EvaluacionCampoDto;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoEntity;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoNotificar;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.ArchivoService;
import pe.gob.serfor.mcsniffs.service.EmailService;
import pe.gob.serfor.mcsniffs.service.EvaluacionCampoService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

// import com.google.common.base.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.gob.serfor.mcsniffs.service.ServicioExternoService;



@RestController
@RequestMapping(Urls.evaluacionCampo.BASE)
public class EvaluacionCampoController {

@Autowired
EvaluacionCampoService serEvaCampo;

@Autowired
private ArchivoService serArchivo;

@Autowired
private EmailService serMail;

@Autowired
private ServicioExternoService serExt;

@Value("${spring.urlSeguridad}")
private String urlSeguridad;

private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(EvaluacionCampoController.class);


@PostMapping(path = "/notificacionEvaluacionCampo")
@ApiOperation(value = "notificacionEvaluacionCampo" , authorizations = {@Authorization(value="JWT")})
@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity notificacionEvaluacionCampo(@RequestBody EvaluacionCampoEntity request,HttpServletRequest request1){
        log.info("EvaluacionCampoController - notificacionEvaluacionCampo",request.toString());
        ResultClassEntity result =new ResultClassEntity();
        try{

              result=      serEvaCampo.NotificacionEvaluacionCampo(request,request1);

            if (result.getSuccess()) {
                log.info("EvaluacionCampoController - notificacionEvaluacionCampo","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("EvaluacionCampoController - notificacionEvaluacionCampo"+"Ocurrió un error :"+ e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

 @PostMapping(path = "/notificacionFinalizarInspeccionOcular")
@ApiOperation(value = "notificacionFinalizarInspeccionOcular" , authorizations = {@Authorization(value="JWT")})
@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity notificacionFinalizarInspeccionOcular(@RequestBody EvaluacionCampoEntity request,HttpServletRequest request1){
        log.info("EvaluacionCampoController - notificacionFinalizarInspeccionOcular",request.toString());
        ResultClassEntity result =new ResultClassEntity();
        try{

              result=      serEvaCampo.notificacionFinalizarInspeccionOcular(request,request1);

            if (result.getSuccess()) {
                log.info("EvaluacionCampoController - notificacionFinalizarInspeccionOcular","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("EvaluacionCampoController - notificacionFinalizarInspeccionOcular"+"Ocurrió un error :"+ e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
@PostMapping(path = "/registroEvaluacionCampo")
@ApiOperation(value = "registroEvaluacionCampo" , authorizations = {@Authorization(value="JWT")})
@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
public ResponseEntity  registroEvaluacionCampo(@RequestBody EvaluacionCampoEntity request){
    log.info("EvaluacionCampoController - registroEvaluacionCampo",request.toString());
    ResultClassEntity result =new ResultClassEntity();
    try{
        result = serEvaCampo.registroEvaluacionCampo(request);

        if (result.getSuccess()) {
            log.info("EvaluacionCampoController - registroEvaluacionCampo","Proceso realizado correctamente");
            return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

        } else {
            return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
        }
    }catch (Exception e){
        log.error("EvaluacionCampoController - registroEvaluacionCampo"+"Ocurrió un error :"+ e.getMessage());
        result.setSuccess(Constantes.STATUS_ERROR);
        result.setMessage(Constantes.MESSAGE_ERROR_500);
        return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

@PostMapping(path = "/obtenerEvaluacionCampo")
@ApiOperation(value = "obtenerEvaluacionCampo" , authorizations = {@Authorization(value="JWT")})
@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
public ResponseEntity obtenerEvaluacionCampo(@RequestBody EvaluacionCampoEntity request){
    log.info("EvaluacionCampoController - obtenerEvaluacionCampo",request.toString());
    ResultClassEntity result =new ResultClassEntity();
    try{
        result = serEvaCampo.obtenerEvaluacionCampo(request);

        if (result.getSuccess()) {
            log.info("EvaluacionCampoController - obtenerEvaluacionCampo","Proceso realizado correctamente");
            return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

        } else {
            return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
        }
    }catch (Exception e){
        log.error("PlanManejoEvaluacion - actualizarEstadoPlanManejoEvaluacion"+"Ocurrió un error :"+ e.getMessage());
        result.setSuccess(Constantes.STATUS_ERROR);
        result.setMessage(Constantes.MESSAGE_ERROR_500);
        return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

    @PostMapping(path = "/obtenerEvaluacionCampoNotificar")
    @ApiOperation(value = "obtenerEvaluacionCampoNotificar" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity obtenerEvaluacionCampoNotificar(@RequestBody EvaluacionCampoEntity request){
        log.info("EvaluacionCampoController - obtenerEvaluacionCampoNotificar",request.toString());
        ResultClassEntity result =new ResultClassEntity();
        try{
            result = serEvaCampo.obtenerEvaluacionCampoNotificar(request);

            if (result.getSuccess()) {
                log.info("EvaluacionCampoController - obtenerEvaluacionCampoNotificar","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("PlanManejoEvaluacion - obtenerEvaluacionCampoNotificar"+"Ocurrió un error :"+ e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/eliminarEvaluacionCampoNotificar")
    @ApiOperation(value = "eliminarEvaluacionCampoNotificar" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity eliminarEvaluacionCampoNotificar(@RequestBody EvaluacionCampoNotificar request){
        log.info("EvaluacionCampoController - eliminarEvaluacionCampoNotificar",request.toString());
        ResultClassEntity result =new ResultClassEntity();
        try{
            result = serEvaCampo.eliminarEvaluacionCampoNotificar(request);

            if (result.getSuccess()) {
                log.info("EvaluacionCampoController - eliminarEvaluacionCampoNotificar","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("PlanManejoEvaluacion - eliminarEvaluacionCampoNotificar"+"Ocurrió un error :"+ e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @PostMapping(path = "/eliminarEvluacionCampoArchivo")
    @ApiOperation(value = "eliminarEvluacionCampoArchivo" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity eliminarEvluacionCampoArchivo(@RequestBody EvaluacionCampoArchivoEntity request){
        log.info("EvaluacionCampoController - eliminarEvluacionCampoArchivo",request.toString());
        ResultClassEntity result =new ResultClassEntity();
        try{
            result = serEvaCampo.eliminarEvaluacionCampoArchivo(request);

            if (result.getSuccess()) {
                log.info("EvaluacionCampoController - eliminarEvluacionCampoArchivo","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("PlanManejoEvaluacion - actualizarEstadoPlanManejoEvaluacion"+"Ocurrió un error :"+ e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @PostMapping(path = "/listarEvaluacionCampoArchivoInspeccion")
    @ApiOperation(value = "listarEvaluacionCampoArchivoInspeccion" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarEvaluacionCampoArchivoInspeccion(@RequestBody EvaluacionCampoArchivoEntity request){
        log.info("EvaluacionCampoController - listarEvaluacionCampoArchivoInspeccion",request.toString());
        ResultClassEntity result =new ResultClassEntity();
        try{
            result = serEvaCampo.listarEvaluacionCampoArchivoInspeccion(request);

            if (result.getSuccess()) {
                log.info("EvaluacionCampoController - listarEvaluacionCampoArchivoInspeccion","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("EvaluacionCampoController - listarEvaluacionCampoArchivoInspeccion"+"Ocurrió un error :"+ e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
@PostMapping(path = "/registroEvaluacionCampoArchivo")
@ApiOperation(value = "registroEvaluacionCampoArchivo" , authorizations = {@Authorization(value="JWT")})
@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
public ResponseEntity registroEvaluacionCampoArchivo(@RequestParam(required = false) Integer idEvaluacionCampoArchivo,
                                                        @RequestParam(required = false) Integer idEvaluacionCampo,
                                                        @RequestParam(required = false) Integer idTipoSeccionArchivo,
                                                        @RequestParam(required = false) String idTipoDocumento,
                                                        @RequestParam(required = false) Integer idUsuarioRegistro,
                                                        @RequestParam(required = false) String codigo,
                                                        @RequestParam(required = false) String descripcion,
                                                        @RequestParam(value = "file", required = false) MultipartFile file
                                                        ){
    log.info("EvaluacionCampoController - registroEvaluacionCampoArchivo");

    ResultClassEntity result =new ResultClassEntity();
    try{


           if(file!=null){
              result =  serArchivo.registrarArchivoGeneralCod(file, idUsuarioRegistro, idTipoDocumento,codigo);
           }
           else{
            result.setCodigo(null);
            result.setSuccess(true);
           }
          


            if(result.getSuccess()){
                EvaluacionCampoArchivoEntity objEC=new EvaluacionCampoArchivoEntity();
                objEC.setIdArchivo(result.getCodigo());
                objEC.setIdEvaluacionCampo(idEvaluacionCampo);
                objEC.setIdTipoDocumento(idTipoDocumento);
                objEC.setIdUsuarioRegistro(idUsuarioRegistro);
                objEC.setIdEvaluacionCampoArchivo(idEvaluacionCampoArchivo);
                objEC.setIdTipoSeccionArchivo(idTipoSeccionArchivo);
                objEC.setDescription(descripcion);
                result = serEvaCampo.registroEvaluacionCampoArchivo(objEC);
            }else{

                result.setMessage(result.getMessage());
            }
        if (result.getSuccess()) {
            log.info("EvaluacionCampoController - registroEvaluacionCampoArchivo","Proceso realizado correctamente");
            return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

        } else {
            return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
        }
    }catch (Exception e){
        log.error("EvaluacionCampoController - registroEvaluacionCampoArchivo"+"Ocurrió un error :"+ e.getMessage());
        result.setSuccess(Constantes.STATUS_ERROR);
        result.setMessage(Constantes.MESSAGE_ERROR_500);
        return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

@PostMapping(path = "/obtenerEvaluacionCampoArchivo")
@ApiOperation(value = "obtenerEvaluacionCampoArchivo" , authorizations = {@Authorization(value="JWT")})
@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
public ResponseEntity obtenerEvaluacionCampoArchivo(@RequestBody EvaluacionCampoArchivoEntity request){
    log.info("EvaluacionCampoController - obtenerEvaluacionCampoArchivo",request.toString());
    ResultClassEntity result =new ResultClassEntity();
    try{
        result = serEvaCampo.obtenerEvaluacionCampoArchivo(request);

        if (result.getSuccess()) {
            log.info("EvaluacionCampoController - obtenerEvaluacionCampoArchivo","Proceso realizado correctamente");
            return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

        } else {
            return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
        }
    }catch (Exception e){
        log.error("EvaluacionCampoController - obtenerEvaluacionCampoArchivo"+"Ocurrió un error :"+ e.getMessage());
        result.setSuccess(Constantes.STATUS_ERROR);
        result.setMessage(Constantes.MESSAGE_ERROR_500);
        return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
    @PostMapping(path = "/listarPorSeccionEvaluacionCampoArchivo")
    @ApiOperation(value = "listarPorSeccionEvaluacionCampoArchivo" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarPorSeccionEvaluacionCampoArchivo(@RequestBody EvaluacionCampoArchivoEntity request){
        log.info("EvaluacionCampoController - listarPorSeccionEvaluacionCampoArchivo",request.toString());
        ResultClassEntity result =new ResultClassEntity();
        try{
            result = serEvaCampo.listarPorSeccionEvaluacionCampoArchivo(request);
            if (result.getSuccess()) {
                log.info("EvaluacionCampoController - listarPorSeccionEvaluacionCampoArchivo","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("EvaluacionCampoController - listarPorSeccionEvaluacionCampoArchivo"+"Ocurrió un error :"+ e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


@PostMapping(path = "/listarEvaluacionCampo")
@ApiOperation(value = "listarEvaluacionCampo" , authorizations = {@Authorization(value="JWT")})
@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
public ResponseEntity listarEvaluacionCampo(@RequestBody EvaluacionCampoDto request){
    log.info("EvaluacionCampoController - obtenerEvaluacionCampoInfraccion",request.toString());
    ResultClassEntity result =new ResultClassEntity();
    try{
        result = serEvaCampo.listarEvaluacionCampo(request);
        if (result.getSuccess()) {
            log.info("EvaluacionCampoController - listarEvaluacionCampo","Proceso realizado correctamente");
            return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

        } else {
            return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
        }
    }catch (Exception e){
        log.error("EvaluacionCampoController - listarEvaluacionCampo"+"Ocurrió un error :"+ e.getMessage());
        result.setSuccess(Constantes.STATUS_ERROR);
        result.setMessage(Constantes.MESSAGE_ERROR_500);
        return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
    }
 }



    @PostMapping(path = "/obtenerEvaluacionOcular")
    @ApiOperation(value = "obtenerEvaluacionOcular" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity obtenerEvaluacionOcular(@RequestBody EvaluacionCampoEntity request){
        log.info("EvaluacionCampoController - obtenerEvaluacionOcular",request.toString());
        ResultClassEntity result =new ResultClassEntity();
        try{
            result = serEvaCampo.obtenerEvaluacionOcular(request);

            if (result.getSuccess()) {
                log.info("EvaluacionCampoController - obtenerEvaluacionOcular","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("obtenerEvaluacionOcular - obtenerEvaluacionOcular"+"Ocurrió un error :"+ e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/filtrarEvaluacionCampo")
    @ApiOperation(value = "filtrarEvaluacionCampo" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity filtrarEvaluacionCampo(@RequestBody EvaluacionCampoDto req,HttpServletRequest request){
        log.info("EvaluacionCampoController - obtenerEvaluacionCampoInfraccion",req.toString());
        ResultClassEntity result =new ResultClassEntity();
        try{
            String token =  request.getHeader("Authorization");
            result = serEvaCampo.filtrarEvaluacion(req,token);
            if (result.getSuccess()) {
                log.info("EvaluacionCampoController - filtrarEvaluacionCampo","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("EvaluacionCampoController - filtrarEvaluacionCampo"+"Ocurrió un error :"+ e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


}

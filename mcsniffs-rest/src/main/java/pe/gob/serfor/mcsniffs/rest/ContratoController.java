package pe.gob.serfor.mcsniffs.rest;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.entity.ContratoAdjuntosEntity;
import pe.gob.serfor.mcsniffs.entity.ContratoAdjuntosRequestEntity;
import pe.gob.serfor.mcsniffs.entity.ContratoEntity;
import pe.gob.serfor.mcsniffs.entity.ContratoValidacionesEntity;
import pe.gob.serfor.mcsniffs.entity.ResultArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Contrato.ContratoArchivoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Contrato.ContratoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Contrato.GenerarCodContratoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Resolucion.ResolucionDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Solicitud.DescargarContratoPersonaJuridicaDto;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.ContratoService;
import pe.gob.serfor.mcsniffs.service.EmailService;

import javax.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;


@RestController
@RequestMapping(Urls.contrato.BASE)
public class ContratoController extends AbstractRestController{
    /**
     * @autor: JaquelineDB [22-07-2021]
     * @modificado:
     * @descripción: {Servicio donde se generan los contratos}
     *
     */
    @Autowired
    private ContratoService contratoService;

   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ContratoController.class);

    /**
     * @autor: JaquelineDB [22-07-2021]
     * @modificado:
     * @descripción: {se registra el contrato}
     * @param:ContratoEntity
     */
    
    @PostMapping(path = "/registrarContrato")
    @ApiOperation(value = "Registrar Contrato" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity registrarEvaluacion(@RequestBody ContratoEntity data){
        log.info("ContratoController - registrarEvaluacion",data.toString());

        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = contratoService.registrarContrato(data);            
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - registrarEvaluacion","Proceso realizado correctamente"); 
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - registrarEvaluacion"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: JaquelineDB [22-07-2021]
     * @modificado:
     * @descripción: {se adjuntan los contratos}
     * @param:ContratoAdjuntosRequestEntity
     */
    @PostMapping(path = "/adjuntarArchivosContrato")
    @ApiOperation(value = "Adjuntar Archivos Contrato", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> AdjuntarArchivosContrato(@RequestBody ContratoAdjuntosRequestEntity data){
        log.info("ContratoController - AdjuntarArchivosContrato",data.toString());

        ResultClassEntity result = new ResultClassEntity();
        try{
            result = contratoService.AdjuntarArchivosContrato(data);          
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - AdjuntarArchivosContrato","Proceso realizado correctamente"); 
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - AdjuntarArchivosContrato"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/pruebaZonaHoraria")
    @ApiOperation(value = "pruebaZonaHoraria", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity pruebaZonaHoraria(@RequestBody ContratoEntity dto){
        log.info("ContratoController - pruebaZonaHoraria",dto.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            System.out.println("inicio="+dto.getFechaPrueba().toString());
            //String fechaS="2022-05-23T10:12:00-0400";
            //Timestamp ts = new Timestamp(System.currentTimeMillis());
            Timestamp ts = dto.getFechaPrueba();
            Date date = new Date(ts.getTime());

            //System.out.println("string="+fechaS);
            System.out.println("timestamp="+ts);
            System.out.println("date="+date);

            SimpleDateFormat sdfPrueba = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZZZZ");
            String strTimeZone = sdfPrueba.format(date).substring(19);
            System.out.println("strTimezone="+strTimeZone);

            response = new ResultClassEntity();
            response.setData(new ContratoEntity());
            response.setSuccess(true);


            
            if (!response.getSuccess()) {
                return new ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - pruebaZonaHoraria","Proceso realizado correctamente");
                return new ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - pruebaZonaHoraria"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }



    /**
     * @autor: JaquelineDB [22-07-2021]
     * @modificado:
     * @descripción: {Se listan los contratos}
     * @param:FiltroContratoEntity
     */
    @PostMapping(path = "/listarContrato")
    @ApiOperation(value = "Listar Contrato", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarContrato(@RequestBody ContratoEntity dto){
        log.info("ContratoController - listarContrato",dto.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = contratoService.ListarContrato(dto);            
            if (!response.getSuccess()) {
                return new ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - ListarContrato","Proceso realizado correctamente");
                return new ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - listarContrato"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }  


     /**
     * @autor: JaquelineDB [23-07-2021]
     * @modificado:
     * @descripción: {Se listan los archivos por contrato}
     * @param:IdContrato
     */
    @GetMapping(path = "/obtenerArchivosContrato/{IdContrato}")
    @ApiOperation(value = "Obtener Archivos Contrato", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultEntity<ContratoAdjuntosEntity>> ObtenerArchivosContrato(@PathVariable("IdContrato") Integer IdContrato){
        
        log.info("ContratoController - ObtenerArchivosContrato", IdContrato);
        ResultEntity<ContratoAdjuntosEntity> result = new ResultEntity<ContratoAdjuntosEntity>();
        try {
            result = contratoService.ObtenerArchivosContrato(IdContrato);           
            if (!result.getIsSuccess()) {
                return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - ObtenerArchivosContrato","Proceso realizado correctamente");
                return new ResponseEntity(result, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - ObtenerArchivosContrato"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: JaquelineDB [23-07-2021]
     * @modificado:
     * @descripción: {Se registran las validaciones de los datos del contrato}
     * @param:ContratoValidacionesEntity
     */
    @PostMapping(path = "/registrarValidaciones")
    @ApiOperation(value = "Registrar Validaciones", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> RegistrarValidaciones(@RequestBody ContratoValidacionesEntity data){
        log.info("ContratoController - RegistrarValidaciones", data.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = contratoService.RegistrarValidaciones(data);        
            if (!result.getSuccess()) {
                return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - RegistrarValidaciones","Proceso realizado correctamente");
                return new ResponseEntity(result, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - RegistrarValidaciones"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: JaquelineDB [23-07-2021]
     * @modificado:
     * @descripción: {se Listan las validaciones echas a los datos}
     * @param:IdContrato
     */
    @GetMapping(path = "/listarValidaciones/{IdContrato}")
    @ApiOperation(value = "Listar Validaciones", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultEntity<ContratoValidacionesEntity>> ListarValidaciones(@PathVariable("IdContrato") Integer IdContrato){
        log.info("ContratoController - ListarValidaciones", IdContrato);
        ResultEntity<ContratoValidacionesEntity> result = new ResultEntity<ContratoValidacionesEntity>();
        try {
            result = contratoService.ListarValidaciones(IdContrato);    
            if (!result.getIsSuccess()) {
                return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - ListarValidaciones","Proceso realizado correctamente");
                return new ResponseEntity(result, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - ListarValidaciones"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/actualizarContrato")
    @ApiOperation(value = "Actualizar Contrato" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity actualizarContrato(@RequestBody ContratoEntity data){
        log.info("ContratoController - actualizarContrato",data.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = contratoService.actualizarContrato(data);            
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - actualizarContrato","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - actualizarContrato"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: JaquelineDB [27-07-2021]
     * @modificado:
     * @descripción: {Se actualiza el satus del contrato}
     * @param:IdContrato
     */
    @PostMapping(path = "/actualizarStatusContrato")
    @ApiOperation(value = "Actualizar Status Contrato", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> ActualizarStatusContrato(@RequestBody ContratoEntity data){
        
        log.info("ContratoController - ActualizarStatusContrato",data.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = contratoService.ActualizarStatusContrato(data);        
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - ActualizarStatusContrato","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK); 
            }
        }catch (Exception e){
            log.error("ContratoController - ActualizarStatusContrato"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @PostMapping(path = "/obtenerContratoGeneral")
    @ApiOperation(value = "obtenerContratoGeneral", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity obtenerContratoGeneral(@RequestBody ContratoEntity dto){
        log.info("ContratoController - obtenerContratoGeneral",dto.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = contratoService.obtenerContratoGeneral(dto);            
            if (!response.getSuccess()) {
                return new ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - obtenerContratoGeneral","Proceso realizado correctamente");
                return new ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - obtenerContratoGeneral","Ocurrio un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/generarCodigoContrato")
    @ApiOperation(value = "generarCodigoContrato", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity generarCodigoContrato(@RequestBody GenerarCodContratoDto dto){
        log.info("ContratoController - generarCodigoContrato",dto.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = contratoService.generarCodigoContrato(dto);            
            if (!response.getSuccess()) {
                return new ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - generarCodigoContrato","Proceso realizado correctamente");
                return new ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - generarCodigoContrato","Ocurrio un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/obtenerArchivoContrato")
    @ApiOperation(value = "obtenerArchivoContrato", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity obtenerArchivoContrato(@RequestBody ContratoArchivoDto dto){
        log.info("ContratoController - obtenerArchivoContrato",dto.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = contratoService.obtenerContratoArchivo(dto);
            if (!response.getSuccess()) {
                return new ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - obtenerArchivoContrato","Proceso realizado correctamente");
                return new ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - obtenerArchivoContrato"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/actualizarEstadoContrato")
    @ApiOperation(value = "actualizarEstadoContrato", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity actualizarEstadoContrato(@RequestBody ContratoEntity dto){
        log.info("ContratoController - actualizarEstadoContrato",dto.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = contratoService.actualizarEstadoContrato(dto);
            if (!response.getSuccess()) {
                return new ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - actualizarEstadoContrato","Proceso realizado correctamente");
                return new ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - actualizarEstadoContrato"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @PostMapping(path = "/descargarContratoPersonaJuridica")
    @ApiOperation(value = "descargarContratoPersonaJuridica", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> descargarContratoPersonaJuridica(@RequestBody DescargarContratoPersonaJuridicaDto obj){
        
        log.info("ContratoController - listarComboContrato", obj.toString());
        ResultArchivoEntity result = new ResultArchivoEntity();
        try {
            result = contratoService.descargarContratoPersonaJuridica(obj);
            if (!result.getSuccess()) {
                return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - listarComboContrato","Proceso realizado correctamente");
                return new ResponseEntity(result, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - listarComboContrato"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Abner Valdez [28-12-2021]
     * @modificado: 
     * @descripción: {Obtener geometrias por idcontratos}
     * @param:idsContrato
     */
    @GetMapping(path = "/listarContratoGeometria/{idsContrato}")
    @ApiOperation(value = "listarContratoGeometria", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarPlanManejoGeometria(@PathVariable("idsContrato") String  idsContrato) {
        log.info("ContratoController - listarContratoGeometria", idsContrato.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = contratoService.listarContratoGeometria(idsContrato);

            if (result.getSuccess()) {
                log.info("ContratoController - listarContratoGeometria", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("ContratoController - listarContratoGeometria", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/listarContratoGeometria")
    @ApiOperation(value = "listarContratoGeometria", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarPlanManejoGeometriaPost(@RequestBody ContratoArchivoDto dto) {
        log.info("ContratoController - listarContratoGeometria", dto.getPrefijo());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = contratoService.listarContratoGeometria(dto.getPrefijo());

            if (result.getSuccess()) {
                log.info("ContratoController - listarContratoGeometria", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("ContratoController - listarContratoGeometria", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/notificarResolucion")
    @ApiOperation(value = "notificar resolucion" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity notificarResolucion(@RequestBody ResolucionDto data){
        log.info("ContratoController - notificarResolucion",data.toString());

        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            //String token= http.getHeader("Authorization");
            //data.setToken(token);
            response = contratoService.notificarResolucion(data);
            
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - notificarResolucion","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - notificarResolucion"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(path = "/obtenerResolucion/{nroDocumentoGestion}")
    @ApiOperation(value = "Registrar resolucion" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity obtenerResolucion(@PathVariable("nroDocumentoGestion") Integer nroDocumentoGestion){
        log.info("ContratoController - obtenerResolucion"+nroDocumentoGestion);
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = contratoService.obtenerResolucion(nroDocumentoGestion);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - obtenerResolucion","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - obtenerResolucion"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/actualizarGeometria")
    @ApiOperation(value = "actualizarGeometria", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity actualizarGeometria(@RequestBody ContratoEntity dto){
        log.info("ContratoController - actualizarGeometria",dto.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = contratoService.actualizarGeometria(dto);
            if (!response.getSuccess()) {
                return new ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - actualizarGeometria","Proceso realizado correctamente");
                return new ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - actualizarGeometria"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/actualizarEstadoRemitido")
    @ApiOperation(value = "actualizarEstadoRemitido", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity actualizarEstadoRemitido(@RequestBody ContratoEntity dto){
        log.info("ContratoController - actualizarEstadoRemitido",dto.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try{
            response = contratoService.actualizarEstadoRemitido(dto);
            if (!response.getSuccess()) {
                return new ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - actualizarEstadoRemitido","Proceso realizado correctamente");
                return new ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - actualizarEstadoRemitido"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(path = "/descargarModeloConcesionesMaderables/{idPlanManejo}")
    @ApiOperation(value = "descargarModeloConcesionesMaderables", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> descargarModeloConcesionesMaderables(@PathVariable("idPlanManejo") Integer idPlanManejo){
       
        log.info("ContratoController - descargarModeloConcesionesMaderables",idPlanManejo.toString());
        ResultArchivoEntity result = new ResultArchivoEntity();
        try {
            result = contratoService.descargarModeloConcesionesMaderables(idPlanManejo);
            if (!result.getSuccess()) {
                return new ResponseEntity(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - descargarModeloConcesionesMaderables","Proceso realizado correctamente");
                return new ResponseEntity(result, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - descargarModeloConcesionesMaderables"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/listarGeneracionContrato")
    @ApiOperation(value = "listarGeneracionContrato", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarGeneracionContrato(@RequestBody ContratoDto dto){
        log.info("ContratoController - descargarModeloConcesionesMaderables",dto.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();
        try{
            response = contratoService.listarGeneracionContrato(dto);
            if (!response.getSuccess()) {
                return new ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - listarGeneracionContrato","Proceso realizado correctamente");
                return new ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - listarGeneracionContrato"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/obtenerPostulacion")
    @ApiOperation(value = "obtenerPostulacion", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity obtenerPostulacion(@RequestBody ContratoDto dto){
        log.info("ContratoController - descargarModeloConcesionesMaderables",dto.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();
        try{
            response = contratoService.obtenerPostulacion(dto);
            if (!response.getSuccess()) {
                return new ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - obtenerPostulacion","Proceso realizado correctamente");
                return new ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - obtenerPostulacion"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(path = "/listarComboContratoFilter")
    @ApiOperation(value = "listarComboContratoFilter", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarComboContratoFilter(@RequestParam(required = false)  String codigoEstadoContrato,
                                                    @RequestParam(required = false)  String codigoTipoContrato,
                                                    @RequestParam(required = false)  String numeroDocumentoTitular,
                                                    @RequestParam(required = false)  Integer tipoPlan,
                                                    @RequestParam(required = false)  String typeConsolidado){

        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();
        try{
            response = contratoService.listarComboContratoFilter(codigoEstadoContrato, codigoTipoContrato, numeroDocumentoTitular, typeConsolidado,tipoPlan);
            if (!response.getSuccess()) {
                return new ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - listarComboContratoFilter","Proceso realizado correctamente");
                return new ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - listarComboContratoFilter"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
 @GetMapping(path = "/listarContratoDelegadoFilter")
    @ApiOperation(value = "listarContratoDelegadoFilter", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarContratoDelegadoFilter(@RequestParam(required = false)  String numeroDocumentoTitular){

        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();
        try{
            response = contratoService.listarContratoDelegadoFilter(numeroDocumentoTitular);
            if (!response.getSuccess()) {
                return new ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - listarContratoDelegadoFilter","Proceso realizado correctamente");
                return new ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - listarContratoDelegadoFilter"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(path = "/listarComboContratoPor")
    @ApiOperation(value = "listarComboContratoPor", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarComboContratoPor(@RequestParam(required = false)  String codigoEstadoContrato,
                                                    @RequestParam(required = false)  String modalidadTH,
                                                    @RequestParam(required = false)  String codigProcedencia,
                                                    @RequestParam(required = false)  String ubigeo,
                                                    @RequestParam(required = false) Integer idAutoridadDependencia,
                                                    HttpServletRequest request){

        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();
        try{
            String token =  request.getHeader("Authorization");
            response = contratoService.listarComboContratoPor(codigoEstadoContrato, modalidadTH, codigProcedencia, ubigeo, idAutoridadDependencia, token);
            if (!response.getSuccess()) {
                return new ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ContratoController - listarComboContratoPor","Proceso realizado correctamente");
                return new ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ContratoController - listarComboContratoPor"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

package pe.gob.serfor.mcsniffs.rest.aprovechamiento;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
import pe.gob.serfor.mcsniffs.entity.AprovechamientoEntity;
import pe.gob.serfor.mcsniffs.entity.PlanManejoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ReformulacionBandejaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ReformulacionDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.rest.AbstractRestController;
import pe.gob.serfor.mcsniffs.service.aprovechamiento.ReformulacionService;

import javax.servlet.http.HttpServletRequest;


@RestController
@RequestMapping(Urls.reformulacion.BASE)
public class ReformulacionController extends AbstractRestController {

    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ReformulacionController.class);

    @Autowired
	private ReformulacionService servicio;


    // /**
	//  * @autor:   Ivan Minaya D. / 29-08-2024
	//  * @modificado:   20-09-2021
	//  * @descripción: {Listar/Filtrar Contrato para Reformulacion}
	//  * @param: Integer numeroDocumentoTitular
	//  * @param: Integer idTipoPlan
	//  */


    @GetMapping(path = "/listarContratoReformulacion")
    @ApiOperation(value = "listarContratoReformulacion", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarContratoReformulacion(@RequestParam(required = false)  String numeroDocumentoTitular,
                                                      @RequestParam(required = false)  String codigoTipoPlan){

        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();
        try{
            response = servicio.listarContratoReformulacion(numeroDocumentoTitular,codigoTipoPlan);
            if (!response.getSuccess()) {
                return new ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ReformulacionController - listarContratoReformulacion","Proceso realizado correctamente");
                return new ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ReformulacionController - listarContratoReformulacion"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }



    @GetMapping(path = "/listarPlanManejoReformulacion")
    @ApiOperation(value = "listarPlanManejoReformulacion", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarPlanManejoReformulacion(@RequestParam(required = false)  Integer idContrato,
                                                        @RequestParam(required = false)  String codigoTipoPlan){

        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();
        try{
            response = servicio.listarPlanManejoReformulacion(idContrato,codigoTipoPlan);
            if (!response.getSuccess()) {
                return new ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ReformulacionController - listarContratoReformulacion","Proceso realizado correctamente");
                return new ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ReformulacionController - listarContratoReformulacion"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(path = "/validarVigenciaContratoReformulacion")
    @ApiOperation(value = "validarVigenciaContratoReformulacion", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity validarVigenciaContratoReformulacion(@RequestParam(required = false)  Integer idContrato ,
                                                               @RequestParam(required = false)  Integer idPlanManejo){    

        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();
        try{
            response = servicio.validarVigenciaContratoReformulacion(idContrato,idPlanManejo);
            if (!response.getSuccess()) {
                return new ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ReformulacionController - listarContratoReformulacion","Proceso realizado correctamente");
                return new ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ReformulacionController - listarContratoReformulacion"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @PostMapping(path = "/registrarPlanManejoReformulacion")
    @ApiOperation(value = "registrarPlanManejoReformulacion" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarPlanManejoReformulacion(@RequestBody PlanManejoEntity planManejoEntity){
       log.info("ReformulacionController - registrarPlanManejoReformulacion", planManejoEntity);
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response ;
        try {
            response = servicio.registrarPlanManejoReformulacion(planManejoEntity);
            if (response.getSuccess()) {
                log.info("ReformulacionController - registrarPlanManejoReformulacion", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("ReformulacionController - registrarPlanManejoReformulacion"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }




     @PostMapping(path = "/reformularPlanManejo")
     @ApiOperation(value = "reformularPlanManejo" , authorizations = {@Authorization(value="JWT")})
     @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
     public org.springframework.http.ResponseEntity reformularPlanManejo(@RequestBody PlanManejoEntity planManejoEntity){
        log.info("ReformulacionController - reformularPlanManejo", planManejoEntity);
         pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
         ResultClassEntity response ;
         try {
             response = servicio.reformularPlanManejo(planManejoEntity);
             if (response.getSuccess()) {
                 log.info("ReformulacionController - reformularPlanManejo", "Proceso realizado correctamente");
                 return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
             } else {
                 return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
             }
         } catch (Exception e) {
             log.error("ReformulacionController - reformularPlanManejo"+"Ocurrió un error :"+ e.getMessage());
             result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
             return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
         }
 
     }
 

    // /**
	//  * @autor:   Ivan Minaya D. / 29-08-2024
	//  * @modificado:   20-09-2021
	//  * @descripción: {Listar/Filtrar Plan Manejo para bandeja Reformulacion}
	//  * @param: Integer idPlanManejo
	//  * @param: Integer nroSolicitud
	//  * @param: String codigoEstado
	//  * @param: String ubigeos
	//  */
    @GetMapping(path = "/listarBandeja")
    @ApiOperation(value = "Listar y/o Buscar(Filtrar) PlanManejo", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public Pageable<List<ReformulacionBandejaDto>> listarBandeja
           (@RequestParam(required = false) Integer idPlanManejo,
            @RequestParam(required = false) Integer nroSolicitud,
            @RequestParam(required = false) String codigoEstado,
            @RequestParam(required = false) Integer idTipoPlan,  
            //@RequestParam(required = false) Integer idTipoProceso,
            @RequestParam(required = false) String  codigoTipoPlan,
            @RequestParam(required = false) String  nroDocumento,

  
            @RequestParam(required = false, defaultValue = "1") Long pageNumber,
            @RequestParam(required = false, defaultValue = "10") Long pageSize,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false, defaultValue = "DESC") String sortType//,
            //@RequestParam(required = false) String ubigeos
            ) throws Exception {
        Page p = new Page(pageNumber, pageSize, sortField, sortType);
        
        try {
            Pageable<List<ReformulacionBandejaDto>> response = servicio.listarBandeja(idPlanManejo, nroSolicitud, codigoEstado, idTipoPlan, codigoTipoPlan,nroDocumento, p);  // Agregado al servicio
            log.info("ReformulacionPOController - listarBandeja","Proceso realizado correctamente");
            return response;
    
        } catch (Exception e) {
            log.error("ReformulacionPOController - listarBandeja "+ "Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }


    // /**
    //  * @autor:   Ivan Minaya D. / 29-08-2024
    //  * @modificado:   20-09-2021
    //  * @descripción: {Listar/Filtrar Plan Manejo para bandeja Reformulacion}
    //  * @param: Integer idPlanManejo
    //  * @param: Integer nroSolicitud
    //  * @param: String codigoEstado
    //  * @param: String ubigeos
    //  */
    @GetMapping(path = "/listarBandejaEval")
    @ApiOperation(value = "Listar y/o Buscar(Filtrar) PlanManejo", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public Pageable<List<ReformulacionBandejaDto>> listarBandejaEval
    (@RequestParam(required = false) Integer idPlanManejo,
     @RequestParam(required = false) Integer nroSolicitud,
     @RequestParam(required = false) String codigoEstado,
     @RequestParam(required = false) String tipoTH,
     @RequestParam(required = false, defaultValue = "1") Long pageNumber,
     @RequestParam(required = false, defaultValue = "10") Long pageSize,
     @RequestParam(required = false) String sortField,
     @RequestParam(required = false, defaultValue = "DESC") String sortType,
     @RequestParam(required = false) String ubigeos,
     HttpServletRequest request
    ) throws Exception {
        Page p = new Page(pageNumber, pageSize, sortField, sortType);

        try {
            String token =  request.getHeader("Authorization");
            Pageable<List<ReformulacionBandejaDto>> response = servicio.listarBandejaEval(idPlanManejo, nroSolicitud, codigoEstado,tipoTH, ubigeos, p,token);  // Agregado al servicio
            log.info("ReformulacionPOController - listarBandeja","Proceso realizado correctamente");
            return response;

        } catch (Exception e) {
            log.error("ReformulacionPOController - listarBandeja "+ "Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }


}
package pe.gob.serfor.mcsniffs.rest;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueDemarcacionEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueDetalleActividadEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueGestionAmbientalEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueImpactoAmbientalEntity;
import pe.gob.serfor.mcsniffs.entity.ResponseEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.ProteccionBosqueDetalleDto;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;

@RestController
@RequestMapping(Urls.proteccionBosque.BASE)
public class ProteccionBosqueController  extends AbstractRestController {

   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ProteccionBosqueController.class);



    @Autowired
    private pe.gob.serfor.mcsniffs.service.ProteccionBosqueService proteccionBosqueService;
    /**
     * @autor:  Ivan Minaya [09-06-2021]
     * @descripción: {configuracion de protección de bosque de demarcación}
     * @param: ProteccionBosqueDemarcacionEntity
     * @return: ResponseEntity<ResponseVO>
     */
    @PostMapping(path = "/configuracionProteccionBosqueDemarcacion")
    @ApiOperation(value = "configuracionProteccionBosqueDemarcacion" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity configuracionProteccionBosqueDemarcacion(@RequestBody ProteccionBosqueDemarcacionEntity proteccionBosqueDemarcacion){
        log.info("ProteccionBosqueController - ConfiguracionProteccionBosqueDemarcacion",proteccionBosqueDemarcacion.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{

            response = proteccionBosqueService.ConfiguracionProteccionBosqueDemarcacion(proteccionBosqueDemarcacion);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ProteccionBosqueController - ConfiguracionProteccionBosqueDemarcacion","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }


        }catch (Exception e){
            log.error("ProteccionBosqueController -ConfiguracionProteccionBosqueDemarcacion"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    /**
     * @autor:  Ivan Minaya [09-06-2021]
     * @descripción: {Registrar protección de bosque demarcación}
     * @param: List<ProteccionBosqueDemarcacionEntity>
     * @return: ResponseEntity<ResponseVO>
     */
    @PostMapping(path = "/registrarProteccionBosqueDemarcacion")
    @ApiOperation(value = "registrarProteccionBosqueDemarcacion" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarProteccionBosqueDemarcacion(@RequestBody List<ProteccionBosqueDemarcacionEntity>  proteccionBosqueDemarcacion){
        log.info("ProteccionBosqueController - RegistrarProteccionBosqueDemarcacion",proteccionBosqueDemarcacion.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = proteccionBosqueService.RegistrarProteccionBosqueDemarcacion(proteccionBosqueDemarcacion);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ProteccionBosqueController - RegistrarProteccionBosqueDemarcacion","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }


        }catch (Exception e){
            log.error("ProteccionBosqueController -RegistrarProteccionBosqueDemarcacion"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/actualizarProteccionBosqueDemarcacion")
    @ApiOperation(value = "actualizarProteccionBosqueDemarcacion" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity actualizarProteccionBosqueDemarcacion(@RequestBody List<ProteccionBosqueDemarcacionEntity>  proteccionBosqueDemarcacion){
        log.info("ProteccionBosqueController - ActualizarProteccionBosqueDemarcacion",proteccionBosqueDemarcacion.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{

            response = proteccionBosqueService.ActualizarProteccionBosqueDemarcacion(proteccionBosqueDemarcacion);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ProteccionBosqueController - ActualizarProteccionBosqueDemarcacion","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }


        }catch (Exception e){
            log.error("ProteccionBosqueController -ActualizarProteccionBosqueDemarcacion"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/obtenerProteccionBosqueDemarcacion")
    @ApiOperation(value = "obtenerProteccionBosqueDemarcacion" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity obtenerProteccionBosqueDemarcacion(@RequestBody ProteccionBosqueDemarcacionEntity proteccionBosqueDemarcacion){
        log.info("ProteccionBosqueController - ObtenerProteccionBosqueDemarcacion",proteccionBosqueDemarcacion.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{

            response = proteccionBosqueService.ObtenerProteccionBosqueDemarcacion(proteccionBosqueDemarcacion);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ProteccionBosqueController - ObtenerProteccionBosqueDemarcacion","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }


        }catch (Exception e){
            log.error("ProteccionBosqueController -ObtenerProteccionBosqueDemarcacion"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/registrarProteccionBosqueAmbiental")
    @ApiOperation(value = "registrarProteccionBosqueAmbiental" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarProteccionBosqueAmbiental(@RequestBody List<ProteccionBosqueGestionAmbientalEntity> proteccionBosqueGestionAmbiental){
        log.info("ProteccionBosqueController - RegistrarProteccionBosqueAmbiental",proteccionBosqueGestionAmbiental.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = proteccionBosqueService.RegistrarProteccionBosqueAmbiental(proteccionBosqueGestionAmbiental);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ProteccionBosqueController - RegistrarProteccionBosqueAmbiental","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }


        }catch (Exception e){
            log.error("ProteccionBosqueController -RegistrarProteccionBosqueAmbiental"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/listarPorFiltroProteccionBosqueAmbiental")
    @ApiOperation(value = "listarPorFiltroProteccionBosqueAmbiental" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarPorFiltroProteccionBosqueAmbiental(@RequestBody ProteccionBosqueGestionAmbientalEntity proteccionBosqueGestionAmbiental){
        log.info("ProteccionBosqueController - ListarPorFiltroProteccionBosqueAmbiental",proteccionBosqueGestionAmbiental.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{

            response = proteccionBosqueService.ListarPorFiltroProteccionBosqueAmbiental(proteccionBosqueGestionAmbiental);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ProteccionBosqueController - ListarPorFiltroProteccionBosqueAmbiental","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }


        }catch (Exception e){
            log.error("ProteccionBosqueController -ListarPorFiltroProteccionBosqueAmbiental"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/eliminarProteccionBosqueAmbiental")
    @ApiOperation(value = "eliminarProteccionBosqueAmbiental" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarProteccionBosqueAmbiental(@RequestBody ProteccionBosqueGestionAmbientalEntity proteccionBosqueDemarcacion){
        log.info("ProteccionBosqueController - EliminarProteccionBosqueAmbiental",proteccionBosqueDemarcacion.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{

            response = proteccionBosqueService.EliminarProteccionBosqueAmbiental(proteccionBosqueDemarcacion);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ProteccionBosqueController - EliminarProteccionBosqueAmbiental","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }


        }catch (Exception e){
            log.error("ProteccionBosqueController -EliminarProteccionBosqueAmbiental"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    /**
     * @autor:  Ivan Minaya [09-06-2021]
     * @descripción: {registrar ProteccionBosqueImapctoAmbiental}
     * @param: ProteccionBosqueImapctoAmbientalEntity
     * @return: ResponseEntity<ResponseVO>
     */
    @PostMapping(path = "/registrarProteccionBosqueImpactoAmbiental")
    @ApiOperation(value = "registrarProteccionBosqueImpactoAmbiental" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarProteccionBosqueImpactoAmbiental(@RequestBody List<ProteccionBosqueImpactoAmbientalEntity> proteccionBosqueImapctoAmbiental){
        log.info("ProteccionBosqueController - RegistrarProteccionBosqueImpactoAmbiental",proteccionBosqueImapctoAmbiental.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{

            response = proteccionBosqueService.RegistrarProteccionBosqueImpactoAmbiental(proteccionBosqueImapctoAmbiental);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ProteccionBosqueController - RegistrarProteccionBosqueImpactoAmbiental","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }


        }catch (Exception e){
            log.error("ProteccionBosqueController -RegistrarProteccionBosqueImpactoAmbiental"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    /**
     * @autor:  Ivan Minaya [09-06-2021]
     * @descripción: {Listar por filtro ProteccionBosqueImapctoAmbiental}
     * @param: ProteccionBosqueImapctoAmbientalEntity
     * @return: ResponseEntity<ResponseVO>
     */
    @PostMapping(path = "/listarPorFiltroProteccionBosqueImpactoAmbiental")
    @ApiOperation(value = "listarPorFiltroProteccionBosqueImpactoAmbiental" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarPorFiltroProteccionBosqueImpactoAmbiental(@RequestBody ProteccionBosqueImpactoAmbientalEntity proteccionBosqueImapctoAmbiental){
        log.info("ProteccionBosqueController - ListarPorFiltroProteccionBosqueImpactoAmbiental",proteccionBosqueImapctoAmbiental.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{

            response = proteccionBosqueService.ListarPorFiltroProteccionBosqueImpactoAmbiental(proteccionBosqueImapctoAmbiental);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ProteccionBosqueController - ListarPorFiltroProteccionBosqueImpactoAmbiental","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }


        }catch (Exception e){
            log.error("ProteccionBosqueController -ListarPorFiltroProteccionBosqueImpactoAmbiental"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    /**
     * @autor:  Ivan Minaya [09-06-2021]
     * @descripción: {Eliminar ProteccionBosqueImapctoAmbiental}
     * @param: ProteccionBosqueImapctoAmbientalEntity
     * @return: ResponseEntity<ResponseVO>
     */
    @PostMapping(path = "/eliminarProteccionBosqueImpactoAmbiental")
    @ApiOperation(value = "eliminarProteccionBosqueImpactoAmbiental" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarProteccionBosqueImpactoAmbiental(@RequestBody ProteccionBosqueImpactoAmbientalEntity proteccionBosqueImapctoAmbiental){
        log.info("ProteccionBosqueController - EliminarProteccionBosqueImpactoAmbiental",proteccionBosqueImapctoAmbiental.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{

            response = proteccionBosqueService.EliminarProteccionBosqueImpactoAmbiental(proteccionBosqueImapctoAmbiental);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ProteccionBosqueController - EliminarProteccionBosqueImpactoAmbiental","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }


        }catch (Exception e){
            log.error("ProteccionBosqueController -EliminarProteccionBosqueImpactoAmbiental"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor:  Rafael Azaña [15-10-2021]
     * @descripción: {Registrar y Actualizar ProteccionBosque}
     * @param: ProteccionBosqueEntity
     * @return: ResponseEntity<ResponseVO>
     */

    @PostMapping(path = "/registrarProteccionBosque")
    @ApiOperation(value = "registrarProteccionBosque", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarProteccionBosque(
            @RequestBody List<ProteccionBosqueEntity> list) {
        log.info("registrarProteccionBosqueController - registrarProteccionBosque", list.toString());
        ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = proteccionBosqueService.RegistrarProteccionBosque(list);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ProteccionBosqueController - registrarProteccionBosque", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("ProteccionBosqueController -registrarProteccionBosque", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }



    @PostMapping(path = "/proteccionBosqueDetalleActividadEliminar")
    @ApiOperation(value = "proteccionBosqueDetalleActividadEliminar" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity proteccionBosqueDetalleActividadEliminar(@RequestBody ProteccionBosqueDetalleActividadEntity actividad){
        log.info("ProteccionBosqueController - ProteccionBosqueDetalleActividadEliminar",actividad.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = proteccionBosqueService.ProteccionBosqueDetalleActividadEliminar(actividad);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ProteccionBosqueController - ProteccionBosqueDetalleActividadEliminar","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ProteccionBosqueController - ProteccionBosqueDetalleActividadEliminar"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    /**
     * @autor:  Rafael Azaña [15-10-2021]
     * @descripción: {Listar ProteccionBosque}
     * @param: ProteccionBosqueEntity
     * @return: ResponseEntity<ResponseVO>
     */

    @PostMapping(path = "/listarProteccionBosque")
    @ApiOperation(value = "Listar ProteccionBosque", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<ProteccionBosqueDetalleDto>> listarProteccionBosque(
            @RequestParam(required = false) Integer idPlanManejo,
            @RequestParam(required = false) String codPlanGeneral,
            @RequestParam(required = false) String subCodPlanGeneral) {
        log.info("ProteccionBosqueController - listarProteccionBosque", subCodPlanGeneral);
        try {
            log.info("ProteccionBosqueController - listarProteccionBosque", "Proceso realizado correctamente");
            return proteccionBosqueService.listarProteccionBosque(idPlanManejo, codPlanGeneral, subCodPlanGeneral);
        } catch (Exception ex) {

            ResultClassEntity<List<ProteccionBosqueDetalleDto>> result = new ResultClassEntity<>();
            log.error("ProteccionBosqueController - listarProteccionBosque", "Ocurrió un error en: " + ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Rafael Azaña [26/10-2021]
     * @modificado:
     * @descripción: {ELIMINAR PROTECCION DEL BOSQUE}
     * @param:ProteccionBosqueDetalleDto
     */

    @PostMapping(path = "/eliminarProteccionBosque")
    @ApiOperation(value = "eliminarProteccionBosque" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarProteccionBosque(@RequestBody ProteccionBosqueDetalleDto proteccionBosqueDetalleDto){
        log.info("ProteccionBosqueController - eliminarProteccionBosque",proteccionBosqueDetalleDto.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = proteccionBosqueService.EliminarProteccionBosque(proteccionBosqueDetalleDto);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ProteccionBosqueController - eliminarProteccionBosque","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ProteccionBosqueController - eliminarProteccionBosque"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @PostMapping(path = "/eliminarProteccionBosqueActividad")
    @ApiOperation(value = "eliminarProteccionBosqueActividad" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarProteccionBosqueActividad(@RequestBody List<ProteccionBosqueDetalleActividadEntity> param){
        log.info("ProteccionBosqueController - eliminarProteccionBosqueActividad",param.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = proteccionBosqueService.eliminarProteccionBosqueActividad(param);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ProteccionBosqueController - eliminarProteccionBosque","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ProteccionBosqueController - eliminarProteccionBosqueActividad"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }    

    @PostMapping(path = "/eliminarProteccionBosqueDetalle")
    @ApiOperation(value = "eliminarProteccionBosqueDetalle" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarProteccionBosqueDetalle(@RequestBody List<ProteccionBosqueDetalleEntity> param){
        log.info("ProteccionBosqueController - eliminarProteccionBosqueDetalle",param.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = proteccionBosqueService.eliminarProteccionBosqueDetalle(param);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ProteccionBosqueController - eliminarProteccionBosque","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("ProteccionBosqueController - eliminarProteccionBosqueDetalle"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }       

    /**
     * @autor:  Rafael Azaña [02-02-2022]
     * @modificado:
     * @descripción: {Registra  Excel}
     * @param: ParametroEntity
     * @return: ResponseEntity<ResponseVO>
     */
    @PostMapping(path = "/registrarProteccionBosqueExcel")
    @ApiOperation(value = "registrarProteccionBosqueExcel", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarProteccionBosqueExcel(@RequestParam("file") MultipartFile file,
                                                                                     @RequestParam("nombreHoja") String nombreHoja,
                                                                                     @RequestParam("numeroFila") Integer numeroFila,
                                                                                     @RequestParam("numeroColumna") Integer numeroColumna,
                                                                                     @RequestParam("codPlanGeneral") String codPlanGeneral,
                                                                                     @RequestParam("subCodPlanGeneral") String subCodPlanGeneral,
                                                                                     @RequestParam("codPlanGeneralDet") String codPlanGeneralDet,
                                                                                     @RequestParam("subCodPlanGeneralDet") String subCodPlanGeneralDet,
                                                                                     @RequestParam("idPlanManejo") Integer idPlanManejo,
                                                                                     @RequestParam("idUsuarioRegistro") Integer idUsuarioRegistro) {
        log.info("ProteccionBosqueController - registrarProteccionBosqueExcel");
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = proteccionBosqueService.registrarProteccionBosqueExcel(file, nombreHoja, numeroFila, numeroColumna, codPlanGeneral, subCodPlanGeneral, codPlanGeneralDet, subCodPlanGeneralDet, idPlanManejo, idUsuarioRegistro);
            if (result.getSuccess()) {
                log.info("PotencialProduccionForestal - registrarPotencialProduccionExcel", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("PotencialProduccionForestal - registrarPotencialProduccionExcel", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


}

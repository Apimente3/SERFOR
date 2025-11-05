package pe.gob.serfor.mcsniffs.rest;


import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.entity.EstatusProcesoPostulacionEntity;
import pe.gob.serfor.mcsniffs.entity.ProcesoOfertaDto;
import pe.gob.serfor.mcsniffs.entity.ProcesoOfertaDtoInput;
import pe.gob.serfor.mcsniffs.entity.ProcesoOfertaEntity;
import pe.gob.serfor.mcsniffs.entity.ProcesoOfertaRequestEntity;
import pe.gob.serfor.mcsniffs.entity.ProcesoOfertaSecuenciaDtoInput;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.service.ProcesoOfertaService;

@RestController
@RequestMapping(Urls.procesoOferta.BASE)
public class ProcesoOfertaController {
    /**
     * @autor: JaquelineDB [13-06-2021]
     * @modificado:
     * @descripción: {Servicio de Proceso oferta en esta clase consultan
     * todo lo referente a esta tabla}
     *
     */

    @Autowired
    private ProcesoOfertaService service;

   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ProcesoOfertaController.class);

    /**
     * @autor: JaquelineDB [13-06-2021]
     * @modificado:
     * @descripción: {Guarda e proceso en oferta}
     * @param:ProcesoOfertaEntity
     */
    @PostMapping(path = "/guardarProcesoOferta")
    @ApiOperation(value = "Cargar Archivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> guardarProcesoOferta(@RequestBody ProcesoOfertaEntity obj){
        log.info("ProcesoOfertaController - guardarProcesoOferta",obj.toString());
        ResultClassEntity lst_ua = new ResultClassEntity();
        try {
            lst_ua = service.guardarProcesoOferta(obj);
            if (lst_ua.getSuccess()) {
                log.info("ProcesoOfertaController - guardarProcesoOferta", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(lst_ua, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(lst_ua, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex){
            log.error("ProcesoOfertaController - guardarProcesoOferta"+"Ocurrió un error : "+Ex.getMessage());
            lst_ua.setInnerException(Ex.getMessage());
            return new ResponseEntity<>(lst_ua,HttpStatus.FORBIDDEN);
        }
    }

    /**
     * @autor: JaquelineDB [15-06-2021]
     * @modificado:
     * @descripción: {Lista los procesos en oferta}
     * @param:ProcesoOfertaRequestEntity
     */
    @PostMapping(path = "/listarProcesoOferta")
    @ApiOperation(value = "Cargar Archivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> listarProcesoOferta(@RequestBody ProcesoOfertaRequestEntity obj){
        log.info("ProcesoOfertaController - listarProcesoOferta",obj.toString());
        ResultClassEntity lst_po = new ResultClassEntity();
        try {
            lst_po = service.listarProcesoOferta(obj);
            if (lst_po.getSuccess()) {    
                log.info("ProcesoOfertaController - listarProcesoOferta", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex){
            log.error("ProcesoOfertaController - listarProcesoOferta"+"Ocurrió un error : "+Ex.getMessage());
            lst_po.setInnerException(Ex.getMessage());
            return new ResponseEntity<>(lst_po,HttpStatus.FORBIDDEN);
        }
    }

    /**
     * @autor: JaquelineDB [15-06-2021]
     * @modificado:
     * @descripción: {Actualiza el estatus del proceso en oferta}
     * @param:ProcesoOfertaRequestEntity
     */
    @PostMapping(path = "/actualizarEstatusProcesoOferta")
    @ApiOperation(value = "actualizar Estatus ProcesoOferta", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity> actualizarEsttatusProcesoOferta(@RequestBody EstatusProcesoPostulacionEntity obj){
        log.info("ProcesoOfertaController - actualizarEsttatusProcesoOferta",obj.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = service.actualizarEsttatusProcesoOferta(obj.getIdProcesoOferta(), obj.getIdStatus(), obj.getIdUsuarioModificacion());
            if (result.getSuccess()) {    
                log.info("ProcesoOfertaController - actualizarEsttatusProcesoOferta", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex){
            log.error("ProcesoOfertaController - actualizarEsttatusProcesoOferta"+"Ocurrió un error : "+Ex.getMessage());
            
            return new org.springframework.http.ResponseEntity<>(result,HttpStatus.FORBIDDEN);
        }
    }

    /**
     * @autor: Julio Meza [16-11-2021]
     * @modificado:
     * @descripción: {Elimina un Proceso de oferta, tb elimina el registro de las uas seleccionadas}
     * @param:ProcesoOfertaRequestEntity
     */
    @PostMapping(path = "/eliminarProcesoOferta")
    @ApiOperation(value = "Elimina Proceso Oferta", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity> eliminarProcesoOferta(@RequestBody ProcesoOfertaRequestEntity obj){
        log.info("ProcesoOfertaController - eliminarProcesoOferta",obj.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = service.eliminarProcesoOferta(obj);
            if (result.getSuccess()) {    
                log.info("ProcesoOfertaController - eliminarProcesoOferta", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex){
            log.error("ProcesoOfertaController - eliminarProcesoOferta", "Ocurrió un error en: "+Ex.getMessage());
            
            return new org.springframework.http.ResponseEntity<>(result,HttpStatus.FORBIDDEN);
        }
    }


     /**
     * @autor: Carlos Tang [14-02-2022]
     * @modificado:
     * @descripción: {Lista los procesos en oferta}
     * @param:ProcesoOfertaRequestEntity
     */
    @PostMapping(path = "/listaProcesoOferta")
    @ApiOperation(value = "listaProcesoOferta", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> listaProcesoOferta(@RequestBody ProcesoOfertaDtoInput procesoOfertaDtoInput){
        log.info("ProcesoOfertaController - listaProcesoOferta",procesoOfertaDtoInput.toString());
        ResultClassEntity lst_po = new ResultClassEntity();
        try {
            lst_po = service.listaProcesoOferta(procesoOfertaDtoInput);
            if (lst_po.getSuccess()) {    
                log.info("ProcesoOfertaController - listarProcesoOferta", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex){
            log.error("ProcesoOfertaController - listarProcesoOferta"+"Ocurrió un error : "+Ex.getMessage());
            lst_po.setInnerException(Ex.getMessage());
            return new ResponseEntity<>(lst_po,HttpStatus.FORBIDDEN);
        }
    }

     /**
     * @autor: Joel De la cruz [22-09-2023]
     * @modificado:
     * @descripción: {Secuencia proceso en oferta}
     * @param:ProcesoOfertaRequestEntity
     */
    @PostMapping(path = "/secuenciaProcesoOferta")
    @ApiOperation(value = "secuencia al Crear Proceso Oferta", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> secuenciaProcesoOferta(@RequestBody ProcesoOfertaDtoInput procesoOfertaSecuenciaDtoInput){
        log.info("ProcesoOfertaController - secuenciaProcesoOferta",procesoOfertaSecuenciaDtoInput.toString());
        ResultClassEntity lst_po = new ResultClassEntity();
        try {
            lst_po = service.secuenciaProcesoOferta(procesoOfertaSecuenciaDtoInput);
            if (lst_po.getSuccess()) {    
                log.info("ProcesoOfertaController - secuenciaProcesoOferta", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex){
            log.error("ProcesoOfertaController - secuenciaProcesoOferta, Ocurrió un error : "+Ex.getMessage());
            lst_po.setInnerException(Ex.getMessage());
            return new ResponseEntity<>(lst_po,HttpStatus.FORBIDDEN);
        }
    }    

    /**
     * @autor: Rafael Azaña [16-02-2023]
     * @modificado:
     * @descripción: {Eliminar los procesos en oferta}
     * @param:ProcesoOfertaRequestEntity
     */
    @PostMapping(path = "/eliminarProcessOferta")
    @ApiOperation(value = "eliminarProcessOferta", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> eliminarProcessOferta(@RequestBody ProcesoOfertaDtoInput procesoOfertaDtoInput){
        log.info("ProcesoOfertaController - eliminarProcessOferta",procesoOfertaDtoInput.toString());
        ResultClassEntity lst_po = new ResultClassEntity();
        try {
            lst_po = service.eliminarProcessOferta(procesoOfertaDtoInput);
            if (lst_po.getSuccess()) {
                log.info("ProcesoOfertaController - eliminarProcessOferta", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex){
            log.error("ProcesoOfertaController - eliminarProcessOferta"+"Ocurrió un error : "+Ex.getMessage());
            lst_po.setInnerException(Ex.getMessage());
            return new ResponseEntity<>(lst_po,HttpStatus.FORBIDDEN);
        }
    }

    @PostMapping(path = "/registrarProcesoOferta")
    @ApiOperation(value = "registrarProcesoOferta", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> registrarProcesoOferta(@RequestBody ProcesoOfertaDto procesoOfertaDto){
        log.info("ProcesoOfertaController - registrarProcesoOferta",procesoOfertaDto.toString());
        ResultClassEntity lst_po = new ResultClassEntity();
        try {
            lst_po = service.registrarProcesoOferta(procesoOfertaDto);
            if (lst_po.getSuccess()) {    
                log.info("ProcesoOfertaController - registrarProcesoOferta", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex){
            log.error("ProcesoOfertaController - registrarProcesoOferta"+"Ocurrió un error : "+Ex.getMessage());
            lst_po.setInnerException(Ex.getMessage());
            return new ResponseEntity<>(lst_po,HttpStatus.FORBIDDEN);
        }
    }

    @PostMapping(path = "/actualizarEstadoProcesoOferta")
    @ApiOperation(value = "actualizarEstadoProcesoOferta", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> actualizarEstadoProcesoOferta(@RequestBody ProcesoOfertaDto procesoOfertaDto){
        log.info("ProcesoOfertaController - actualizarEstadoProcesoOferta",procesoOfertaDto.toString());
        ResultClassEntity lst_po = new ResultClassEntity();
        try {
            lst_po = service.actualizarEstadoProcesoOferta(procesoOfertaDto);
            if (lst_po.getSuccess()) {    
                log.info("ProcesoOfertaController - actualizarEstadoProcesoOferta", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex){
            log.error("ProcesoOfertaController - actualizarEstadoProcesoOferta"+"Ocurrió un error : "+Ex.getMessage());
            lst_po.setInnerException(Ex.getMessage());
            return new ResponseEntity<>(lst_po,HttpStatus.FORBIDDEN);
        }
    }


    @PostMapping(path = "/registrarProcesoOfertaTituloHabilitante")
    @ApiOperation(value = "registrarProcesoOfertaTituloHabilitante", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> registrarProcesoOfertaTituloHabilitante(@RequestBody ProcesoOfertaDto procesoOfertaDto){
        log.info("ProcesoOfertaController - registrarProcesoOfertaTituloHabilitante",procesoOfertaDto.toString());
        ResultClassEntity lst_po = new ResultClassEntity();
        try {
            lst_po = service.registrarProcesoOferta(procesoOfertaDto);
            if (lst_po.getSuccess()) {    
                log.info("ProcesoOfertaController - registrarProcesoOfertaTituloHabilitante", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex){
            log.error("ProcesoOfertaController - registrarProcesoOfertaTituloHabilitante"+"Ocurrió un error : "+Ex.getMessage());
            lst_po.setInnerException(Ex.getMessage());
            return new ResponseEntity<>(lst_po,HttpStatus.FORBIDDEN);
        }
    }    
    

    @PostMapping(path = "/actualizarEstadoProcesoOfertaTituloHabilitante")
    @ApiOperation(value = "actualizarEstadoProcesoOfertaTituloHabilitante", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> actualizarEstadoProcesoOfertaTituloHabilitante(@RequestBody ProcesoOfertaDto procesoOfertaDto){
        log.info("ProcesoOfertaController - actualizarEstadoProcesoOfertaTituloHabilitante",procesoOfertaDto.toString());
        ResultClassEntity lst_po = new ResultClassEntity();
        try {
            lst_po = service.actualizarEstadoProcesoOfertaTituloHabilitante(procesoOfertaDto);
            if (lst_po.getSuccess()) {    
                log.info("ProcesoOfertaController - actualizarEstadoProcesoOfertaTituloHabilitante", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex){
            log.error("ProcesoOfertaController - actualizarEstadoProcesoOfertaTituloHabilitante"+"Ocurrió un error : "+Ex.getMessage());
            lst_po.setInnerException(Ex.getMessage());
            return new ResponseEntity<>(lst_po,HttpStatus.FORBIDDEN);
        }
    }   

   
}

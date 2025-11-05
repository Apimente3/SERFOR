package pe.gob.serfor.mcsniffs.rest;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.PGMFAbreviadoService;


@RestController
@RequestMapping(Urls.PGMFAbreviado.BASE)
public class PGMFAbreviadoController {
    /**
     * @autor: Miguel F. [01-07-2021]
     * @modificado:
     * @descripción: {obtener anexo2 PGMF}
     *
     */
    @Autowired
    private PGMFAbreviadoService service;

   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(PGMFAbreviadoController.class);

    
    /**
     * @autor: Miguel F. [31-07-2021]
     * @modificado:
     * @descripción: {obtener anexo 4 PGMF}
     *
     */
    @PostMapping(path = "/protecionVigilanciaObtener")
    @ApiOperation(value = "Organizacion Manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<OrdenamientoDetalleEntity>> protecionVigilanciaObtener(@RequestBody OrdenamientoDetalleEntity params){    
        log.info("PGMFAbreviadoController - protecionVigilanciaObtener", params.toString());
        try {
            log.info("PGMFAbreviadoController - protecionVigilanciaObtener", "Proceso realizado correctamente");
            return service.protecionVigilanciaObtener(  params);
        }catch(Exception ex){
            ResultClassEntity<List<OrdenamientoDetalleEntity>> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - protecionVigilanciaObtener", "Ocurrió un error en: "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Miguel F. [24-07-2021]
     * @modificado:
     * @descripción: {eliminar anexo 15 PGMF} actualmetne no se usa
     *
     */
    @PostMapping(path = "/protecionVigilanciaArchivo")
    @ApiOperation(value = "Organizacion Manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<String> protecionVigilanciaArchivo(@RequestParam("file") MultipartFile file, OrdenamientoDetalleEntity params){    
        log.info("PGMFAbreviadoController - protecionVigilanciaArchivo", params.toString());
        try {
            log.info("PGMFAbreviadoController - protecionVigilanciaArchivo", "Proceso realizado correctamente");
        
            return service.protecionVigilanciaArchivo(file, params);
        }catch(Exception ex){
            ResultClassEntity<String> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - protecionVigilanciaArchivo", "Ocurrió un error en: "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Miguel F. [24-07-2021]
     * @modificado:
     * @descripción: {eliminar anexo 15 PGMF} actualmetne no se usa
     *
     */
    @PostMapping(path = "/cronogramaActividadEliminar")
    @ApiOperation(value = "Organizacion Manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<Boolean> cronogramaActividadEliminar(@RequestBody CronogramaActividadEntity param){    
        log.info("PGMFAbreviadoController - cronogramaActividadEliminar", param.toString());
        try {
            log.info("PGMFAbreviadoController - cronogramaActividadEliminar", "Proceso realizado correctamente");
        
            return service.cronogramaActividadEliminar(param);
        }catch(Exception ex){
            ResultClassEntity<Boolean> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - cronogramaActividadEliminar", "Ocurrió un error en: "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }


    /**
     * @autor: Miguel F. [24-07-2021]
     * @modificado:
     * @descripción: {eliminar anexo 15 PGMF} actualmetne no se usa
     *
     */
    @PostMapping(path = "/cronogramaActividadDetalle_listarDetalle")
    @ApiOperation(value = "Organizacion Manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<CronogramaActividadDetalleEntity>> cronogramaActividadDetalle_ListarDetalle(@RequestBody CronogramaActividadDetalleEntity param){    
        log.info("PGMFAbreviadoController - cronogramaActividadDetalle_ListarDetalle", param.toString());
        try {
            log.info("PGMFAbreviadoController - cronogramaActividadDetalle_ListarDetalle", "Proceso realizado correctamente");
        
            return service.cronogramaActividadDetalle_ListarDetalle(param);
        }catch(Exception ex){
            ResultClassEntity<List<CronogramaActividadDetalleEntity>> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - cronogramaActividadDetalle_ListarDetalle", "Ocurrió un error en: "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }
    
    /**
     * @autor: Miguel F. [22-07-2021]
     * @modificado:
     * @descripción: {eliminar anexo 15 PGMF} actualmetne no se usa
     *
     */
    @PostMapping(path = "/cronogramaActividadDetalle")
    @ApiOperation(value = "Organizacion Manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<Boolean> cronogramaActividadDetalleRegistar(@RequestBody CronogramaActividadDetalleEntity param){    
        log.info("PGMFAbreviadoController - cronogramaActividadDetalleRegistar", param.toString());
        try {
            log.info("PGMFAbreviadoController - cronogramaActividadDetalleRegistar", "Proceso realizado correctamente");
        
            return service.cronogramaActividadDetalleRegistar(param);
        }catch(Exception ex){
            ResultClassEntity<Boolean> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - cronogramaActividadDetalleRegistar", "Ocurrió un error en: "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Miguel F. [22-07-2021]
     * @modificado:
     * @descripción: {actualizar anexo 15 PGMF} actualmetne no se usa
     *
     */
    @PostMapping(path = "/cronogramaActividadActualizar")
    @ApiOperation(value = "Organizacion Manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<Boolean> cronogramaActividadActualizar(@RequestBody CronogramaActividadEntity param){    
        log.info("PGMFAbreviadoController - cronogramaActividadActualizar", param.toString());
        try {
            log.info("PGMFAbreviadoController - cronogramaActividadActualizar", "Proceso realizado correctamente");
        
            return service.cronogramaActividadActualizar(param);
        }catch(Exception ex){
            ResultClassEntity<Boolean> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - cronogramaActividadActualizar", "Ocurrió un error en: "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }
    
    /**
     * @autor: Miguel F. [16-07-2021]
     * @modificado:
     * @descripción: {registrar anexo 12 PGMF} actualmetne no se usa
     *
     */
    @PostMapping(path = "/cronogramaActividadRegistrar")
    @ApiOperation(value = "Organizacion Manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<Boolean> cronogramaActividadRegistrar(@RequestBody CronogramaActividadEntity param){    
        log.info("PGMFAbreviadoController - cronogramaActividadRegistrar", param.toString());
        try {
            log.info("PGMFAbreviadoController - cronogramaActividadRegistrar", "Proceso realizado correctamente");
        
            return service.cronogramaActividadRegistrar(param);
        }catch(Exception ex){
            ResultClassEntity<Boolean> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - cronogramaActividadRegistrar", "Ocurrió un error en: "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }
   
    
    /**
     * @autor: Miguel F. [16-07-2021]
     * @modificado:
     * @descripción: {registrar anexo 12 PGMF} 
     *
     */
    @PostMapping(path = "/programaInversionObtener")
    @ApiOperation(value = "Organizacion Manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<ProgramaInversionEntity> ProgramaInversionObtener(@RequestBody ProgramaInversionEntity param){    
        log.info("PGMFAbreviadoController - ProgramaInversionObtener", param.toString());
        try {
            log.info("PGMFAbreviadoController - ProgramaInversionObtener", "Proceso realizado correctamente");
        
            return service.ProgramaInversionObtener(param);
        }catch(Exception ex){
            ResultClassEntity<ProgramaInversionEntity> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - ProgramaInversionObtener", "Ocurrió un error en: "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

     /**
     * @autor: Miguel F. [16-07-2021]
     * @modificado:
     * @descripción: {registrar anexo 12 PGMF}
     *
     */
    @PostMapping(path = "/programaInversionRegistrar")
    @ApiOperation(value = "Organizacion Manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<Boolean> ProgramaInversionRegistrar(@RequestBody ProgramaInversionEntity param){    
        log.info("PGMFAbreviadoController - ProgramaInversionRegistrar", param.toString());
        try {
            log.info("PGMFAbreviadoController - ProgramaInversionRegistrar", "Proceso realizado correctamente");
        
            return service.ProgramaInversionRegistrar(param);
        }catch(Exception ex){
            ResultClassEntity<Boolean> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - ProgramaInversionRegistrar", "Ocurrió un error en: "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Miguel F. [16-07-2021]
     * @modificado:
     * @descripción: {eliminar anexo 12 PGMF}
     *
     */
    @PostMapping(path = "/programaInversionEliminar")
    @ApiOperation(value = "Organizacion Manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<Boolean> ProgramaInversionEliminar(@RequestBody ProgramaInversionEntity param){
                
        log.info("PGMFAbreviadoController - ProgramaInversionEliminar", param.toString());
        try {
            log.info("PGMFAbreviadoController - ProgramaInversionEliminar", "Proceso realizado correctamente");
        
            return service.ProgramaInversionEliminar(param);
        }catch(Exception ex){
            ResultClassEntity<Boolean> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - ProgramaInversionEliminar", "Ocurrió un error en: "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
        
    }


    /**
     * @autor: Miguel F. [12-07-2021]
     * @modificado:
     * @descripción: {obtener anexo 11 PGMF}
     *
     */
    @PostMapping(path = "/organizacionManejo")
    @ApiOperation(value = "Organizacion Manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<OrganizacionManejoEntity>> OrganizacionManejo(@RequestBody OrganizacionManejoEntity param){
                
        log.info("PGMFAbreviadoController - OrganizacionManejo", param.toString());
        try {
            log.info("PGMFAbreviadoController - OrganizacionManejo", "Proceso realizado correctamente");
        
            return service.OrganizacionManejo(param);
        }catch(Exception ex){
            ResultClassEntity<List<OrganizacionManejoEntity>> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoService - OrganizacionManejo", "Ocurrió un error en: "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
        
    }

    /**
     * @autor: Miguel F. [12-07-2021]
     * @modificado:
     * @descripción: {obtener anexo 8 PGMF}
     *
     */
    @PostMapping(path = "/monitoreo")
    @ApiOperation(value = "Cargar Archivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<MonitoreoAbreviadoEntity>> Monitoreo(@RequestBody MonitoreoAbreviadoEntity param){
                
        log.info("PGMFAbreviadoController - Monitoreo", param.toString());
        try {
            log.info("PGMFAbreviadoController - Monitoreo", "Proceso realizado correctamente");
        
            return service.Monitoreo(param);
        }catch(Exception ex){
            ResultClassEntity<List<MonitoreoAbreviadoEntity>> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoService - Monitoreo", "Ocurrió un error en: "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
        
    }

    /**
     * @autor: Miguel F. [12-07-2021]
     * @modificado:
     * @descripción: {obtener anexo 8 PGMF}
     *
     */
    @PostMapping(path = "/monitoreoActualizar")
    @ApiOperation(value = "Cargar Archivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<Boolean> MonitoreoActualizar(@RequestBody List< MonitoreoAbreviadoEntity> param){
                
        log.info("PGMFAbreviadoController - MonitoreoActualizar", param.toString());
        try {
            log.info("PGMFAbreviadoController - MonitoreoActualizar", "Proceso realizado correctamente");
        
            return service.MonitoreoActualizar(param);
        }catch(Exception ex){
            ResultClassEntity<Boolean> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoService - MonitoreoActualizar", "Ocurrió un error en: "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
        
    }
    
    /**
     * @autor: Miguel F. [01-07-2021]
     * @modificado:
     * @descripción: {obtener anexo2 PGMF}
     *
     */
    @PostMapping(path = "/obtenerObjetivo2")
    @ApiOperation(value = "Cargar Archivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<PGMFAbreviadoObjetivo2Entity> obtenerObjetivo2(@RequestBody PGMFAbreviadoObjetivo2Entity param){
                
        log.info("PGMFAbreviadoController - obtenerObjetivo2", param.toString());
        try {
            log.info("PGMFAbreviadoController - obtenerObjetivo2", "Proceso realizado correctamente");
        
            return service.obtenerObjetivo2(param);
        }catch(Exception ex){
            ResultClassEntity<PGMFAbreviadoObjetivo2Entity> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - obtenerObjetivo2"+"Ocurrió un error : "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
        
    }

    /**
     * @autor: Miguel F. [01-07-2021]
     * @modificado:
     * @descripción: {insertar anexo2 PGMF}
     *
     */
    @PostMapping(path = "/insertarObjetivo2")
    @ApiOperation(value = "Cargar Archivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<String> insertarObjetivo2(@RequestBody PGMFAbreviadoObjetivo2Entity param){
        log.info("PGMFAbreviadoController - insertarObjetivo2", param.toString());
        try {
            log.info("PGMFAbreviadoController - insertarObjetivo2", "Proceso realizado correctamente");
        
            return service.insertarObjetivo2(param);
        }catch(Exception ex){
            ResultClassEntity<String> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - insertarObjetivo2"+"Ocurrió un error : "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
        
    }

    /**
     * @autor: Miguel F. [01-07-2021]
     * @modificado:
     * @descripción: {insertar anexo2 PGMF}
     *
     */
    @PostMapping(path = "/obtenerObjetivo1")
    @ApiOperation(value = "Cargar Archivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<PGMFAbreviadoObjetivo1Entity> pgmfAbreviadoObj1(@RequestBody PGMFAbreviadoObjetivo1Entity param){
        log.info("PGMFAbreviadoController - pgmfAbreviadoObj1", param.toString());
        try {
            log.info("PGMFAbreviadoController - pgmfAbreviadoObj1", "Proceso realizado correctamente");
        
            return service.pgmfAbreviadoObj1(param);
        }catch(Exception ex){
            ResultClassEntity<PGMFAbreviadoObjetivo1Entity> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - pgmfAbreviadoObj1"+"Ocurrió un error : "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Miguel F. [07-07-2021]
     * @modificado:
     * @descripción: {obtener anexo11 PGMF}
     *
     */
    @PostMapping(path = "/participacionCiudadana")
    @ApiOperation(value = "Cargar Archivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List< ParticipacionCiudadanaEntity>> participacionCiudadana(@RequestBody ParticipacionCiudadanaEntity param){
        log.info("PGMFAbreviadoController - participacionCiudadana", param.toString());
        try {
            log.info("PGMFAbreviadoController - participacionCiudadana", "Proceso realizado correctamente");
        
            return service.participacionCiudadana(param);
        }catch(Exception ex){
            ResultClassEntity<List< ParticipacionCiudadanaEntity>> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - participacionCiudadana"+"Ocurrió un error : "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }


    /**
     * @autor: Miguel F. [07-07-2021]
     * @modificado:
     * @descripción: {obtener anexo11 PGMF}
     *
     */
    @PostMapping(path = "/capacitacion")
    @ApiOperation(value = "capacitación", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List< CapacitacionPGMFAbreviadoEntity>> Capacitacion(@RequestBody CapacitacionPGMFAbreviadoEntity param){
        log.info("PGMFAbreviadoController - Capacitacion", param.toString());
        try {
            log.info("PGMFAbreviadoController - Capacitacion", "Proceso realizado correctamente");
        
            return service.Capacitacion(param);
        }catch(Exception ex){
            ResultClassEntity<List< CapacitacionPGMFAbreviadoEntity>> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - Capacitacion"+"Ocurrió un error : "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }


    /**
     * @autor: Miguel F. [07-07-2021]
     * @modificado:
     * @descripción: {obtener anexo11 PGMF}
     *
     */
    @PostMapping(path = "/PGMFAbreviadoDetalleRegistrar")
    @ApiOperation(value = "detalle registrar", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<String> PGMFAbreviadoDetalleRegistrar(@RequestBody PGMFAbreviadoDetalleRegistrarEntity param){
        log.info("PGMFAbreviadoController - PGMFAbreviadoDetalleRegistrar", param.toString());
        try {
            log.info("PGMFAbreviadoController - PGMFAbreviadoDetalleRegistrar", "Proceso realizado correctamente");
        
            return service.PGMFAbreviadoDetalleRegistrar(param);
        }catch(Exception ex){
            ResultClassEntity<String> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - PGMFAbreviadoDetalleRegistrar"+"Ocurrió un error : "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Maycol Yauri
     * @modificado:
     * @descripción: {carga masiva de excel}
     *
     */
    @PostMapping(path = "/PGMFAbreviadoDetalleRegistrarExcel")
    @ApiOperation(value = "detalle registrar", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity PGMFAbreviadoDetalleRegistrarExcel(@RequestParam("file") MultipartFile file,
                                                                @RequestParam("codigoSeccion") String codigoSeccion,
                                                                @RequestParam("codigoTipoDetalle") String codigoTipoDetalle,
                                                                @RequestParam("idOrganizacionManejo") Integer idOrganizacionManejo,
                                                                @RequestParam("idPlanManejo") Integer idPlanManejo,
                                                                @RequestParam("idUsuarioRegistro") Integer idUsuarioRegistro){
        log.info("PGMFAbreviadoController - PGMFAbreviadoDetalleRegistrarExcel", file);
        try {
            log.info("PGMFAbreviadoController - PGMFAbreviadoDetalleRegistrarExcel", "Proceso realizado correctamente");
        
            return service.PGMFAbreviadoDetalleRegistrarExcel(file, codigoSeccion, codigoTipoDetalle, idOrganizacionManejo, idPlanManejo, idUsuarioRegistro);
        }catch(Exception ex){
            ResultClassEntity<String> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - PGMFAbreviadoDetalleRegistrarExcel"+"Ocurrió un error : "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }


        /**
     * @autor: Jorge Flores
     * @modificado:
     * @descripción: {obtener anexo11 PGMF}
     *
     */
    @PostMapping(path = "/PGMFAbreviadoDetalleRegistrarMasivo")
    @ApiOperation(value = "detalle registrar", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity PGMFAbreviadoDetalleRegistrarMasivo(@RequestBody List<PGMFAbreviadoDetalleRegistrarEntity> param){
        log.info("PGMFAbreviadoController - PGMFAbreviadoDetalleRegistrarMasivo", param.toString());
        try {
            log.info("PGMFAbreviadoController - PGMFAbreviadoDetalleRegistrarMasivo", "Proceso realizado correctamente");
        
            return service.PGMFAbreviadoDetalleRegistrarMasivo(param);
        }catch(Exception ex){
            ResultClassEntity<String> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - PGMFAbreviadoDetalleRegistrarMasivo"+"Ocurrió un error : "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    @PostMapping(path = "/PGMFAbreviadoDetalleRegistrarOrganizacion")
    @ApiOperation(value = "detalle registrar", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity PGMFAbreviadoDetalleRegistrarOrganizacion(@RequestBody List<PGMFAbreviadoDetalleRegistrarEntity> param){
        log.info("PGMFAbreviadoController - PGMFAbreviadoDetalleRegistrarOrganizacion", param.toString());
        try {
            log.info("PGMFAbreviadoController - PGMFAbreviadoDetalleRegistrarOrganizacion", "Proceso realizado correctamente");
        
            return service.PGMFAbreviadoDetalleRegistrarOrganizacion(param);
        }catch(Exception ex){
            ResultClassEntity<String> result = new ResultClassEntity<>();
            log.error("PGMFAbreviadoController - PGMFAbreviadoDetalleRegistrarOrganizacion"+"Ocurrió un error : "+ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }    


    /**
     * @autor: Miguel F. [08-07-2021]
     * @modificado:
     * @descripción: {eliminar detalle PGMF}
     *
     */
    @PostMapping(path = "/detalleEliminar")
    @ApiOperation(value = "detalle eliminar", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity PGMFAbreviadoDetalleEliminar(@RequestBody PGMFAbreviadoDetalleEntity param){
        log.info("PGMFAbreviadoController - PGMFAbreviadoDetalleEliminar", param);
        ResponseEntity result = null;
        ResultClassEntity response ;

        try{
            response = service.PGMFAbreviadoDetalleEliminar(param);
            log.info("PGMFAbreviadoController - PGMFAbreviadoDetalleEliminar","Proceso realizado correctamente");
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        }catch(Exception ex){
            response = new ResultClassEntity();
            log.error("PGMFAbreviadoController - PGMFAbreviadoDetalleEliminar", "Ocurrió un error al eliminar el requerimiento personal en: " + ex.getMessage());
            response.setInnerException(ex.getMessage());
            response.setSuccess(false);
            response.setData(null);
            return new org.springframework.http.ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
}

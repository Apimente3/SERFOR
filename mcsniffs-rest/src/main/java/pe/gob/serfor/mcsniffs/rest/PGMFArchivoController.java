package pe.gob.serfor.mcsniffs.rest;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import pe.gob.serfor.mcsniffs.entity.PGMFArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.PGMFArchivoService;

@RestController
@RequestMapping(Urls.pgmfArchivo.BASE)
public class PGMFArchivoController extends AbstractRestController {
    /**
     * @autor: JaquelineDB [26-08-2021]
     * @modificado:
     * @descripción: {Repository de los archivos relaciones con el plan de manejo}
     *
     */

   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(PGMFArchivoController.class);

    @Autowired
    private PGMFArchivoService service;

    /**
     * @autor: JaquelineDB [26-08-2021]
     * @modificado:
     * @descripción: {registrar archivos}
     * @param:PGMFArchivoEntity
     */
    @PostMapping(path = "/registrarArchivo")
    @ApiOperation(value = "registrar Archivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
            public ResponseEntity<ResultClassEntity> registrarArchivo(@RequestBody PGMFArchivoEntity obj) {
        log.info("PGMFArchivoController - registrarArchivo",obj.toString());       
        ResultClassEntity result = new ResultClassEntity();
        try{
            result = service.registrarArchivo(obj);
            if (result.getSuccess()) {
                log.info("PGMFArchivoController - registrarArchivo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex) {
            log.error("PGMFArchivoController - registrarArchivo"+"Ocurrió un error : " + Ex.getMessage());
            
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }        
    }

    /**
     * @autor: JaquelineDB [1-09-2021]
     * @modificado:
     * @descripción: {listar los archivos del proceso}
     * @param:PGMFArchivoEntity
     */
    @PostMapping(path = "/listarArchivosPGMF")
    @ApiOperation(value = "listar Archivos PGMF", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultEntity<PGMFArchivoEntity>> listarArchivosPGMF(@RequestBody PGMFArchivoEntity obj) {
        ResultEntity<PGMFArchivoEntity> result = new ResultEntity<PGMFArchivoEntity>();
        log.info("PGMFArchivoController - listarArchivosPGMF",obj.toString());       
        try{
            result = service.listarArchivosPGMF(obj);
            if (result.getIsSuccess()) {
                log.info("PGMFArchivoController - listarArchivosPGMF", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("PGMFArchivoController - listarArchivosPGMF"+"Ocurrió un error : " + e.getMessage());
        
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

    /**
     * @autor: JaquelineDB [2-09-2021]
     * @modificado:
     * @descripción: {se genera el anexo2pgmf}
     * @param:PGMFArchivoEntity
     */
    @PostMapping(path = "/generarAnexo2PGMF")
    @ApiOperation(value = "generar Anexo2PGMF", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> generarAnexo2PGMF(@RequestBody PGMFArchivoEntity obj) {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PGMFArchivoController - generarAnexo2PGMF",obj.toString());       
        try{
            result = service.generarAnexo2PGMF(obj);
            if (result.getSuccess()) {
                log.info("PGMFArchivoController - generarAnexo2PGMF", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex) {
            log.error("PGMFArchivoController - generarAnexo2PGMF"+"Ocurrió un error : " + Ex.getMessage());
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

    /**
     * @autor: JaquelineDB [2-09-2021]
     * @modificado:
     * @descripción: {se genera el anexo3pgmf}
     * @param:PGMFArchivoEntity
     */
    @PostMapping(path = "/generarAnexo3PGMF")
    @ApiOperation(value = "generar Anexo3PGMF", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> generarAnexo3PGMF(@RequestBody PGMFArchivoEntity obj) {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PGMFArchivoController - generarAnexo3PGMF",obj.toString());       
        try{
            result = service.generarAnexo3PGMF(obj);
            if (result.getSuccess()) {
                log.info("PGMFArchivoController - generarAnexo3PGMF", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex) {
            log.error("PGMFArchivoController - generarAnexo3PGMF"+"Ocurrió un error : " + Ex.getMessage());
            
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

    /**
     * @autor: Abner Valdez [02-09-2021]
     * @descripción: {Listar listarDetalleArchivo}
     * @param: idPlanManejo
     * @return: ResponseEntity<ResponseVO>
     */
    @GetMapping(path = "/listarDetalleArchivo/{idPlanManejo}/{codigoTipoPGMF}")
    @ApiOperation(value = "listarDetalleArchivo", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultEntity<PGMFArchivoEntity>> listarDetalleArchivo(@PathVariable Integer idPlanManejo,@PathVariable String codigoTipoPGMF) {
        ResultEntity<PGMFArchivoEntity> result = new ResultEntity<PGMFArchivoEntity>();
        log.info("PGMFArchivoController - listarDetalleArchivo",idPlanManejo.toString(), codigoTipoPGMF.toString());       
        try{
            result = service.listarDetalleArchivo(idPlanManejo,codigoTipoPGMF);
            if (result.getIsSuccess()) {
                log.info("PGMFArchivoController - listarDetalleArchivo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("PGMFArchivoController - listarDetalleArchivo"+"Ocurrió un error : " +e.getMessage());

            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

    /**
     * @autor: Abner Valdez [06-09-2021]
     * @descripción: { eliminar un archivo detalle PGMF}
     * @param: Integer idArchivo
     * @param: Integer idUsuario
     */
    @GetMapping(path = "/eliminarDetalleArchivo/{idArchivo}/{idUsuario}")
    @ApiOperation(value = "Eliminar PGMFArchivo", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity<Integer>> eliminarDetalleArchivo(
        @PathVariable Integer idArchivo, @PathVariable Integer idUsuario) {
        ResultClassEntity<Integer> response = new ResultClassEntity<>();
        log.info("PGMFArchivoController - eliminarEvaluacionAmbiental",idUsuario.toString());       
        try{
            response = service.eliminarDetalleArchivo(idArchivo, idUsuario);
            if (response.getSuccess()) {
                log.info("PGMFArchivoController - listarDetalleArchivo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("PGMFArchivoController - listarDetalleArchivo",
            "Ocurrió un error : " + e.getMessage());
            response.setError(Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/eliminarPGMFArchivoPorCodigo")
    @ApiOperation(value = "eliminarPGMFArchivoPorCodigo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> eliminarPGMFArchivoPorCodigo(@RequestBody PGMFArchivoEntity obj) {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PGMFArchivoController - eliminarPGMFArchivoPorCodigo",obj.toString());       
        try{
            result = service.eliminarPGMFArchivoPorCodigo(obj);
            if (result.getSuccess()) {
                log.info("PGMFArchivoController - eliminarPGMFArchivoPorCodigo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex) {
            log.error("PGMFArchivoController - eliminarPGMFArchivoPorCodigo"+"Ocurrió un error : " + Ex.getMessage());
            
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }
    
    /**
     * @autor: Abner Valdez H. [16-09-2024]
     * @modificado:
     * @descripción: {registrar archivo detalle desde una lista}
     * @param:List<PGMFArchivoEntity>
     */
    @PostMapping(path = "/registrarArchivoDetalle")
    @ApiOperation(value = "registrar Archivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
            public ResponseEntity<ResultClassEntity> registrarArchivoDetalle(@RequestBody List<PGMFArchivoEntity> items) {
        log.info("PGMFArchivoController - registrarArchivoDetalle");       
        ResultClassEntity result = new ResultClassEntity();
        try{
            result = service.registrarArchivoDetalle(items);
            if (result.getSuccess()) {
                log.info("PGMFArchivoController - registrarArchivoDetalle", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex) {
            log.error("PGMFArchivoController - registrarArchivoDetalle"+"Ocurrió un error : " + Ex.getMessage());
            
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }        
    }

     /**
     * @autor: Abner Valdez H. [18-09-2024]
     * @modificado:
     * @descripción: {actualiza archivo detalle desde una lista}
     * @param:List<PGMFArchivoEntity>
     */
    @PostMapping(path = "/actualizarArchivoDetalle")
    @ApiOperation(value = "actualizar Archivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
            public ResponseEntity<ResultClassEntity> actualizarArchivoDetalle(@RequestBody List<PGMFArchivoEntity> items) {
        log.info("PGMFArchivoController - actualizarArchivoDetalle");       
        ResultClassEntity result = new ResultClassEntity();
        try{
            result = service.actualizarArchivoDetalle(items);
            if (result.getSuccess()) {
                log.info("PGMFArchivoController - actualizarArchivoDetalle", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex) {
            log.error("PGMFArchivoController - actualizarArchivoDetalle"+"Ocurrió un error : " + Ex.getMessage());
            
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }        
    }
}

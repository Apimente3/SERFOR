package pe.gob.serfor.mcsniffs.rest;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import org.apache.logging.log4j.LogManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import pe.gob.serfor.mcsniffs.dto.planmanejo.ManejoBosqueDetalleRequest;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Parametro.ManejoBosqueDto;
import pe.gob.serfor.mcsniffs.entity.PlanificacionBosque.PGMF.PotencialProdRecursoForestal.PotencialProduccionForestalDto;
import pe.gob.serfor.mcsniffs.entity.PlanificacionBosque.PGMF.PotencialProdRecursoForestal.PotencialProduccionForestalEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.*;
import java.util.List;

@RestController
@RequestMapping(Urls.manejoBosque.BASE)
public class ManejoBosqueController extends AbstractRestController {

   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ManejoBosqueController.class);
    //@Autowired
    //private ManejoBosqueActividadService manejoBosqueActividadService;
    @Autowired
    private ManejoBosqueService manejoBosqueService;
    @Autowired
    private ManejoBosqueEspecieService manejoBosqueEspecieService;
    //@Autowired
    //private ManejoBosqueAprovechamientoService manejoBosqueAprovechamientoService;
    //@Autowired
    //private ManejoBosqueAprovechamientoCaminoService manejoBosqueAprovechamientoCaminoService;
    //@Autowired
    //private ManejoBosqueOperacionService manejoBosqueOperacionService;
    @Autowired
    private ManejoBosqueEspecieProtegerService manejoBosqueEspecieProtegerService;


    /**
     * @autor:  Ivan Minaya [09-06-2021]
     * @descripción: {registra el ManejoBosque}
     * @param: ManejoBosqueEntity
     * @return: ResultClassEntity<ResponseVO>
     */

    @PostMapping(path = "/registrarManejoBosque")
    @ApiOperation(value = "registrarManejoBosque" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarManejoBosque(@RequestBody ManejoBosqEntity manejoBosque){
        log.info("ManejoBosqueController - RegistrarManejoBosque",manejoBosque.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = manejoBosqueService.RegistrarManejoBosque(manejoBosque);
            if (response.getSuccess()) {
                log.info("ManejoBosqueController - RegistrarManejoBosque","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("ManejoBosqueController -RegistrarManejoBosque"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor:  Ivan Minaya [09-06-2021]
     * @descripción: {registra el ManejoBosque}
     * @param: ManejoBosqueEntity
     * @return: ResultClassEntity<ResponseVO>
     */

    @PostMapping(path = "/obtenerManejoBosque")
    @ApiOperation(value = "obtenerManejoBosque" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity obtenerManejoBosque(@RequestBody ManejoBosqEntity manejoBosque){
        log.info("ManejoBosqueController - ObtenerManejoBosque",manejoBosque.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = manejoBosqueService.ObtenerManejoBosque(manejoBosque);
            if (response.getSuccess()) {
                log.info("ManejoBosqueController - ObtenerManejoBosque","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("ManejoBosqueController -ObtenerManejoBosque"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor:  Ivan Minaya [09-06-2021]
     * @descripción: {registra el ManejoBosqueEspecie}
     * @param: List<ManejoBosqueEspecieEntity>
     * @return: ResultClassEntity<ResponseVO>
     */

    @PostMapping(path = "/registrarManejoBosqueEspecie")
    @ApiOperation(value = "registrarManejoBosqueEspecie" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarManejoBosqueEspecie(@RequestBody List<ManejoBosqueEspecieEntity> list){
        log.info("ManejoBosqueController - RegistrarManejoBosqueEspecie",list.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = manejoBosqueEspecieService.RegistrarManejoBosqueEspecie(list);
            if (response.getSuccess()) {
                log.info("ManejoBosqueController - RegistrarManejoBosqueEspecie","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("ManejoBosqueController -RegistrarManejoBosqueEspecie"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor:  Ivan Minaya [09-06-2021]
     * @descripción: {Listar el ManejoBosqueEspecie}
     * @param: ManejoBosqueEntity
     * @return: ResultClassEntity<ResponseVO>
     */


    @PostMapping(path = "/listarManejoBosqueEspecie")
    @ApiOperation(value = "listarManejoBosqueEspecie" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarManejoBosqueEspecie(@RequestBody ManejoBosqueEntity manejoBosque) throws Exception {
        log.info("ManejoBosqueController - ListarManejoBosqueEspecie",manejoBosque.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        return new org.springframework.http.ResponseEntity(manejoBosqueEspecieService.ListarManejoBosqueEspecie(manejoBosque), HttpStatus.OK);
    }

    /**
     * @autor:  Ivan Minaya [09-06-2021]
     * @descripción: {Listar el ManejoBosque}
     * @param: ManejoBosqueEntity
     * @return: ResultClassEntity<ResponseVO>
     */

    @PostMapping(path = "/eliminarManejoBosqueEspecie")
    @ApiOperation(value = "eliminarManejoBosqueEspecie" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarManejoBosqueEspecie(@RequestBody ManejoBosqueEspecieEntity manejoBosqueEspecie){
        log.info("ManejoBosqueController - EliminarManejoBosqueEspecie",manejoBosqueEspecie.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = manejoBosqueEspecieService.EliminarManejoBosqueEspecie(manejoBosqueEspecie);
            if (response.getSuccess()) {
                log.info("ManejoBosqueController - EliminarManejoBosqueEspecie","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("ManejoBosqueController -EliminarManejoBosqueEspecie"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor:  Ivan Minaya [09-06-2021]
     * @descripción: {registrar el ManejoBosqueEspecieProteger}
     * @param: List<ManejoBosqueEspecieProtegerEntity>
     * @return: ResultClassEntity<ResponseVO>
     */

    @PostMapping(path = "/registrarManejoBosqueEspecieProteger")
    @ApiOperation(value = "registrarManejoBosqueEspecieProteger" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarManejoBosqueEspecieProteger(@RequestBody List<ManejoBosqueEspecieProtegerEntity> list){
        log.info("ManejoBosqueController - RegistrarManejoBosqueEspecieProteger",list.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = manejoBosqueEspecieProtegerService.RegistrarManejoBosqueEspecieProteger(list);
            if (response.getSuccess()) {
                log.info("ManejoBosqueController - RegistrarManejoBosqueEspecieProteger","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("ManejoBosqueController -RegistrarManejoBosqueEspecieProteger"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor:  Ivan Minaya [09-06-2021]
     * @descripción: {Listar el ManejoBosqueEspecieProteger}
     * @param: PlanManejoEntity
     * @return: ResultClassEntity<ResponseVO>
     */

    @PostMapping(path = "/listarManejoBosqueEspecieProteger")
    @ApiOperation(value = "listarManejoBosqueEspecieProteger" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarManejoBosqueEspecieProteger(@RequestBody PlanManejoEntity planManejo) throws Exception {
        log.info("ManejoBosqueController - ListarManejoBosqueEspecieProteger",planManejo.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        //try{
            return new org.springframework.http.ResponseEntity(manejoBosqueEspecieProtegerService.ListarManejoBosqueEspecieProteger(planManejo), HttpStatus.OK);
            /*if (response.getSuccess()) {
                log.info("ManejoBosqueController - ListarManejoBosqueEspecieProteger","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("ManejoBosqueController -ListarManejoBosqueEspecieProteger"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }*/
    }

    /**
     * @autor:  Ivan Minaya [09-06-2021]
     * @descripción: {Eliminar el ManejoBosqueEspecieProteger}
     * @param: ManejoBosqueEspecieProtegerEntity
     * @return: ResultClassEntity<ResponseVO>
     */

    @PostMapping(path = "/eliminarManejoBosqueEspecieProteger")
    @ApiOperation(value = "eliminarManejoBosqueEspecieProteger" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarManejoBosqueEspecieProteger(@RequestBody ManejoBosqueEspecieProtegerEntity manejoBosqueEspecieProteger) throws Exception {
        log.info("ManejoBosqueController - EliminarManejoBosqueEspecieProteger",manejoBosqueEspecieProteger.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        //try{
            return new org.springframework.http.ResponseEntity(manejoBosqueEspecieProtegerService.EliminarManejoBosqueEspecieProteger(manejoBosqueEspecieProteger), HttpStatus.OK);
            /*if (response.getSuccess()) {
                log.info("ManejoBosqueController - EliminarManejoBosqueEspecieProteger","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("ManejoBosqueController -EliminarManejoBosqueEspecieProteger"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }*/
    }

    /**
     * @autor: Rafael Azaña [19/10-2021]
     * @modificado:
     * @descripción: {Listado de cabecera y detalle de Manejo del bosque}
     * @param:ManejoBosqueDto
     */

    @PostMapping(path = "/ListarManejoBosqueDetalle")
    @ApiOperation(value = "Listar ManejoBosque", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity ListarManejoBosqueDetalle(
            @RequestParam(required = false) Integer idPlanManejo,
            @RequestParam(required = false) String codigoGeneral  ,
            @RequestParam(required = false) String subCodigoGeneral ,
            @RequestParam(required = false) String subCodigoGeneralDet,
            @RequestParam(required = false) Integer dapCmIni,
            @RequestParam(required = false) Integer dapCmFin) {

            log.info("ManejoBosqueController - ListarManejoBosqueDetalle",idPlanManejo,codigoGeneral,subCodigoGeneral,subCodigoGeneralDet);
            ResultClassEntity result = new ResultClassEntity<>();
            
        try {
            if(subCodigoGeneral != null && subCodigoGeneral.length() == 0){
                subCodigoGeneral = null;
            }
            if(subCodigoGeneralDet != null && subCodigoGeneralDet.length() == 0){
                subCodigoGeneralDet = null;
            }
            log.info("ManejoBosqueController - ListarManejoBosqueDetalle","Proceso realizado correctamente");
            return manejoBosqueService.ListarManejoBosque(idPlanManejo,codigoGeneral,subCodigoGeneral,subCodigoGeneralDet,dapCmIni,dapCmFin);
        } catch (Exception ex) {

            
            log.error("ManejoBosqueController - ListarManejoBosqueDetalle"+"Ocurrió un error : " + ex.getMessage());            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    @PostMapping(path = "/ListarManejoBosqueDetalleTitular")
    @ApiOperation(value = "Listar ManejoBosque Titular", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<ManejoBosqueEntity>> ListarManejoBosqueDetalleTitular(
            @RequestParam(required = true) String tipoDocumento,
            @RequestParam(required = true) String nroDocumento,
            @RequestParam(required = true) String codigoProcesoTitular,
            @RequestParam(required = true) String subcodigoProcesoTitular,
            @RequestParam(required = true) Integer idPlanManejo,
            @RequestParam(required = true) String codigoProceso,
            @RequestParam(required = true) String subCodigoProceso) {
           log.info("ManejoBosqueController - ListarManejoBosqueDetalleTitular", tipoDocumento, nroDocumento,
                codigoProcesoTitular, subcodigoProcesoTitular, idPlanManejo, codigoProceso, subCodigoProceso);
        try {
            log.info("ManejoBosqueController - ListarManejoBosqueDetalleTitular", "Proceso realizado correctamente");
            return manejoBosqueService.ListarManejoBosqueTitular(tipoDocumento, nroDocumento, codigoProcesoTitular,
                    subcodigoProcesoTitular, idPlanManejo, codigoProceso, subCodigoProceso);
        } catch (Exception ex) {

            ResultClassEntity<List<ManejoBosqueEntity>> result = new ResultClassEntity<>();
            log.error("ManejoBosqueController - ListarManejoBosqueDetalleTitular"+"Ocurrió un error : " + ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Rafael Azaña [19/10-2021]
     * @modificado:
     * @descripción: {Registra y actualizar la cabecera y detalle de Manejo del bosque}
     * @param:ManejoBosqueEntity
     */

    @PostMapping(path = "/registrarListaManejoBosque")
    @ApiOperation(value = "registrarListaManejoBosque", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarListaManejoBosque(
             @RequestBody List<ManejoBosqueEntity> list) {
        log.info("ManejoBosqueController - registrarListaManejoBosque", list.toString());
        ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = manejoBosqueService.RegistrarManejoBosque(list);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ManejoBosqueController - registrarListaManejoBosque", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("ManejoBosqueController -registrarListaManejoBosque", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/registrarManejoBosque2")
    @ApiOperation(value = "registrarManejoBosque2", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),@ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarManejoBosque2(
            @RequestBody ManejoBosqueEntity request) {
        log.info("ManejoBosqueController - registrarManejoBosque2", request.toString());
        ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = manejoBosqueService.registrarManejoBosque2(request);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("ManejoBosqueController - registrarManejoBosque2", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("ManejoBosqueController -registrarEspecieProteger", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/listarManejoBosque2")
    @ApiOperation(value = "Listar Manejo Bosque", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity listarManejoBosque2(@RequestBody ManejoBosqueDetalleRequest request) {

            log.info("ManejoBosqueController - listarManejoBosque2",request.toString());
            ResultClassEntity result = new ResultClassEntity<>();
            
        try {
            log.info("ManejoBosqueController - listarManejoBosque2","Proceso realizado correctamente");
            return manejoBosqueService.listarManejoBosque2(request);
        } catch (Exception ex) {

            
            log.error("ManejoBosqueController - listarManejoBosque2"+"Ocurrió un error : " + ex.getMessage());            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }


    /**
     * @autor: Rafael Azaña [19/10-2021]
     * @modificado:
     * @descripción: {REliminar la cabecera y detalle de Manejo del bosque}
     * @param:ManejoBosqueDto
     */

    @PostMapping(path = "/eliminarManejoBosque")
    @ApiOperation(value = "eliminarManejoBosque" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarManejoBosque(@RequestBody ManejoBosqueDto manejoBosqueDto){
        log.info("ManejoBosqueController - eliminarManejoBosque",manejoBosqueDto.toString());
        ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = manejoBosqueService.eliminarManejoBosque(manejoBosqueDto);
            if (response.getSuccess()) {
                log.info("ManejoBosqueController - eliminarManejoBosque","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        }catch (Exception e){
            log.error("ManejoBosqueController - eliminarManejoBosque"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor:  Danny Nazario [28-12-2021]
     * @modificado:
     * @descripción: {Registra Manejo Bosque Especies a Aprovechar Excel}
     * @param: ParametroEntity
     * @return: ResponseEntity<ResponseVO>
     */
    @PostMapping(path = "/registrarManejoBosqueExcel")
    @ApiOperation(value = "registrarManejoBosqueExcel" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarManejoBosqueExcel(@RequestParam("file") MultipartFile file,
                                                                              @RequestParam("nombreHoja") String nombreHoja,
                                                                              @RequestParam("numeroFila") Integer numeroFila,
                                                                              @RequestParam("numeroColumna") Integer numeroColumna,
                                                                              @RequestParam("codigoManejo") String codigoManejo,
                                                                              @RequestParam("subCodigoManejo") String subCodigoManejo,
                                                                              @RequestParam("codtipoManejoDet") String codtipoManejoDet,
                                                                              @RequestParam("idPlanManejo") Integer idPlanManejo,
                                                                              @RequestParam("idManejoBosque") Integer idManejoBosque,
                                                                              @RequestParam("idUsuarioRegistro") Integer idUsuarioRegistro) {
        log.info("ManejoBosqueController - registrarManejoBosqueExcel");
        ResultClassEntity result = new ResultClassEntity();
        try{
            result = manejoBosqueService.registrarManejoBosqueExcel(file, nombreHoja, numeroFila, numeroColumna, codigoManejo, subCodigoManejo, codtipoManejoDet, idPlanManejo, idManejoBosque, idUsuarioRegistro);
            if (result.getSuccess()) {
                log.info("ManejoBosqueController - registrarManejoBosqueExcel", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("ManejoBosqueController - registrarManejoBosqueExcel", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}

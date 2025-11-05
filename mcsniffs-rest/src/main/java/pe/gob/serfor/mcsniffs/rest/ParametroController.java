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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.ParametroService;

import java.util.List;

@RestController
@RequestMapping(Urls.parametro.BASE)
public class ParametroController extends AbstractRestController{
   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ParametroController.class);

    @Autowired
    private ParametroService parametroValorService;

    /**
     * @autor: Julio Meza Vela [28-06-2021]
     * @modificado:
     * @descripción: {Método creada para consultar Parametros por código}
     * @param: Objeto ParametroValorEntity
     *
     * @return: ResponseEntity
     */
    @PostMapping(path = "/ListarPorCodigoParametroValor")
    @ApiOperation(value = "ListarPorCodigoParametroValor")
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity ListarPorCodigoParametroValor(@RequestBody ParametroValorEntity parametroValor){
        
        log.info("ParametroController - ListarPorCodigoParametroValor",parametroValor.toString());
        try{
            log.info("ParametroController - ListarPorCodigoParametroValor","Proceso realizado correctamente");
            return  new ResponseEntity (true, "ok", parametroValorService.ListarPorCodigoParametroValor(parametroValor));
        }catch (Exception e){
            log.error("ParametroController - ListarPorCodigoParametroValor"+"Ocurrió un error :"+ e.getMessage());
            return new ResponseEntity(false,e.getMessage(),null);
        }
    }


    @PostMapping(path = "/registrarParametroGeneral")
    @ApiOperation(value = "ListarPorCodigoParametroValor")
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity>  registrarParametroGeneral(@RequestBody ParametroEntity parametroEntity){
        log.info("ParametroController - registrarParametroGeneral",parametroEntity.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = parametroValorService.registrarParametroGeneral(parametroEntity);
            if (result.getSuccess()) {
                log.info("ParametroController - registrarParametroGeneral","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex){
            log.error("ParametroController - registrarParametroGeneral"+"Ocurrió un error : "+Ex.getMessage());
            
            return new org.springframework.http.ResponseEntity<ResultClassEntity>(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/actualizarParametroGeneral")
    @ApiOperation(value = "ListarPorCodigoParametroValor")
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity>  actualizarParametroGeneral(@RequestBody ParametroEntity parametroEntity){
        log.info("ParametroController - actualizarParametroGeneral",parametroEntity.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = parametroValorService.actualizarParametroGeneral(parametroEntity);
            if (result.getSuccess()) {
                log.info("ParametroController - actualizarParametroGeneral","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex){
            log.error("ParametroController - actualizarParametroGeneral"+"Ocurrió un error : "+Ex.getMessage());
            
            return new org.springframework.http.ResponseEntity<ResultClassEntity>(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/eliminarParametroGeneral")
    @ApiOperation(value = "ListarPorCodigoParametroValor")
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity>  eliminarParametroGeneral(@RequestBody ParametroEntity parametroEntity){
        log.info("ParametroController - eliminarParametroGeneral",parametroEntity.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = parametroValorService.eliminarParametroGeneral(parametroEntity);
            if (result.getSuccess()) {
                log.info("ParametroController - eliminarParametroGeneral","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex){
            log.error("ParametroController - eliminarParametroGeneral"+"Ocurrió un error : "+Ex.getMessage());
            
            return new org.springframework.http.ResponseEntity<ResultClassEntity>(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/listarTipoParametroGeneralPorFiltro")
    @ApiOperation(value = "ListarPorCodigoParametroValor")
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarTipoParametroGeneralPorFiltro(@RequestBody ParametroEntity  parametroEntity){
        log.info("ParametroController - listarTipoParametroGeneralPorFiltro",parametroEntity.toString());
        ResultClassEntity<List<ParametroEntity>> response = new ResultClassEntity<>();
        try {
            response = parametroValorService.listarTipoParametroGeneralPorFiltro(parametroEntity);
            if (response.getSuccess()) {
                log.info("ParametroController - listarTipoParametroGeneralPorFiltro","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("ParametroController - listarTipoParametroGeneralPorFiltro"+ e.getMessage());
            response.setError(Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity<ResultClassEntity>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }



}

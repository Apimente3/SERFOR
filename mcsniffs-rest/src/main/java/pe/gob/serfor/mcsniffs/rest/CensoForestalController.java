package pe.gob.serfor.mcsniffs.rest;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pe.gob.serfor.mcsniffs.entity.Dto.Contrato.CensoForestalListarDto;
import pe.gob.serfor.mcsniffs.entity.Dto.VolumenComercialPromedio.VolumenComercialPromedioDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ContratoTHDto;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.CensoForestalListarService;

import java.util.Arrays;


@RestController
@RequestMapping(Urls.censoForestal.BASE)
public class CensoForestalController extends AbstractRestController {
    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(CensoForestalController.class);

    @Autowired
    private CensoForestalListarService censoForestalListarService;
    
    @PostMapping(path = "/censoForestalListar")
    @ApiOperation(value = "Listar Censo Forestal" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity censoForestalListar(@RequestBody CensoForestalListarDto request) {
        log.info("CensoForestalController - censoForestalListar", request.toString());
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = censoForestalListarService.CensoForestalListar(request);
            if (response.getSuccess()) {
                log.info("CensoForestalController - censoForestalListar", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalController - censoForestalListar", "Ocurrió un error :" + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/listaTHContratoPorFiltro")
    @ApiOperation(value = "listaTHContratoPorFiltro", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity listaTHContratoPorFiltro(@RequestBody ContratoTHDto param) {
        log.info("CensoForestalController - listaTHContratoPorFiltro", param.toString());
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = censoForestalListarService.listaTHContratoPorFiltro(param);
            if (response.getSuccess()) {
                log.info("CensoForestalController - listaTHContratoPorFiltro", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalController - listaTHContratoPorFiltro", "Ocurrió un error :" + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/ListarCensoControllerAnexo")
    @ApiOperation(value = "Listar CensoForestal", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity ListarCensoControllerAnexo(
            @RequestParam(required = false) Integer idPlanManejo,
            @RequestParam(required = false) String codigoGeneral  ,
            @RequestParam(required = false) String subCodigoGeneral ,
            @RequestParam(required = false) String subCodigoGeneralDet,
            @RequestParam(required = false) Integer dapCmIni,
            @RequestParam(required = false) Integer dapCmFin) {

        log.info("CensoForestalController - ListarCensoDetalle",idPlanManejo,codigoGeneral,subCodigoGeneral,subCodigoGeneralDet);
        ResultClassEntity result = new ResultClassEntity<>();

        try {
            if(subCodigoGeneral != null && subCodigoGeneral.length() == 0){
                subCodigoGeneral = null;
            }
            if(subCodigoGeneralDet != null && subCodigoGeneralDet.length() == 0){
                subCodigoGeneralDet = null;
            }
            log.info("CensoForestalController - ListarCensoDetalle","Proceso realizado correctamente");
            return censoForestalListarService.ListarCensoForestalInv(idPlanManejo,codigoGeneral,subCodigoGeneral,subCodigoGeneralDet,dapCmIni,dapCmFin);
        } catch (Exception ex) {


            log.error("CensoForestalController - ListarCensoDetalle"+"Ocurrió un error : " + ex.getMessage());
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }
}

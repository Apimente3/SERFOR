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
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Parametro.PlanManejoForestalContratoDto;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.OtorgamientoService;

import java.util.Arrays;

@RestController
@RequestMapping(Urls.otorgamiento.BASE)
public class OtorgamientoController extends AbstractRestController {
   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ProteccionBosqueController.class);

    @Autowired
    private OtorgamientoService otorgamientoService;

    /**
     * @autor: Danny Nazario [23-12-2021]
     * @modificado: Danny Nazario [21-01-2022]
     * @descripción: {Listar Otorgamiento por filtro}
     * @param: OtorgamientoEntity
     * @return: ResponseEntity<ResponseVO>
     */
    @PostMapping(path = "/listarPorFiltroOtorgamiento")
    @ApiOperation(value = "listarPorFiltroOtorgamiento" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity<OtorgamientoEntity>> listarPorFiltroOtorgamiento(@RequestBody ContratoEntity obj) {
        log.info("OtorgamientoController - listarPorFiltroOtorgamiento");
        ResultClassEntity<OtorgamientoEntity> response = new ResultClassEntity<>();
        try {
            response = otorgamientoService.listarPorFiltroOtorgamiento(obj);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("OtorgamientoController - listarPorFiltroOtorgamiento", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("OtorgamientoController - listarPorFiltroOtorgamiento"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

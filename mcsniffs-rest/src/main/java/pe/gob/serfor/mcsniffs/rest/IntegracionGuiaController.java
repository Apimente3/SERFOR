package pe.gob.serfor.mcsniffs.rest;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.gob.serfor.mcsniffs.dto.integracion.FiltroGuias;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.IntegracionGuiaService;
import pe.gob.serfor.mcsniffs.service.IntegracionTituloHabilitanteService;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

@RestController
@RequestMapping(Urls.integracionGuia.BASE)
public class IntegracionGuiaController extends AbstractRestController{

    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(IntegracionGuiaController.class);

    @Autowired
    IntegracionGuiaService  integracionGuiaService;

    @PostMapping("/registrarGuia")
    @ApiOperation(value = "registrarGuia", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity registrarGuia(@RequestBody FiltroGuias filtroGuias, HttpServletRequest req) throws IOException {

        org.springframework.http.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = integracionGuiaService.registrarGuia(filtroGuias,req.getHeader("Authorization"));

            if (response.getData() != null) {
                log.info("registrarGuia: Proceso Correctamente");
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            System.out.println(e);
            log.error("IntegracionGuiaController - registrarGuia", "Ocurrió un error :" + e.getMessage());

            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

}

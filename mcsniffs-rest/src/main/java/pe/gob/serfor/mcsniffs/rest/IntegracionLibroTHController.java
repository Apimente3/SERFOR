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
import pe.gob.serfor.mcsniffs.dto.integracion.FiltroPlanManejo;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.IntegracionLibroTHService;
import pe.gob.serfor.mcsniffs.service.IntegracionTituloHabilitanteService;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

@RestController
@RequestMapping(Urls.integracionLibroTH.BASE)
public class IntegracionLibroTHController extends AbstractRestController {

    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(IntegracionLibroTHController.class);

    @Autowired
    IntegracionLibroTHService integracionLibroTHService;

    @PostMapping("/registrarLothOperacion")
    @ApiOperation(value = "registrarLothOperacion", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity registrarLothOperacion(@RequestBody FiltroPlanManejo filtroPlanManejo, HttpServletRequest req) throws IOException {

        org.springframework.http.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = integracionLibroTHService.registrarLothOperacion(filtroPlanManejo,req.getHeader("Authorization"));

            if (response.getData() != null) {
                log.info("registrarLothOperacion: Proceso Correctamente");
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            System.out.println("error operacion: "+e);
            log.error("IntegracionTituloHabilitanteController - registrarLothOperacion", "Ocurrió un error :" + e.getMessage());

            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }


}

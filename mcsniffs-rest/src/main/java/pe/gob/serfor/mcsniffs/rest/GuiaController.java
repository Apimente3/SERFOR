package pe.gob.serfor.mcsniffs.rest;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.gob.serfor.mcsniffs.dto.guia.GuiaRequest;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.GuiaService;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

@RestController
@RequestMapping(Urls.consultaGuia.BASE)
public class GuiaController {
    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(GuiaController.class);

    @Autowired
    private GuiaService guiaService;

    @PostMapping("/consultarGuias")
    @ApiOperation(value = "consultarGuias", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResponseEntity consultarGuias(@RequestBody GuiaRequest filtroGuia, HttpServletRequest req) throws IOException {

        ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = guiaService.consultarGuias(filtroGuia);

            if (response.getData() != null) {
                log.info("GuiaController - consultarGuias: Proceso Correctamente");
            } else {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("GuiaController - consultarGuias ", "Ocurrió un error :" + e.getMessage());

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }


    }


}

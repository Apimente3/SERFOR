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
import pe.gob.serfor.mcsniffs.dto.libroCTP.LibroCTPRequest;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.GuiaService;
import pe.gob.serfor.mcsniffs.service.LibroCTPService;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

@RestController
@RequestMapping(Urls.consultaLibroCTP.BASE)
public class LibroCTPController {
    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(LibroCTPController.class);

    @Autowired
    private LibroCTPService libroCTPService;

    @PostMapping("/consultarLibroCTPFormatoConsumo")
    @ApiOperation(value = "consultarLibroCTPFormatoConsumo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResponseEntity consultarLibroCTPFormatoConsumo(@RequestBody LibroCTPRequest filtroLibroCTP, HttpServletRequest req) throws IOException {

        ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = libroCTPService.consultarLibroCTPFormatoConsumo(filtroLibroCTP);

            if (response.getData() != null) {
                log.info("LibroCTPController - consultarLibroCTPFormatoConsumo: Proceso Correctamente");
            } else {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("LibroCTPController - consultarLibroCTPFormatoConsumo ", "Ocurrió un error :" + e.getMessage());

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }


    @PostMapping("/consultarLibroCTPFormatoIngreso")
    @ApiOperation(value = "consultarLibroCTPFormatoIngreso", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResponseEntity consultarLibroCTPFormatoIngreso(@RequestBody LibroCTPRequest filtroLibroCTP, HttpServletRequest req) throws IOException {

        ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = libroCTPService.consultarLibroCTPFormatoIngreso(filtroLibroCTP);

            if (response.getData() != null) {
                log.info("LibroCTPController - consultarLibroCTPFormatoIngreso: Proceso Correctamente");
            } else {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("LibroCTPController - consultarLibroCTPFormatoIngreso ", "Ocurrió un error :" + e.getMessage());

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }


    @PostMapping("/consultarLibroCTPFormatoProduccion")
    @ApiOperation(value = "consultarLibroCTPFormatoProduccion", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResponseEntity consultarLibroCTPFormatoProduccion(@RequestBody LibroCTPRequest filtroLibroCTP, HttpServletRequest req) throws IOException {

        ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = libroCTPService.consultarLibroCTPFormatoProduccion(filtroLibroCTP);

            if (response.getData() != null) {
                log.info("LibroCTPController - consultarLibroCTPFormatoProduccion: Proceso Correctamente");
            } else {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("LibroCTPController - consultarLibroCTPFormatoProduccion ", "Ocurrió un error :" + e.getMessage());

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }


    @PostMapping("/consultarLibroCTPFormatoSalida")
    @ApiOperation(value = "consultarLibroCTPFormatoSalida", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResponseEntity consultarLibroCTPFormatoSalida(@RequestBody LibroCTPRequest filtroLibroCTP, HttpServletRequest req) throws IOException {

        ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = libroCTPService.consultarLibroCTPFormatoSalida(filtroLibroCTP);

            if (response.getData() != null) {
                log.info("LibroCTPController - consultarLibroCTPFormatoSalida: Proceso Correctamente");
            } else {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("LibroCTPController - consultarLibroCTPFormatoSalida ", "Ocurrió un error :" + e.getMessage());

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }
}

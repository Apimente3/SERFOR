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
import pe.gob.serfor.mcsniffs.dto.libroCTP.LibroCTPRequest;
import pe.gob.serfor.mcsniffs.dto.libroTH.LibroTHRequest;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.LibroCTPService;
import pe.gob.serfor.mcsniffs.service.LibroTHService;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

@RestController
@RequestMapping(Urls.consultaLibroTH.BASE)
public class LibroTHController {
    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(LibroCTPController.class);

    @Autowired
    private LibroTHService libroTHService;

    @PostMapping("/consultarLibroTHDespachoTrozas")
    @ApiOperation(value = "consultarLibroTHDespachoTrozas", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResponseEntity consultarLibroTHDespachoTrozas(@RequestBody LibroTHRequest filtroLibroTH, HttpServletRequest req) throws IOException {

        ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = libroTHService.consultarLibroTHDespachoTrozas(filtroLibroTH);

            if (response.getData() != null) {
                log.info("LibroTHController - consultarLibroTHDespachoTrozas: Proceso Correctamente");
            } else {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("LibroTHController - consultarLibroTHDespachoTrozas ", "Ocurrió un error :" + e.getMessage());

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }


    @PostMapping("/consultarLibroTHFormatoConsumoTrozas")
    @ApiOperation(value = "consultarLibroTHFormatoConsumoTrozas", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResponseEntity consultarLibroTHFormatoConsumoTrozas(@RequestBody LibroTHRequest filtroLibroTH, HttpServletRequest req) throws IOException {

        ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = libroTHService.consultarLibroTHDespachoTrozas(filtroLibroTH);

            if (response.getData() != null) {
                log.info("LibroTHController - consultarLibroTHFormatoConsumoTrozas: Proceso Correctamente");
            } else {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("LibroTHController - consultarLibroTHFormatoConsumoTrozas ", "Ocurrió un error :" + e.getMessage());

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }


    @PostMapping("/consultarLibroTHFormatoDespachoProducto")
    @ApiOperation(value = "consultarLibroTHFormatoDespachoProducto", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResponseEntity consultarLibroTHFormatoDespachoProducto(@RequestBody LibroTHRequest filtroLibroTH, HttpServletRequest req) throws IOException {

        ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = libroTHService.consultarLibroTHFormatoDespachoProducto(filtroLibroTH);

            if (response.getData() != null) {
                log.info("LibroTHController - consultarLibroTHFormatoDespachoProducto: Proceso Correctamente");
            } else {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("LibroTHController - consultarLibroTHFormatoDespachoProducto ", "Ocurrió un error :" + e.getMessage());

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }


    @PostMapping("/consultarLibroTHFormatoDespachoTrozas")
    @ApiOperation(value = "consultarLibroTHFormatoDespachoTrozas", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResponseEntity consultarLibroTHFormatoDespachoTrozas(@RequestBody LibroTHRequest filtroLibroTH, HttpServletRequest req) throws IOException {

        ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = libroTHService.consultarLibroTHFormatoDespachoTrozas(filtroLibroTH);

            if (response.getData() != null) {
                log.info("LibroTHController - consultarLibroTHFormatoDespachoTrozas: Proceso Correctamente");
            } else {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("LibroTHController - consultarLibroTHFormatoDespachoTrozas ", "Ocurrió un error :" + e.getMessage());

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }


    @PostMapping("/consultarLibroTHFormatoProductoTerminado")
    @ApiOperation(value = "consultarLibroTHFormatoProductoTerminado", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResponseEntity consultarLibroTHFormatoProductoTerminado(@RequestBody LibroTHRequest filtroLibroTH, HttpServletRequest req) throws IOException {

        ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = libroTHService.consultarLibroTHFormatoProductoTerminado(filtroLibroTH);

            if (response.getData() != null) {
                log.info("LibroTHController - consultarLibroTHFormatoProductoTerminado: Proceso Correctamente");
            } else {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("LibroTHController - consultarLibroTHFormatoProductoTerminado ", "Ocurrió un error :" + e.getMessage());

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }


    @PostMapping("/consultarLibroTHFormatoTala")
    @ApiOperation(value = "consultarLibroTHFormatoTala", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResponseEntity consultarLibroTHFormatoTala(@RequestBody LibroTHRequest filtroLibroTH, HttpServletRequest req) throws IOException {

        ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = libroTHService.consultarLibroTHFormatoTala(filtroLibroTH);

            if (response.getData() != null) {
                log.info("LibroTHController - consultarLibroTHFormatoTala: Proceso Correctamente");
            } else {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("LibroTHController - consultarLibroTHFormatoTala ", "Ocurrió un error :" + e.getMessage());

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }


    @PostMapping("/consultarLibroTHFormatoTrozado")
    @ApiOperation(value = "consultarLibroTHFormatoTrozado", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResponseEntity consultarLibroTHFormatoTrozado(@RequestBody LibroTHRequest filtroLibroTH, HttpServletRequest req) throws IOException {

        ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = libroTHService.consultarLibroTHFormatoTrozado(filtroLibroTH);

            if (response.getData() != null) {
                log.info("LibroTHController - consultarLibroTHFormatoTrozado: Proceso Correctamente");
            } else {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("LibroTHController - consultarLibroTHFormatoTrozado ", "Ocurrió un error :" + e.getMessage());

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }



}

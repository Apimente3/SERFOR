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
import pe.gob.serfor.mcsniffs.dto.integracion.FiltroLopIngresos;
import pe.gob.serfor.mcsniffs.dto.integracion.FiltroLopProveedor;
import pe.gob.serfor.mcsniffs.dto.integracion.FiltroLoteCodigo;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.IntegracionLibroCTPService;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

@RestController
@RequestMapping(Urls.integracionLibroCTP.BASE)
public class IntegracionLibroCTPController extends AbstractRestController{

    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(IntegracionLibroCTPController.class);

    @Autowired
    IntegracionLibroCTPService integracionLibroCTPService;


    @PostMapping("/consultarLopEstablecimientos")
    @ApiOperation(value = "consultarLopEstablecimientos", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResponseEntity consultarLopEstablecimientos(HttpServletRequest req) throws IOException {

        ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = integracionLibroCTPService.consultarLopEstablecimientos(req.getHeader("Authorization"));

            if (response.getData() != null) {
                log.info("consultarLopEstablecimientos: Proceso Correctamente");
            } else {
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("IntegraciónLibroCTPController - consultarLopEstablecimientos", "Ocurrió un error :" + e.getMessage());

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }


    }
    @PostMapping("/registrarLopProduccion")
    @ApiOperation(value = "registrarLopProduccion", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity registrarLopProduccion(@RequestBody FiltroLopProveedor filtroLopProveedor, HttpServletRequest req) throws IOException {

        org.springframework.http.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = integracionLibroCTPService.registrarLopProduccion(filtroLopProveedor,req.getHeader("Authorization"));

            if (response.getData() != null) {
                log.info("registrarLopProduccion: Proceso Correctamente");
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            System.out.println("error produccion: "+e);
            log.error("IntegracionTituloHabilitanteController - registrarLopProduccion", "Ocurrió un error :" + e.getMessage());

            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/registrarLopLote")
    @ApiOperation(value = "registrarLopLote", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity registrarLopLote(@RequestBody FiltroLopProveedor filtroLopProveedor, HttpServletRequest req) throws IOException {

        org.springframework.http.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = integracionLibroCTPService.registrarLopLote(filtroLopProveedor,req.getHeader("Authorization"));

            if (response.getData() != null) {
                log.info("registrarLopLote: Proceso Correctamente");
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("IntegracionTituloHabilitanteController - registrarLopLote", "Ocurrió un error :" + e.getMessage());

            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }


    @PostMapping("/registrarLopIngreso")
    @ApiOperation(value = "registrarLopIngreso", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity registrarLopIngreso(@RequestBody FiltroLopIngresos filtroLopIngresos, HttpServletRequest req) throws IOException {

        org.springframework.http.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = integracionLibroCTPService.registrarLopIngreso(filtroLopIngresos,req.getHeader("Authorization"));

            if (response.getData() != null) {
                log.info("registrarLopIngreso: Proceso Correctamente");
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("IntegracionTituloHabilitanteController - registrarLopIngreso", "Ocurrió un error :" + e.getMessage());

            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }


    @PostMapping("/registrarLopLoteCodigo")
    @ApiOperation(value = "registrarLopLoteCodigo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity registrarLopLoteCodigo(@RequestBody FiltroLoteCodigo filtroLoteCodigo, HttpServletRequest req) throws IOException {

        org.springframework.http.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = integracionLibroCTPService.registrarLopLoteCodigo(filtroLoteCodigo,req.getHeader("Authorization"));
            System.out.println("respuesta: "+response.getData());
            if (response.getData() != null) {
                System.out.println("ok: "+response.getData());
                log.info("registrarLopLoteCodigo: Proceso Correctamente");
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("IntegracionTituloHabilitanteController - registrarLopLoteCodigo", "Ocurrió un error :" + e.getMessage());

            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/registrarLopProveedor")
    @ApiOperation(value = "registrarLopProveedor", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity registrarLopProveedor(@RequestBody FiltroLopProveedor filtroLopProveedor, HttpServletRequest req) throws IOException {

        org.springframework.http.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = integracionLibroCTPService.registrarLopProveedor(filtroLopProveedor,req.getHeader("Authorization"));

            if (response.getData() != null ) {
                log.info("registrarLopProveedor: Proceso Correctamente");
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("IntegracionTituloHabilitanteController - registrarLopProveedor", "Ocurrió un error :" + e.getMessage());

            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/registrarLopRegistro")
    @ApiOperation(value = "registrarLopRegistro", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity registrarLopRegistro(@RequestBody FiltroLopProveedor filtroLopProveedor, HttpServletRequest req) throws IOException {

        org.springframework.http.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();

        try {
            response = integracionLibroCTPService.registrarLopRegistro(filtroLopProveedor,req.getHeader("Authorization"));

            if (response.getData() != null ) {
                log.info("registrarLopRegistro: Proceso Correctamente");
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("IntegracionTituloHabilitanteController - registrarLopProveedor", "Ocurrió un error :" + e.getMessage());

            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }



}

package pe.gob.serfor.mcsniffs.rest;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pe.gob.serfor.mcsniffs.entity.Dto.ResponseBaseDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteDTO;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.InformacionTH.InformacionTHDto;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping(Urls.tituloHabilitante.BASE)
public class TituloHabilitanteController extends AbstractRestController {

   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(TituloHabilitanteController.class);


    @Autowired
    private pe.gob.serfor.mcsniffs.service.TituloHabilitanteService tituloHabilitanteService;

    @PostMapping(path = "/listarInformacionTH")
    @ApiOperation(value = "listarInformacionTH" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarInformacionTH(@RequestBody InformacionTHDto request) {
        log.info("tituloHabilitante - listarInformacionTH", request.toString());
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = tituloHabilitanteService.listarInformacionTH(request);
            log.info("tituloHabilitante- listarInformacionTH", "Proceso realizado correctamente");

            return new ResponseEntity<>(true, "ok",response);
        } catch (Exception e) {
            log.error("tituloHabilitante- listarInformacionTH"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new ResponseEntity<>(false, e.getMessage(),response);
        }
    }

    @GetMapping(path = "/buscar") // /{idAutoridadDependencia}/{modalidad}/{tituloHabilitante}/{tipoDocumento}/{numeroDocumento}/{titular}/{estado}")
    @ApiOperation(value = "Listar Titulos Habilitantes", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResponseEntity buscarPorFiltros(HttpServletRequest req /*
            @PathVariable Integer idAutoridadDependencia,
            @PathVariable String modalidad,
            @PathVariable String tituloHabilitante,
            @PathVariable String tipoDocumento,
            @PathVariable String numeroDocumento,
            @PathVariable String titular,
            @PathVariable String estado*/) {
        ResultClassEntity response = new ResultClassEntity<>();
        //log.info("CONTROLLER TITULO HABILITANTE");

        Integer idAutoridadDependencia = Integer.parseInt(req.getParameter("idAutoridadDependencia"));
        String modalidad = req.getParameter("modalidad");
        String tituloHabilitante = req.getParameter("tituloHabilitante");
        String tipoDocumento = req.getParameter("tipoDocumento");
        String numeroDocumento = req.getParameter("numeroDocumento");
        String titular = req.getParameter("titular");
        String estado = req.getParameter("estado");
        String ubigeos = req.getParameter("ubigeos");


        tituloHabilitante = (tituloHabilitante == null || "null".equals(tituloHabilitante)) ? null : tituloHabilitante;
        modalidad = (modalidad == null || "null".equals(modalidad)) ? null : modalidad;
        tipoDocumento = (tipoDocumento == null || "null".equals(tipoDocumento)) ? null : tipoDocumento;
        numeroDocumento = (numeroDocumento == null || "null".equals(numeroDocumento)) ? null : numeroDocumento;
        titular = (titular == null || "null".equals(titular)) ? null : titular;
        estado = (estado == null || "null".equals(estado)) ? null : estado;
        ubigeos = (ubigeos == null || "null".equals(ubigeos)) ? null : ubigeos;

        try {
            String token =  req.getHeader("Authorization");
            response = tituloHabilitanteService.buscarPorFiltrosAutoridad(idAutoridadDependencia,modalidad, tituloHabilitante, tipoDocumento, numeroDocumento, titular, estado,ubigeos,token);
            log.info("tituloHabilitante- listarInformacionTH", "Proceso realizado correctamente");

            return new ResponseEntity(true, "ok", response);
        } catch (Exception e) {
            log.error("tituloHabilitante- listarInformacionTH"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new ResponseEntity(false, e.getMessage(), response);
        }

    }

    @GetMapping(path = "/obtenerPorId/{id}")
    @ApiOperation(value = "Obtener Titulo Habilitante", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity obtenerPorId(@PathVariable(name = "id") Integer id) {
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = tituloHabilitanteService.obtenerPorId(id);
            log.info("tituloHabilitante- listarInformacionTH", "Proceso realizado correctamente");

            return new org.springframework.http.ResponseEntity(response, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("tituloHabilitante- listarInformacionTH"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/insertar")
    @ApiOperation(value = "Insertar Titulo Habilitante", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity insertar(
            @Valid @RequestBody TituloHabilitanteDTO tituloHabilitanteDTO,HttpServletRequest request) {
        String token =  request.getHeader("Authorization");
        ResultClassEntity response = new ResultClassEntity<>();
        return new org.springframework.http.ResponseEntity(tituloHabilitanteService.insertar(tituloHabilitanteDTO,token), HttpStatus.CREATED);
    }

    @PutMapping(path = "/actualizar")
    @ApiOperation(value = "Actualizar Titulo Habilitante", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity actualizar(
            @Valid @RequestBody TituloHabilitanteDTO tituloHabilitanteDTO,HttpServletRequest request) {
        String token =  request.getHeader("Authorization");
        ResultClassEntity response = new ResultClassEntity<>();
        return new org.springframework.http.ResponseEntity<>(tituloHabilitanteService.actualizar(tituloHabilitanteDTO,token), HttpStatus.OK);
    }

    @GetMapping(path = "/validarVigenciaTH/{id}")
    @ApiOperation(value = "Validar Vigencia del Título Habilitante", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity validarVigenciaTH(@PathVariable(name = "id") Integer id) {
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = tituloHabilitanteService.validarVigenciaTH(id);
            log.info("tituloHabilitante- validarVigenciaTH", "Proceso realizado correctamente");
            return new org.springframework.http.ResponseEntity(response, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("tituloHabilitante- validarVigenciaTH"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}


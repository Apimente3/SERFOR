package pe.gob.serfor.mcsniffs.rest.proteccionUmf;


import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.SolicitanteRequest;
import pe.gob.serfor.mcsniffs.entity.ActividadSilviculturalEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionUmfEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.rest.titulohabilitante.SolicitudPermisoController;
import pe.gob.serfor.mcsniffs.service.proteccionUmf.ProteccionUmfService;
import pe.gob.serfor.mcsniffs.service.titulohabilitante.SolicitudPermisoService;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping(Urls.solicitudPermiso.BASE)
public class ProteccionUmfController {
    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ProteccionUmfController.class);

    @Autowired
    private ProteccionUmfService servicio;

    @PostMapping(path = "/insertar")
    @ApiOperation(value = "insertar", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({
            @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 500, message = "Error del servidor")
    })
    public ResponseEntity<ResultClassEntity> insertarProteccionUfm(@RequestBody List<ProteccionUmfEntity> dto) {
        log.info("ProteccionUmfController - insertar", dto.toString());
        ResultClassEntity resultado = new ResultClassEntity();

        try {


            resultado = servicio.insertarProteccionUfm(dto);

            if (resultado.getSuccess() != null && resultado.getSuccess()) {
                log.info("ProteccionUmfController - insertar", "Registro exitoso.");
                return new ResponseEntity<>(resultado, HttpStatus.OK); // éxito
            } else {
                log.warn("ProteccionUmfController - insertar", "Registro fallido: " + resultado.getMessage());
                return new ResponseEntity<>(resultado, HttpStatus.INTERNAL_SERVER_ERROR); // error lógico
            }

        } catch (Exception ex) {
            log.error("ProteccionUmfController - insertar", "Excepción al registrar: " + ex.getMessage());
            resultado.setSuccess(false);
            resultado.setMessage("Excepción del sistema al insertar Protección UMF.");
            resultado.setError("Error interno: " + ex.getMessage(), ex);

            return new ResponseEntity<>(resultado, HttpStatus.INTERNAL_SERVER_ERROR); // error técnico
        }
    }

    @PutMapping(path = "/actualizar")
    @ApiOperation(value = "Actualizar Protección UMF", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({
            @ApiResponse(code = 200, message = "Actualización realizada correctamente"),
            @ApiResponse(code = 500, message = "Error interno al actualizar")
    })
    public ResponseEntity<ResultClassEntity> actualizarProteccionUfm(@RequestBody ProteccionUmfEntity dto) {
        log.info("ProteccionUmfController - actualizar", dto.toString());
        ResultClassEntity resultado = new ResultClassEntity();

        try {
            resultado = servicio.updateProteccionUfm(dto);

            if (Boolean.TRUE.equals(resultado.getSuccess())) {
                log.info("ProteccionUmfController - actualizar", "Actualización exitosa.");
                return new ResponseEntity<>(resultado, HttpStatus.OK);
            } else {
                log.warn("ProteccionUmfController - actualizar", "Falló la actualización: " + resultado.getMessage());
                return new ResponseEntity<>(resultado, HttpStatus.INTERNAL_SERVER_ERROR);
            }

        } catch (Exception ex) {
            log.error("ProteccionUmfController - actualizar", "Excepción al actualizar: " + ex.getMessage());
            resultado.setSuccess(false);
            resultado.setMessage("Error del sistema al actualizar Protección UMF.");
            resultado.setError("Excepción del sistema", ex);

            return new ResponseEntity<>(resultado, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(path = "/listarProteccionUfm")
    @ApiOperation(value = "listarProteccionUfm", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity encontrarPor(@RequestParam("idPlanManejo") int idPlanManejo) {
        log.info("ProteccionUmfController - listar", idPlanManejo);
        ResultClassEntity resultado = new ResultClassEntity();
        try {
            resultado = servicio.listarProteccionUfm(idPlanManejo);
            log.info("ProteccionUmfController - listar", "Proceso realizado correctamente");
            return new org.springframework.http.ResponseEntity(resultado, HttpStatus.OK);

        } catch (Exception e) {
            log.error("ProteccionUmfController - listar", "Ocurrió un error :" + e.getMessage());
            resultado.setSuccess(Constantes.STATUS_ERROR);
            resultado.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(resultado, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}

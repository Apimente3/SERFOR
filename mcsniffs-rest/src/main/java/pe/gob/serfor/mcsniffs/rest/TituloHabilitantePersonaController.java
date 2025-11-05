package pe.gob.serfor.mcsniffs.rest;


import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteArchivoDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitantePersonaDTO;
import pe.gob.serfor.mcsniffs.entity.TituloHabilitantePersonaInput;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.TituloHabilitantePersonaService;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Arrays;

@RestController
@RequestMapping(Urls.tituloHabilitantePersona.BASE)
public class TituloHabilitantePersonaController {
    /**
     * @autor: JaquelineDB [13-06-2021]
     * @modificado:
     * @descripción: {Servicio de Proceso oferta en esta clase consultan
     * todo lo referente a esta tabla}
     *
     */

    @Autowired
    private TituloHabilitantePersonaService planManejoTHService;
    @Autowired
    private TituloHabilitantePersonaService tituloHabilitantePersonaService;

   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(TituloHabilitantePersonaController.class);

     /**
     * @autor: Carlos Tang [14-02-2022]
     * @modificado:
     * @descripción: {Lista los procesos de la unidad ofertable}
     * @param:ProcesoOfertaRequestEntity
     */
    @PostMapping(path = "/listaTituloHabilitantePersona")
    @ApiOperation(value = "Cargar Archivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> listarTituloHabilitantePersona(@RequestBody TituloHabilitantePersonaInput tituloHabilitantePersonaInput){
        log.info("TituloHabilitantePersonaController - listarTituloHabilitantePersona",tituloHabilitantePersonaInput.toString());
        ResultClassEntity lst_po = new ResultClassEntity();
        try {
            lst_po = planManejoTHService.listarTituloHabilitantePersona(tituloHabilitantePersonaInput);
            if (lst_po.getSuccess()) {    
                log.info("TituloHabilitantePersonaController - listarTituloHabilitantePersona", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(lst_po, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception Ex){
            log.error("TituloHabilitantePersonaController - listarTituloHabilitantePersona"+"Ocurrió un error : "+Ex.getMessage());
            lst_po.setInnerException(Ex.getMessage());
            return new ResponseEntity<>(lst_po,HttpStatus.FORBIDDEN);
        }
    }

    @GetMapping(path = "/listarPorTHID/{idth}")
    @ApiOperation(value = "listar personas por ID de Titulo Habilitante", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResponseEntity listarPorTHID(@PathVariable(name = "idth") Integer idth) {
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = tituloHabilitantePersonaService.listarPorTHID(idth);
            log.info("tituloHabilitante- listarInformacionTH", "Proceso realizado correctamente");
            return new ResponseEntity(response, HttpStatus.CREATED);
            //return new pe.gob.serfor.mcsniffs.entity.ResponseEntity(true, "ok", response);
        } catch (Exception e) {
            log.error("tituloHabilitante- listarInformacionTH"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/insertar")
    @ApiOperation(value = "Insertar personas de Titulo Habilitante", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity insertar(
            @Valid @RequestBody TituloHabilitantePersonaDTO tituloHabilitantePersonaDTO,HttpServletRequest request) {
        String token =  request.getHeader("Authorization");
        ResultClassEntity response = new ResultClassEntity<>();
        return new org.springframework.http.ResponseEntity(tituloHabilitantePersonaService.insertar(tituloHabilitantePersonaDTO,token), HttpStatus.CREATED);
    }

    @PutMapping(path = "/actualizar")
    @ApiOperation(value = "Actualizar personas de Titulo Habilitante", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public org.springframework.http.ResponseEntity actualizar(
            @Valid @RequestBody TituloHabilitantePersonaDTO tituloHabilitantePersonaDTO,HttpServletRequest request) {
        String token =  request.getHeader("Authorization");
        ResultClassEntity response = new ResultClassEntity<>();
        return new org.springframework.http.ResponseEntity<>(tituloHabilitantePersonaService.actualizar(tituloHabilitantePersonaDTO,token), HttpStatus.OK);
    }

   
}

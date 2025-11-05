package pe.gob.serfor.mcsniffs.rest.planmanejo;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.dto.planmanejo.GeometriaEspacialRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.PlanManejoGeometriaRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.VerticeRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.AreaRequest;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.ListarEvaluacionDto;
import pe.gob.serfor.mcsniffs.entity.PlanManejoGeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaActualizarCatastroDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaTipoBosqueDto;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.planmanejo.PlanManejoGeometriaService;
import pe.gob.serfor.mcsniffs.service.planmanejo.PlanManejoService;

@RestController("NuevoPlanManejoController")
@RequestMapping(Urls.planManejo2.BASE)
public class PlanManejoController {

	private static final org.apache.logging.log4j.Logger log = LogManager
			.getLogger(PlanManejoController.class);
	@Autowired
	PlanManejoService service;


	 /**
     * @autor: Joguer Tacas Misaico [2023-09-01]
     * @modificado: 
     * @descripción: {Obtener geometrias por idcontratos}
     * @param:idsContrato
     */
    @GetMapping(path = "/encontrartitulohabilitantes")
    @ApiOperation(value = "Encontrar  TituloHabilitantes", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity encontrarTituloHabilitantes(@RequestParam("id") int id, @RequestParam("esPrincipal") Boolean esPrincipal) {
        log.info("PlanManejoController - encontrarTituloHabilitantes", id);
        ResultClassEntity result = new ResultClassEntity();
        try {
			result = service.encontrarTituloHabilitantes(id, esPrincipal);
                log.info("PlanManejoController - encontrarTituloHabilitantes", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

          } catch (Exception e) {
            log.error("PlanManejoController - encontrarTituloHabilitantes", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

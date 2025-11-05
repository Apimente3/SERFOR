package pe.gob.serfor.mcsniffs.rest.aprovechamiento;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.entity.AprovechamientoEntity;
import pe.gob.serfor.mcsniffs.entity.PlanManejoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ReingresoBandejaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ReingresoDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.rest.AbstractRestController;
import pe.gob.serfor.mcsniffs.service.aprovechamiento.ReingresoService;
import pe.gob.serfor.mcsniffs.service.planmanejo.AntecedenteService;

@RestController
@RequestMapping(Urls.reingreso.BASE)
public class ReingresoController extends AbstractRestController {

    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ReingresoController.class);

    @Autowired
	private ReingresoService servicio;

    @PostMapping(path = "/registrar")
    @ApiOperation(value = "registrar", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrar(
            @RequestBody ReingresoDto dto) {
        log.info("ReingresoController - registrar", dto.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity<String> result = null;
        ResultClassEntity response;
        try {
            response = null;
            log.info("ReingresoController - registrar", "Proceso realizado correctamente");
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("ReingresoController - registrar" + "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
	 * @autor:   Abner Valdez H. / 29-08-2024
	 * @modificado:   20-09-2021
	 * @descripción: {Listar/Filtrar Plan Manejo para bandeja reingreso}
	 * @param: Integer idPlanManejo
	 * @param: Integer nroSolicitud
	 * @param: String codigoEstado
	 * @param: String ubigeos
	 */
    @GetMapping(path = "/listarBandeja")
    @ApiOperation(value = "Listar y/o Buscar(Filtrar) PlanManejo", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public Pageable<List<ReingresoBandejaDto>> listarBandeja
           (@RequestParam(required = false) Integer idPlanManejo,
            @RequestParam(required = true) Integer idTipoPlan,
            @RequestParam(required = false) Integer nroSolicitud,
            @RequestParam(required = false) String codigoEstado,
            @RequestParam(required = false) String ubigeos,
            @RequestParam(required = true) String nroDocumento,
            @RequestParam(required = false) String perfil,
            @RequestParam(required = false) String contratos,
            @RequestParam(required = false, defaultValue = "1") Long pageNumber,
            @RequestParam(required = false, defaultValue = "10") Long pageSize,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false, defaultValue = "DESC") String sortType
            ) throws Exception {
        Page p = new Page(pageNumber, pageSize, sortField, sortType);
        
        try {
            Pageable<List<ReingresoBandejaDto>> response = servicio.listarBandeja(idPlanManejo,idTipoPlan, nroSolicitud, codigoEstado, ubigeos,nroDocumento,perfil,contratos, p);
            log.info("ReingresoController - listarBandeja","Proceso realizado correctamente");
            return response;

        } catch (Exception e) {
            log.error("ReingresoController - listarBandeja "+ "Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }

}

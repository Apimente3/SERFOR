package pe.gob.serfor.mcsniffs.rest.aprovechamiento;


import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;

import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ReingresoEvalBandejaDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.rest.AbstractRestController;
import pe.gob.serfor.mcsniffs.service.aprovechamiento.ReingresoEvalService;

@RestController
@RequestMapping(Urls.reingresoEval.BASE)
public class ReingresoEvalController extends AbstractRestController {
    
private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ReingresoEvalController.class);

    @Autowired
	private ReingresoEvalService servicio;

    /**
	 * @autor:   Abner Valdez H. / 09-09-2024
	 * @descripción: {Listar/Filtrar Plan Manejo para bandeja reingreso de evaluación}
	 * @param: String  razonSocial
	 * @param: Integer nroSolicitud
	 * @param: String codigoEstado
	 * @param: String ubigeos
	 */
    @GetMapping(path = "/listarBandeja")
    @ApiOperation(value = "Listar y/o Buscar(Filtrar) PlanManejo de Evaluación", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public Pageable<List<ReingresoEvalBandejaDto>> listarBandeja
           (@RequestParam(required = false) String razonSocial,
            @RequestParam(required = true) Integer idTipoPlan,
            @RequestParam(required = false) Integer nroSolicitud,
            @RequestParam(required = false) String codigoEstado,
            @RequestParam(required = false) String ubigeos,
            @RequestParam(required = false) String nroDocumento,
            @RequestParam(required = false) String perfil,
            @RequestParam(required = false, defaultValue = "1") Long pageNumber,
            @RequestParam(required = false, defaultValue = "10") Long pageSize,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false, defaultValue = "DESC") String sortType
            ) throws Exception {
        Page p = new Page(pageNumber, pageSize, sortField, sortType);
        
        try {
            Pageable<List<ReingresoEvalBandejaDto>> response = servicio.listarBandeja(razonSocial,idTipoPlan, nroSolicitud, codigoEstado, ubigeos,nroDocumento,perfil, p);
            log.info("ReingresoEvalController - listarBandeja","Proceso realizado correctamente");
            return response;

        } catch (Exception e) {
            log.error("ReingresoEvalController - listarBandeja "+ "Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }
}

package pe.gob.serfor.mcsniffs.rest.aprovechamiento;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.dto.planmanejo.EspacialRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioCensoForestalObervacionRequest;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ArbolProductoQueryRequest;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.InventarioCensoSincronizarDto;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.rest.BaseController;
import pe.gob.serfor.mcsniffs.service.aprovechamiento.ArbolProductoService;
import pe.gob.serfor.mcsniffs.repository.util.Urls;

@RestController("ArbolProductoController")
@RequestMapping(Urls.arbolProducto.BASE)
public class ArbolProductoController extends BaseController {
    private static final org.apache.logging.log4j.Logger log = LogManager
            .getLogger(ArbolProductoController.class);

     @Autowired
     ArbolProductoService service;
     
    /**
     * @autor: Abner Valdez Huaraca [10-09-2024]
     * @modificado:
     * @descripción: {Importar excel para registrar arbol producto}
     * @param:
     */
    @PostMapping(path = "/importarExcel")
    @ApiOperation(value = "Importar archivo excel de arbol producto de un Reingreso o Movilizacion de saldo", authorizations = {
            @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity importarExcel(
            @RequestParam("file") MultipartFile file,
            @RequestParam("item") String item,
            @RequestParam("tipodocumento") String tipodocumento,
            @RequestParam("codigoruta") String codigoruta,
            @RequestParam("codigotipo") String codigotipo,
            @RequestParam("tipoPlan") String tipoPlan,
            HttpServletRequest request) {

        log.info("ArbolProductoController - importarExcel", item.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            String token = request.getHeader("Authorization");
            EspacialRequest dto = EspacialRequest.<EspacialRequest>fromString(item);
            result = service.importarExcel(file, dto, tipodocumento, codigoruta, codigotipo, tipoPlan, token);
            log.info("ArbolProductoController - importarExcel", "Proceso realizado correctamente");
            return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

        } catch (Exception e) {
            log.error("ArbolProductoController - importarExcel",
                    "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

     /**
     * @autor: Abner Valdez Huaraca [12-09-2024]
     * @modificado:
     * @descripción: listar Arboles a aprovechar}
     * @param:
     */
    @PostMapping(path = "/listarArbolAprovechar")
	@ApiOperation(value = "Listar Identificación y Volúmenes de árboles a aprovechar", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity obtener(@RequestBody ArbolProductoQueryRequest dto) {
		log.info("ArbolProductoController - listarArbolAprovechar", dto.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.listarArbolAprovechar(dto);
			log.info("ArbolProductoController - listarArbolAprovechar", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			log.error("ArbolProductoController - listarArbolAprovechar", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

    
     /**
     * @autor: Abner Valdez Huaraca [25-09-2024]
     * @modificado:
     * @descripción: listar Resumen Arboles a aprovechar}
     * @param:
     */
    @PostMapping(path = "/listarArbolAprovecharResumen")
	@ApiOperation(value = "Listar Identificación y Volúmenes de árboles a aprovechar", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity listarArbolAprovecharResumen(@RequestBody ArbolProductoQueryRequest dto) {
		log.info("ArbolProductoController - listarArbolAprovecharResumen", dto.toString());
		ResultClassEntity result = new ResultClassEntity();
		try {
			result = service.listarArbolAprovecharResumen(dto);
			log.info("ArbolProductoController - listarArbolAprovecharResumen", "Proceso realizado correctamente");
			return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

		} catch (Exception e) {
			log.error("ArbolProductoController - listarArbolAprovecharResumen", "Ocurrió un error :" + e.getMessage());
			result.setSuccess(Constantes.STATUS_ERROR);
			result.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

    @PostMapping(path = "/eliminarCensoArbol/{idArchivo}/{idUsuario}")
    @ApiOperation(value = "eliminarCensoArbol", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultClassEntity> eliminarCensoArbol(@PathVariable(name = "idArchivo") Integer idArchivo,@PathVariable(name = "idUsuario") Integer idUsuario) {
        log.info("ArbolProductoController - eliminarCensoArbol", idArchivo);
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = service.eliminarCensoArbol(idArchivo,idUsuario);
            if (response.getSuccess()) {
                log.info("ArbolProductoController - eliminarCensoArbol", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.info(e);
            log.error("ArbolProductoController - eliminarCensoArbol", "Ocurrió un error :" + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Abner Valdez Huaraca [02-10-2024]
     * @modificado: 
     * @descripción: {Registrar Inventario censo desde la sincronizacion}
     * @param: 
     */
	@PostMapping(path = "/registrarSincronizacion")
	@ApiOperation(value = "Registrar Inventario censo desde la sincronizacion", authorizations = { @Authorization(value = "JWT") })
	@ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
			@ApiResponse(code = 404, message = "No encontrado") })
	public ResponseEntity registrarSincronizacion(@RequestBody List<InventarioCensoSincronizarDto> dtos) {
		log.info("registrarSincronizacion - registrarSincronizacion", dtos.toString());
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			resultado = service.registrarSincronizacion(dtos);
			return new org.springframework.http.ResponseEntity(resultado, HttpStatus.OK);
		} catch (Exception e) {
			log.error("ArbolProductoController - registrarSincronizacion","Ocurrió un error :" + e.getMessage());
			resultado.setSuccess(Constantes.STATUS_ERROR);
			resultado.setMessage(Constantes.MESSAGE_ERROR_500);
			return new org.springframework.http.ResponseEntity(resultado, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
}

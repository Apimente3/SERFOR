package pe.gob.serfor.mcsniffs.rest;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.dto.planmanejo.EspacialRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioCensoForestalValidarRequest;
import pe.gob.serfor.mcsniffs.entity.Anexo2CensoEntity;
import pe.gob.serfor.mcsniffs.entity.Anexo3CensoEntity;
import pe.gob.serfor.mcsniffs.entity.CensoForestalDetalleDesktopEntity;
import pe.gob.serfor.mcsniffs.entity.CensoForestalDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.CensoForestalEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.CensoForestal.CensoForestalMobileDto;
import pe.gob.serfor.mcsniffs.entity.ParametroValorEntity;
import pe.gob.serfor.mcsniffs.entity.PlanManejoAppEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.VolumenComercialPromedio.VolumenComercialPromedioDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadesDeAprovechamientoDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Anexo2Dto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Anexo2PGMFDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Anexo3PGMFDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.AprovechamientoRFNMDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.CensoForestalDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ContratoTHDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.DatosTHDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.EspecieNombreDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ListaEspecieDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ResultadosAnexo6;
import pe.gob.serfor.mcsniffs.entity.Parametro.ResultadosArbolesAprovechablesMaderables;
import pe.gob.serfor.mcsniffs.entity.Parametro.ResultadosEspeciesMuestreoDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ResultadosRecursosForestalesMaderablesDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.TablaAnexo3PGMF;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.ArchivoService;
import pe.gob.serfor.mcsniffs.service.CensoForestalDetalleService;
import pe.gob.serfor.mcsniffs.service.InventarioCensoForestalDetalleService;

@RestController
@RequestMapping(Urls.censoForestal.BASE)

public class CensoForestalDetalleController extends AbstractRestController {

    @Autowired
    private CensoForestalDetalleService service;

    @Autowired
    private InventarioCensoForestalDetalleService serviceInventario;

    @Autowired
    private ArchivoService ArServ;

   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(CensoForestalDetalleController.class);


    /**
     * @autor: Roberto Meiggs Sotelo [09-08-2021]
     * @modificado: Roberto Meiggs Sotelo [17-08-2021]
     * @descripción: {Método creado para sincronizar datos a la tabla censo forestal detalle, creado para el app movil}
     * @param: List<CensoForestalDetalleEntity> listCensoForestal, Integer IdUsuarioRegistro
     * @return: ResultClassEntity<String>
     */
    @PostMapping(path = "/sincronizarCensoForestalDetalle")
    @ApiOperation(value = "Sincronizar Censo Forestal Detalle", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> SincronizarCensoForestalDetalle(
            @RequestBody List<CensoForestalDetalleEntity> listCensoForestal,
            @RequestParam(required = true) Integer IdUsuarioRegistro,
            @RequestParam(required = true) Integer IdCensoForestal
            ) {
        log.info("CensoForestalDetalleController - SincronizarCensoForestalDetalle", listCensoForestal, IdUsuarioRegistro, IdCensoForestal );
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = service.RegistrarIndividualCensoForestalDetalle(listCensoForestal, IdUsuarioRegistro, IdCensoForestal);
            if (response.getSuccess()) {
                log.info("CensoForestalDetalleController - SincronizarCensoForestalDetalle", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController - SincronizarCensoForestalDetalle", "Ocurrió un error :" + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/mobile/sincronizarCensoForestalDetalle")
    @ApiOperation(value = "Sincronizar Censo Forestal Detalle Mobile", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> SincronizarCensoForestalDetalleMobile(
            @RequestBody List<CensoForestalDetalleEntity> listCensoForestal,
            @RequestParam(required = true) Integer IdUsuarioRegistro,
            @RequestParam(required = true) Integer IdCensoForestal
    ) {
        log.info("CensoForestalDetalleController - SincronizarCensoForestalDetalle", listCensoForestal, IdUsuarioRegistro, IdCensoForestal );
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = service.RegistrarIndividualCensoForestalDetalleMobile(listCensoForestal, IdUsuarioRegistro, IdCensoForestal);
            if (response.getSuccess()) {
                log.info("CensoForestalDetalleController - SincronizarCensoForestalDetalle", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController - SincronizarCensoForestalDetalle", "Ocurrió un error :" + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Tomas Casas [01-02-2022]
     * @modificado:
     * @descripción: {Método creada para obtener Censo Comercial Aprovechamiento Maderable}
     *
     * @return: ResultClassEntity<ResultadosRecursosForestalesMaderablesDto>
     */
    @PostMapping(path = "/CensoComercialAprovechamientoMaderable")
    @ApiOperation(value = "Obtener Censo Comercial Aprovechamiento Maderable", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<ResultadosRecursosForestalesMaderablesDto>  listaCensoComercialAprovechamientoMaderable(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan
    ) {
        log.info("CensoForestalDetalleController - listaCensoComercialAprovechamientoMaderable", idPlanDeManejo.toString(), tipoPlan.toString());
        try {
            log.info("CensoForestalDetalleController - listaCensoComercialAprovechamientoMaderable","Proceso realizado correctamente");
            return service.ListaCensoComercialAprovechamientoMaderable(idPlanDeManejo,tipoPlan);
        } catch (Exception ex) {
            ResultClassEntity<ResultadosRecursosForestalesMaderablesDto> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaCensoComercialAprovechamientoMaderable"+"Ocurrió un error : " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Tomas Casas [19-01-2022]
     * @modificado:
     * @descripción: {Método creado para actualizar Censo Forestal}
     * @return: ResponseEntity<ResultClassEntity>
     */
    @PostMapping(path = "/actualizarCensoForestalDetalle")
    @ApiOperation(value = "Actualizar Censo Forestal Detalle", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> actualizarCensoForestalDetalle(
            @RequestParam(required = true) Integer idUsuarioRegistro,
            @RequestParam(required = true) Integer idCensoForestalDetalle ,
            @RequestBody CensoForestalDetalleEntity censoForestalDetalleEntity
    ) {
        log.info("CensoForestalDetalleController - SincronizarCensoForestalDetalle", idUsuarioRegistro, idCensoForestalDetalle, censoForestalDetalleEntity );
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = service.ActualizarIndividualCensoForestalDetalle(idUsuarioRegistro, idCensoForestalDetalle,censoForestalDetalleEntity);
            
            if (response.getSuccess()) {
                log.info("CensoForestalDetalleController - SincronizarCensoForestalDetalle", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController - SincronizarCensoForestalDetalle", "Ocurrió un error :" + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/actualizarCensoForestalDetalleDesktop")
    @ApiOperation(value = "Actualizar Censo Forestal Detalle Desktop", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> actualizarCensoForestalDetalleDesktop(
            @RequestBody CensoForestalDetalleDesktopEntity censoForestalDetalleDesktopEntity
    ) {
        log.info("CensoForestalDetalleController - actualizarCensoForestalDetalleDesktop", censoForestalDetalleDesktopEntity );
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = service.ActualizarCensoForestalDetalleDesktop(censoForestalDetalleDesktopEntity);
            if (response.getSuccess()) {
                log.info("CensoForestalDetalleController - actualizarCensoForestalDetalleDesktop", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController - actualizarCensoForestalDetalleDesktop", "Ocurrió un error :" + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Rafael Azaña [03-04-2022]
     * @modificado:
     * @descripción: {Método creado para registrar Censo Forestal Det}
     * @return: ResponseEntity<ResultClassEntity>
     */

    @PostMapping(path = "/registrarCensoForestalDet")
    @ApiOperation(value = "registrarCensoForestalDet", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarCensoForestalDet(
            @RequestBody List<CensoForestalDetalleEntity> list) {
        log.info("CensoForestalDetalleController - registrarCensoForestalDet", list.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = service.registrarCensoForestalDet(list);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("CensoForestalDetalleController - registrarCensoForestalDet", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController -registrarCensoForestalDet", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Tomas Casas [20-01-2022]
     * @modificado:
     * @descripción: {Método creado para registrar Censo Forestal}
     * @return: ResponseEntity<ResultClassEntity>
     */
    @PostMapping(path = "/registrarCensoForestalDetalle")
    @ApiOperation(value = "Registrar Censo Forestal Detalle", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity>  registrarCensoForestalDetalle(
            @RequestParam(required = true) Integer idUsuarioRegistro,
            @RequestParam(required = true) Integer idPlanManejo,
            @RequestBody CensoForestalDetalleEntity censoForestalDetalleEntity
    ) {
        log.info("CensoForestalDetalleController - registrarCensoForestalDetalle", idUsuarioRegistro, idPlanManejo,censoForestalDetalleEntity );
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = service.RegistrarCensoForestalDetalle(idUsuarioRegistro, idPlanManejo,censoForestalDetalleEntity);
            if (response.getSuccess()) {
                log.info("CensoForestalDetalleController - registrarCensoForestalDetalle", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController - registrarCensoForestalDetalle", "Ocurrió un error :" + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Tomas Casas [20-01-2022]
     * @modificado:
     * @descripción: {Método creado para  eliminar Censo Forestal detalle}
     * @return: ResponseEntity<ResultClassEntity>
     */
    @PostMapping(path = "/eliminarCensoForestalDetalle")
    @ApiOperation(value = "Eliminar Censo Forestal Detalle", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> eliminarCensoForestalDetalle(
            @RequestParam(required = true) Integer idUsuarioElimina,
            @RequestParam(required = true) Integer idCensoForestalDetalle,
            @RequestParam(required = false) Integer idPlanManejo
    ) {
       
        ResultClassEntity response = new ResultClassEntity<>();
        try {
            response = service.EliminarCensoForestalDetalle(idUsuarioElimina, idCensoForestalDetalle,idPlanManejo);
            if (response.getSuccess()) {
                log.info("CensoForestalDetalleController - eliminarCensoForestalDetalle", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController - eliminarCensoForestalDetalle", "Ocurrió un error :" + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Roberto Meiggs Sotelo [31-07-2021]
     * @modificado:
     * @descripción: {Método creado para cargar masivamente la tabla censo forestal}
     * @param: MultipartFile file, Integer IdUsuarioRegistro
     * @return: ResultClassEntity<String>
     */
    @PostMapping(path = "/registrarMasivoCensoForestalDetalle")
    @ApiOperation(value = "Cargar masiva de censo forestal", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResultClassEntity<String> RegistrarMasivoCensoForestalDetalle(@RequestParam("file") MultipartFile file,
            @RequestParam("IdUsuarioRegistro") Integer IdUsuarioRegistro,
            @RequestParam("tipoCenso") String tipoCenso) {
              
        try {
            log.info("CensoForestalDetalleController - RegistrarMasivoCensoForestalDetalle","Proceso realizado correctamente");
            return service.RegistrarMasivoCensoForestalDetalle(file, IdUsuarioRegistro,tipoCenso);
        } catch (Exception ex) {
            ResultClassEntity<String> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - RegistrarMasivoCensoForestalDetalle"+"Ocurrió un error : " + ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Roberto Meiggs Sotelo [04-08-2021]
     * @modificado:
     * @descripción: {Método creada para consultar el tipo de bosque}
     *
     * @return: ResultClassEntity<List<ParametroValorEntity>>
     */
    @PostMapping(path = "/listarTipoBosque")
    @ApiOperation(value = "Lista tipo de bosque")
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<ParametroValorEntity>> ListarTipoBosque() {
        log.info("CensoForestalDetalleController - ListarTipoBosque");
        try {
            log.info("CensoForestalDetalleController - ListarTipoBosque","Proceso realizado correctamente");
            return service.ListarTipoBosque();
        } catch (Exception ex) {
            ResultClassEntity<List<ParametroValorEntity>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - ListarTipoBosque"+"Ocurrió un error : " + ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Roberto Meiggs Sotelo [05-08-2021]
     * @modificado:
     * @descripción: {Método creada para listar Especie nombre}
     *
     * @return: ResultClassEntity<EspecieNombreDto>
     */
    @PostMapping(path = "/listarEspecieNombre")
    @ApiOperation(value = "Lista especie nombre")
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<EspecieNombreDto> ListarEspecieNombre() {
        log.info("CensoForestalDetalleController - ListarEspecieNombre");
        try {
            log.info("CensoForestalDetalleController - ListarEspecieNombre","Proceso realizado correctamente");
            return service.ListarEspecie();
        } catch (Exception ex) {
            ResultClassEntity<EspecieNombreDto> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - ListarEspecieNombre"+"Ocurrió un error : " + ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }


    @PostMapping(path = "/obtenerCensoForestal")
    @ApiOperation(value = "Obtener censo forestal", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<CensoForestalDto> CensoForestalObtener(  @RequestParam(required = false) Integer idPlanManejo,
                                                                      @RequestParam(required = false) String  tipoPlan) {
        log.info("CensoForestalDetalleController - CensoForestalObtener");
        try {
            log.info("CensoForestalDetalleController - CensoForestalObtener","Proceso realizado correctamente");
            return service.CensoForestalObtener(idPlanManejo,tipoPlan);
        } catch (Exception ex) {
            ResultClassEntity<CensoForestalDto> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - CensoForestalObtener",
                    "Ocurrió un error en: " + ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }


    /**
     * @autor: Roberto Meiggs Sotelo [18-08-2021]
     * @modificado:
     * @descripción: {Método creada para obtener lista de contratos}
     *
     * @return: ResultClassEntity<List<ContratoTHDto>>
     */
    @PostMapping(path = "/listaTHContratosObtener")
    @ApiOperation(value = "Obtener Listado Contratos Titulos Habilitantes", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<ContratoTHDto>> listaTHContratosObtener(@RequestBody ContratoTHDto data) {

        log.info("CensoForestalDetalleController - listaTHContratosObtener");
        try {
            log.info("CensoForestalDetalleController - listaTHContratosObtener","Proceso realizado correctamente");
            return service.ListaTHContratosObtener(data);
        } catch (Exception ex) {
            ResultClassEntity<List<ContratoTHDto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaTHContratosObtener",
                    "Ocurrió un error en: " + ex.getMessage());
            //
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Tomas Casas  [14-01-2022]
     * @modificado:
     * @descripción: {Método para Obtener Tabla Anexo 3 PGMF Fustales}
     *
     * @return: ResultClassEntity<List<TablaAnexo3PGMF>>
     */
    @PostMapping(path = "/ObtenerTablaAnexo3PGMFFustales")
    @ApiOperation(value = "Obtener Tabla Anexo 3 PGMF Fustales", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<TablaAnexo3PGMF>>  ObtenerTablaAnexo3PGMFFustales(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan
    ) {
        log.info("CensoForestalDetalleController - ObtenerTablaAnexo3PGMFFustales");
        try {
            log.info("CensoForestalDetalleController - ObtenerTablaAnexo3PGMFFustales","Proceso realizado correctamente");
            return service.ObtenerTablaAnexo3PGMFFustales(idPlanDeManejo,tipoPlan);
        } catch (Exception ex) {
            ResultClassEntity<List<TablaAnexo3PGMF>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - ObtenerTablaAnexo3PGMFFustales",
                    "Ocurrió un error en: " + ex.getMessage());
            
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }


    /**
     * @autor: Tomas Casas  [14-01-2022]
     * @modificado:
     * @descripción: {Método para Obtener Tabla Anexo 3 PGMF VolumenPotencial}
     *
     * @return: ResultClassEntity<List<TablaAnexo3PGMF>>
     */
    @PostMapping(path = "/ObtenerTablaAnexo3PGMFVolumenPotencial")
    @ApiOperation(value = "Obtener Tabla Anexo 3 PGMF Volumen Potencial", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<TablaAnexo3PGMF>>  ObtenerTablaAnexo3PGMFVolumenPotencial(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan
    ) {
        log.info("CensoForestalDetalleController - ObtenerTablaAnexo3PGMFVolumenPotencial");
        try {
            log.info("CensoForestalDetalleController - ObtenerTablaAnexo3PGMFVolumenPotencial","Proceso realizado correctamente");
            return service.ObtenerTablaAnexo3PGMFVolumenPotencial(idPlanDeManejo,tipoPlan);
        } catch (Exception ex) {
            ResultClassEntity<List<TablaAnexo3PGMF>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - ObtenerTablaAnexo3PGMFVolumenPotencial",
                    "Ocurrió un error en: " + ex.getMessage());
            
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Tomas Casas  [14-01-2022]
     * @modificado:
     * @descripción: {Método creada para obtener Lista Especies Inventariadas Maderables}
     *
     * @return: ResultClassEntity<List<ListaEspecieDto>>
     */
    @PostMapping(path = "/ListaEspeciesInventariadasMaderablesObtener")
    @ApiOperation(value = "Obtener Lista Especies Inventariadas Maderables", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<ListaEspecieDto>> ListaEspeciesInventariadasMaderablesObtener(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan
    ) {
        log.info("CensoForestalDetalleController - ListaEspeciesInventariadasMaderablesObtener");
        try {
            log.info("CensoForestalDetalleController - ListaEspeciesInventariadasMaderablesObtener","Proceso realizado correctamente");
            return service.ListaEspeciesInventariadasMaderablesObtener(idPlanDeManejo,tipoPlan);
        } catch (Exception ex) {
            ResultClassEntity<List<ListaEspecieDto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - ListaEspeciesInventariadasMaderablesObtener",
                    "Ocurrió un error en: " + ex.getMessage());
            
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }



    /**
     * @autor: Roberto Meiggs Sotelo [18-08-2021]
     * @modificado:
     * @descripción: {Método creada para obtener plan de manejo por contrato}
     *
     * @return: ResultClassEntity<List<PlanManejoDto>>
     */
    @PostMapping(path = "/listaPlanManejoPorContratoObtener")
    @ApiOperation(value = "Obtener Listado Plan Manejo por Contrato", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<PlanManejoAppEntity>> ListaPlanManejoPorContratoObtener(@RequestParam("idContrato") Integer idContrato,@RequestParam("tipoPlanManejo") String  tipoPlanManejo,@RequestParam("tipoCensoForestal")  String tipoCensoForestal) {
        log.info("CensoForestalDetalleController - ListaPlanManejoPorContratoObtener");
        try {
            log.info("CensoForestalDetalleController - ListaPlanManejoPorContratoObtener","Proceso realizado correctamente");
            return service.ListaPlanManejoPorContratoObtener(idContrato,tipoPlanManejo, tipoCensoForestal);
        } catch (Exception ex) {
            ResultClassEntity<List<PlanManejoAppEntity>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - ListaPlanManejoPorContratoObtener",
                    "Ocurrió un error en: " + ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    @PostMapping(path = "/listaDatosTH")
    @ApiOperation(value = "Obtener Lista datos TH", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<DatosTHDto> ListaDatosTHObtener(@RequestParam("idPlanDeManejo") Integer idPlanDeManejo) {
        log.info("CensoForestalDetalleController - ListaDatosTHObtener");
        try {
            log.info("CensoForestalDetalleController - ListaDatosTHObtener","Proceso realizado correctamente");
            return service.ListaDatosTHObtener(idPlanDeManejo);
        } catch (Exception ex) {
            ResultClassEntity<DatosTHDto> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - ListaDatosTHObtener",
                    "Ocurrió un error en: " + ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    @GetMapping(path = "/listaPoligonosCensoMobile")
    @ApiOperation(value = "Obtener Lista poligonos de censo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<CensoForestalMobileDto> listaPoligonosCensoMobile(@RequestParam("idPlanDeManejo") Integer idPlanDeManejo) {
        log.info("CensoForestalDetalleController - ListaDatosTHObtener");
        try {
            log.info("CensoForestalDetalleController - ListaDatosTHObtener","Proceso realizado correctamente");
            return service.listaPoligonosCensoMobile(idPlanDeManejo);
        } catch (Exception ex) {
            ResultClassEntity<CensoForestalMobileDto> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - ListaDatosTHObtener",
                    "Ocurrió un error en: " + ex.getMessage());

            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Tomas Casas [23-12-2021]
     * @modificado:
     * @descripción: {Método creada para obtener CensoComercial :Lista de especies ,ResultadosRecursosForestalesMaderables, AprovechamientoRecursosForestalesNoMaderables
     ,VolumenCorta mediante idPlanManejo y tipo de plan}
     *
     * @return: ResultClassEntity<ActividadesDeAprovechamientoDto>
     */
    @PostMapping(path = "/actividadesDeAprovechamiento")
    @ApiOperation(value = "Obtener Censo Comercial y Volumen de Corta", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<ActividadesDeAprovechamientoDto> listaDatosActividadesAprovechamiento(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
             @RequestParam("tipoPlan") String  tipoPlan,
            @RequestParam(required = false,name = "flag") String flag
    ) {
        log.info("CensoForestalDetalleController - listaDatosActividadesAprovechamiento");
        try {
            log.info("CensoForestalDetalleController - listaDatosActividadesAprovechamiento","Proceso realizado correctamente");
            return service.ListaDatosActividadesAprovechamiento(idPlanDeManejo,tipoPlan,flag);
        } catch (Exception ex) {
            ResultClassEntity<ActividadesDeAprovechamientoDto> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaDatosActividadesAprovechamiento",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }



    @GetMapping(path = "/actividadesDeAprovechamientoPago")
    @ApiOperation(value = "Obtener Censo Comercial y Volumen de Corta", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResponseEntity listaDatosActividadesAprovechamiento(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
             @RequestParam("tipoPlan") String  tipoPlan,
             @RequestParam("pageSize") Long  pageSize,
             @RequestParam("offset") Long  offset) {
   
             pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
             ResultClassEntity response;
             try{
                 response = service.listaEspeciePago(idPlanDeManejo, tipoPlan, pageSize, offset);
                 if (!response.getSuccess()) {
                     return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
                    } else {
                     log.info("CensoForestalDetalleController - listaDatosActividadesAprovechamiento","Proceso realizado correctamente");
                     return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
                 }
             }catch (Exception e){
                 log.error("CensoForestalDetalleController - listarMesaPartesDetalle"+"Ocurrió un error :"+ e.getMessage());
                 result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
                 return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
             }
    }

    /**
     * @autor: Tomas Casas [28-01-2022]
     * @modificado:
     * @descripción: {Método creada para obtener Resultados Arboles Aprovechables Maderables}
     * @return: ResultClassEntity<ResultadosArbolesAprovechablesMaderables>
     */
    @PostMapping(path = "/PotencialProduccionForestal/ArbolesAprovechablesMaderables")
    @ApiOperation(value = "Obtener Resultados Arboles Aprovechables Maderables", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<ResultadosArbolesAprovechablesMaderables>  listaArbolesAprovechablesMaderables(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan
    ) {
        log.info("CensoForestalDetalleController - listaArbolesAprovechablesMaderables");
        try {
            log.info("CensoForestalDetalleController - listaArbolesAprovechablesMaderables","Proceso realizado correctamente");
            return service.ListaResultadosArbolesAprovechablesMaderables(idPlanDeManejo,tipoPlan);
        } catch (Exception ex) {
            ResultClassEntity<ResultadosArbolesAprovechablesMaderables> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaArbolesAprovechablesMaderables",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Tomas Casas [02-02-2022]
     * @modificado:
     * @descripción: {Método creada para obtener Resultados Aprovechable Forestal No Maderable}
     * @return: ResultClassEntity<ResultadosArbolesAprovechablesMaderables>
     */
    @PostMapping(path = "/PotencialProduccionForestal/AprovechableForestalNoMaderable")
    @ApiOperation(value = "Obtener Resultados Aprovechable Forestal No Maderable", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<ResultadosArbolesAprovechablesMaderables>  listaAprovechableForestalNoMaderable(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan
    ) {
        log.info("CensoForestalDetalleController - ListarEspecieNombre");
        try {
            log.info("CensoForestalDetalleController - listaAprovechableForestalNoMaderable","Proceso realizado correctamente");
            return service.ListaResultadosAprovechableForestalNoMaderable(idPlanDeManejo,tipoPlan);
        } catch (Exception ex) {
            ResultClassEntity<ResultadosArbolesAprovechablesMaderables> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaAprovechableForestalNoMaderable",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Tomas Casas [02-02-2022]
     * @modificado:
     * @descripción: {Método creada para obtener Resultados Censo Comercial Aprovechamiento No Maderable}
     * @return: ResultClassEntity<ResultadosRecursosForestalesMaderablesDto>
     */
    @PostMapping(path = "/CensoComercial/AprovechamientoNoMaderable")
    @ApiOperation(value = "Obtener Resultados Aprovechable Forestal No Maderable", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<ResultadosRecursosForestalesMaderablesDto>  listaCensoComercialAprovechamientoNoMaderable(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan
    ) {
     
        try {
            log.info("CensoForestalDetalleController - listaCensoComercialAprovechamientoNoMaderable","Proceso realizado correctamente");
            return service.ListaResultadosCensoComercialAprovechamientoNoMaderable(idPlanDeManejo,tipoPlan);
        } catch (Exception ex) {
            ResultClassEntity<ResultadosRecursosForestalesMaderablesDto> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaCensoComercialAprovechamientoNoMaderable",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Tomas Casas [31-01-2022]
     * @modificado:
     * @descripción: {Método creada para obtener datos de Arboles Aprovechables Fustales}
     * @return: ResultClassEntity<ResultadosArbolesAprovechablesMaderables>
     */
    @PostMapping(path = "/PotencialProduccionForestal/ArbolesAprovechablesMaderablesFustales")
    @ApiOperation(value = "Obtener Resultados Arboles Aprovechables Maderables Fustales", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<ResultadosArbolesAprovechablesMaderables>  listaArbolesAprovechablesFustales(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan
    ) {
        log.info("CensoForestalDetalleController - listaArbolesAprovechablesFustales");
        try {
            log.info("CensoForestalDetalleController - listaArbolesAprovechablesFustales","Proceso realizado correctamente");
            return service.ListaResultadosArbolesAprovechablesFustales(idPlanDeManejo,tipoPlan);
        } catch (Exception ex) {
            ResultClassEntity<ResultadosArbolesAprovechablesMaderables> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaArbolesAprovechablesFustales",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Tomas Casas [28-12-2021]
     * @modificado:
     * @descripción: {Método creada para obtener los datos de POConcesiones del Anexos2}
     * @return: ResultClassEntity<List<Anexo2Dto>>
     */
    @PostMapping(path = "/POConcesiones/Anexos/Anexo2")
    @ApiOperation(value = "Obtener Anexo 2 del PO", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<Anexo2Dto>> listaDatosPOConcesionesAnexo2(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan,
               @RequestParam(required = false) Integer tipoProceso
    ) {
        log.info("CensoForestalDetalleController - listaDatosPOConcesionesAnexo2");
        try {
            log.info("CensoForestalDetalleController - listaDatosPOConcesionesAnexo2","Proceso realizado correctamente");
            return service.listaDatosPOConcesionesAnexo2(idPlanDeManejo,tipoPlan,tipoProceso);
        } catch (Exception ex) {
            ResultClassEntity<List<Anexo2Dto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaDatosPOConcesionesAnexo2",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    @PostMapping(path = "/POConcesiones/Anexos/Anexo2Dema")
    @ApiOperation(value = "Obtener Anexo 2 del PO", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<Anexo2Dto>> listaDatosPOConcesionesAnexo2Dema(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan,
               @RequestParam(required = false) Integer tipoProceso
    ) {
        log.info("CensoForestalDetalleController - listaDatosPOConcesionesAnexo2Dema");
        try {
            log.info("CensoForestalDetalleController - listaDatosPOConcesionesAnexo2Dema","Proceso realizado correctamente");
            return service.listaDatosPOConcesionesAnexo2Dema(idPlanDeManejo,tipoPlan,tipoProceso);
        } catch (Exception ex) {
            ResultClassEntity<List<Anexo2Dto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaDatosPOConcesionesAnexo2Dema",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }    

    /**
     * @autor: Tomas Casas [26-01-2022]
     * @modificado:
     * @descripción: {Método creada para listar Anexo 7 No Maderable}
     * @return: ResultClassEntity<List<Anexo2Dto>>
     */
    @PostMapping(path = "/ListaAnexo7NoMaderable")
    @ApiOperation(value = "Obtener Anexo  7 No Maderable", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<Anexo2Dto>> listaAnexo7NoMaderable(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan
    ) {
        log.info("CensoForestalDetalleController - listaAnexo7NoMaderable");
        try {
            log.info("CensoForestalDetalleController - listaAnexo7NoMaderable","Proceso realizado correctamente");
            return service.ListaAnexo7NoMaderable(idPlanDeManejo,tipoPlan);
        } catch (Exception ex) {
            ResultClassEntity<List<Anexo2Dto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaAnexo7NoMaderable",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }


    /**
     * @autor: Tomas Casas [15-02-2022]
     * @modificado:
     * @descripción: {Método creada para Buscar datos de  Anexo 7 No Maderable}
     * @return: ResultClassEntity<List<Anexo2Dto>>
     */
    @PostMapping(path = "/BuscarAnexo7NoMaderable")
    @ApiOperation(value = "Obtener Busqueda datos Anexo  7 No Maderable", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<Anexo2Dto>> buscarAnexo7NoMaderable(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan,
            @RequestBody Anexo2Dto data
    ) {
        log.info("CensoForestalDetalleController - buscarAnexo7NoMaderable");
        try {
            log.info("CensoForestalDetalleController - buscarAnexo7NoMaderable","Proceso realizado correctamente");
            return service.BuscarAnexo7NoMaderable(idPlanDeManejo,tipoPlan,data);
        } catch (Exception ex) {
            ResultClassEntity<List<Anexo2Dto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - buscarAnexo7NoMaderable",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor:  Tomas Casas [10-01-2022]
     * @modificado:
     * @descripción: { Registrar Recursos Forestales Maderable Excel }
     * @return: ResultClassEntity<ResultadosRecursosForestalesMaderablesDto>
     */
    @PostMapping(path = "/registrarRecursosForestalesMaderableExcel")
    @ApiOperation(value = "Registrar Recursos Forestales Maderable Excel", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<ResultadosRecursosForestalesMaderablesDto> registrarRecursosForestalesMaderableExcel(@RequestParam("file") MultipartFile file,
                                                                                                @RequestParam(required = false) Integer idPlanDeManejo,
                                                                                                @RequestParam(required = false) String tipoPlan


    ) throws IOException {
        log.info("CensoForestalDetalleController - registrarRecursosForestalesMaderableExcel");
        try {
            log.info("CensoForestalDetalleController - registrarRecursosForestalesMaderableExcel","Proceso realizado correctamente");
            return service.registrarRecursosForestalesMaderableExcel(file,idPlanDeManejo,tipoPlan);
        } catch (Exception ex) {
            ResultClassEntity<ResultadosRecursosForestalesMaderablesDto> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - registrarRecursosForestalesMaderableExcel ",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos registrados  para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }


    /**
     * @autor:  Tomas Casas [07-01-2022]
     * @modificado:
     * @descripción: { Registra  de resultados de inventario de especies maderables por muestreo  Excel }
     * @return: ResultClassEntity<List<ResultadosEspeciesMuestreoDto>>
     */
    @PostMapping(path = "/registrarListaEspeciesMuestreoExcel")
    @ApiOperation(value = "Registrar Lista Especies Muestreo Excel", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<ResultadosEspeciesMuestreoDto>> registrarEspecieMuestreoExcel(@RequestParam("file") MultipartFile file,
                                                                                                @RequestParam(required = false) Integer idPlanDeManejo,
                                                                                                @RequestParam(required = false) String tipoPlan


    ) throws IOException {
        log.info("CensoForestalDetalleController - registrarEspecieMuestreoExcel");
        try {
            log.info("CensoForestalDetalleController - registrarEspecieMuestreoExcel","Proceso realizado correctamente");
            return service.registrarEspecieMuestreoExcel(file,idPlanDeManejo,tipoPlan);
        } catch (Exception ex) {
            ResultClassEntity<List<ResultadosEspeciesMuestreoDto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - registrarEspecieMuestreoExcel ",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos registrados  para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor:  Tomas Casas [07-01-2022]
     * @modificado:
     * @descripción: { Registra  de resultados de inventario de especies maderables por frutales  Excel }
     * @return: ResultClassEntity<List<ResultadosEspeciesMuestreoDto>>
     */
    @PostMapping(path = "/registrarListaEspeciesFrutalesExcel")
    @ApiOperation(value = "Registrar Lista Especies Frutales Excel", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<ResultadosEspeciesMuestreoDto>> registrarEspecieFrutalesExcel(@RequestParam("file") MultipartFile file,
                                                                                                @RequestParam(required = false) Integer idPlanDeManejo,
                                                                                                @RequestParam(required = false) String tipoPlan


    ) throws IOException {
        log.info("CensoForestalDetalleController - registrarEspecieFrutalesExcel");
        try {
            log.info("CensoForestalDetalleController - registrarEspecieFrutalesExcel","Proceso realizado correctamente");
            return service.registrarEspecieFrutalesExcel(file,idPlanDeManejo,tipoPlan);
        } catch (Exception ex) {
            ResultClassEntity<List<ResultadosEspeciesMuestreoDto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - registrarEspecieFrutalesExcel ",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos registrados  para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }


    /**
     * @autor: Tomas Casas [04-01-2022]
     * @modificado:
     * @descripción: {Método creada para  adjuntar excel de Formato de PGMF formulado  del Anexos2}
     * @return: ResponseEntity<ResultClassEntity>
     */
    @PostMapping ("/FormatoPGMFFormuladoAnexo2Excel")
    @ApiOperation(value = "Registrar Formato PGMFA Anexo 2 Adjuntar Excel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity> registrarFormatoPGMFAAnexo2Excel(@RequestParam("file") MultipartFile file,
                                                                                                        @RequestParam(required = false) Integer idPlanDeManejo,
                                                                                                        @RequestParam(required = false) String tipoPlan


    ) throws IOException {

        ResultClassEntity obj = new ResultClassEntity();
        log.info("CensoForestalDetalleController - registrarFormatoPGMFAAnexo2Excel");
        try {
            log.info("CensoForestalDetalleController - registrarFormatoPGMFAAnexo2Excel","Proceso realizado correctamente");
            obj =service.registrarFormatoPGMFAAnexo2Excel(file, idPlanDeManejo, tipoPlan);
            return new org.springframework.http.ResponseEntity<>(obj, HttpStatus.OK);
        } catch (Exception e) {
            obj.setSuccess(false);
            obj.setMessage("Se produjo un error al cargar archivo Anexo 2");
            obj.setMessageExeption(e.getMessage());
            log.error("CensoForestalDetalleController - registrarFormatoPGMFAAnexo2Excel" + e.getMessage());
            return new org.springframework.http.ResponseEntity<>(obj, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * @autor: Tomas Casas [22-02-2022]
     * @modificado:
     * @descripción: {Método creada para  carga Tipo Plan Masivo Excel Anexo 4}
     * @return: ResultClassEntity<List<CensoForestalDetalleEntity>>
     */
    @PostMapping ("/cargaTipoPlanMasivoExcel")
    @ApiOperation(value = "Carga Tipo Plan Masivo Excel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResultClassEntity<List<CensoForestalDetalleEntity>> cargaTipoPlanMasivoExcel(@RequestParam("file") MultipartFile file
    ) throws IOException {
        log.info("CensoForestalDetalleController - cargaTipoPlanMasivoExcel");
        try {
            log.info("CensoForestalDetalleController - cargaTipoPlanMasivoExcel","Proceso realizado correctamente");
            return service.cargaTipoPlanMasivoExcel(file);
        } catch (Exception e) {
            ResultClassEntity<List<CensoForestalDetalleEntity>>  result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - cargaTipoPlanMasivoExcel",
                    "Ocurrió un error en: " + e.getMessage());
            result.setMessage("No existen datos sincronizados ");
            result.setInnerException(e.getMessage());
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Maycol Yauri [24-03-2023]
     * @modificado:
     * @descripción: {Método creada para Carga Inventario Excel Anexo 1}
     * @return: ResultClassEntity<List<CensoForestalDetalleEntity>>
     */
    @PostMapping ("/cargaInventarioExcel")
    @ApiOperation(value = "Carga Tipo Plan Masivo Excel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResultEntity cargaInventarioExcel(@RequestParam("file") MultipartFile file, @RequestParam("idPlanManejo") Integer idPlanManejo,@RequestParam("idUsuario") Integer idUsuario
    ) throws IOException {
        log.info("CensoForestalDetalleController - cargaTipoPlanMasivoExcel");
        try {
            log.info("CensoForestalDetalleController - cargaTipoPlanMasivoExcel","Proceso realizado correctamente");
            return serviceInventario.GuardarInventarioCensoForestalDetalle(file, idPlanManejo, idUsuario, null, null);
        } catch (Exception e) {
            ResultEntity result = new ResultEntity<>();
            log.error("CensoForestalDetalleController - cargaTipoPlanMasivoExcel",
                    "Ocurrió un error en: " + e.getMessage());
            result.setMessage("No existen datos sincronizados ");
            result.setInnerException(e.getMessage());
            result.setIsSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Ramiro Luque [09-10-2023]
     * @modificado:
     * @descripción: {Método creada para Carga Inventario Excel Anexo 1 con validaciones}
     * @return: ResultClassEntity<List<CensoForestalDetalleEntity>>
     */
    //SE COMENTA POR DESUSO
    // @PostMapping ("/cargaInventarioExcelValidacion")
    // @ApiOperation(value = "Carga Tipo Plan Masivo Excel", authorizations = @Authorization(value = "JWT"))
    // @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    // public ResultEntity cargaInventarioExcelValidacion(@RequestPart(value = "file") MultipartFile file, @RequestPart(value = "validacionesDTO") String validacionesDTO, @RequestParam("idPlanManejo") Integer idPlanManejo, @RequestParam("idUsuario") Integer idUsuario,
    //                                                    @RequestParam("tipoPlan") String tipoPlan

    // ) throws IOException {
    //     log.info("CensoForestalDetalleController - cargaTipoPlanMasivoExcel");
    //     InventarioCensoForestalValidarRequest validaciones = new ObjectMapper().readValue(validacionesDTO, InventarioCensoForestalValidarRequest.class);

    //     try {
    //         log.info("CensoForestalDetalleController - cargaTipoPlanMasivoExcelValidacion","Proceso realizado correctamente");
    //         return serviceInventario.GuardarInventarioCensoForestalDetalle(file, idPlanManejo, idUsuario, validaciones, tipoPlan);
    //     } catch (Exception e) {
    //         ResultEntity result = new ResultEntity<>();
    //         log.error("CensoForestalDetalleController - cargaInventarioExcelValidacion",
    //                 "Ocurrió un error en: " + e.getMessage());
    //         result.setMessage("No existen datos sincronizados ");
    //         result.setInnerException(e.getMessage());
    //         result.setIsSuccess(false);
    //         result.setData(null);
    //         return result;
    //     }
    // }
    /**
     * @autor: Abner Valdez H. [01-12-2023]
     * @modificado:
     * @descripción: {Método creada para Carga Inventario Excel  con validaciones}
     * @return: ResultClassEntity<List<CensoForestalDetalleEntity>>
     */
    @PostMapping ("/cargaInventarioExcelValidacion2")
    @ApiOperation(value = "Carga Tipo Plan Masivo Excel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResultEntity cargaInventarioExcelValidacion2(@RequestPart(value = "file") MultipartFile file, @RequestPart(value = "validacionesDTO") String validacionesDTO, @RequestParam("idPlanManejo") Integer idPlanManejo, @RequestParam("idUsuario") Integer idUsuario, @RequestParam("tipoPlan") String tipoPlan) throws IOException {
        log.info("CensoForestalDetalleController - cargaTipoPlanMasivoExcel");
        InventarioCensoForestalValidarRequest validaciones = new ObjectMapper().readValue(validacionesDTO, InventarioCensoForestalValidarRequest.class);

        try {
            log.info("CensoForestalDetalleController - cargaTipoPlanMasivoExcelValidacion","Proceso realizado correctamente");
            return serviceInventario.guardarInventarioCensoForestalDetalleNuevo(file, idPlanManejo, idUsuario, validaciones,tipoPlan);
        } catch (Exception e) {
            ResultEntity result = new ResultEntity<>();
            log.error("CensoForestalDetalleController - cargaInventarioExcelValidacion2",
                    "Ocurrió un error en: " + e.getMessage());
            result.setMessage("No existen datos sincronizados ");
            result.setInnerException(e.getMessage());
            result.setIsSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Abner Valdez H. [08-02-2024]
     * @modificado:
     * @descripción: {Método creada para Carga Inventario Excel para Comunidades Nativas  con validaciones}
     * @return: ResultClassEntity<List<CensoForestalDetalleEntity>>
     */
    @PostMapping ("/cargaInventarioExcelValidacionCNCC")
    @ApiOperation(value = "Carga Tipo Plan Masivo Excel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResultEntity cargaInventarioExcelValidacionCNCC(@RequestPart(value = "file") MultipartFile file, @RequestPart(value = "validacionesDTO") String validacionesDTO, @RequestParam("idPlanManejo") Integer idPlanManejo,@RequestParam("tipoPlan") String tipoPlan, @RequestParam("idUsuario") Integer idUsuario
    ) throws IOException {
        log.info("CensoForestalDetalleController - cargaInventarioExcelValidacionCNCC");
        InventarioCensoForestalValidarRequest validaciones = new ObjectMapper().readValue(validacionesDTO, InventarioCensoForestalValidarRequest.class);

        try {
            log.info("CensoForestalDetalleController - cargaInventarioExcelValidacionCNCC","Proceso realizado correctamente");
            return serviceInventario.guardarInventarioCensoForestalDetalleCNCC(file, idPlanManejo, idUsuario, tipoPlan,validaciones);
        } catch (Exception e) {
            ResultEntity result = new ResultEntity<>();
            log.error("CensoForestalDetalleController - cargaInventarioExcelValidacionCNCC",
                    "Ocurrió un error en: " + e.getMessage());
            result.setMessage("No existen datos sincronizados ");
            result.setInnerException(e.getMessage());
            result.setIsSuccess(false);
            result.setData(null);
            return result;
        }
    }

 
    @PostMapping ("/cargaInventarioExcelPmfi")
    @ApiOperation(value = "Carga Tipo Plan Masivo Excel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResultEntity cargaInventarioExcelPmfi(@RequestParam("file") MultipartFile file, @RequestParam("idPlanManejo") Integer idPlanManejo,@RequestParam("idUsuario") Integer idUsuario
    ) throws IOException {
        log.info("CensoForestalDetalleController - cargaInventarioExcelPmfi");
        try {
            log.info("CensoForestalDetalleController - cargaInventarioExcelPmfi","Proceso realizado correctamente");
            return serviceInventario.GuardarInventarioPmfiCensoForestalDetalle(file, idPlanManejo, idUsuario, null);
        } catch (Exception e) {
            ResultEntity result = new ResultEntity<>();
            log.error("CensoForestalDetalleController - cargaInventarioExcelPmfi",
                    "Ocurrió un error en: " + e.getMessage());
            result.setMessage("No existen datos sincronizados ");
            result.setInnerException(e.getMessage());
            result.setIsSuccess(false);
            result.setData(null);
            return result;
        }
    }

    
    @PostMapping ("/cargaInventarioExcelPmfiNm")
    @ApiOperation(value = "Carga Tipo Plan Masivo Excel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResultEntity cargaInventarioExcelPmfiNm(@RequestParam("file") MultipartFile file, @RequestParam("idPlanManejo") Integer idPlanManejo,@RequestParam("idUsuario") Integer idUsuario
    ) throws IOException {
        log.info("CensoForestalDetalleController - cargaInventarioExcelPmfiNm");
        try {
            log.info("CensoForestalDetalleController - cargaInventarioExcelPmfiNm","Proceso realizado correctamente");
            return serviceInventario.GuardarInventarioPmfiCensoForestalDetalleNm(file, idPlanManejo, idUsuario);
        } catch (Exception e) {
            ResultEntity result = new ResultEntity<>();
            log.error("CensoForestalDetalleController - cargaInventarioExcelPmfiNm",
                    "Ocurrió un error en: " + e.getMessage());
            result.setMessage("No existen datos sincronizados ");
            result.setInnerException(e.getMessage());
            result.setIsSuccess(false);
            result.setData(null);
            return result;
        }
    }

     @PostMapping ("/cargaCensoExcelPmfiNm")
     @ApiOperation(value = "Carga Tipo Plan Masivo Excel", authorizations = @Authorization(value = "JWT"))
     @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
     public ResultEntity cargaCensoExcelPmfiNm(
        @RequestParam("file") MultipartFile file, @RequestParam("idPlanManejo") Integer idPlanManejo,
        @RequestParam("idUsuario") Integer idUsuario, @RequestParam("tipoPlan") String tipoPlan
     ) throws IOException {
         log.info("CensoForestalDetalleController - cargaCensoExcelPmfiNm");
         try {
             log.info("CensoForestalDetalleController - cargaCensoExcelPmfiNm","Proceso realizado correctamente");
             return serviceInventario.GuardarCensoPmfiCensoForestalDetalleNm(file, idPlanManejo, idUsuario, tipoPlan);
         } catch (Exception e) {
             ResultEntity result = new ResultEntity<>();
             log.error("CensoForestalDetalleController - cargaCensoExcelPmfiNm",
                     "Ocurrió un error en: " + e.getMessage());
             result.setMessage("No existen datos sincronizados ");
             result.setInnerException(e.getMessage());
             result.setIsSuccess(false);
             result.setData(null);
             return result;
         }
     }


     @GetMapping(path = "/listarInventario/{idPlanManejo}/{tipo}")
     @ApiOperation(value = "listarInventario", authorizations = @Authorization(value = "JWT"))
     @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
             @ApiResponse(code = 404, message = "No encontrado")})
     public ResponseEntity<ResultEntity> listarInventario(@PathVariable(name = "idPlanManejo") Integer idPlanManejo,@PathVariable(name = "tipo") String tipo) {
         log.info("InventarioCensoForestalController - listarInventario", idPlanManejo);
         ResultEntity response = new ResultEntity<>();
         try {
             response = serviceInventario.listarInventario(idPlanManejo,tipo);
             if (response.getIsSuccess()) {
                 log.info("InventarioCensoForestalController - listarInventario", "Proceso realizado correctamente");
                 return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
             } else {
                 return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
             }
         } catch (Exception e) {
             log.info(e);
             log.error("InventarioCensoForestalController - consultarInventarioCensoforestalActivo", "Ocurrió un error :" + e.getMessage());
             response.setIsSuccess(Constantes.STATUS_ERROR);
             response.setMessage(Constantes.MESSAGE_ERROR_500);
             return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
         }
     }

    


    @PostMapping ("/cargaInventarioExcelPO")
    @ApiOperation(value = "Carga Tipo Plan Masivo Excel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResultEntity cargaInventarioExcelPO(@RequestParam("file") MultipartFile file, @RequestParam("item") String item) throws IOException {
    	EspacialRequest dto = EspacialRequest.<EspacialRequest>fromString(item);
        log.info("CensoForestalDetalleController - cargaTipoPlanMasivoExcel");
        try {
            log.info("CensoForestalDetalleController - cargaTipoPlanMasivoExcel","Proceso realizado correctamente");
            return serviceInventario.GuardarInventarioCensoForestalDetallePO(file, dto);
        } catch (Exception e) {
            ResultEntity result = new ResultEntity<>();
            log.error("CensoForestalDetalleController - cargaTipoPlanMasivoExcel",
                    "Ocurrió un error en: " + e.getMessage());
            result.setMessage("No existen datos sincronizados ");
            result.setInnerException(e.getMessage());
            result.setIsSuccess(false);
            result.setData(null);
            return result;
        }
    }

    @PostMapping ("/cargaInventarioExcelPMFI")
    @ApiOperation(value = "Carga Tipo Plan Masivo Excel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResultEntity cargaInventarioExcelPMFI(@RequestParam("file") MultipartFile file, @RequestParam("idPlanManejo") Integer idPlanManejo,@RequestParam("idUsuario") Integer idUsuario
    ) throws IOException {
        log.info("CensoForestalDetalleController - cargaInventarioExcelPMFI");
        try {
            log.info("CensoForestalDetalleController - cargaInventarioExcelPMFI","Proceso realizado correctamente");
            return serviceInventario.guardarInventarioCensoForestalDetallePMFI(file, idPlanManejo, idUsuario);
        } catch (Exception e) {
            ResultEntity result = new ResultEntity<>();
            log.error("CensoForestalDetalleController - cargaInventarioExcelPMFI",
                    "Ocurrió un error en: " + e.getMessage());
            result.setMessage("No existen datos sincronizados ");
            result.setInnerException(e.getMessage());
            result.setIsSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Wilfredo Elias [30-03-2022]
     * @modificado:
     * @descripción: {Método creada para  carga Tipo Plan Masivo Excel Anexo 4}
     * @return: ResultClassEntity<List<CensoForestalDetalleEntity>>
     */
    @PostMapping ("/cargaMasivaTipoPlanExcel")
    @ApiOperation(value = "Carga Masiva Tipo Plan Excel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResultClassEntity<List<CensoForestalDetalleEntity>> cargaMasivaTipoPlanExcel(@RequestParam("file") MultipartFile file, @RequestParam("idPlanManejo") Integer idPlanManejo,@RequestParam("idUsuario") Integer idUsuario
    ) throws IOException {
        log.info("CensoForestalDetalleController - cargaMasivaTipoPlanExcel");
        try {
            log.info("CensoForestalDetalleController - cargaMasivaTipoPlanExcel","Proceso realizado correctamente");
            return service.cargaMasivaTipoPlanExcel(file,idPlanManejo,idUsuario);
        } catch (Exception e) {
            ResultClassEntity<List<CensoForestalDetalleEntity>>  result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - cargaMasivaTipoPlanExcel",
                    "Ocurrió un error en: " + e.getMessage());
            result.setMessage("No existen datos sincronizados ");
            result.setInnerException(e.getMessage());
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }


    /**
     * @autor: Tomas Casas [29-12-2021]
     * @modificado:
     * @descripción: {Método creada para obtener los datos Formato de PGMF formulado  del Anexos2}
     * @return: ResultClassEntity<List<Anexo2PGMFDto>>
     */
    @PostMapping(path = "/FormatoPGMFformulado/Anexos/Anexo2")
    @ApiOperation(value = "Obtener Formato PGMF Anexos 2", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<Anexo2PGMFDto>> listaFormatoPGMFAnexo2(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan,
            @RequestParam("idTipoBosque") String  idTipoBosque
    ) {
        log.info("CensoForestalDetalleController - listaFormatoPGMFAnexo2");
        try {
            log.info("CensoForestalDetalleController - listaFormatoPGMFAnexo2","Proceso realizado correctamente");
            return service.ListaFormatoPGMFAnexo2(idPlanDeManejo,tipoPlan,idTipoBosque);
        } catch (Exception ex) {
            ResultClassEntity<List<Anexo2PGMFDto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaFormatoPGMFAnexo2",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan+" Id Bosque "+idTipoBosque);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Tomas Casas [22-02-2022]
     * @modificado:
     * @descripción: {Método creada para obtener los datos Formato de PGMF formulado  del Anexos3 PMFIC}
     * @return: ResultClassEntity<List<Anexo2PGMFDto>>
     */
    @PostMapping(path = "/PMFIC/Anexos/Anexo3")
    @ApiOperation(value = "Obtener Anexo 3 PMFIC", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<List<Anexo2PGMFDto>>> listaTablasPMFICAnexo3(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan,
            @RequestParam(required = false) String codigoRecurso
    ) {
        log.info("CensoForestalDetalleController - listaTablasPMFICAnexo3");
        try {
            log.info("CensoForestalDetalleController - listaTablasPMFICAnexo3","Proceso realizado correctamente");
            return service.ListaTablasPMFICAnexo3(idPlanDeManejo,tipoPlan,codigoRecurso);
        } catch (Exception ex) {
            ResultClassEntity<List<List<Anexo2PGMFDto>>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaTablasPMFICAnexo3",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Tomas Casas [22-02-2022]
     * @modificado:
     * @descripción: {Método creada para obtener los datos Formato de PGMF formulado  del Anexos 4 PMFIC}
     * @return: ResultClassEntity<List<Anexo2PGMFDto>>
     */
    @PostMapping(path = "/PMFIC/Anexos/Anexo4")
    @ApiOperation(value = "Obtener Anexo 4 PMFIC", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<List<Anexo3PGMFDto>>> listaTablasPMFICAnexo4(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan
    ) {
        log.info("CensoForestalDetalleController - listaTablasPMFICAnexo4");
        try {
            log.info("CensoForestalDetalleController - listaTablasPMFICAnexo4","Proceso realizado correctamente");
            return service.ListaTablasPMFICAnexo4(idPlanDeManejo,tipoPlan);
        } catch (Exception ex) {
            ResultClassEntity<List<List<Anexo3PGMFDto>>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaTablasPMFICAnexo4",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    @PostMapping(path = "/pgmfInventarioExploracionVolumenPotencial")
    @ApiOperation(value = "pgmfInventarioExploracionVolumenPotencial", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<Anexo2PGMFDto>> pgmfInventarioExploracionVolumenPotencial(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan,
            @RequestParam("idTipoBosque") String  idTipoBosque,
            @RequestParam("bloqueQuinquenal") String bloqueQuinquenal
    ) {
        log.info("CensoForestalDetalleController - pgmfInventarioExploracionVolumenPotencial");
        try {
            log.info("CensoForestalDetalleController - pgmfInventarioExploracionVolumenPotencial","Proceso realizado correctamente");
            return service.PGMFInventarioExploracionVolumenP(idPlanDeManejo,tipoPlan,idTipoBosque,bloqueQuinquenal);
        } catch (Exception ex) {
            ResultClassEntity<List<Anexo2PGMFDto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - pgmfInventarioExploracionVolumenPotencial",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan+" Id Bosque "+idTipoBosque);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }


    /**
     * @autor: Tomas Casas [04-01-2022]
     * @modificado:
     * @descripción: {Método creada para  adjuntar excel de Formato de PGMF formulado  del Anexos 3}
     * @return: ResponseEntity<ResultClassEntity>
     */
    @PostMapping ("/FormatoPGMFFormuladoAnexo3Excel")
    @ApiOperation(value = "Registrar Formato PGMFA Anexo 3 Adjuntar Excel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity> registrarFormatoPGMFAAnexo3Excel(@RequestParam("file") MultipartFile file,
                                                                                                       @RequestParam(required = false) Integer idPlanDeManejo,
                                                                                                       @RequestParam(required = false) String tipoPlan


    ) throws IOException {

        ResultClassEntity obj = new ResultClassEntity();
        log.info("CensoForestalDetalleController - registrarFormatoPGMFAAnexo3Excel", file.toString(), idPlanDeManejo.toString(), tipoPlan.toString());
        try {
            log.info("CensoForestalDetalleController - registrarFormatoPGMFAAnexo3Excel","Proceso realizado correctamente");
            obj =service.registrarFormatoPGMFAAnexo3Excel(file, idPlanDeManejo, tipoPlan);
            return new org.springframework.http.ResponseEntity<>(obj, HttpStatus.OK);
        } catch (Exception e) {
            obj.setSuccess(false);
            obj.setMessage("Se produjo un error al cargar archivo Anexo 3 ");
            obj.setMessageExeption(e.getMessage());
            log.error("CensoForestalDetalleController - registrarFormatoPGMFAAnexo3Excel",
                    "Ocurrió un error en: " + e.getMessage());
            return new org.springframework.http.ResponseEntity<>(obj, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * @autor: Tomas Casas [29-12-2021]
     * @modificado:
     * @descripción: {Método creada para obtener los datos Formato de PGMF formulado  del Anexos 3}
     * @return: ResultClassEntity<List<Anexo3PGMFDto>>
     */
    @PostMapping(path = "/Anexo3")
    @ApiOperation(value = "Obtener Formato PGMF Anexos 3", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<Anexo3PGMFDto>> listaFormatoPGMFAnexo3(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan,
            @RequestParam("idTipoBosque") String  idTipoBosque
    ) {
        log.info("CensoForestalDetalleController - listaFormatoPGMFAnexo3");
        try {
            log.info("CensoForestalDetalleController - listaFormatoPGMFAnexo3","Proceso realizado correctamente");
            return service.ListaFormatoPGMFAnexo3(idPlanDeManejo,tipoPlan,idTipoBosque);
        } catch (Exception ex) {
            ResultClassEntity<List<Anexo3PGMFDto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaFormatoPGMFAnexo3",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan+" Id Bosque "+idTipoBosque);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor:  [29-12-2021]
     * @modificado:
     * @descripción: {Método creada para obtener los datos Formato de PGMF formulado  del Anexos 3}
     * @return: ResultClassEntity<List<Anexo3PGMFDto>>
     */
    @PostMapping(path = "/PGMFInventarioExploracionFustales")
    @ApiOperation(value = "Obtener Formato PGMF Anexos 3", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<Anexo3PGMFDto>> PGMFInventarioExploracionFustales(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan,
            @RequestParam("idTipoBosque") String  idTipoBosque
    ) {
        log.info("CensoForestalDetalleController - PGMFInventarioExploracionFustales");
        try {
            if(idTipoBosque != null && idTipoBosque.length() == 0){
                idTipoBosque = null;
            }
            log.info("CensoForestalDetalleController - PGMFInventarioExploracionFustales","Proceso realizado correctamente");
            return service.PGMFInventarioExploracionFustales(idPlanDeManejo,tipoPlan,idTipoBosque);
        } catch (Exception ex) {
            ResultClassEntity<List<Anexo3PGMFDto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - PGMFInventarioExploracionFustales",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan+" Id Bosque "+idTipoBosque);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Tomas Casas [27-01-2022]
     * @modificado:
     * @descripción: {Método creada para obtener los datos de Anexo 6 No Maderable}
     * @return: ResultClassEntity<List<ResultadosEspeciesMuestreoDto>>
     */
    @PostMapping(path = "/Anexo6")
    @ApiOperation(value = "Obtener Anexo 6 No Maderable", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public  ResultClassEntity<List<ResultadosAnexo6>>  listaAnexo6 (
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan,
               @RequestParam(required = false) String  codigoRecurso
    ) {
        log.info("CensoForestalDetalleController - listaAnexo6");
        try {
            log.info("CensoForestalDetalleController - listaAnexo6","Proceso realizado correctamente");
            return service.ListaAnexo6(idPlanDeManejo,tipoPlan, codigoRecurso);
        } catch (Exception ex) {
            ResultClassEntity<List<ResultadosAnexo6>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaAnexo6 ",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }


    /**
     * @autor: Tomas Casas [30-12-2021]
     * @modificado:
     * @descripción: {Método creada para obtener los datos Inventario Especies Maderables Muestreo}
     * @return: ResultClassEntity<List<ResultadosEspeciesMuestreoDto>>
     */
    @PostMapping(path = "/InfoPotencialProduccionForestal/ResultadosEspecieMuestreo")
    @ApiOperation(value = "Obtener Inventario Especies Maderables Muestreo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<ResultadosEspeciesMuestreoDto>> listaResultadosEspecieMuestreo (
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan,
            @RequestParam(value = "tipoRecurso",required = false) String tipoRecurso 
    ) {
        log.info("CensoForestalDetalleController - listaResultadosEspecieMuestreo");
        try {
            log.info("CensoForestalDetalleController - listaResultadosEspecieMuestreo","Proceso realizado correctamente");
            return service.ListaResultadosEspecieMuestreo(idPlanDeManejo,tipoPlan, tipoRecurso);
        } catch (Exception ex) {
            ResultClassEntity<List<ResultadosEspeciesMuestreoDto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaResultadosEspecieMuestreo ",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Tomas Casas [30-12-2021]
     * @modificado:
     * @descripción: {Método creada para obtener los datos Inventario Especies Maderables Muestreo Frutales}
     * @return: ResultClassEntity<List<ResultadosEspeciesMuestreoDto>>
     */
    @PostMapping(path = "/InfoPotencialProduccionForestal/ResultadosEspecieFustales")
    @ApiOperation(value = "Obtener Inventario Especies Maderables Muestreo Frutales", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<ResultadosEspeciesMuestreoDto>> listaResultadosEspecieFrutales(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan
    ) {
        log.info("CensoForestalDetalleController - listaResultadosEspecieFrutales");
        try {
            log.info("CensoForestalDetalleController - listaResultadosEspecieFrutales","Proceso realizado correctamente");
            return service.ListaResultadosEspecieFrutales(idPlanDeManejo,tipoPlan);
        } catch (Exception ex) {
            ResultClassEntity<List<ResultadosEspeciesMuestreoDto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaResultadosEspecieFrutales ",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Tomas Casas [06-01-2022]
     * @modificado:
     * @descripción: {Método creada para obtener Resultados Aprovechamiento RFNM }
     * @return: ResultClassEntity<List<AprovechamientoRFNMDto>>
     */
    @PostMapping(path = "/AprovechamientoRFNM/Especies")
    @ApiOperation(value = "Obtener Aprovechamiento RFNM", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<AprovechamientoRFNMDto>> listaResultadosAprovechamientoRFNM(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan
    ) {
        log.info("CensoForestalDetalleController - listaResultadosAprovechamientoRFNM");
        try {
            log.info("CensoForestalDetalleController - listaResultadosAprovechamientoRFNM","Proceso realizado correctamente");
            return service.ListaResultadosAprovechamientoRFNM(idPlanDeManejo,tipoPlan);
        } catch (Exception ex) {
            ResultClassEntity<List<AprovechamientoRFNMDto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaResultadosAprovechamientoRFNM ",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }


    @PostMapping(path = "/AprovechamientoRFNM/Especiesfiltro")
    @ApiOperation(value = "Obtener Aprovechamiento RFNM", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<AprovechamientoRFNMDto>> listaResultadosAprovechamientoRFM(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan
    ) {
        log.info("CensoForestalDetalleController - listaResultadosAprovechamientoRFM",idPlanDeManejo.toString(),tipoPlan.toString());
        try {
            log.info("CensoForestalDetalleController - listaResultadosAprovechamientoRFM","Proceso realizado correctamente");
            return service.ListaResultadosAprovechamientoRFM(idPlanDeManejo,tipoPlan);
        } catch (Exception ex) {
            ResultClassEntity<List<AprovechamientoRFNMDto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaResultadosAprovechamientoRFM ",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }


    @PostMapping(path = "/ListaTipoRecursoForestal")
    @ApiOperation(value = "Listar recurso", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<ListaEspecieDto>> ListaTipoRecursoForestal(
            @RequestParam("tipoEspecie") String tipoEspecie,
            @RequestParam("tipoCenso") String tipoCenso) {
        log.info("CensoForestalDetalleController - ListaTipoRecursoForestal");
        try {
            log.info("CensoForestalDetalleController - ListaTipoRecursoForestal","Proceso realizado correctamente");
            return service.ListaTipoRecursoForestal(tipoEspecie, tipoCenso);
        } catch (Exception ex) {

            ResultClassEntity<List<ListaEspecieDto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - ListaTipoRecursoForestal", "Ocurrió un error en: " + ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    @PostMapping(path = "/ListaTipoRecursoForestalManejo")
    @ApiOperation(value = "Listar recurso", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<ListaEspecieDto>> ListaTipoRecursoForestalManejo(
            @RequestParam(required = true)  Integer idPlanManejo,
            @RequestParam("tipoCenso") String tipoCenso,
            @RequestParam("tipoEspecie") String tipoEspecie) {
        log.info("CensoForestalDetalleController - ListaTipoRecursoForestalManejo");
        try {
            log.info("CensoForestalDetalleController - ListaTipoRecursoForestalManejo","Proceso realizado correctamente");
            return service.ListaTipoRecursoForestalManejo(idPlanManejo, tipoCenso,tipoEspecie);
        } catch (Exception ex) {

            ResultClassEntity<List<ListaEspecieDto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - ListaTipoRecursoForestal", "Ocurrió un error en: " + ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    @PostMapping(path = "/listaResumenEspecies")
    @ApiOperation(value = "Listar resumen especies", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<ListaEspecieDto>> ListaResumenEspecies(
            @RequestParam(required = true)  Integer idPlanManejo,
            @RequestParam("tipoCenso") String tipoCenso,
            @RequestParam("tipoEspecie") String tipoEspecie) {
        log.info("CensoForestalDetalleController - ListaResumenEspecies");
        try {
            log.info("CensoForestalDetalleController - ListaResumenEspecies","Proceso realizado correctamente");
            return service.ListaResumenEspecies(idPlanManejo, tipoCenso,tipoEspecie);
        } catch (Exception ex) {

            ResultClassEntity<List<ListaEspecieDto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listaResumenEspecies", "Ocurrió un error en: " + ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    @PostMapping(path = "/listaResumenEspeciesInventario")
    @ApiOperation(value = "Listar resumen especies Inventario", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<ListaEspecieDto>> ListaResumenEspeciesInventario(
            @RequestParam(required = true)  Integer idPlanManejo,
            @RequestParam("tipoRecurso") String tipoRecurso,
            @RequestParam("tipoInventario") String tipoInventario) {
        log.info("CensoForestalDetalleController - ListaResumenEspeciesInventario");
        try {
            log.info("CensoForestalDetalleController - ListaResumenEspeciesInventario","Proceso realizado correctamente");
            return service.ListaResumenEspeciesInventario(idPlanManejo, tipoRecurso,tipoInventario);
        } catch (Exception ex) {

            ResultClassEntity<List<ListaEspecieDto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - ListaResumenEspeciesInventario", "Ocurrió un error en: " + ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    @PostMapping(path = "/listaCensoForestalDetalle")
    @ApiOperation(value = "Listar Censo Forestal Detalle", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<CensoForestalDetalleEntity>> ListarCensoForestalDetalle(
            @RequestParam(required = false) Integer idPlanManejo,
            @RequestParam(required = false) String tipoCenso,
            @RequestParam(required = false) String tipoRecurso) {
        log.info("CensoForestalDetalleController - ListarCensoForestalDetalle");
        try {
            log.info("CensoForestalDetalleController - ListarCensoForestalDetalle","Proceso realizado correctamente");
            return service.ListarCensoForestalDetalle(idPlanManejo, tipoCenso,tipoRecurso);
        } catch (Exception ex) {

            ResultClassEntity<List<CensoForestalDetalleEntity>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - ListarCensoForestalDetalle", "Ocurrió un error en: " + ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    @PostMapping(path = "/sincronizacionCenso")
    @ApiOperation(value = "Listar esincronizacionCenso", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<CensoForestalEntity>> sincronizacionCenso(
            @RequestParam(required = false) Integer idPlanManejo,
            @RequestParam(required = false)  String tipoCenso,
            @RequestParam(required = false)  String tipoRecurso) {
        log.info("CensoForestalDetalleController - sincronizacionCenso");
        try {
            log.info("CensoForestalDetalleController - ListarEspsincronizacionCensoecieNombre","Proceso realizado correctamente");
            return service.SincronizacionCenso(idPlanManejo, tipoCenso,tipoRecurso);
        } catch (Exception ex) {

            ResultClassEntity<List<CensoForestalEntity>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - sincronizacionCenso", "Ocurrió un error en: " + ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    @PostMapping(path = "/ListarCensoForestalAnexo2")
    @ApiOperation(value = "Listar Anexo2", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<Anexo2CensoEntity>> ListarCensoForestalAnexo2(@RequestParam("idPlanManejo") Integer idPlanManejo,@RequestParam("tipoEspecie") String tipoEspecie) {
        log.info("CensoForestalDetalleController - ListarCensoForestalAnexo2");
        try {
            log.info("CensoForestalDetalleController - ListarCensoForestalAnexo2","Proceso realizado correctamente");
            return service.ListarCensoForestalAnexo2(idPlanManejo,tipoEspecie);
        } catch (Exception ex) {

            ResultClassEntity<List<Anexo2CensoEntity>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - ListarCensoForestalAnexo2", "Ocurrió un error en: " + ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }



    @PostMapping(path = "/ListarCensoForestalAnexo2Totales")
    @ApiOperation(value = "ListarCensoForestalAnexo2Totales", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultEntity<Anexo3CensoEntity>> ListarCensoForestalAnexo2VolumenTotal(@RequestParam("idPlanManejo") Integer idPlanManejo,@RequestParam("tipoEspecie") String tipoEspecie){
        ResultEntity<Anexo3CensoEntity> result = new ResultEntity<Anexo3CensoEntity>();
        log.info("CensoForestalDetalleController - ListarCensoForestalAnexo2VolumenTotal");
        try {
            log.info("CensoForestalDetalleController - ListarCensoForestalAnexo2VolumenTotal","Proceso realizado correctamente");
            result = service.ListarCensoForestalAnexo2VolumenTotal(idPlanManejo,tipoEspecie);
            return new ResponseEntity<>(result, HttpStatus.OK );
        } catch (Exception Ex){
            log.error("CensoForestalDetalleController - ListarCensoForestalAnexo2VolumenTotal", "Ocurrió un error al generar en: "+Ex.getMessage());
            
            return new ResponseEntity<>(result,HttpStatus.FORBIDDEN);
        }
    }



    @PostMapping(path = "/ListarCensoForestalAnexo3")
    @ApiOperation(value = "listar Anexo3", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultEntity<Anexo3CensoEntity>> ListarCensoForestalAnexo3(@RequestParam("idPlanManejo") Integer idPlanManejo,@RequestParam("tipoEspecie") String tipoEspecie){
        ResultEntity<Anexo3CensoEntity> result = new ResultEntity<Anexo3CensoEntity>();
        log.info("CensoForestalDetalleController - ListarCensoForestalAnexo3");
        try {
            log.info("CensoForestalDetalleController - ListarCensoForestalAnexo3","Proceso realizado correctamente");
            result = service.ListarCensoForestalAnexo3(idPlanManejo,tipoEspecie);
            return new ResponseEntity<>(result, HttpStatus.OK );
        } catch (Exception Ex){
            log.error("CensoForestalDetalleController - ListarCensoForestalAnexo3", "Ocurrió un error al generar en: "+Ex.getMessage());
            
            return new ResponseEntity<>(result,HttpStatus.FORBIDDEN);
        }
    }

    @PostMapping(path = "/listarEspecieXCenso")
    @ApiOperation(value = "listarEspecieXCenso", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultEntity> listarEspecieXCenso(@RequestBody CensoForestalDto censoForestalDto){
        ResultEntity result = new ResultEntity();
        log.info("CensoForestalDetalleController - listarEspecieXCenso");
        try {
            result = service.listarEspecieXCenso(censoForestalDto);
            
            if (result.getIsSuccess()) {
                log.info("CensoForestalDetalleController - listarEspecieXCenso","Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e){
            log.error("CensoForestalDetalleController listarEspecieXCenso", "Ocurrió un error al generar en: "+e.getMessage());
            result.setIsSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            result.setStackTrace(Arrays.toString(e.getStackTrace()));
           
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Danny Nazario [07-01-2022]
     * @modificado:
     * @descripción: { Lista Potencial Producción Resultados Fustales }
     * @param: ParametroEntity
     * @return: ResponseEntity<ResponseVO>
     */
    @PostMapping(path = "/infoPotencialProduccionForestal/listarResultadosFustales")
    @ApiOperation(value = "listarResultadosFustales", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarResultadosFustales(@RequestParam("idPlanManejo") Integer idPlanManejo,
                                                                             @RequestParam("tipoPlan") String tipoPlan,
                                                                             @RequestParam(value = "estadoArbol",required = false) String estadoArbol ) {
        log.info("CensoForestalDetalleController listarResultadosFustales");
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = service.listarResultadosFustales(idPlanManejo, tipoPlan, estadoArbol);
            if (result.getSuccess()) {
                log.info("CensoForestalDetalleController listarResultadosFustales", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController listarResultadosFustales", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/listarProyeccionCosecha")
    @ApiOperation(value = "listarProyeccionCosecha", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarProyeccionCosecha(@RequestParam("idPlanManejo") Integer idPlanManejo,
                                                                            @RequestParam("codigoGeneral") String codigoGeneral, @RequestParam("subCodigoGeneral") String subCodigoGeneral) {
        log.info("CensoForestalDetalleController listarProyeccionCosecha");
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = service.ListarProyeccionCosecha(idPlanManejo,codigoGeneral,subCodigoGeneral);
            if (result.getSuccess()) {
                log.info("CensoForestalDetalleController listarProyeccionCosecha", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController listarProyeccionCosecha", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @PostMapping(path = "/listarVolumenComercialPromedio")
    @ApiOperation(value = "listarVolumenComercialPromedio", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarVolumenComercialPromedio(@RequestParam("idPlanManejo") Integer idPlanManejo,
                                                                           @RequestParam("tipoPlan") String tipoPlan) {
        log.info("CensoForestalDetalleController listarVolumenComercialPromedio");
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = service.listarVolumenComercialPromedio(idPlanManejo, tipoPlan);
            if (result.getSuccess()) {
                log.info("CensoForestalDetalleController listarVolumenComercialPromedio", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK/*HttpStatus.BAD_REQUEST*/);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController listarVolumenComercialPromedio", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.OK/*HttpStatus.INTERNAL_SERVER_ERROR*/);
        }
    }
    @PostMapping(path = "/listarEspecieVolumenComercialPromedio")
    @ApiOperation(value = "listarEspecieVolumenComercialPromedio", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarEspecieVolumenComercialPromedio(@RequestParam("idPlanManejo") Integer idPlanManejo,
                                                                                  @RequestParam("tipoPlan") String tipoPlan) {
        log.info("CensoForestalDetalleController listarEspecieVolumenComercialPromedio");
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = service.listarEspecieVolumenComercialPromedio(idPlanManejo, tipoPlan);
            if (result.getSuccess()) {
                log.info("CensoForestalDetalleController listarEspecieVolumenComercialPromedio", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController listarEspecieVolumenComercialPromedio", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/listarEspecieVolumenCortaAnualPermisible")
    @ApiOperation(value = "listarEspecieVolumenCortaAnualPermisible", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarEspecieVolumenCortaAnualPermisible(@RequestParam("idPlanManejo") Integer idPlanManejo,
                                                                                  @RequestParam("tipoPlan") String tipoPlan) {
        log.info("CensoForestalDetalleController listarEspecieVolumenComercialPromedio");
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = service.listarEspecieVolumenCortaAnualPermisible(idPlanManejo, tipoPlan);
            if (result.getSuccess()) {
                log.info("CensoForestalDetalleController listarEspecieVolumenCortaAnualPermisible", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController listarEspecieVolumenCortaAnualPermisible", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Tomas Casas [24-03-2022]
     * @modificado:
     * @descripción: { Lista Aprovechamiento Recurso Forestal No Maderable Resumen  }
     * @param: ParametroEntity
     * @return: ResponseEntity<ResponseVO>
     */
    @PostMapping(path = "/DEMA/AprovechamientoRecursoForestalNoMaderableResumen")
    @ApiOperation(value = "Lista Aprovechamiento Recurso Forestal No Maderable Resumen ", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarAprovechamientoRecursoForestalNoMaderableResumen(
            @RequestParam("idPlanManejo") Integer idPlanManejo,
            @RequestParam("tipoPlan") String tipoPlan,
            @RequestParam(required = false) Integer tipoProceso
    ) {
        log.info("CensoForestalDetalleController - listarAprovechamientoRecursoForestalNoMaderableResumen");
         ResultClassEntity result = new ResultClassEntity();
        try {
            result = service.ListaAprovechamientoForestalNMResumen( idPlanManejo,tipoPlan, tipoProceso);
            if (result.getSuccess()) {
                log.info("CensoForestalDetalleController  - listarAprovechamientoRecursoForestalNoMaderableResumen", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController listarResultadosFustales", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Tomas Casas [25-03-2022]
     * @modificado:
     * @descripción: { Lista Resultados Inventarios por parcela   }
     * @param: ParametroEntity
     * @return: ResponseEntity<ResponseVO>
     */
    @PostMapping(path = "/PMFI/ResultadosInventarios")
    @ApiOperation(value = "Lista  Resultados Inventarios por parcela   ", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarResultadosInventarios(
            @RequestParam("idPlanManejo") Integer idPlanManejo,
            @RequestParam("tipoPlan") String tipoPlan,
            @RequestParam(required = false) Integer tipoProceso
    ) {
        log.info("CensoForestalDetalleController - listarResultadosInventarios");
         ResultClassEntity result = new ResultClassEntity();
        try {
            result = service.ListarResultadosInventarios( idPlanManejo,tipoPlan, tipoProceso);
            if (result.getSuccess()) {
                log.info("CensoForestalDetalleController -listarResultadosInventarios", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController - listarResultadosInventarios", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/listarRecursosMaderablesCensoForestalDetalle")
    @ApiOperation(value = "listarRecursosMaderablesCensoForestalDetalle", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarRecursosMaderablesCensoForestalDetalle(@RequestBody CensoForestalDetalleEntity request
                                                                                            ) {
        log.info("CensoForestalDetalleController listarRecursosMaderablesCensoForestalDetalle");
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = service.listarRecursosMaderablesCensoForestalDetalle(request);
            if (result.getSuccess()) {
                log.info("CensoForestalDetalleController listarRecursosMaderablesCensoForestalDetalle", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController listarRecursosMaderablesCensoForestalDetalle", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/listarRecursosDiferentesCensoForestalDetalle")
    @ApiOperation(value = "listarRecursosDiferentesCensoForestalDetalle", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarRecursosDiferentesCensoForestalDetalle(@RequestBody CensoForestalDetalleEntity request
    ) {
        log.info("CensoForestalDetalleController listarRecursosDiferentesCensoForestalDetalle");
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = service.listarRecursosDiferentesCensoForestalDetalle(request);
            if (result.getSuccess()) {
                log.info("CensoForestalDetalleController listarRecursosDiferentesCensoForestalDetalle", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController listarRecursosDiferentesCensoForestalDetalle", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Wilfredo Elias [04-03-2022]
     * @modificado:
     * @descripción: {Método obtener la lista de Anexos de Censo Forestal Detalle}
     *
     * @return: ResultClassEntity<List<CensoForestalDetalleEntity>>
     */
    @GetMapping(path = "/obtenerInfoAnexoCensoForestalDetalle/{idPlanManejo}")
    @ApiOperation(value = "Obtener Información Anexo de Censo Forestal Detalle", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity obtenerInfoAnexoCensoForestalDetalle(@PathVariable("idPlanManejo") Integer idPlanManejo
    ) {
        log.info("CensoForestalDetalle - obtenerInfoAnexoCensoForestalDetalle", idPlanManejo.toString());
        ResultClassEntity result = new ResultClassEntity();
        CensoForestalDetalleEntity request = new CensoForestalDetalleEntity();
        try {
            request.setIdPlanManejo(idPlanManejo);
            result = service.listarCensoForestalDetalleAnexo(request);
            if (result.getSuccess()) {
                log.info("CensoForestalDetalle - obtenerInfoAnexoCensoForestalDetalle", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalle - obtenerInfoAnexoCensoForestalDetalle", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            result.setStackTrace(Arrays.toString(e.getStackTrace()));
           
            return new org.springframework.http.ResponseEntity<>(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/actualizarCensoForestal")
    @ApiOperation(value = "actualizarCensoForestal", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarRecursosDiferentesCensoForestalDetalle(@RequestBody CensoForestalEntity request
    ) {
        log.info("CensoForestalDetalleController - listarRecursosDiferentesCensoForestalDetalle");
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = service.actualizarCensoForestal(request);
            if (result.getSuccess()) {
                log.info("CensoForestalDetalleController - listarRecursosDiferentesCensoForestalDetalle", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController - listarRecursosDiferentesCensoForestalDetalle", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    /**
     * @autor: Tomas Casas [15-02-2022]
     * @modificado:
     * @descripción: {Método creada  la lista de los Contratos TH para el Movil}
     *
     * @return: ResultClassEntity<List<ContratoTHDto>>
     */
    @PostMapping(path = "/Movil/ListarContratoTHMovil")
    @ApiOperation(value = "Obtener lista de los Contratos TH para el Movil", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<ContratoTHDto>> listarContratoTHMovil(@RequestBody ContratoTHDto data) {

        log.info("CensoForestalDetalleController - listarContratoTHMovil");
        try {
            log.info("CensoForestalDetalleController - listarContratoTHMovil","Proceso realizado correctamente");
            return service.ListarContratoTHMovil(data);
        } catch (Exception ex) {
            ResultClassEntity<List<ContratoTHDto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - listarContratoTHMovil",
                    "Ocurrió un error en: " + ex.getMessage());
            //
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }


    /**
     * @autor: Wilfredo Elias [07-04-2022]
     * @modificado:
     * @descripción: {Método Sincronizar Listado de Información de Censo}
     *
     * @return: ResultClassEntity<List<CensoForestalDetalleEntity>>
     */
    @PostMapping(path = "/listarSincroInformacionCenso")
    @ApiOperation(value = "Listar Sincronización de Información de Censo Forestal", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarSincroInformacionCenso(@RequestBody CensoForestalDetalleEntity request
    ) {
        log.info("CensoForestalDetalle - listarSincroInformacionCenso", request.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = service.listarSincronizacionCensoForestalDetalle(request);
            if (result.getSuccess()) {
                log.info("CensoForestalDetalle - listarSincroInformacionCenso", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalle - listarSincroInformacionCenso", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            result.setStackTrace(Arrays.toString(e.getStackTrace()));
           
            return new org.springframework.http.ResponseEntity<>(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
        
    }
    @PostMapping(path = "/actualizarPeriodoAprovechamiento")
    @ApiOperation(value = "actualizarPeriodoAprovechamiento", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity actualizarPeriodoAprovechamiento(@RequestBody VolumenComercialPromedioDetalleDto request
    ) {
        log.info("CensoForestalDetalle - actualizarPeriodoAprovechamiento", request.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = service.actualizarPeriodoAprovechamiento(request);
            if (result.getSuccess()) {
                log.info("CensoForestalDetalle - actualizarPeriodoAprovechamiento", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalle - actualizarPeriodoAprovechamiento", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            result.setStackTrace(Arrays.toString(e.getStackTrace()));
           
            return new org.springframework.http.ResponseEntity<>(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/actualizarJustificacion")
    @ApiOperation(value = "Actualizar Información de Censo Forestal", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity actualizarJustificacion(@RequestBody CensoForestalDetalleEntity request
    ) {
        log.info("CensoForestalDetalle - actualizarJustificacion", request.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = service.actualizarJustificacion(request);
            if (result.getSuccess()) {
                log.info("CensoForestalDetalle - actualizarJustificacion", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalle - actualizarJustificacion", "Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            result.setStackTrace(Arrays.toString(e.getStackTrace()));

            return new org.springframework.http.ResponseEntity<>(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }
    @PostMapping(path = "/resumenRecursoForestalMaderableDEMA")
    @ApiOperation(value = "Obtener resumen de aprovechamiento de recurso forestal maderable DEMA", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<Anexo2Dto>> resumenRecursoForestalMaderableDEMA(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String  tipoPlan,
            @RequestParam(required = false) Integer tipoProceso,
            @RequestParam("tipoRegistro") String tipoRegistro
    ) {
        log.info("CensoForestalDetalleController - resumenRecursoForestalMaderableDEMA");
        try {
            log.info("CensoForestalDetalleController - resumenRecursoForestalMaderableDEMA","Proceso realizado correctamente");
            return service.resumenRecursoForestalMaderableDEMA(idPlanDeManejo,tipoPlan,tipoProceso,tipoRegistro);
        } catch (Exception ex) {
            ResultClassEntity<List<Anexo2Dto>> result = new ResultClassEntity<>();
            log.error("CensoForestalDetalleController - resumenRecursoForestalMaderableDEMA",
                    "Ocurrió un error en: " + ex.getMessage());
            result.setMessage("No existen datos sincronizados para el Plan de Manejo "+idPlanDeManejo+" Tipo de plan "+tipoPlan);
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Jhonny mayta Felix [02-09-2025]
     * @modificado:
     * @descripción: {Método creada para Carga Inventario Excel  con validaciones}
     * @return: ResultClassEntity<List<CensoForestalDetalleEntity>>
     */
    @PostMapping ("/cargaInventarioExcelValidacionPMFI")
    @ApiOperation(value = "Carga Tipo Plan Masivo Excel", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResultEntity cargaInventarioExcelValidacionPMFI(@RequestPart(value = "file") MultipartFile file, @RequestPart(value = "validacionesDTO") String validacionesDTO, @RequestParam("idPlanManejo") Integer idPlanManejo, @RequestParam("idUsuario") Integer idUsuario, @RequestParam("tipoPlan") String tipoPlan) throws IOException {
        log.info("CensoForestalDetalleController - cargaTipoPlanMasivoExcel");
        InventarioCensoForestalValidarRequest validaciones = new ObjectMapper().readValue(validacionesDTO, InventarioCensoForestalValidarRequest.class);

        try {
            log.info("CensoForestalDetalleController - cargaTipoPlanMasivoExcelValidacion","Proceso realizado correctamente");
            return serviceInventario.guardarInventarioCensoForestalDetallePMFI(file, idPlanManejo, idUsuario, validaciones,tipoPlan);
        } catch (Exception e) {
            ResultEntity result = new ResultEntity<>();
            log.error("CensoForestalDetalleController - cargaInventarioExcelValidacion2",
                    "Ocurrió un error en: " + e.getMessage());
            result.setMessage("No existen datos sincronizados ");
            result.setInnerException(e.getMessage());
            result.setIsSuccess(false);
            result.setData(null);
            return result;
        }
    }
}

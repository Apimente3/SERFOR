package pe.gob.serfor.mcsniffs.rest;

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
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.InventarioForestalAnexo3DTO;
import pe.gob.serfor.mcsniffs.entity.InventarioCensoForestalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.InventarioCensoForestalDetalleService;

import java.util.Objects;

@RestController
@RequestMapping(Urls.inventarioCensoForestal.BASE)
public class InventarioCensoForestalController {
    @Autowired
    private InventarioCensoForestalDetalleService service;

   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(InventarioCensoForestalController.class);

/**
     * @autor: Roberto Meiggs Sotelo [09-08-2021]
     * @modificado: Roberto Meiggs Sotelo [17-08-2021]
     * @descripción: {Método creado para sincronizar datos a la tabla censo forestal detalle, creado para el app movil}
     * @param: List<CensoForestalDetalleEntity> listCensoForestal, Integer IdUsuarioRegistro
     * @return: ResultClassEntity<String>
     */
    @PostMapping(path = "/GuardarInvenCensoFore")
    @ApiOperation(value = "Guardar InvenCensoFore", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultEntity> GuardarInvenCensoFore(@RequestBody InventarioCensoForestalEntity  inventario) {
        log.info("CensoForestalDetalleController - GuardarInvenCensoFore", inventario);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.GuardarInvenCensoFore(inventario);
            if (response.getIsSuccess()) {
                log.info("CensoForestalDetalleController - GuardarInvenCensoFore", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController - GuardarInvenCensoFore", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(false);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Roberto Meiggs Sotelo [09-08-2021]
     * @modificado: Roberto Meiggs Sotelo [17-08-2021]
     * @descripción: {Método creado para sincronizar datos a la tabla censo forestal detalle, creado para el app movil}
     * @param: List<CensoForestalDetalleEntity> listCensoForestal, Integer IdUsuarioRegistro
     * @return: ResultClassEntity<String>
     */
    @PostMapping(path = "/ListarInvenCensoFore")
    @ApiOperation(value = "ListarInvenCensoFore", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultEntity> ListarInvenCensoFore(@RequestBody InventarioCensoForestalEntity  inventario) {
        log.info("CensoForestalDetalleController - ListarInvenCensoFore", inventario);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.ListarInvenCensoFore(inventario);
            if (response.getIsSuccess()) {
                log.info("CensoForestalDetalleController - ListarInvenCensoFore", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("CensoForestalDetalleController - ListarInvenCensoFore", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/ListarInventarioForestalAnexo3Potencial/{idPlanManejo}")
    @ApiOperation(value = "ListarInventarioForestalAnexo3Potencial", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultEntity> ListarInventarioForestalPotencial(@PathVariable(name = "idPlanManejo") Integer idPlanManejo) {
        log.info("InventarioCensoForestalController - ListarInventarioForestalPotencial", idPlanManejo);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.ListarInventarioForestalAnexo3(idPlanManejo);
            if (response.getIsSuccess()) {
                log.info("InventarioCensoForestalController - ListarInventarioForestalPotencial", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("InventarioCensoForestalController - ListarInventarioForestalPotencial", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    //PERMISOS
    @PostMapping(path = "/ListarInventarioForestalPotencialPermisos/{idPlanManejo}")
    @ApiOperation(value = "ListarInventarioForestalPotencialPermisos", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultEntity> ListarInventarioForestalPotencialPermisos(@PathVariable(name = "idPlanManejo") Integer idPlanManejo) {
        log.info("InventarioCensoForestalController - ListarInventarioForestalPotencialPermisos", idPlanManejo);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.ListarInventarioForestalPotencialPermisos(idPlanManejo);
            if (response.getIsSuccess()) {
                log.info("InventarioCensoForestalController - ListarInventarioForestalPotencialPermisos", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("InventarioCensoForestalController - ListarInventarioForestalPotencialPermisos", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/ListarInventarioForestalFustalConcesion/{idPlanManejo}")
    @ApiOperation(value = "ListarInventarioForestalFustalConcesion", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultEntity> ListarInventarioForestalFustalConcesion(@PathVariable(name = "idPlanManejo") Integer idPlanManejo) {
        log.info("InventarioCensoForestalController - ListarInventarioForestalFustalConcesion", idPlanManejo);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.ListarInventarioForestalFustalConcesion(idPlanManejo);
            if (response.getIsSuccess()) {
                log.info("InventarioCensoForestalController - ListarInventarioForestalFustalConcesion", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("InventarioCensoForestalController - ListarInventarioForestalFustalConcesion", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/ListarInventarioForestalFustalPermisos/{idPlanManejo}")
    @ApiOperation(value = "ListarInventarioForestalFustalPermisos", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultEntity> ListarInventarioForestalFustalPermisos(@PathVariable(name = "idPlanManejo") Integer idPlanManejo) {
        log.info("InventarioCensoForestalController - ListarInventarioForestalFustalPermisos", idPlanManejo);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.ListarInventarioForestalFustalPermisos(idPlanManejo);
            if (response.getIsSuccess()) {
                log.info("InventarioCensoForestalController - ListarInventarioForestalFustalPermisos", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("InventarioCensoForestalController - ListarInventarioForestalFustalPermisos", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    //FIN PERMISOS

    @PostMapping(path = "/ListarInventarioForestalAnexo3PotencialDetalle")
    @ApiOperation(value = "ListarInvenCensoFore", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultEntity> ListarInventarioForestalPotencialDetalle(@RequestBody InventarioForestalAnexo3DTO InventarioForestalPotencial) {
        return null;
    }

    @PostMapping(path = "/recursosForestalesMaderables")
    @ApiOperation(value = "recursosForestalesMaderables", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultEntity> recursosForestalesMaderables(@RequestParam("idPlanManejo") Integer idPlanManejo,
                                                                    @RequestParam(required = false) String tipoGeometria,
                                                                    @RequestParam(required = false) String tipoPlan) {
        log.info("InventarioCensoForestalController - recursosForestalesMaderables", idPlanManejo);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.recursosForestalesMaderables(idPlanManejo,tipoGeometria,tipoPlan);
            if (response.getIsSuccess()) {
                log.info("InventarioCensoForestalController - recursosForestalesMaderables", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.info(e);
            log.error("InventarioCensoForestalController - recursosForestalesMaderables", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/resultadosPotencialMaderable/{idPlanManejo}")
    @ApiOperation(value = "resultadosPotencialMaderable", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultEntity> resultadosPotencialMaderable(@PathVariable(name = "idPlanManejo") Integer idPlanManejo,
                                                                     @RequestParam(name = "typeModule", required = false) String typeModule) {
        log.info("InventarioCensoForestalController - resultadosPotencialMaderable", idPlanManejo);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.resultadosPotencialMaderable(idPlanManejo, Objects.nonNull(typeModule) ? typeModule : "");
            if (response.getIsSuccess()) {
                log.info("InventarioCensoForestalController - resultadosPotencialMaderable", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.info(e);
            log.error("InventarioCensoForestalController - resultadosPotencialMaderable", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/resultadosFustalMaderable/{idPlanManejo}")
    @ApiOperation(value = "resultadosFustalMaderable", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultEntity> resultadosFustalMaderable(@PathVariable(name = "idPlanManejo") Integer idPlanManejo,
                                                                  @RequestParam(name = "typeModule", required = false) String typeModule) {
        log.info("InventarioCensoForestalController - resultadosFustalMaderable", idPlanManejo);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.resultadosFustalMaderable(idPlanManejo, Objects.nonNull(typeModule) ? typeModule : "");
            if (response.getIsSuccess()) {
                log.info("InventarioCensoForestalController - resultadosFustalMaderable", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.info(e);
            log.error("InventarioCensoForestalController - resultadosFustalMaderable", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    //PERMISOS
    @PostMapping(path = "/resultadosRecursosMaderables/{idPlanManejo}/{categoria}")
    @ApiOperation(value = "resultadosRecursosMaderables", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultEntity> resultadosRecursosMaderables(@PathVariable(name = "idPlanManejo") Integer idPlanManejo, @PathVariable(name = "categoria") String categoria) {
        log.info("InventarioCensoForestalController - resultadosRecursosMaderables", idPlanManejo);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.resultadosRecursosMaderables(idPlanManejo, categoria);
            if (response.getIsSuccess()) {
                log.info("InventarioCensoForestalController - resultadosRecursosMaderables", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.info(e);
            log.error("InventarioCensoForestalController - resultadosRecursosMaderables", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    /*
    @PostMapping(path = "/resultadosFustalMaderablePermisos/{idPlanManejo}")
    @ApiOperation(value = "resultadosFustalMaderable", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultEntity> resultadosFustalMaderablePermisos(@PathVariable(name = "idPlanManejo") Integer idPlanManejo) {
        log.info("InventarioCensoForestalController - resultadosFustalMaderablePermisos", idPlanManejo);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.resultadosFustalMaderablePermisos(idPlanManejo);
            if (response.getIsSuccess()) {
                log.info("InventarioCensoForestalController - resultadosFustalMaderablePermisos", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.info(e);
            log.error("InventarioCensoForestalController - resultadosFustalMaderablePermisos", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }*/
    //FIN PERMISOS

    @PostMapping(path = "/resultadosEspeciesAbundantes/{idPlanManejo}/{categoria}")
    @ApiOperation(value = "resultadosEspeciesAbundantes", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultEntity> resultadosEspeciesAbundantes(@PathVariable(name = "idPlanManejo") Integer idPlanManejo, @PathVariable(name = "categoria") String categoria) {
        log.info("InventarioCensoForestalController - resultadosEspeciesAbundantes", idPlanManejo);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.resultadosEspeciesAbundantes(idPlanManejo,categoria);
            if (response.getIsSuccess()) {
                log.info("InventarioCensoForestalController - resultadosEspeciesAbundantes", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.info(e);
            log.error("InventarioCensoForestalController - resultadosEspeciesAbundantes", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/resultadosVolumenCorta/{idPlanManejo}")
    @ApiOperation(value = "resultadosVolumenCorta", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultEntity> resultadosVolumenCorta(@PathVariable(name = "idPlanManejo") Integer idPlanManejo) {
        log.info("InventarioCensoForestalController - resultadosVolumenCorta", idPlanManejo);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.resultadosVolumenCorta(idPlanManejo);
            if (response.getIsSuccess()) {
                log.info("InventarioCensoForestalController - resultadosVolumenCorta", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.info(e);
            log.error("InventarioCensoForestalController - resultadosVolumenCorta", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/eliminarInventarioCensoforestal/{idPlanManejo}/{tipo}/{idUsuario}")
    @ApiOperation(value = "eliminarInventarioCensoforestal", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultEntity> eliminarInventarioCensoforestal(@PathVariable(name = "idPlanManejo") Integer idPlanManejo,@PathVariable(name = "tipo") String tipo,@PathVariable(name = "idUsuario") Integer idUsuario) {
        log.info("InventarioCensoForestalController - eliminarInventarioCensoforestal", idPlanManejo);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.eliminarInventarioCensoforestal(idPlanManejo,tipo,idUsuario);
            if (response.getIsSuccess()) {
                log.info("InventarioCensoForestalController - eliminarInventarioCensoforestal", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.info(e);
            log.error("InventarioCensoForestalController - eliminarInventarioCensoforestal", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/eliminarInventarioCensoforestalDema/{idPlanManejo}/{tipo}/{idUsuario}")
    @ApiOperation(value = "eliminarInventarioCensoforestalDema", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultEntity> eliminarInventarioCensoforestalDema(@PathVariable(name = "idPlanManejo") Integer idPlanManejo,@PathVariable(name = "tipo") String tipo,@PathVariable(name = "idUsuario") Integer idUsuario) {
        log.info("InventarioCensoForestalController - eliminarInventarioCensoforestalDema", idPlanManejo);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.eliminarInventarioCensoforestalDema(idPlanManejo,tipo,idUsuario);
            if (response.getIsSuccess()) {
                log.info("InventarioCensoForestalController - eliminarInventarioCensoforestalDema", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.info(e);
            log.error("InventarioCensoForestalController - eliminarInventarioCensoforestalDema", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @PostMapping(path = "/consultarInventarioCensoforestalActivo/{idPlanManejo}/{tipo}")
    @ApiOperation(value = "consultarInventarioCensoforestalActivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultEntity> consultarInventarioCensoforestalActivo(@PathVariable(name = "idPlanManejo") Integer idPlanManejo,@PathVariable(name = "tipo") String tipo) {
        log.info("InventarioCensoForestalController - consultarInventarioCensoforestalActivo", idPlanManejo);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.consultarInventarioCensoforestalActivo(idPlanManejo,tipo);
            if (response.getIsSuccess()) {
                log.info("InventarioCensoForestalController - consultarInventarioCensoforestalActivo", "Proceso realizado correctamente");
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

    @PostMapping(path = "/consultarInventarioCensoforestalActivoDema/{idPlanManejo}/{tipo}")
    @ApiOperation(value = "consultarInventarioCensoforestalActivoDema", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultEntity> consultarInventarioCensoforestalActivoDema(@PathVariable(name = "idPlanManejo") Integer idPlanManejo,@PathVariable(name = "tipo") String tipo) {
        log.info("InventarioCensoForestalController - consultarInventarioCensoforestalActivoDema", idPlanManejo);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.consultarInventarioCensoforestalActivoDema(idPlanManejo,tipo);
            if (response.getIsSuccess()) {
                log.info("InventarioCensoForestalController - consultarInventarioCensoforestalActivoDema", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.info(e);
            log.error("InventarioCensoForestalController - consultarInventarioCensoforestalActivoDema", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    @PostMapping(path = "/listarEspecieInventarioCensoForestal/{idPlanManejo}")
    @ApiOperation(value = "Listar Especie del Inventario Censo Forestal Detalle agrupados", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultEntity> listarEspecieInventarioCensoForestal(@PathVariable(name = "idPlanManejo") Integer idPlanManejo) {
        log.info("InventarioCensoForestalController - listarEspecieInventarioCensoForestal", idPlanManejo);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.listarEspecieInventarioCensoForestal(idPlanManejo);
            if (response.getIsSuccess()) {
                log.info("InventarioCensoForestalController - listarEspecieInventarioCensoForestal", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.info(e);
            log.error("InventarioCensoForestalController - listarEspecieInventarioCensoForestal", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/listarEspecieSincronizado/{idPlanManejo}")
    @ApiOperation(value = "Listar Especie Sincronizados desde Integracion de LOT y Plan Manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({@ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado")})
    public ResponseEntity<ResultEntity> listarEspecieSincronizado(@PathVariable(name = "idPlanManejo") Integer idPlanManejo) {
        log.info("InventarioCensoForestalController - listarEspecieSincronizado", idPlanManejo);
        ResultEntity response = new ResultEntity<>();
        try {
            response = service.listarEspecieSincronizado(idPlanManejo);
            if (response.getIsSuccess()) {
                log.info("InventarioCensoForestalController - listarEspecieSincronizado", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.info(e);
            log.error("InventarioCensoForestalController - listarEspecieSincronizado", "Ocurrió un error :" + e.getMessage());
            response.setIsSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

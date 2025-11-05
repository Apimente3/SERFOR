package pe.gob.serfor.mcsniffs.rest;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;
import pe.gob.serfor.mcsniffs.dto.planmanejoaprobado.PlanManejoAprobadoRequest;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.Archivo.ArchivoAprovechamientoRequest;
import pe.gob.serfor.mcsniffs.entity.Dto.Colindancia.ColindanciaPredioDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Contrato.ContratoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.DescargarDeclaracionManejoProductosForestales.DescargarArchivoDeclaracionManejoProductosForestalesDto;
import pe.gob.serfor.mcsniffs.entity.Dto.DescargarPGMF.DescargarPGMFDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanGeneralManejoForestal.PGMFEnvioCorreo;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoCensoForestalDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoCompletarInformacionDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoObtenerContrato;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoArchivo.PlanManejoArchivoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoEvaluacion.CompiladoPgmfDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoEvaluacion.PlanManejoEvaluacionIterDto;
import pe.gob.serfor.mcsniffs.entity.Dto.reporte.PmficReporte;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;
import pe.gob.serfor.mcsniffs.entity.Parametro.PlanManejoDto;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.*;

/**
 * @autor: Harry Coa [02-09-2021]
 * @modificado:
 * @descripción: { Controlador para Plan Manejo}
 */
@RestController
@RequestMapping(Urls.planManejo.BASE)
public class PlanManejoController extends AbstractRestController {
    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(PlanManejoController.class);

    @Autowired
    private PlanManejoService planManejoService;

    @Autowired
    private ArchivoPDFPGMFAService archivoPDFPGMFAService;

    @Autowired
    private ArchivoPDFPMFICService archivoPDFPMFICService;

    @Autowired
    private ArchivoPDFDEMAService archivoPDFDEMAService;

    //@Autowired
    //private ArchivoPDFPMFIService archivoPDFPMFIService;

    @Autowired
    private ArchivoPDFPOPACService archivoPDFPOPACService;

    //@Autowired
    //private ArchivoPDFPOACService archivoPDFPOACService;

    @Autowired
    private ArchivoPDFPOCCService archivoPDFPOCCService;

    //@Autowired
    //private ColindanciaPredioService colindanciaPredioService;

    @Autowired
    private ArchivoService serArchivo;

    //@Autowired
    //private ArchivoDeclaracionManejoProductosForestalesService archivoDeclaracionManejoProductosForestalesService;

    @Autowired
    private ArchivoPGMFService archivoPGMFService;

    @Autowired
    private ArchivoPMFIPService archivoPMFIPService;

    @Autowired
    private ArchivoPDFPOPACANEXOService archivoPDFPOPACANEXOService;

    @Autowired
    private ArchivoPDFPMFICANEXOService archivoPDFPMFICANEXOService;

    @Autowired
    private ArchivoDEMAPrediosPrivadosService archivoDEMAPrediosPrivadosService;

    //@Autowired
    //private RegenteService regenteService;

    @Autowired
    private ArchivoPDFPMFIService archivoPDFPMFIService;

    @PostMapping(path = "/registrarPlanManejo")
    @ApiOperation(value = "registrarPlanManejo", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarPlanManejo(@RequestBody PlanManejoEntity planManejoEntity) {
        log.info("PlanManejoController - RegistrarPlanManejo", planManejoEntity.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = planManejoService.RegistrarPlanManejo(planManejoEntity);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - RegistrarPlanManejo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("PlanManejoController -RegistrarPlanManejo", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    @PostMapping(path = "/registrarPlanManejoAprobado")
    @ApiOperation(value = "registrarPlanManejoAprobado", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarPlanManejoAprobado(@RequestBody PlanManejoAprobadoRequest request) {
        log.info("PlanManejoController - registrarPlanManejoAprobado", request.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = planManejoService.registrarPlanManejoAprobado(request);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - registrarPlanManejoAprobado", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("PlanManejoController -RegistrarPlanManejo", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    @PostMapping(path = "/listarPlanManejo")
    @ApiOperation(value = "listarPlanManejo por idContrato", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity<PlanManejoEntity>> ListarPlanManejo(
            @RequestBody PlanManejoEntity planManejoEntity) {
        log.info("PlanManejoController - ListarPlanManejo", planManejoEntity.toString());
        ResultClassEntity<PlanManejoEntity> response = new ResultClassEntity<>();
        try {
            response = planManejoService.ListarPlanManejo(planManejoEntity);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - ListarPlanManejo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - ListarPlanManejo", "Ocurrió un error :" + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Alexis Salgado 11-09-2021
     * @modificado: Alexis Salgado 20-09-2021
     * @descripción: {Listar/Filtrar Plan Manejo}
     * @param: Integer idPlanManejo
     * @param: Integer idTipoProceso
     * @param: Integer idTipoPlan
     * @param: Integer idContrato
     * @param: String  dniElaborador
     * @param: String  rucComunidad
     * @param: String  rucComunidad
     * @param: String  rucComunidad
     */
    @GetMapping(path = "")
    @ApiOperation(value = "Listar y/o Buscar(Filtrar) PlanManejo", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public Pageable<List<PlanManejoEntity>> filtrar(@RequestParam(required = false) Integer idPlanManejo, //
            @RequestParam(required = false) Integer idTipoPlan, //
            @RequestParam(required = false) String dniElaborador, //
            @RequestParam(required = false) String nombreTitular, //
            @RequestParam(required = false) String codigoEstado,
            @RequestParam(required = false, defaultValue = "1") Long pageNumber, //
            @RequestParam(required = false, defaultValue = "10") Long pageSize,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false, defaultValue = "DESC") String sortType,
            @RequestParam(required = false) String tituloHabilitante,
            @RequestParam(required = false) Integer numPMAprobado,
            @RequestParam(required = false) String listaContrato,
            @RequestParam(required = false) Boolean cites
            ) throws Exception {
                log.info("PlanManejoController - filtrar", idPlanManejo, idTipoPlan, listaContrato);

        Page p = new Page(pageNumber, pageSize, sortField, sortType);
        try {
            Pageable<List<PlanManejoEntity>> response = planManejoService.filtrar(idPlanManejo,
                    idTipoPlan, dniElaborador, nombreTitular, codigoEstado,
                    tituloHabilitante, numPMAprobado, listaContrato,cites, p);
            log.info("PlanManejoController - filtrar", "Proceso realizado correctamente");
            return response;

        } catch (Exception e) {
            log.error("PlanManejoController - filtrar", "Ocurrió un error :" + e.getMessage());
            throw new Exception(e);
        }
    }

    /**
     * @autor: Abner Valdez H.  02-11-2023
     * @modificado:
     * @descripción: {Listar/Filtrar Plan Manejo aprobado}
     * @param: Integer idPlanManejo
     * @param: Integer idTipoProceso
     * @param: Integer idTipoPlan
     * @param: Integer tituloHabilitante
     * @param: String  dniElaborador
     * @param: String  nombreTitular
     * @param: String  numResolucion
     * @param: String  ubigeo
     */
    @GetMapping(path = "listarPlanManejoAprobado")
    @ApiOperation(value = "Listar y/o Buscar(Filtrar) PlanManejo", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public Pageable<List<PlanManejoEntity>> listarPlanManejoAprobado(@RequestParam(required = false) Integer idPlanManejo, //
            @RequestParam(required = false) Integer idTipoProceso, //
            @RequestParam(required = false) Integer idTipoPlan, //
            @RequestParam(required = false) String codigoEstado, //
            @RequestParam(required = false) String dniElaborador, //
            @RequestParam(required = false) String rucComunidad, //
            @RequestParam(required = false) String nombreTitular,
            @RequestParam(required = false) Integer idAutoridadDependencia, //
            @RequestParam(required = false, defaultValue = "1") Long pageNumber, //
            @RequestParam(required = false, defaultValue = "10") Long pageSize,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false, defaultValue = "DESC") String sortType,
            @RequestParam(required = false) String tituloHabilitante,
            @RequestParam(required = false) String numResolucion,
            @RequestParam(required = false) String ubigeo, HttpServletRequest request
            ) throws Exception {
                log.info("PlanManejoController - listarPlanManejoAprobado", idPlanManejo, idTipoProceso, idTipoPlan, idAutoridadDependencia);

        Page p = new Page(pageNumber, pageSize, sortField, sortType);
        try {
            String token =  request.getHeader("Authorization");
            Pageable<List<PlanManejoEntity>> response = planManejoService.listarPlanManejoAprobado(idPlanManejo,codigoEstado, idTipoProceso,
                    idTipoPlan, dniElaborador, rucComunidad, nombreTitular,
                    tituloHabilitante, numResolucion, ubigeo, idAutoridadDependencia,token, p);
            log.info("PlanManejoController - listarPlanManejoAprobado", "Proceso realizado correctamente");
            return response;

        } catch (Exception e) {
            log.error("PlanManejoController - listarPlanManejoAprobado", "Ocurrió un error :" + e.getMessage());
            throw new Exception(e);
        }
    }
    /**
     * @autor: JaquelineDB [15-09-2021]
     * @modificado:
     * @descripción: {Guardar estado del plan de manejo}
     * @param:PlanManejoEstadoEntity
     */
    @PostMapping(path = "/registrarEstadoPlanManejo")
    @ApiOperation(value = "registra rEstado Plan Manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> registrarEstadoPlanManejo(@RequestBody List<PlanManejoEstadoEntity> obj) {
        ResultClassEntity result = new ResultClassEntity();
        log.info("PlanManejoController - registrarEstadoPlanManejo", obj.toString());
        try {
            result = planManejoService.registrarEstadoPlanManejo(obj);
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - registrarEstadoPlanManejo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - registrarEstadoPlanManejo"+"Ocurrió un error : " + e.getMessage());
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

    /**
     * @autor: JaquelineDB [15-09-2021]
     * @modificado:
     * @descripción: {actualizar estado del plan de manejo}
     * @param:PlanManejoEstadoEntity
     */
    @PostMapping(path = "/actualizarEstadoPlanManejo")
    @ApiOperation(value = "actualizar rEstado Plan Manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> actualizarEstadoPlanManejo(@RequestBody PlanManejoEstadoEntity obj) {
        ResultClassEntity result = new ResultClassEntity();
        log.info("PlanManejoController - actualizarEstadoPlanManejo", obj.toString());
        try {
            result = planManejoService.actualizarEstadoPlanManejo(obj);
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - actualizarEstadoPlanManejo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - actualizarEstadoPlanManejo"+"Ocurrió un error : " + e.getMessage());
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }
    
    /**
     * @autor: Abner Valdez H. [10-11-2023]
     * @modificado: 
     * @descripción: {actualizar estado del plan de manejo aprobado}
     * @param:PlanManejoEstadoEntity
     */
    @PostMapping(path = "/actualizarEstadoPlanManejoAprobado")
    @ApiOperation(value = "actualizar rEstado Plan Manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> actualizarEstadoPlanManejoAprobado(@RequestBody PlanManejoEstadoEntity obj) {
        ResultClassEntity result = new ResultClassEntity();
        log.info("PlanManejoController - actualizarEstadoPlanManejoAprobado", obj.toString());
        try {
            result = planManejoService.actualizarEstadoPlanManejoAprobado(obj);
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - actualizarEstadoPlanManejoAprobado", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - actualizarEstadoPlanManejoAprobado"+"Ocurrió un error : " + e.getMessage());
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

     /**
     * @autor: Abner Valdez H. [10-11-2023]
     * @modificado: 
     * @descripción: {actualizar estados del plan de manejo aprobado detalle (Archivos y geometrias) }
     * @param:PlanManejoEstadoEntity
     */
    @PostMapping(path = "/actualizarEstadoPlanManejoDetalle")
    @ApiOperation(value = "actualizar rEstado Plan Manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> actualizarEstadoPlanManejoDetalle(@RequestBody PlanManejoEstadoEntity obj) {
        ResultClassEntity result = new ResultClassEntity();
        log.info("PlanManejoController - actualizarEstadoPlanManejoDetalle", obj.toString());
        try {
            result = planManejoService.actualizarEstadoPlanManejoDetalle(obj);
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - actualizarEstadoPlanManejoDetalle", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - actualizarEstadoPlanManejoDetalle"+"Ocurrió un error : " + e.getMessage());
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }
    /**
     * @autor: Rafael AZ [27-03-2023]
     * @modificado:
     * @descripción: {actualizar estado del plan de manejo TH}
     * @param:PlanManejoEstadoEntity
     */
    @PostMapping(path = "/actualizarEstadoPlanManejoTH")
    @ApiOperation(value = "actualizar Estado Plan Manejo TH", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> actualizarEstadoPlanManejoTH(@RequestBody PlanManejoEstadoEntity obj) {
        ResultClassEntity result = new ResultClassEntity();
        log.info("PlanManejoController - actualizarEstadoPlanManejoTH", obj.toString());
        try {
            result = planManejoService.actualizarEstadoPlanManejoTH(obj);
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - actualizarEstadoPlanManejoTH", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - actualizarEstadoPlanManejoTH"+"Ocurrió un error : " + e.getMessage());
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

    /**
     * @autor: Jason Retamozo [30-03-2022]
     * @modificado:
     * @descripción: {listar informacion del plan de manejo de un titular ingresando
     *               nro y tipo de documento}
     * @param:PlanManejoEntity
     */
    @GetMapping(path = "/obtenerPlanesManejoTitular")
    @ApiOperation(value = "Informacion de Plan por nro documento y tipo documento de Titular", authorizations = {
            @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultEntity<PlanManejoEntity>> obtenerPlanesManejoTitular(
            @RequestParam(defaultValue = "") String nroDocumento,
            @RequestParam(defaultValue = "") String tipoDocumento) throws Exception {
        ResultEntity<PlanManejoEntity> result = new ResultEntity<PlanManejoEntity>();
        log.info("PlanManejoController - obtenerPlanesManejoTitular", nroDocumento.toString(), tipoDocumento.toString());
        try {
            result = planManejoService.obtenerPlanesManejoTitular(nroDocumento, tipoDocumento);
            if (!result.getIsSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - obtenerPlanesManejoTitular", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - obtenerPlanesManejoTitular",
                    "Ocurrió un error al obtener en: " + e.getMessage());
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

    /**
     * @autor: Jason Retamozo [17-03-2022]
     * @modificado:
     * @descripción: {listar informacion del plan de manejo}
     * @param:PlanManejoInformacionEntity
     */
    @GetMapping(path = "/obtenerInformacionPlan")
    @ApiOperation(value = "Informacion de Plan por IdPlanManejo y tipoPlan", authorizations = {
            @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultEntity<PlanManejoInformacionEntity>> obtenerInformacionPlan(
            @RequestParam(defaultValue = "0") Integer idPlanManejo,
            @RequestParam(defaultValue = "") String tipoPlan) throws Exception {
        ResultEntity<PlanManejoInformacionEntity> result = new ResultEntity<PlanManejoInformacionEntity>();
        log.info("PlanManejoController - obtenerInformacionPlan", idPlanManejo.toString(), tipoPlan.toString());
        try {
            result = planManejoService.obtenerInformacionPlan(idPlanManejo, tipoPlan);
            if (!result.getIsSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - obtenerInformacionPlan", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - obtenerInformacionPlan"+"Ocurrió un error : " + e.getMessage());
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }


    }

    /**
     * @autor: JaquelineDB [15-09-2021]
     * @modificado:
     * @descripción: {listar estado del plan de manejo}
     * @param:PlanManejoEstadoEntity
     */
    @PostMapping(path = "/listarEstadoPlanManejo")
    @ApiOperation(value = "listar rEstado Plan Manejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultEntity<PlanManejoEstadoEntity>> listarEstadoPlanManejo(
            @RequestBody PlanManejoEstadoEntity obj) {
        ResultEntity<PlanManejoEstadoEntity> result = new ResultEntity<PlanManejoEstadoEntity>();
        log.info("PlanManejoController - listarEstadoPlanManejo", obj.toString());
        try {
            result = planManejoService.listarEstadoPlanManejo(obj);
            if (!result.getIsSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - listarEstadoPlanManejo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - listarEstadoPlanManejo"+"Ocurrió un error : " + e.getMessage());
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

    @GetMapping(path = "/DatosGeneralesPlan")
    @ApiOperation(value = "DatosGeneralesPlan por IdPlanManejo", authorizations = {
            @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity<PlanManejoDto>> DatosGeneralesPlan(
            @RequestParam(defaultValue = "0") Integer idPlanManejo) {
                log.info("PlanManejoController - DatosGeneralesPlan", idPlanManejo.toString());
        ResultClassEntity<PlanManejoDto> response = new ResultClassEntity<>();
        try {
            response = planManejoService.DatosGeneralesPlan(idPlanManejo);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - DatosGeneralesPlan", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - DatosGeneralesPlan"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/registrarArchivoPlanManejo")
    @ApiOperation(value = "registrarArchivoPlanManejo", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarArchivoPlanManejo(
            @RequestParam(required = false) Integer idPlanManejoArchivo,
            @RequestParam(required = false) Integer idUsuarioRegistro,
            @RequestParam(required = false) Integer idPlanManejo,
            @RequestParam(required = false) String codTipo,
            @RequestParam(required = false) String codTipoDocumento,
            @RequestParam(required = false) String subCodTipo,
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String numeroDocumento,
            @RequestParam(required = false) String observacion) {
        log.info("PlanManejoController - registrarArchivoPlanManejo", idPlanManejoArchivo.toString(), idUsuarioRegistro.toString(),
        idPlanManejo.toString(), codTipo.toString(), codTipoDocumento.toString(), subCodTipo.toString(), file.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();
        try {

            response = planManejoService.registrarArchivoPlanManejo(idPlanManejoArchivo, idUsuarioRegistro,
                    idPlanManejo, codTipo, codTipoDocumento, subCodTipo, file,codigo,numeroDocumento,observacion);

                    if (!response.getSuccess()) {
                        return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
                    } else {
                        log.info("PlanManejoController - registrarArchivoPlanManejo", "Proceso realizado correctamente");
                        return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
                    }
            // return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
        } catch (Exception e) {
            log.error("PlanManejoController - registrarArchivoPlanManejo", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, e.getMessage(), Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: IVAN MINAYA [15-09-2021]
     * @modificado:
     * @descripción: {listar por filtro Plan Manejo Archivo}
     * @param:PlanManejoEstadoEntity
     */
    @PostMapping(path = "/listarPorFiltroPlanManejoArchivo")
    @ApiOperation(value = "listarPorFiltroPlanManejoArchivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarPorFiltroPlanManejoArchivo(@RequestBody PlanManejoArchivoEntity obj) {
        log.info("PlanManejoController - listarPorFiltroPlanManejoArchivo", obj.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = planManejoService.ListarPorFiltroPlanManejoArchivo(obj);
            log.info("PlanManejoController - listarPorFiltroPlanManejoArchivo", "Proceso realizado correctamente");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - listarPorFiltroPlanManejoArchivo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception Ex) {
            log.error("PlanManejoController - listarPorFiltroPlanManejoArchivo", "Ocurrió un error: " + Ex.getMessage() );
            
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

    /**
     * @autor: Rafael Azaña 15-02-2022
     * @modificado:
     * @descripción: {Obtener Archivo Consolidado Anexos PMFIC}
     * @param: Integer idPlanManejo
     */
    @GetMapping(path = "/consolidadoAnexosPMFIC")
    @ApiOperation(value = "Obtener Archivo consolidadoAnexosPMFIC", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> consolidadoAnexosPMFIC(
            @RequestParam(required = true) Integer idPlanManejo)
            throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PlanManejoController - consolidadoAnexosPMFIC", idPlanManejo);
        try {

            ByteArrayResource bytes = planManejoService.consolidadoAnexosPMFIC(idPlanManejo);
            log.info("Service - consolidado: Proceso realizado correctamente");
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("consolidadoAnexosPMFIC.docx");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el consolidado del Plan de Manejo Intermedio - PMFIC.");
            log.error("Service - Se descargo los anexos de PMFIC correctamente");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - consolidadoAnexosPMFIC", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("Service - obtener: Ocurrió un error: {}"+ e.getMessage());
            throw new Exception(e);
        }
    }

    /**
     * @autor: Rafael Azaña 09-03-2022
     * @modificado:
     * @descripción: {Obtener Archivo Consolidado Anexos PMFIC PDF}
     * @param: Integer idPlanManejo
     */
    @GetMapping(path = "/pdf/consolidadoAnexosPMFIC")
    @ApiOperation(value = "Obtener Archivo consolidadoAnexosPMFIC", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> consolidadoAnexosPMFIC_PDF(
            @RequestParam(required = true) Integer idPlanManejo)
            throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PlanManejoController - consolidadoAnexosPMFIC_PDF", idPlanManejo);
        try {

            ByteArrayResource bytes = archivoPDFPMFICANEXOService.consolidadoPMFICANEXO_PDF(idPlanManejo);
            log.info("Service - consolidado: Proceso realizado correctamente");
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("consolidadoAnexosPMFIC.docx");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el consolidado del Plan de Manejo Intermedio - PMFIC.");
            log.error("Service - Se descargo los anexos de PMFIC correctamente");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - consolidadoAnexosPMFIC_PDF", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - consolidadoAnexosPMFIC_PDF","Ocurrió un error : "+ e.getMessage());
            throw new Exception(e);
        }
    }


    /**
     * @autor: Rafael Azaña 09-03-2022
     * @modificado:
     * @descripción: {Obtener Archivo Consolidado Anexos POPAC PDF}
     * @param: Integer idPlanManejo
     */
    @GetMapping(path = "/pdf/consolidadoAnexosPOPAC")
    @ApiOperation(value = "Obtener Archivo consolidadoAnexosPOPAC", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> consolidadoAnexosPOPAC_PDF(
            @RequestParam(required = true) Integer idPlanManejo)
            throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PlanManejoController - consolidadoAnexosPOPAC_PDF", idPlanManejo);
        try {

            ByteArrayResource bytes = archivoPDFPOPACANEXOService.consolidadoPOPACANEXO_PDF(idPlanManejo);
            log.info("Service - consolidado: Proceso realizado correctamente");
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("consolidadoAnexosPOPAC.docx");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el consolidado del  - POPAC.");
            log.error("Service - Se descargo los anexos de POPAC correctamente");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - consolidadoAnexosPOPAC_PDF", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - consolidadoAnexosPOPAC_PDF"+"Ocurrió un error : "+ e.getMessage());
            throw new Exception(e);
        }
    }

    /**
     * @autor: Rafael Azaña 15-02-2022
     * @modificado:
     * @descripción: {Obtener Archivo Consolidado Anexos POPAC}
     * @param: Integer idPlanManejo
     */
    @GetMapping(path = "/consolidadoAnexosPOPAC")
    @ApiOperation(value = "Obtener Archivo consolidadoAnexosPOPAC", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> consolidadoAnexosPOPAC(
            @RequestParam(required = true) Integer idPlanManejo)
            throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PlanManejoController - consolidadoAnexosPOPAC", idPlanManejo);
        try {

            ByteArrayResource bytes = planManejoService.consolidadoAnexosPOPAC(idPlanManejo);
            log.info("Service - consolidado: Proceso realizado correctamente");
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("consolidadoAnexosPOPAC.docx");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el consolidado del Plan de Manejo Intermedio - POPAC.");
            log.error("Service - Se descargo los anexos de POPAC correctamente");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - consolidadoAnexosPOPAC", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - consolidadoAnexosPOPAC", "Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }

    /**
     * @autor: Rafael Azaña 11-02-2022
     * @modificado:
     * @descripción: {Obtener Archivo Consolidado POPAC}
     * @param: Integer idPlanManejo
     */
    /*
    @GetMapping(path = "/consolidadoPOPAC")
    @ApiOperation(value = "Obtener Archivo consolidadoPOPAC", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> consolidadoPOPAC(@RequestParam(required = true) Integer idPlanManejo)
            throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PlanManejoController - consolidadoPOPAC", idPlanManejo);
        try {

            ByteArrayResource bytes = planManejoService.consolidadoPOPAC(idPlanManejo);
            log.info("Service - consolidado: Proceso realizado correctamente");
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("consolidadoPOPAC.docx");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el consolidado del Plan Operativo PMFI en comunidades campesinas y nativas ");
            log.error("Service - Se descargo el consolidado POPAC correctamente");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - consolidadoPOPAC", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("PlanManejoController - consolidadoPOPAC", "Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }*/

    /**
     * @autor: Rafael Azaña 30-12-2021
     * @modificado:
     * @descripción: {Obtener Archivo Consolidado PFCR}
     * @param: Integer idPlanManejo
     */
    @GetMapping(path = "/consolidadoPFCR")
    @ApiOperation(value = "Obtener Archivo consolidadoPFCR", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> consolidadoPFCR(@RequestParam(required = true) Integer idPermisoForestal)
            throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PlanManejoController - consolidadoPFCR", idPermisoForestal);
        try {

            ByteArrayResource bytes = planManejoService.consolidadoPFCR(idPermisoForestal);
            log.info("Service - consolidado: Proceso realizado correctamente");
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("consolidadoPFCR.docx");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el consolidado de Permisos Forestales - PFCR.");
            log.error("Service - Se descargo el PFCR correctamente");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - consolidadoPFCR", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }

        } catch (Exception e) {
            log.error("PlanManejoController - consolidadoPFCR", "Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }


    @PostMapping(path = "/eliminarPlanManejoArchivo")
    @ApiOperation(value = "eliminarPlanManejoArchivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity eliminarPlanManejoArchivo(@RequestBody PlanManejoArchivoDto request) {
        log.info("PlanManejoController - eliminarPlanManejoArchivo", request.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = planManejoService.eliminarPlanManejoArchivo(request);
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - ListarPlanManejo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception Ex) {
            log.error("PlanManejoController - eliminarPlanManejoArchivo", "Ocurrió un error: ");
            
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

    @PostMapping(path = "/obtenerPlanManejoArchivo")
    @ApiOperation(value = "obtenerPlanManejoArchivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity obtenerPlanManejoArchivo(@RequestBody PlanManejoArchivoDto request) {
        log.info("PlanManejoController - obtenerPlanManejoArchivo", request.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = planManejoService.obtenerPlanManejoArchivo(request);
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - obtenerPlanManejoArchivo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception Ex) {
            log.error("PlanManejoController - obtenerPlanManejoArchivo", "Ocurrió un error: ");
            
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

    @PostMapping(path = "/actualizarPlanManejoArchivo")
    @ApiOperation(value = "actualizarPlanManejoArchivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity actualizarPlanManejoArchivo(@RequestBody PlanManejoArchivoDto request) {
        log.info("PlanManejoController - actualizarPlanManejoArchivo", request.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = planManejoService.actualizarPlanManejoArchivo(request);
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - actualizarPlanManejoArchivo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception Ex) {
            log.error("PlanManejoController - actualizarPlanManejoArchivo", "Ocurrió un error: ");
            
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

    @PostMapping(path = "/actualizarPlanManejoArchivoLista")
    @ApiOperation(value = "actualizarPlanManejoArchivoLista", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity actualizarPlanManejoArchivoLista(@RequestBody List<PlanManejoArchivoDto> request) {
        log.info("PlanManejoController - actualizarPlanManejoArchivoLista", request.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = planManejoService.actualizarPlanManejoArchivoLista(request);
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - actualizarPlanManejoArchivoLista", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception Ex) {
            log.error("PlanManejoController - actualizarPlanManejoArchivoLista", "Ocurrió un error: ");
            
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }



    @GetMapping(path = "/listarPlanManejoContrato")
    @ApiOperation(value = "listarPlanManejoContrato ", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity<PlanManejoObtenerContrato>> listarPlanManejoContrato(
            @RequestParam(required = false) Integer idPlanManejo) {
        log.info("Listar listarPlanManejoContrato: {}", idPlanManejo);
        ResultClassEntity<PlanManejoObtenerContrato> response = new ResultClassEntity<>();
        log.info("PlanManejoController - listarPlanManejoContrato", idPlanManejo);
        try {
            response = planManejoService.listarPlanManejoContrato(idPlanManejo);
            if (response.getSuccess()) {
                log.info("PlanManejoController - listarPlanManejoContrato", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - listarPlanManejoContrato", "Ocurrió un error :"+ e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/guardarPlanManejoArchivo")
    @ApiOperation(value = "guardarPlanManejoArchivo", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity registrarPlanManejoEvaluacionArchivo(
            @RequestParam(name = "file", required = false) MultipartFile file,
            @RequestParam(required = false) Integer idPlanManejoArchivo,
            @RequestParam(required = false) Integer idUsuario,
            @RequestParam(required = false) String idTipoDocumento,
            @RequestParam(required = false) Integer idArchivo,
            @RequestParam(required = false) String asunto,
            @RequestParam(required = false) String descripcion) {
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();
        log.info("PlanManejoController - registrarPlanManejoEvaluacionArchivo", idPlanManejoArchivo.toString());
        try {
            PlanManejoArchivoDto archivoDto = new PlanManejoArchivoDto();
            archivoDto.setIdPlanManejoArchivo(idPlanManejoArchivo);
            archivoDto.setIdUsuarioModificacion(idUsuario);
            archivoDto.setIdTipoDocumento(idTipoDocumento);
            archivoDto.setIdArchivo(idArchivo);
            archivoDto.setAsunto(asunto);
            archivoDto.setDescripcion(descripcion);

            response = planManejoService.guardarArchivoPlanManejoArchivo(archivoDto, file);
            log.info("PlanManejoEvaluacion - registrarPlanManejoEvaluacionArchivo", "Proceso realizado correctamente");
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoEvaluacion - registrarPlanManejoEvaluacionArchivo"+"Ocurrió un error :" + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/obtenerPlanManejo")
    @ApiOperation(value = "obtenerPlanManejo", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultEntity> listarPlanManejoEvaluacionIter(
            @RequestBody PlanManejoDto planManejoEvaluacionIterDto) {
        log.info("PlanManejoController - listarPlanManejoEvaluacionIter", planManejoEvaluacionIterDto);
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = planManejoService.ObtenerPlanManejo(planManejoEvaluacionIterDto);
            
            if (result.getSuccess()) {
                log.info("PlanManejoController - listarPlanManejoEvaluacionIter", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - ObtenerPlanManejo", "Ocurrió un error :"+ e.getMessage());

            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            result.setStackTrace(Arrays.toString(e.getStackTrace()));
           
            return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping(path = "/actualizarPlanManejoEstado")
    @ApiOperation(value = "actualizar Plan Manejo codigo estado", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> actualizarPlanManejoEstado(@RequestBody PlanManejoDto obj) {
        ResultClassEntity result = new ResultClassEntity();
        log.info("PlanManejoController - actualizarPlanManejoEstado", obj.toString());
        try {
            PGMFEnvioCorreo request = new PGMFEnvioCorreo();
            request.setIdPlanManejo(obj.getIdPlanManejo());
            request.setIdUsuario(obj.getIdUsuarioRegistro());
            request.setTipoPlan(obj.getTipoPlanManejo());
            result = planManejoService.actualizarPlanManejoEstado(request);
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - actualizarPlanManejoEstado", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - actualizarPlanManejoEstado"+"Ocurrió un error : " + e.getMessage());
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);

        }
    }

    @PostMapping(path = "/obtenerPlanManejoDetalleContrato")
    @ApiOperation(value = "obtenerPlanManejoDetalleContrato", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity obtenerPlanManejoDetalleContrato(@RequestBody PlanManejoArchivoDto filtro) {
        log.info("PlanManejoController - obtenerPlanManejoDetalleContrato", filtro.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = planManejoService.obtenerPlanManejoDetalleContrato(filtro);
            
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - obtenerPlanManejoDetalleContrato", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - obtenerPlanManejoDetalleContrato", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Rafael Azaña [03-12-2021]
     * @descripción: {Listar plan manejo archivo}
     * @param: PlanManejoArchivoDto
     * @return: ResponseEntity<ResponseVO>
     */

    @PostMapping(path = "/listarPlanManejoListar")
    @ApiOperation(value = "Listar PlanManejoListar", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<PlanManejoArchivoDto>> listarPlanManejoListar(
            @RequestParam(required = false) Integer idPlanManejo,
            @RequestParam(required = false) Integer idArchivo,
            @RequestParam(required = false) String tipoDocumento,
            @RequestParam(required = false) String codigoProceso,
            @RequestParam(required = false) String extension) {

        try {
            log.info("PlanManejoController - listarPlanManejoListar", "Proceso realizado correctamente");
            return planManejoService.listarPlanManejoListar(idPlanManejo, idArchivo, tipoDocumento, codigoProceso,
                    extension);
        } catch (Exception ex) {

            ResultClassEntity<List<PlanManejoArchivoDto>> result = new ResultClassEntity<>();
            log.error("ProteccionBosqueController - listarPlanManejoListar", "Ocurrió un error en: " + ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    @PostMapping(path = "/PlanManejoArchivoEntidad")
    @ApiOperation(value = "Listar PlanManejoListar", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado"), @ApiResponse(code = 403, message = "No autorizado") })
    public ResultClassEntity<List<PlanManejoArchivoDto>> PlanManejoArchivoEntidad(
            @RequestParam(required = true) Integer idPlanManejoArchivo) {
        log.info("PlanManejoController - PlanManejoArchivoEntidad", idPlanManejoArchivo.toString());
        try {
            log.info("PlanManejoController - PlanManejoArchivoEntidad", "Proceso realizado correctamente");
            return planManejoService.PlanManejoArchivoEntidad(idPlanManejoArchivo);
        } catch (Exception ex) {

            ResultClassEntity<List<PlanManejoArchivoDto>> result = new ResultClassEntity<>();
            log.error("ProteccionBosqueController - PlanManejoArchivoEntidad",
                    "Ocurrió un error en: " + ex.getMessage());
            
            result.setSuccess(false);
            result.setData(null);
            return result;
        }
    }

    /**
     * @autor: Danny Nazario [17-12-2021]
     * @descripción: {Listar Plan Manejo Anexo Archivo}
     * @param: PlanManejoArchivoEntity
     * @return: ResponseEntity<ResponseVO>
     */
    @PostMapping(path = "/listarPlanManejoAnexoArchivo")
    @ApiOperation(value = "listarPlanManejoAnexoArchivo", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity<PlanManejoArchivoEntity>> listarOtorgamientoArchivo(
            @RequestBody PlanManejoArchivoEntity filtro) {
        log.info("PlanManejoController - listarOtorgamientoArchivo", filtro.toString());
        ResultClassEntity<PlanManejoArchivoEntity> response = new ResultClassEntity<>();
        try {
            response = planManejoService.listarPlanManejoAnexoArchivo(filtro);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - listarOtorgamientoArchivo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - listarOtorgamientoArchivo"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Danny Nazario [29-03-2022]
     * @descripción: {Registrar Plan Manejo Contrato}
     * @param: PlanManejoContratoEntity
     * @return: ResponseEntity<ResponseVO>
     */
    @PostMapping(path = "/registrarPlanManejoContrato")
    @ApiOperation(value = "registrarPlanManejoContrato", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity<PlanManejoContratoEntity>> registrarPlanManejoContrato(
            @RequestBody PlanManejoContratoEntity obj) {
        log.info("PlanManejoController - registrarPlanManejoContrato", obj.toString());
        ResultClassEntity<PlanManejoContratoEntity> response = new ResultClassEntity<>();
        try {
            response = planManejoService.registrarPlanManejoContrato(obj);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - registrarPlanManejoContrato", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - registrarPlanManejoContrato"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/obtenerPlanManejoContrato")
    @ApiOperation(value = "obtenerPlanManejoContrato", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity obtenerPlanManejoContrato(
            @RequestBody PlanManejoContratoEntity planManejoContratoEntity) {
        log.info("PlanManejoController - obtenerPlanManejoContrato: {}", planManejoContratoEntity);

        ResultClassEntity response = new ResultClassEntity();
        try {
            response = planManejoService.obtenerPlanManejoContrato(planManejoContratoEntity);
            
            if (response.getSuccess()) {
                log.info("PlanManejoController - obtenerPlanManejoContrato", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - obtenerPlanManejoContrato","Ocurrió un error :"+ e.getMessage());

            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping(path = "/obtenerPlanManejoAprobadoContrato")
    @ApiOperation(value = "obtenerPlanManejoAprobadoContrato", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity obtenerPlanManejoAprobadoContrato(@RequestBody PlanManejoContratoEntity planManejoContratoEntity,HttpServletRequest request) {
        log.info("PlanManejoController - obtenerPlanManejoAprobadoContrato: {}", planManejoContratoEntity);
        ResultClassEntity response = new ResultClassEntity();
        try {
            String token =  request.getHeader("Authorization");
            response = planManejoService.obtenerPlanManejoAprobadoContrato(planManejoContratoEntity, token);
            
            if (response.getSuccess()) {
                log.info("PlanManejoController - obtenerPlanManejoAprobadoContrato", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - obtenerPlanManejoAprobadoContrato","Ocurrió un error :"+ e.getMessage());

            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping(path = "/validarNroPlanOperativo")
    @ApiOperation(value = "validarNroPlanOperativo", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity validarNroPlanOperativo(@RequestBody PlanManejoObtenerContrato request) {
        log.info("PlanManejoController - obtenerPlanManejoAprobadoContrato: {}", request);

        ResultClassEntity response = new ResultClassEntity();
        try {
            response = planManejoService.validarNroPlanOperativo(request);
            
            if (response.getSuccess()) {
                log.info("PlanManejoController - validarNroPlanOperativo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - obtenerPlanManejoAprobadoContrato","Ocurrió un error :"+ e.getMessage());

            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * @autor: Danny Nazario [13-01-2022]
     * @modificado: Danny Nazario [21-03-2022]
     * @descripción: {Listar PlanManejo Contrato por filtro}
     * @param: ParametroEntity
     * @return: ResponseEntity<ResponseVO>
     */
    @PostMapping(path = "/listarPorFiltroPlanManejoContrato")
    @ApiOperation(value = "listarPorFiltroPlanManejoContrato", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity<OtorgamientoEntity>> listarPorFiltroPlanManejoContrato(
            @RequestBody ContratoDto request) {
        log.info("PlanManejoController - listarPorFiltroPlanManejoContrato", request);
        ResultClassEntity<OtorgamientoEntity> response = new ResultClassEntity<>();
        try {
            response = planManejoService.listarPorFiltroPlanManejoContrato(request);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - listarPorFiltroPlanManejoContrato", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - listarPorFiltroPlanManejoContrato",
                    "Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/listarPorPlanManejoTipoBosque")
    @ApiOperation(value = "listarPorPlanManejoTipoBosque", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarPorPlanManejoTipoBosque(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo,
            @RequestParam("tipoPlan") String tipoPlan) {

        ResultClassEntity response = new ResultClassEntity();
        log.info("PlanManejoController - ListarPlanManejo", idPlanDeManejo.toString(), tipoPlan.toString());
        try {
            response = planManejoService.listarPorPlanManejoTipoBosque(idPlanDeManejo, tipoPlan);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - listarPorPlanManejoTipoBosque", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - listarPorPlanManejoTipoBosque"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/listarPorPlanManejoBloqueQuinquenal")
    @ApiOperation(value = "listarPorPlanManejoBloqueQuinquenal", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity listarPorPlanManejoBloqueQuinquenal(
            @RequestParam("idPlanDeManejo") Integer idPlanDeManejo) {

        ResultClassEntity response = new ResultClassEntity();
        log.info("PlanManejoController - ListarPlanManejoBloqueQuinquenal", idPlanDeManejo.toString());
        try {
            response = planManejoService.listarPorPlanManejoBloqueQuinquenal(idPlanDeManejo);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - listarPorPlanManejoBloqueQuinquenal", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - listarPorPlanManejoBloqueQuinquenal"+"Ocurrió un error : " + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/ListarTabsRegistrado")
    @ApiOperation(value = "ListarTabsRegistrado", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public pe.gob.serfor.mcsniffs.entity.ResponseEntity ListarTabsRegistrado(@RequestBody RegistroTabEntity param) {
        log.info("PlanManejoController - ListarTabsRegistrado", param.toString());
        try {
            log.info("PlanManejoController - ListarTabsRegistrado", "Proceso realizado correctamente");
            return new pe.gob.serfor.mcsniffs.entity.ResponseEntity(true, "ok",
                    planManejoService.listarTabsRegistrados(param));
        } catch (Exception e) {
            log.error(e.getMessage());
            return new pe.gob.serfor.mcsniffs.entity.ResponseEntity(false, e.getMessage(), null);
        }
    }

    @GetMapping(path = "/descargarFormatoPlantacionesForestales")
    @ApiOperation(value = "descargarFormatoPlantacionesForestales", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> descargarFormatoPlantacionesForestales() throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PlanManejoController - descargarFormatoPlantacionesForestales");
        try {
            ByteArrayResource bytes = planManejoService.descargarFormatoPlantacionesForestales();
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("FormatoPlantacionesForestales.docx");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se genero el archivo.");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - descargarFormatoPlantacionesForestales", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - descargarFormatoPlantacionesForestales", "Ocurrió un error: {}"+ e.getMessage());
            throw new Exception(e);
        }
    }

    @GetMapping(path = "/descargarPlantillaFormatoFiscalizacion2")
    @ApiOperation(value = "descargarPlantillaFormatoFiscalizacion2", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> descargarPlantillaFormatoFiscalizacion2() throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PlanManejoController - descargarPlantillaFormatoFiscalizacion2");
        try {
            ByteArrayResource bytes = planManejoService.descargarPlantillaFormatoFiscalizacion2();
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("PlantillaFormatoFiscalizacion2.docx");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se genero el archivo.");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - descargarPlantillaFormatoFiscalizacion2", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - descargarPlantillaFormatoFiscalizacion2", "Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }

    /**
     * @autor: Jason Retamozo [21-02-2022]
     * @creado:
     * @descripción: { Consolidado PMFIC resumido para pruebas PDF}
     * @param:PlanManejoEstadoEntity
     */
    @GetMapping(path = "/consolidadoPMFIC_resumido")
    @ApiOperation(value = "Obtener Archivo consolidadoPPMFIC resumido", authorizations = {
            @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> consolidadoPMFIC_resumido(
            @RequestParam(required = true) Integer idPlanManejo) throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PlanManejoController - consolidadoPMFIC_resumido", idPlanManejo);
        try {

            ByteArrayResource bytes = planManejoService.consolidadoPMFIC_Resumido(idPlanManejo);
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("consolidadoPMFC.pdf");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el consolidado del Plan Manejo Forestal Intermedio - PMFIC.");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - consolidadoPMFIC_resumido", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - consolidadoPMFIC_resumido", "Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }

    /**
     * @autor: Rafael Azaña [23-02-2022]
     * @creado:
     * @descripción: { Consolidado PMFIC resumido para pruebas PDF}
     * @param:PlanManejoEstadoEntity
     */
    @GetMapping(path = "/consolidadoPOPAC_resumido")
    @ApiOperation(value = "Obtener Archivo consolidadoPOPAC resumido", authorizations = {
            @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> consolidadoPOPAC_resumido(
            @RequestParam(required = true) Integer idPlanManejo) throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PlanManejoController - consolidadoPOPAC_resumido", idPlanManejo);
        try {

            ByteArrayResource bytes = planManejoService.consolidadoPOPAC_Resumido(idPlanManejo);
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("consolidadoPOPAC.pdf");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el consolidado del Plan Operativo PMFI en comunidades campesinas y nativas ");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - consolidadoPOPAC_resumido", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - consolidadoPOPAC_resumido", "Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }


    /**
     * @autor: Rafael Azaña [19-02-2022]
     * @modificado:
     * @descripción: { Consolidado PGMFA PDF}
     * @param:PlanManejoEstadoEntity
     */
    @GetMapping(path = "/pdf/consolidadoPGMFA")
    @ApiOperation(value = "Obtener Archivo consolidadoPGMFA resumido", authorizations = {
            @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> consolidadoPGMFA_PDF(@RequestParam(required = true) Integer idPlanManejo,
            HttpServletRequest request1)
            throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PlanManejoController - consolidadoPGMFA_PDF", idPlanManejo);
        try {
            String token = request1.getHeader("Authorization");
            ByteArrayResource bytes = archivoPDFPGMFAService.consolidadoPGMFA_PDF(idPlanManejo, token);
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("consolidadoPGMFA.pdf");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el consolidado del Plan General - PGMFA.");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - consolidadoPGMFA_PDF", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - consolidadoPGMFA_PDF", "Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }

    /**
     * @autor: Rafael Azaña / 18-03-2022
     * @modificado:
     * @descripción: { Consolidado DEMA PDF}
     * @param:PlanManejoEstadoEntity
     */
    @GetMapping(path = "/pdf/consolidadoDEMA")
    @ApiOperation(value = "Obtener Archivo consolidadoDEMA", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> consolidadoDEMA_PDF(@RequestParam(required = true) Integer idPlanManejo)
            throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("consolidadoDEMA_PDF: idPlanManejo:{},", idPlanManejo);
        log.info("PlanManejoController - consolidadoDEMA_PDF", idPlanManejo);
        try {

            ByteArrayResource bytes = archivoPDFDEMAService.consolidadoDEMA_PDF(idPlanManejo);
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("consolidadoDEMA.pdf");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el consolidado de la Declaracion de Manejo - DEMA correctamente.");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - consolidadoDEMA_PDF", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - consolidadoDEMA_PDF", "Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }

    /**
     * @autor: RAFAEL AZAÑA
     * @modificado:
     * @descripción: { Consolidado PMFIC PDF}
     * @param:PlanManejoEstadoEntity
     */
    @PostMapping(path = "/pdf/consolidadoPMFIC")
    @ApiOperation(value = "Obtener Archivo consolidadoPMFIC", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> consolidadoPMFIC_PDF(@RequestBody PmficReporte param,HttpServletRequest request1)
            throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PlanManejoController - consolidadoPMFIC_PDF", param.toString());
        try {
            String token = request1.getHeader("Authorization");
            ByteArrayResource bytes = archivoPDFPMFICService.consolidadoPMFIC_PDF(param, token);
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("consolidadoPMFIC.pdf");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el consolidado del Plan de Manejo Forestal Intermedio - PMFIC correctamente.");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - consolidadoPMFIC_PDF", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - consolidadoPMFIC_PDF", "Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }

    /**
     * @autor: RAFAEL AZAÑA
     * @modificado:
     * @descripción: { Consolidado POPAC PDF}
     * @param:PlanManejoEstadoEntity
     */
    @GetMapping(path = "/pdf/consolidadoPOPAC")
    @ApiOperation(value = "Obtener Archivo consolidadoPMFIC resumido", authorizations = {
            @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> consolidadoPOPAC_PDF(@RequestParam(required = true) Integer idPlanManejo,HttpServletRequest request1)
            throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PlanManejoController - consolidadoPOPAC_PDF", idPlanManejo);
        try {
            String token = request1.getHeader("Authorization");
            ByteArrayResource bytes = archivoPDFPOPACService.consolidadoPOPAC_PDF(idPlanManejo,token);
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("consolidadoPOPAC.pdf");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el consolidado del Plan Operativo - POPAC correctamente.");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - consolidadoPOPAC_PDF", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - consolidadoPOPAC_PDF", "Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }

    /**
     * @autor: Rafael Azaña [26-02-2022]
     * @modificado:
     * @descripción: { Consolidado POCC PDF}
     * @param:PlanManejoEstadoEntity
     */
    @GetMapping(path = "/pdf/consolidadoPOCC")
    @ApiOperation(value = "Obtener Archivo consolidadoPOCC resumido", authorizations = {
            @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> consolidadoPOCC_PDF(@RequestParam(required = true) Integer idPlanManejo
            , HttpServletRequest request1)
            throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PlanManejoController - consolidadoPOCC_PDF", idPlanManejo);
        try {
            String token = request1.getHeader("Authorization");
            ByteArrayResource bytes = archivoPDFPOCCService.consolidadoPOCC(idPlanManejo, token);
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("consolidadoPOCC.pdf");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el consolidado del POCC.");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - consolidadoPOCC_PDF", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - consolidadoPOCC_PDF", "Ocurrió un error :" + e.getMessage());
            throw new Exception(e);
        }
    }


    @PostMapping(path = "/descargarConsolidadoPGMF_PDF")
    @ApiOperation(value = "descargarConsolidadoPGMF_PDF", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> descargarConsolidadoPGMF_PDF(@RequestBody DescargarPGMFDto obj,
            HttpServletRequest request1) {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PlanManejoController - descargarConsolidadoPGMF_PDF "+obj.getIdPlanManejo(), obj.toString());
        try {
            String token = request1.getHeader("Authorization");
            ByteArrayResource bytes = archivoPGMFService.archivoConsolidadoPGMF(obj, token);
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("ConsolidadoPGMF.pdf");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el consolidado PGMF");
            if (!result.getSuccess()) {
                 log.info("PlanManejoController - descargarConsolidadoPGMF_PDF - BAD_REQUEST "+obj.getIdPlanManejo(), "Error");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - descargarConsolidadoPGMF_PDF - Proceso realizado correctamente"+obj.getIdPlanManejo(), "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - descargarConsolidadoPGMF_PDF"+"Ocurrió un error : "+obj.getIdPlanManejo()+"   " + e.getMessage());
            result.setInnerException(e.getMessage());
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

    @PostMapping(path = "/listarDivisionAdministrativa")
    @ApiOperation(value = "listarDivisionAdministrativa", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public pe.gob.serfor.mcsniffs.entity.ResponseEntity listarDivisionAdministrativa(
            @RequestBody DivisionAdministrativaEntity param) {
        log.info("PlanManejoController - listarDivisionAdministrativa", param.toString());
        try {
            log.info("PlanManejoController - listarDivisionAdministrativa", "Proceso realizado correctamente");
            return new pe.gob.serfor.mcsniffs.entity.ResponseEntity(true, "ok",
                    planManejoService.listarDivisionAdministrativa(param));
        } catch (Exception e) {
            log.error("PlanManejoController - plantillaInformeGeneral","Ocurrió un error : " + e.getMessage());
            return new pe.gob.serfor.mcsniffs.entity.ResponseEntity(false, e.getMessage(), null);
        }
    }

    /**
     * @autor: Abner Valdez [26-04-2022]
     * @descripción: {Listar plan manejo de Censo Forestal}
     * @param:
     * @return: ResponseEntity<ResponseVO>
     */
    @PostMapping(path = "/listarPlanManejoOfCensoForestal")
    @ApiOperation(value = "listarPlanManejoOfCensoForestal", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarPlanManejoOfCensoForestal(@RequestBody PlanManejoCensoForestalDto item) {
        ResultClassEntity result = new ResultClassEntity();
        log.info("PlanManejoController - listarPlanManejoOfCensoForestal", item.toString());
        try {
            result = planManejoService.listarPlanManejoOfCensoForestal(item);

            if (result.getSuccess()) {
                log.info("PlanManejoController - listarPlanManejoOfCensoForestal",
                        "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - listarPlanManejoOfCensoForestal"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(Constantes.STATUS_ERROR);
            result.setMessage(Constantes.MESSAGE_ERROR_500);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Ivan Minaya [06-10-2022]
     * @descripción: {obtener Contrato PlanManejo Por Filtro}
     * @param:
     * @return: ResponseEntity<ResponseVO>
     */
    @PostMapping(path = "/obtenerContratoPlanManejoPorFiltro")
    @ApiOperation(value = "obtenerContratoPlanManejoPorFiltro", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity obtenerContratoPlanManejoPorFiltro(@RequestBody PlanGeneralManejoForestalEntity planmanejo) {
        ResultClassEntity result = new ResultClassEntity();
        log.info("PlanManejoController - obtenerContratoPlanManejoPorFiltro", planmanejo.toString());
        try {
            result = planManejoService.obtenerContratoPlanManejoPorFiltro(planmanejo);

            if (result.getSuccess()) {
                log.info("PlanManejoController - obtenerContratoPlanManejoPorFiltro",
                        "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);

            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - obtenerContratoPlanManejoPorFiltro"+"Ocurrió un error :" + e.getMessage());
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(path = "/eliminarPlanManejo")
    @ApiOperation(value = "eliminarPlanManejo" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarPlanManejo(@RequestBody PlanManejoEntity planManejoEntity){
      log.info("PlanManejoController - eliminarPlanManejo", planManejoEntity);
      ResultClassEntity result = new ResultClassEntity();
        try {
            result = planManejoService.EliminarPlanManejo(planManejoEntity);

            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - eliminarPlanManejo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
             

        } catch (Exception e) {
            log.error("PlanManejoController - eliminarPlanManejo", "Ocurrió un error :" + e.getMessage());
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }
    @PostMapping(path = "/registrarPlanManejoCompletarInformacion")
    @ApiOperation(value = "registrar PlanManejo Completar Informacion", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity> registrarPlanManejoCompletarInformacion(@RequestBody PlanManejoCompletarInformacionDto request) {
        ResultClassEntity result = new ResultClassEntity();
        log.info("PlanManejoController - registrarPlanManejoCompletarInformacion", request.toString());
        try {
            result = planManejoService.registrarPlanManejoCompletarInformacion(request);
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - registrarPlanManejoCompletarInformacion", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - registrarPlanManejoCompletarInformacion"+"Ocurrió un error : " + e.getMessage());
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }


    @PostMapping(path = "/listarPlanManejoCompletarInformacion")
    @ApiOperation(value = "listarPlanManejoCompletarInformacion", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultEntity<PlanManejoCompletarInformacionDto>> listarPlanManejoCompletarInformacion(@RequestBody PlanManejoCompletarInformacionDto obj) {
        ResultEntity<PlanManejoCompletarInformacionDto> result = new ResultEntity<PlanManejoCompletarInformacionDto>();
        log.info("PlanManejoController - listarPlanManejoCompletarInformacion", obj.toString());
        try {
            result = planManejoService.listarPlanManejoCompletarInformacion(obj);
            if (!result.getIsSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - listarPlanManejoCompletarInformacion", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - listarPlanManejoCompletarInformacion"+"Ocurrió un error : " + e.getMessage());
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

    @PostMapping(path = "/listarDocumentoTupa")
    @ApiOperation(value = "listarDocumentoTupa", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarDocumentoTupa(@RequestBody PlanManejoArchivoEntity obj) {
        log.info("PlanManejoController - listarDocumentoTupa", obj.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = planManejoService.listarDocumentoTupa(obj);
            log.info("PlanManejoController - listarDocumentoTupa", "Proceso realizado correctamente");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - listarDocumentoTupa", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception Ex) {
            log.error("PlanManejoController - listarDocumentoTupa", "Ocurrió un error: " + Ex.getMessage() );
            
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

       @PostMapping(path = "/validarcitePorPlanManejo")
    @ApiOperation(value = "validarcitePorPlanManejo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity validarcitePorPlanManejo(@RequestBody PlanManejoArchivoEntity plan, HttpServletRequest request) {
        log.info("PlanManejoController - validarcitePorPlanManejo", plan.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            String token= request.getHeader("Authorization");

            result = planManejoService.validarcitePorPlanManejo(plan.getIdPlanManejo(),token);
            log.info("PlanManejoController - validarcitePorPlanManejo", "Proceso realizado correctamente");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - validarcitePorPlanManejo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception Ex) {
            log.error("PlanManejoController - validarcitePorPlanManejo", "Ocurrió un error: " + Ex.getMessage() );
            
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

    @PostMapping(path = "/descargarConsolidadoPMFIP_PDF")
    @ApiOperation(value = "descargarConsolidadoPMFIP_PDF", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> descargarConsolidadoPMFIP_PDF(@RequestBody DescargarPGMFDto obj,
                                                                            HttpServletRequest request1) {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PlanManejoController - descargarConsolidadoPMFIP_PDF "+obj.getIdPlanManejo(), obj.toString());
        try {
            String token = request1.getHeader("Authorization");
            ByteArrayResource bytes = archivoPMFIPService.archivoConsolidadoPMFIP(obj, token);
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("ConsolidadoPMFIP.pdf");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el consolidado PMFIP");
            if (!result.getSuccess()) {
                log.info("PlanManejoController - descargarConsolidadoPMFIP_PDF - BAD_REQUEST "+obj.getIdPlanManejo(), "Error");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - descargarConsolidadoPMFIP_PDF - Proceso realizado correctamente"+obj.getIdPlanManejo(), "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - descargarConsolidadoPMFIP_PDF"+"Ocurrió un error : "+obj.getIdPlanManejo()+"   " + e.getMessage());
            result.setInnerException(e.getMessage());
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

    @GetMapping(path = "/descargarConsolidadoDEMA_PP_PDF")
    @ApiOperation(value = "descargarConsolidadoDEMA_PP_PDF", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> descargarConsolidadoDEMA_PP_PDF(@RequestParam(required = true) Integer idPlanManejo,
                                                                            HttpServletRequest request1) {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PlanManejoController - descargarConsolidadoDEMA_PP_PDF");
        log.info("PlanManejoController - idPlanManejo "+idPlanManejo);
        try {
            String token = request1.getHeader("Authorization");
            ByteArrayResource bytes = archivoDEMAPrediosPrivadosService.archivoConsolidadoDEMA_PP(idPlanManejo, token);
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("ConsolidadoDEMA.pdf");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el consolidado DEMA");
            if (!result.getSuccess()) {
                log.info("PlanManejoController - descargarConsolidadoDEMA_PP_PDF - BAD_REQUEST "+idPlanManejo, "Error");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - descargarConsolidadoDEMA_PP_PDF - Proceso realizado correctamente"+idPlanManejo, "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - descargarConsolidadoDEMA_PP_PDF"+"Ocurrió un error : "+idPlanManejo+"   " + e.getMessage());
            result.setInnerException(e.getMessage());
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }

    @PostMapping(path = "/actualizarPlanManejoPdf")
    @ApiOperation(value = "actualizarPlanManejoPdf", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity actualizarPlanManejoPdf(@RequestBody PlanManejoEntity planManejoEntity) {
        log.info("PlanManejoController - actualizarPlanManejoPdf", planManejoEntity.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response;
        try {
            response = planManejoService.actualizarPlanManejoPdf(planManejoEntity);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - actualizarPlanManejoPdf", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController -actualizarPlanManejoPdf", "Ocurrió un error :" + e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    @PostMapping(path = "/listarPlanManejoPdf")
    @ApiOperation(value = "listarPlanManejo por idContrato", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity<PlanManejoEntity>> ListarPlanManejoPdf(
            @RequestBody PlanManejoEstadoEntity planManejoEntity) {
        log.info("PlanManejoController - listarPlanManejoPdf", planManejoEntity.toString());
        ResultClassEntity<PlanManejoEntity> response = new ResultClassEntity<>();
        try {
            response = planManejoService.ListarPlanManejoPdfs(planManejoEntity);
            if (!response.getSuccess()) {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - listarPlanManejoPdf", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - listarPlanManejoPdf", "Ocurrió un error :" + e.getMessage());
            response.setSuccess(Constantes.STATUS_ERROR);
            response.setMessage(Constantes.MESSAGE_ERROR_500);
            response.setStackTrace(Arrays.toString(e.getStackTrace()));
            response.setMessageExeption(e.getMessage());
            return new org.springframework.http.ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: Abner Valdez H. [28-08-2024]
     * @descripción: {obtener Tipo Plan por Titulo Habilitante}
     * @param:
     * @return: ResponseEntity<ResponseVO>
     */
    @GetMapping(path = "/listarTipoPlanByTH")
    @ApiOperation(value = "listarTipoPlanByTH", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarTipoPlanByTH(@RequestParam(required = false)  Integer idTituloHabilitante){
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response = new ResultClassEntity();
        try{
            response = planManejoService.listarTipoPlanByTH(idTituloHabilitante);
            if (!response.getSuccess()) {
                return new ResponseEntity(response, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - listarTipoPlanByTH","Proceso realizado correctamente");
                return new ResponseEntity(response, HttpStatus.OK);
            }
        }catch (Exception e){
            log.error("PlanManejoController - listarTipoPlanByTH "+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

        /**
     * @autor: Abner Valdez H. [30-09-2024]
     * @modificado:
     * @descripción: {listar por filtro Plan Manejo Archivo para esquema aprovechamiento}
     * @param:PlanManejoEstadoEntity
     */
    @PostMapping(path = "/listarPorFiltroPlanManejoArchivoAprovechamiento")
    @ApiOperation(value = "listarPorFiltroPlanManejoArchivoAprovechamiento", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity listarPorFiltroPlanManejoArchivoAprovechamiento(@RequestBody ArchivoAprovechamientoRequest obj) {
        log.info("PlanManejoController - listarPorFiltroPlanManejoArchivoAprovechamiento", obj.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = planManejoService.listarPorFiltroPlanManejoArchivoAprovechamiento(obj);
            log.info("PlanManejoController - listarPorFiltroPlanManejoArchivoAprovechamiento", "Proceso realizado correctamente");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - listarPorFiltroPlanManejoArchivoAprovechamiento", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception Ex) {
            log.error("PlanManejoController - listarPorFiltroPlanManejoArchivoAprovechamiento", "Ocurrió un error: " + Ex.getMessage() );
            
            return new ResponseEntity<>(result, HttpStatus.FORBIDDEN);
        }
    }


    /**
     * @autor: Jhonny Mayta / 29-08-2025
     * @modificado:
     * @descripción: { Consolidado PMFI PDF}
     * @param:PlanManejoEstadoEntity
     */
    @PostMapping(path = "/pdf/consolidadoPMFI")
    @ApiOperation(value = "Obtener Archivo consolidadoPMFI", authorizations = { @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> consolidadoPMFI_PDF(@RequestBody PmficReporte param,HttpServletRequest request1)
            throws Exception {
        ResultArchivoEntity result = new ResultArchivoEntity();
        log.info("PlanManejoController - consolidadoPMFIC_PDF", param.toString());
        try {
            String token = request1.getHeader("Authorization");
            ByteArrayResource bytes = archivoPDFPMFIService.consolidadoPMFI_PDF(param, token);
            result.setArchivo(bytes.getByteArray());
            result.setNombeArchivo("consolidadoPMFI.pdf");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se generó el consolidado del Plan de Manejo Forestal Intermedio - PMFI correctamente.");
            if (!result.getSuccess()) {
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            } else {
                log.info("PlanManejoController - consolidadoPMFI_PDF", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity<>(result, HttpStatus.OK);
            }
        } catch (Exception e) {
            log.error("PlanManejoController - consolidadoPMFI_PDF", "Ocurrió un error :"+ e.getMessage());
            throw new Exception(e);
        }
    }

}

package pe.gob.serfor.mcsniffs.rest;

import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import io.swagger.annotations.Authorization;

import org.apache.logging.log4j.LogManager;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import pe.gob.serfor.mcsniffs.dto.coreCentral.EspecieForestalDto;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.CoreCentral.EspecieForestalEntity;
import pe.gob.serfor.mcsniffs.entity.seguridad.UserEntity;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.repository.util.FileServerConexion;
import pe.gob.serfor.mcsniffs.repository.util.Urls;
import pe.gob.serfor.mcsniffs.service.ArchivoService;
import pe.gob.serfor.mcsniffs.service.types.TipoFormato;
import pe.gob.serfor.mcsniffs.service.types.ValidGeometryType;
import pe.gob.serfor.mcsniffs.service.types.ValidSpatialReferenceType;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

import java.util.*;

@RestController
@RequestMapping(Urls.archivo.BASE)
public class ArchivoController extends AbstractRestController {

    /**
     * @autor: JaquelineDB [21-06-2021]
     * @modificado:
     * @descripción: {Servicio de la gestion de los adjuntos}
     *
     */
    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ArchivoController.class);
    @Autowired
    private FileServerConexion fileCn;

    @Autowired
    private ArchivoService ArServ;


    @Value("${smb.file.server.path}")
    private String fileServerPath;


    @PostMapping ("/cargarArchivo")
    @ApiOperation(value = "Cargar Archivo en Azure Container", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultEntity> CargarArchivo(@RequestParam("file") MultipartFile file,
                                                      @RequestParam(required = false) Integer IdUsuarioCreacion,
                                                      @RequestParam(required = false) Integer IdUsuarioEdicion,
                                                      @RequestParam(required = false) Integer IdArchivo,
                                                      @RequestParam(required = false) String TipoDocumento,
                                                      @RequestParam(required = false) Integer CodigoTabla) throws IOException {


        ResultEntity res = new ResultEntity();

        try {
            String nombreGenerado = fileCn.uploadFile(file);

            ArchivoEntity archivo = new ArchivoEntity();
            archivo.setIdUsuarioRegistro(IdUsuarioCreacion);
            archivo.setTipoDocumento(TipoDocumento);
            archivo.setIdUsuarioRegistro(IdUsuarioCreacion);
            archivo.setIdUsuarioModificacion(IdUsuarioEdicion);
            archivo.setIdArchivo(IdArchivo);
            archivo.setEstado("A");


            archivo.setRuta(fileServerPath + ( !nombreGenerado.equals("")?nombreGenerado:file.getOriginalFilename()) ) ;

            archivo.setExtension(file.getOriginalFilename().substring(file.getOriginalFilename().indexOf("."),file.getOriginalFilename().length()));
            archivo.setNombre(file.getOriginalFilename());
            archivo.setNombreGenerado((!nombreGenerado.equals("")?nombreGenerado:file.getOriginalFilename()));
            archivo.setIdArchivo(IdArchivo);

            if(!nombreGenerado.equals("")){
                res =ArServ.registroArchivo(archivo);
                log.info("ArchivoController - CargarArchivo", "Proceso realizado correctamente","Se cargo archivo con éxito");
            }else{
                res.setMessage("Archivo no Cargado");
                res.setIsSuccess(false);
                log.info("ArchivoController - CargarArchivo", "Archivo no Cargado");
            }
            res.setInformacion(nombreGenerado);

            return new ResponseEntity<>(res, HttpStatus.OK);
        } catch (Exception e) {
            res.setIsSuccess(false);
            res.setMessage("Se produjo un error al cargar archivo en Azure Container");
            res.setMessageExeption(e.getMessage());
            log.error("ArchivoController - CargarArchivo", "Ocurrió un error :" + e.getMessage());
            return new ResponseEntity<>(res, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * @autor: JaquelineDB [26-08-2021]
     * @modificado:
     * @descripción: {obtener un archivo}
     * @param:IdArchivo
     */
    @GetMapping(path = "/obtenerArchivo/{IdArchivo}")
    @ApiOperation(value = "obtener Archivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultClassEntity<ArchivoEntity>> obtenerArchivo(@PathVariable("IdArchivo") Integer IdArchivo){
        log.info("ArchivoController - obtenerArchivo", IdArchivo);
        ResultClassEntity<ArchivoEntity> result = new ResultClassEntity<ArchivoEntity>();
        try {
            result = ArServ.obtenerArchivo(IdArchivo);
            if (result.getSuccess()) {
                log.info("ArchivoController - obtenerArchivo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("ArchivoController -obtenerArchivo", "Ocurrió un error :" + e.getMessage());
            result.setInnerException(e.getMessage());
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: JaquelineDB [26-08-2021]
     * @modificado: Harry Coa [26-08-2021]
     * @descripción: { eliminar un archivo }
     * @param: Integer idArchivo
     * @param: Integer idUsuarioElimina
     */
    @PostMapping(path = "/eliminarArchivo")
    @ApiOperation(value = "Eliminar Archivo")
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity<Integer>> eliminarArchivo(
            @RequestParam(required = true) Integer idArchivo,
            @RequestParam(required = true) Integer idUsuarioElimina) {
        log.info("ArchivoController - eliminarArchivo", idArchivo, idUsuarioElimina);
        ResultClassEntity<Integer> response = new ResultClassEntity<>();
        try {
            response = ArServ.EliminarArchivoGeneral(idArchivo, idUsuarioElimina);
            if (response.getSuccess()) {
                log.info("ArchivoController - eliminarArchivo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("ArchivoController -eliminarArchivo", "Ocurrió un error :" + e.getMessage());
            response.setError(Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: JaquelineDB [26-08-2021]
     * @modificado:
     * @descripción: {listar los archivos}
     * @param:ArchivoEntity
     */
    @PostMapping(path = "/listarArchivo")
    @ApiOperation(value = "listar Archivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultEntity<ArchivoEntity>> listarArchivo(@RequestBody ArchivoEntity filtro){

        log.info("ArchivoController - listarArchivo", filtro);
        ResultEntity<ArchivoEntity> result = new ResultEntity<ArchivoEntity>();
        try {
            result = ArServ.listarArchivo(filtro);
            if (result.getIsSuccess()) {
                log.info("ArchivoController - listarArchivo", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("ArchivoController - listarArchivo", "Ocurrió un error :" + e.getMessage());
            result.setInnerException(e.getMessage());
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    /**
     * @autor: Harry Coa [26-08-2021]
     * @modificado:
     * @descripción: {Obtener archivo por id}
     * @param: Integer idArchivo
     */
    @GetMapping(path = "/obtenerArchivoGeneral")
    @ApiOperation(value = "Obtener archivo por id", authorizations = {  @Authorization(value = "JWT") })
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),  @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity<ResultClassEntity<ArchivoEntity>> ObtenerArchivoGeneral(
            @RequestParam(defaultValue = "0") Integer idArchivo) {
        log.info("ArchivoController - ObtenerArchivoGeneral", idArchivo, idArchivo);
        ResultClassEntity<ArchivoEntity> response = new ResultClassEntity<>();
        try {
            response = ArServ.ObtenerArchivoGeneral(idArchivo);
            if (response.getSuccess()) {
                log.info("ArchivoController - ObtenerArchivoGeneral", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("ArchivoController - ObtenerArchivoGeneral", "Ocurrió un error :" + e.getMessage());
            response.setError(Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping ("/cargarArchivoGeneral")
    @ApiOperation(value = "Cargar Archivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity CargarArchivoGeneral(@RequestParam("file") MultipartFile file,
                                               @RequestParam Integer IdUsuarioCreacion,
                                               @RequestParam String TipoDocumento) throws IOException {
        ResultClassEntity<Integer> response = new ResultClassEntity();

        try {

            response = ArServ.RegistrarArchivoGeneral(file, IdUsuarioCreacion, TipoDocumento);

            if(response.getSuccess()){
                log.info("ArchivoController - CargarArchivoGeneral", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Se produjo un error al cargar archivo en Azure Container");
            log.error("ArchivoController - CargarArchivoGeneral", "Ocurrió un error :" + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping ("/cargarArchivoGeneralCod")
    @ApiOperation(value = "Cargar Archivo")
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity cargarArchivoGeneralCod(@RequestParam("file") MultipartFile file,
                                                  @RequestParam Integer IdUsuarioCreacion,
                                                  @RequestParam String TipoDocumento,
                                                  @RequestParam String codigo) throws IOException {
        ResultClassEntity<Integer> response = new ResultClassEntity();

        try {

            response = ArServ.registrarArchivoGeneralCod(file, IdUsuarioCreacion, TipoDocumento,codigo);

            if(response.getSuccess()){
                log.info("ArchivoController - CargarArchivoGeneral", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(response, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Se produjo un error al cargar archivo en Azure Container");
            log.error("ArchivoController - CargarArchivoGeneral", "Ocurrió un error :" + e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }
    /**
     * @autor: IVAN MINAYA [26-08-2021]
     * @modificado:
     * @descripción: {Descarga de archivo general}
     * @param:ArchivoEntity
     */
    @PostMapping(path = "/DescargarArchivoGeneral")
    @ApiOperation(value = "DescargarArchivoGeneral", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity  DescargarArchivoGeneral(@RequestBody ArchivoEntity param){
        log.info("ArchivoController - DescargarArchivoGeneral", param.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = ArServ.DescargarArchivoGeneral(param);
            if (result.getSuccess()) {
                log.info("ArchivoController - DescargarArchivoGeneral", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("ArchivoController - DescargarArchivoGeneral", "Ocurrió un error :" + e.getMessage());
            result.setInnerException(e.getMessage());
            return new org.springframework.http.ResponseEntity(result, HttpStatus.FORBIDDEN);
        }
    }

    @PostMapping(path = "/DescargarArchivoGeneralCod")
    @ApiOperation(value = "DescargarArchivoGeneralCod", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity  DescargarArchivoGeneralCod(@RequestBody ArchivoEntity param){
        log.info("ArchivoController - DescargarArchivoGeneralCod", param.toString());
        ResultClassEntity result = new ResultClassEntity();
        try {
            result = ArServ.DescargarArchivoGeneralCod(param);
            if (result.getSuccess()) {
                log.info("ArchivoController - DescargarArchivoGeneral", "Proceso realizado correctamente");
                return new org.springframework.http.ResponseEntity(result, HttpStatus.OK);
            } else {
                return new org.springframework.http.ResponseEntity(result, HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            log.error("ArchivoController - DescargarArchivoGeneral", "Ocurrió un error :" + e.getMessage());
            result.setInnerException(e.getMessage());
            return new org.springframework.http.ResponseEntity(result, HttpStatus.FORBIDDEN);
        }
    }


    @PostMapping(path = "/eliminarArchivoGeometria")
    @ApiOperation(value = "eliminarArchivoGeometria" , authorizations = {@Authorization(value="JWT")})
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public org.springframework.http.ResponseEntity eliminarArchivoGeometria(@RequestBody ArchivoEntity archivoEntity){
        log.info("ArchivoController - eliminarArchivoGeometria",archivoEntity.toString());
        pe.gob.serfor.mcsniffs.entity.ResponseEntity result = null;
        ResultClassEntity response ;
        try{
            response = ArServ.eliminarArchivoGeometria(archivoEntity);
            log.info("ArchivoController - eliminarArchivoGeometria","Proceso realizado correctamente");
            return new org.springframework.http.ResponseEntity(response, HttpStatus.OK);
        }catch (Exception e){
            log.error("ArchivoController - eliminarArchivoGeometria"+"Ocurrió un error :"+ e.getMessage());
            result = buildResponse(Constantes.STATUS_ERROR, null, Constantes.MESSAGE_ERROR_500, e);
            return new org.springframework.http.ResponseEntity(result, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    /**
     * @autor: JaquelineDB [28-03-2022]
     * @modificado:
     * @descripción: {cargar un plantilla}
     * @param:archivo
     */
    @PostMapping ("/cargarPlantillas")
    @ApiOperation(value = "carga plantillas directamente al repositorio", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> cargarPlantillas(@RequestParam("file") MultipartFile file) throws IOException {
        log.info("ArchivoController - cargarPlantillas", file.toString());
        ResultArchivoEntity res = new ResultArchivoEntity();
        try {
            String nombreGenerado = fileCn.uploadFile(file);
            if(!nombreGenerado.equals("")){
                res.setMessage("Se cargo archivo con éxito. Guarde el nombre y la extensión del archivo.");
                res.setIsSuccess(true);
                res.setContenTypeArchivo("application/octet-stream");
                log.info("CargarArchivo", "Se cargo archivo con éxito");
            }else{
                res.setMessage("Archivo no Cargado");
                res.setIsSuccess(false);
                log.warn("CargarArchivo", "Archivo no Cargado");
            }
            res.setInformacion("Nombre generado:" + nombreGenerado + " Extensión:"+file.getOriginalFilename().substring(file.getOriginalFilename().indexOf("."),file.getOriginalFilename().length()));
            log.info("ArchivoController - cargarPlantillas","Proceso realizado correctamente");
            return new ResponseEntity<>(res, HttpStatus.OK);
        } catch (Exception e) {
            res.setIsSuccess(false);
            res.setMessage("Se produjo un error al cargar archivo en el repositorio de archivos");
            res.setMessageExeption(e.getMessage());
            log.error("ArchivoController - cargarPlantillas"+"Ocurrió un error : " + e.getMessage());
            return new ResponseEntity<>(res, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * @autor: JaquelineDB [28-03-2022]
     * @modificado: Harry Coa [18-04-2022]
     * @descripción: {descargar un plantilla}
     * @param:archivo
     */
    @PostMapping ("/descargarPlantillas")
    @ApiOperation(value = "descarga de plantillas subidas al fileserver", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> descargarPlantillas(@RequestParam("nombreGeneradoExtension") String nombreGeneradoExtension) throws IOException {
        log.info("ArchivoController - descargarPlantillas", nombreGeneradoExtension.toString());
        ResultArchivoEntity res = new ResultArchivoEntity();
        try {
            byte[] fileContent = fileCn.loadFileAsResource(nombreGeneradoExtension);
            if(fileContent.length > 0){
                res.setMessage("Se descargo la plantilla correctamente.");
                res.setIsSuccess(true);
                res.setContenTypeArchivo("application/octet-stream");
                res.setArchivo(fileContent);
                log.info("Descarga de Archivo", "Se descargo la plantilla correctamente.");
            }else{
                res.setMessage("Archivo no encontrado en el file server");
                res.setIsSuccess(false);
                log.warn("Descargar Archivo", "Archivo no encontrado");
            }
            res.setInformacion(nombreGeneradoExtension);
            res.setNombeArchivo(nombreGeneradoExtension);
            log.info("ArchivoController - descargarPlantillas","Proceso realizado correctamente");
            return new ResponseEntity<>(res, HttpStatus.OK);
        } catch (Exception e) {
            res.setIsSuccess(false);
            res.setMessage("Se produjo un error al descargar archivo.");
            res.setMessageExeption(e.getMessage());
            log.error("ArchivoController - descargarPlantillas"+"Ocurrió un error : " + e.getMessage());
            return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    /**
     * @autor: Joguer Tacas Misaico [2023-03-28]
     * @modificado:
     * @descripción: {Permite procesar archivos que contienen datos espaciales}
     * @param:MultiPartFile
     * @param: TipoFormato
     */
    @PostMapping("/procesarArchivoEspacial")
    @ApiOperation(value = "Cargar Archivo", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"),
            @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity procesaArchivoEspacial(
            @RequestParam("file") MultipartFile archivo,
            TipoFormato tipoFormato,
            ValidSpatialReferenceType tipoSistemaReferencial,
            ValidGeometryType tipoValido,
            Integer sridSalida,
            Boolean validarContenido
    ) throws IOException {

        ResultClassEntity<byte[]> res = new ResultClassEntity<>();
        try {
            res = ArServ.procesarArchivoEspacial(archivo, tipoFormato, tipoSistemaReferencial, tipoValido, sridSalida, validarContenido);
            if (res.getSuccess() == true)
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(res.getData());
            else
                return new ResponseEntity<>(res, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(res, HttpStatus.BAD_REQUEST);
        }
    }


    /**
     * @autor: MAYCOL YAURI
     * @modificado:
     * @descripción: {descargar un plantilla}
     * @param:archivo
     */
    @PostMapping ("/descargarInventario")
    @ApiOperation(value = "descarga de plantillas subidas al fileserver", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> descargarPlantillas(@RequestBody List<EspecieForestalDto> data) throws IOException {
        log.info("ArchivoController - descargarPlantillas", data.toString());
        ResultArchivoEntity res = new ResultArchivoEntity();
        try {
            byte[] fileContent = fileCn.loadFileAsResourceInventario( data.get(0).getNombreGeneradoExtension(),data);
            if(fileContent.length > 0){
                res.setMessage("Se descargo la plantilla correctamente.");
                res.setIsSuccess(true);
                res.setContenTypeArchivo("application/octet-stream");
                res.setArchivo(fileContent);
                log.info("Descarga de Archivo", "Se descargo la plantilla correctamente.");
            }else{
                res.setMessage("Archivo no encontrado en el file server");
                res.setIsSuccess(false);
                log.warn("Descargar Archivo", "Archivo no encontrado");
            }
            res.setInformacion(data.get(0).getNombreGeneradoExtension());
            res.setNombeArchivo(data.get(0).getNombreGeneradoExtension());
            log.info("ArchivoController - descargarPlantillas","Proceso realizado correctamente");
            return new ResponseEntity<>(res, HttpStatus.OK);
        } catch (Exception e) {
            res.setIsSuccess(false);
            res.setMessage("Se produjo un error al descargar archivo.");
            res.setMessageExeption(e.getMessage());
            log.error("ArchivoController - descargarPlantillas"+"Ocurrió un error : " + e.getMessage());
            return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * @autor: JAQUELINE DIAZ
     * @modificado:
     * @descripción: {descargar un plantilla}
     * @param:archivo
     */
    @PostMapping ("/descargarInventarioFormato")
    @ApiOperation(value = "descarga de plantillas subidas al fileserver", authorizations = @Authorization(value = "JWT"))
    @ApiResponses({ @ApiResponse(code = 200, message = "Resuelto correctamente"), @ApiResponse(code = 404, message = "No encontrado") })
    public ResponseEntity<ResultArchivoEntity> descargarPlantillasIventario(@RequestBody List<EspecieForestalEntity> data) throws IOException {
        log.info("ArchivoController - descargarPlantillas", data.toString());
        ResultArchivoEntity res = new ResultArchivoEntity();
        try {
            res = ArServ.template(data);
            log.info("ArchivoController - descargarPlantillas","Proceso realizado correctamente");
            return new ResponseEntity<>(res, HttpStatus.OK);
        } catch (Exception e) {
            res.setIsSuccess(false);
            res.setMessage("Se produjo un error al descargar archivo.");
            res.setMessageExeption(e.getMessage());
            log.error("ArchivoController - descargarPlantillas"+"Ocurrió un error : " + e.getMessage());
            return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}

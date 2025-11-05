package pe.gob.serfor.mcsniffs.service;

import org.springframework.web.multipart.MultipartFile;

import pe.gob.serfor.mcsniffs.entity.ArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.CoreCentral.EspecieForestalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.service.types.TipoFormato;
import pe.gob.serfor.mcsniffs.service.types.ValidGeometryType;
import pe.gob.serfor.mcsniffs.service.types.ValidSpatialReferenceType;

import java.io.IOException;
import java.util.List;

public interface ArchivoService {
    ResultEntity<ArchivoEntity> registroArchivo(ArchivoEntity request);
    ResultEntity<ArchivoEntity> listarArchivo(ArchivoEntity request);
    ResultClassEntity<ArchivoEntity> obtenerArchivo(Integer IdArchivo);
    ResultClassEntity<ArchivoEntity> ObtenerArchivoGeneral(Integer idArchivo) throws Exception;
    ResultClassEntity<Integer> EliminarArchivoGeneral(Integer idArchivo, Integer idUsuario) throws Exception;
    ResultClassEntity<Integer> RegistrarArchivoGeneral(MultipartFile file, Integer IdUsuarioCreacion, String TipoDocumento) throws Exception;
    ResultClassEntity DescargarArchivoGeneral(ArchivoEntity param);
    ResultClassEntity DescargarArchivoGeneralCod(ArchivoEntity param);
    ResultClassEntity downloadFile(String name);

    ResultClassEntity eliminarArchivoGeometria(ArchivoEntity param) throws Exception;
    ResultClassEntity<Integer> registrarArchivoGeneralCod(MultipartFile file, Integer IdUsuarioCreacion, String TipoDocumento, String codigo) throws Exception;
    ResultClassEntity<byte[]> procesarArchivoEspacial(MultipartFile archivo, TipoFormato tipoFormato,ValidSpatialReferenceType tipoSistemaReferencial, ValidGeometryType tipoValido, Integer sridSalida, Boolean validarContenido)  throws Exception;

    ResultArchivoEntity template(List<EspecieForestalEntity> data) throws IOException;
}

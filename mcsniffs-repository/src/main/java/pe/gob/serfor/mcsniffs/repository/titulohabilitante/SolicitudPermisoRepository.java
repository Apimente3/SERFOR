package pe.gob.serfor.mcsniffs.repository.titulohabilitante;

import java.util.List;

import javax.sql.DataSource;

import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.AreaEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.DocumentoEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.PersonaEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.SolicitudPermisoEntity;

public interface SolicitudPermisoRepository {
	DMLEntity insertar(DataSource ds, SolicitudPermisoEntity item)  throws Exception;
	DMLEntity actualizar(DataSource ds, SolicitudPermisoEntity item) throws Exception;
	DMLEntity actualizarSolicitado(DataSource ds, SolicitudPermisoEntity item) throws Exception;
	DMLEntity actualizarArea(DataSource ds, AreaEntity item) throws Exception;
	DMLEntity eliminar(DataSource ds, SolicitudPermisoEntity item)  throws Exception;	
    SolicitudPermisoEntity obtener(DataSource ds, Integer id) throws Exception;
    List<SolicitudPermisoEntity> buscar(DataSource ds, Integer tamanioPagina, Integer pagina, String tipoPermiso, String tipoPersona,
			String nombres, Integer id, String estadoSolicitud) throws Exception;
    
    DMLEntity inacPersonaPorRelacion(DataSource ds, Integer idSolicitudPermiso, PersonaEntity item) throws Exception;
    
    DMLEntity eliminarPersona(DataSource ds, Integer id) throws Exception;
    DMLEntity eliminarPersonas(DataSource ds, Integer id) throws Exception;
    List<PersonaEntity> buscarPersonas(DataSource ds, Integer id) throws Exception;
    
    
    DMLEntity inacDocumentoPorCodigo(DataSource ds,Integer idSolicitudPermiso, DocumentoEntity item, Boolean esUnico) throws Exception;
    DMLEntity eliminarDocumento(DataSource ds, Integer id) throws Exception;
    DMLEntity eliminarPersona(DataSource ds, String numeroDocumento) throws Exception;
    DMLEntity eliminarDocumentos(DataSource ds, Integer id) throws Exception;
    List<DocumentoEntity> buscarDocumentos(DataSource ds, Integer id) throws Exception;
    
    DMLEntity insertarGeometria(DataSource ds, Integer idSolicitudPermiso, GeometriaEntity item) throws Exception;
    DMLEntity eliminarGeometria(DataSource ds, Integer id) throws Exception;
    DMLEntity eliminarGeometrias(DataSource ds, Integer id) throws Exception;
    List<GeometriaEntity> buscarGeometrias(DataSource ds, Integer id) throws Exception;
}

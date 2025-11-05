package pe.gob.serfor.mcsniffs.service.titulohabilitante;

import pe.gob.serfor.mcsniffs.dto.titulohabilitante.AreaRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.DocumentoRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.EliminarRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.SolicitadoRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.SolicitanteRequest;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface SolicitudPermisoService {
	ResultClassEntity guardar(SolicitanteRequest dto,String token);

	ResultClassEntity actualizarSolicitado(SolicitadoRequest dto);

	ResultClassEntity actualizarArea(AreaRequest dto,String token);

	ResultClassEntity eliminarGeometrias(Integer id);
	
	ResultClassEntity eliminar(EliminarRequest dto);
	
	ResultClassEntity insertarDocumento(DocumentoRequest dto);
	
	

	ResultClassEntity eliminarDocumento(Integer id);
	ResultClassEntity eliminarPersona(String numeroDocumento);

	ResultClassEntity buscar(Integer tamanioPagina, Integer pagina, String tipoPermiso, String tipoPersona,
			String nombres, Integer id, String estadoSolicitud);

	ResultClassEntity obtener(Integer id);
	ResultClassEntity encontrarDocumentos(Integer id);
}

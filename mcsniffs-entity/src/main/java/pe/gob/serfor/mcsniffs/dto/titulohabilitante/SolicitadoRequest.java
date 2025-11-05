package pe.gob.serfor.mcsniffs.dto.titulohabilitante;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.SolicitanteRequest.PersonaRequest;

@Getter
@Setter
public class SolicitadoRequest {
	int id;
	
	
	String numeroTituloPropiedad;
	String numeroPartidaTituloPropiedad;	
	String numeroVigenciaPoder;		
	String numeroComprobantePago;		
	String tipoAprovechamiento;		
	String escalaAprovechamiento;
	
	int idUsuario;
	List<PersonaRequest> personas;
	List<DocumentoRequest> documentos;
}

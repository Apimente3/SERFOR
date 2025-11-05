package pe.gob.serfor.mcsniffs.dto.titulohabilitante;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SolicitanteRequest implements Serializable {
	int id;
	
	String tipoActor;
	String tipoComunidadNativa;
	String ubigeo;
	String comunidadNativa;

	String codigoTH;
	String estadoTH;
	String codigoSituacion;
	String codigoProcedencia;
	String codigoModalidad;
	String estado;
	int idUsuario;
	boolean variosTitulares;

	int idAutoridadForestal;
	int idAutoridadForestalDependencia;

	List<PersonaRequest> personas;
	public SolicitanteRequest() {
		
	}
	@Data
	public static class PersonaRequest {
		Integer id;
		String nombres;
		String apellidoPaterno;
		String apellidoMaterno;
		String tipoPersona;
		String numeroDocumento;
		String tipoDocumento;
		String correo;
		String direccion;
		String tipoRelacion;
		String ubigeo;
		public PersonaRequest() {
			
		}
	}
}

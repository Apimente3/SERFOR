package pe.gob.serfor.mcsniffs.dto.titulohabilitante;

import java.io.Serializable;

import lombok.Getter;
import lombok.Setter;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;

@Getter
@Setter
public class DocumentoRequest implements Serializable {
	int id;
	String codigo;
	String descripcion;
	int idArchivo;
	int idSolicitudPermiso;
	int idUsuario;
	public DocumentoRequest() {
		
	}
}

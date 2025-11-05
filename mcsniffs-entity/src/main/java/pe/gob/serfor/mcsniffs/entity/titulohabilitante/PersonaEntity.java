package pe.gob.serfor.mcsniffs.entity.titulohabilitante;

import java.util.Date;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;

@Data
public class PersonaEntity extends BaseEntity {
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
	String nombreCompleto;
	String ubigeo;
	String departamento;
	String provincia;
	String distrito;
	public PersonaEntity() {
		
	}
}

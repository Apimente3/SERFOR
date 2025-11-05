package pe.gob.serfor.mcsniffs.dto.planmanejo;

import java.util.List;

import lombok.Data;
import pe.gob.serfor.mcsniffs.dto.BaseDTO;

@Data
public class VerticeRequest extends BaseDTO {
	Integer id;
	List<Object> vertices;
	Integer idUsuario;
	String tipo;

}

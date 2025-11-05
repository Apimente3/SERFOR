package pe.gob.serfor.mcsniffs.dto.planmanejo;

import lombok.Data;
import pe.gob.serfor.mcsniffs.dto.BaseDTO;

@Data
public class EspacialRequest extends BaseDTO{
	private String tipoGeometria;
	private String color;
	private String nombre;
	private Integer idPlanManejo;
	private Integer idUsuario;
	private String tipoPlan;
}

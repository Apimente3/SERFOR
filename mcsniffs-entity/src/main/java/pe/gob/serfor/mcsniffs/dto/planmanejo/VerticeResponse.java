package pe.gob.serfor.mcsniffs.dto.planmanejo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import lombok.Data;
import pe.gob.serfor.mcsniffs.dto.BaseDTO;

@Data
public class VerticeResponse extends BaseDTO {
	Integer id;
	Double area;
	List<Object> vertices;
	public VerticeResponse() {
		this.vertices = new ArrayList<>();
	}
}

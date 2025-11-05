package pe.gob.serfor.mcsniffs.dto.planmanejo;

import java.util.List;

import lombok.Data;

@Data
public class CaracterizacionResponse {
	Integer id;
	PlanManejo planManejo;
	String codigo;
	String nombre;
	Boolean seleccionado;
	String detalle;
	CaracterizacionResponse padre;

	List<CaracterizacionResponse> listaHijo;
	
	public CaracterizacionResponse() {
		this.planManejo = new PlanManejo();
	}
	@Data
	public static class PlanManejo {
		Integer id;
	}
}

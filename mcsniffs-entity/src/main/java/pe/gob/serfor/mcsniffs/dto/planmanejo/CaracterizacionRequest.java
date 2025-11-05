package pe.gob.serfor.mcsniffs.dto.planmanejo;

import java.util.List;

import lombok.Data;
import pe.gob.serfor.mcsniffs.dto.planmanejo.AntecedenteRequest.PlanManejo;

@Data
public class CaracterizacionRequest {
	Integer id;
	PlanManejo planManejo;
	String codigo;
	String nombre;
	Boolean seleccionado;
	String detalle;
	List<CaracterizacionRequest> hijos;
	CaracterizacionRequest padre;
	Integer idUsuario;
	@Data
	public static class PlanManejo {
		Integer id;
	}
}

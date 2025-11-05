package pe.gob.serfor.mcsniffs.dto.planmanejo;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class AntecedenteResponse {
	Integer id;
	PlanManejo planManejo;
	String tipo;
	String codigo;
	List<Especie> especies;
	List<Observacion> observaciones;
	List<Conflicto> conflictos;
	List<PropuestaSolucion> propuestasSoluciones;
//	String observacion;
//	String conflicto;
//	String propuestaSolucion;
	Integer idUsuario;
	public AntecedenteResponse() {
		this.planManejo = new PlanManejo();
		this.especies = new ArrayList<>();
		this.observaciones = new ArrayList<>();
		this.conflictos = new ArrayList<>();
		this.propuestasSoluciones = new ArrayList<>();
	}
	@Data
	public static class PlanManejo {
		Integer id;
	}
	@Data
	public static class Especie{
		Integer id;
		String nombre;
		String tipo;
	}

	@Data
	public static class Observacion{
		Integer id;
		String descripcion;
	}

	@Data
	public static class Conflicto{
		Integer id;
		String descripcion;
	}

	@Data
	public static class PropuestaSolucion{
		Integer id;
		String descripcion;
	}
}

package pe.gob.serfor.mcsniffs.dto.planmanejo;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.planmanejo.AntecedenteEntity;

@Data
public class AntecedenteRequest {
	Integer id;
	PlanManejo planManejo;
	String codigo;
	String tipo;
	List<Especie> especies;
	List<Observacion> observaciones;
	List<Conflicto> conflictos;
	List<PropuestaSolucion> propuestasSoluciones;
	Integer idUsuario;
	public AntecedenteRequest() {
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
	static class Especie{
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

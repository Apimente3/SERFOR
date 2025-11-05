package pe.gob.serfor.mcsniffs.dto.titulohabilitante;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;
import pe.gob.serfor.mcsniffs.dto.BaseDTO;

@Data
public class TituloHabilitantePorPlanManejoResponse  extends BaseDTO{
	Integer id;
	@JsonInclude(Include.NON_NULL)
	List<TituloHabilitante> tituloHabilitantes;
	@JsonInclude(Include.NON_NULL)
	TituloHabilitante tituloHabilitante;
	public TituloHabilitantePorPlanManejoResponse() {
		this.tituloHabilitantes = new ArrayList<>();
	}
	@Data
	public static class TituloHabilitante{
		Integer id;
		String codigo;
		String estado;
		String tipo;
		Double areaTotal;
		String aprovechamiento;
		Boolean esPrincipal;
		String codigoEstado;
		Titular titular;
		PlanManejo planManejo;
		Ubigeo ubigeo;
		public TituloHabilitante() {
			this.titular = new Titular();
			this.ubigeo = new Ubigeo();
			this.planManejo= new PlanManejo();
		}
		@Data
		public static class Titular{
			String nombreCompleto;
			String numeroDocumento;
			String tipoRelacion;
		}
		@Data
		public static class PlanManejo{
			Integer id;
			Integer padreId;
			String correlativo;
			Integer numeroAnios;
			String tipo;
		}
		@Data
		public static class Ubigeo{
			String departamento;
			String provincia;
			String distrito;
			String codigo;
		}
	}
	
}

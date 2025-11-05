package pe.gob.serfor.mcsniffs.entity.planmanejo;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;

@Entity
@Data
public class AntecedenteEntity extends BaseEntity{
	@JsonIgnore
	private ObjectMapper mapper;
	Integer id;
	PlanManejoEntity planManejo;
	String tipo;
	String codigo;
	List<Especie> especies;
	List<Observacion> observaciones;
	List<Conflicto> conflictos;
	List<PropuestaSolucion> propuestasSoluciones;
	public AntecedenteEntity() {
		this.mapper= new ObjectMapper();
		this.planManejo = new PlanManejoEntity();
		this.especies = new ArrayList<>();
		this.observaciones = new ArrayList<>();
		this.conflictos = new ArrayList<>();
		this.propuestasSoluciones = new ArrayList<>();
	}
	public String getEspeciesString() {
		try {
			return mapper.writeValueAsString(this.especies);
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
	}
	public void setEspeciesString(String valor) {
		List<Especie> items = null;
		try {
			if (valor != null && !valor.equals(""))
				this.especies = this.mapper.readValue(valor, new TypeReference<List<Especie>>(){});
		} catch (JsonMappingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	@Data
	public static class Especie{
		Integer id;
		String nombre;
		String tipo;
	}

	public String getObservacionesString() {
		try {
			return mapper.writeValueAsString(this.observaciones);
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
	}
	public void setObservacionesString(String valor) {
		List<Observacion> items = null;
		try {
			if (valor != null && !valor.equals(""))
				this.observaciones = this.mapper.readValue(valor, new TypeReference<List<Observacion>>(){});
		} catch (JsonMappingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	@Data
	public static class Observacion{
		Integer id;
		String descripcion;
	}

	public String getConflictosString() {
		try {
			return mapper.writeValueAsString(this.conflictos);
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
	}
	public void setConflictosString(String valor) {
		List<Conflicto> items = null;
		try {
			if (valor != null && !valor.equals(""))
				this.conflictos = this.mapper.readValue(valor, new TypeReference<List<Conflicto>>(){});
		} catch (JsonMappingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	@Data
	public static class Conflicto{
		Integer id;
		String descripcion;
	}

	public String getPropuestaSolucionString() {
		try {
			return mapper.writeValueAsString(this.propuestasSoluciones);
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
	}
	public void setPropuestaSolucionString(String valor) {
		List<PropuestaSolucion> items = null;
		try {
			if (valor != null && !valor.equals(""))
				this.propuestasSoluciones = this.mapper.readValue(valor, new TypeReference<List<PropuestaSolucion>>(){});
		} catch (JsonMappingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	@Data
	public static class PropuestaSolucion{
		Integer id;
		String descripcion;
	}
}

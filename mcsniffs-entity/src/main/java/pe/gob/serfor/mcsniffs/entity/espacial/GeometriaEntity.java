package pe.gob.serfor.mcsniffs.entity.espacial;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.locationtech.jts.geom.Geometry;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import lombok.Data;
import lombok.EqualsAndHashCode;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;
import pe.gob.serfor.mcsniffs.entity.tipo.PropertyMap;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometryDeserializer;

@Data
@EqualsAndHashCode(callSuper = false)
public class GeometriaEntity extends BaseEntity {
	Integer id;
	Integer idPlanManejo;
	Integer sridOriginal;
	Integer sridProyectada;
	@JsonProperty("properties")
	PropertyMap<String, Object> propiedades;
	@JsonDeserialize(using = GeometryDeserializer.class)
	@JsonProperty("geometry")
	Geometry geometria;
	Integer idArchivo;
	String nombre;
	String color;
	String tipoCapa;
	Double area;
	Double longitud;
	String detalle;
	String tipo;
	private String nombreTitular;
	List<Object> vertices;
	GeometriaEntity padre;
	public GeometriaEntity() {
		this.propiedades = new PropertyMap<>();
		this.vertices = new ArrayList<>();
	}
	public void setVertices(List<Object> valor) {
		this.vertices= valor;
	}
	public void setVertices(String valor) {
		try {
			if (valor != null) {
				ObjectMapper om = new ObjectMapper();
				this.vertices = om.readValue(valor, List.class);
			}
		} catch (Exception ex) {

		}
	}

	public String getVerticesSerializado() throws Exception {
		ObjectMapper om = new ObjectMapper();
		return om.writeValueAsString(this.vertices);
	}
}

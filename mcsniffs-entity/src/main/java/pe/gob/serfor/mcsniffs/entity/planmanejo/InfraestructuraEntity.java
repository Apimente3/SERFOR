package pe.gob.serfor.mcsniffs.entity.planmanejo;

import javax.persistence.Entity;

import org.locationtech.jts.geom.Geometry;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;
import pe.gob.serfor.mcsniffs.entity.tipo.PropertyMap;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometryDeserializer;
@Entity
@Data
public class InfraestructuraEntity extends BaseEntity{
	Integer id;
	PlanManejoEntity planManejo;
	String codigo;
	String tipo;
	String nombre;
	@JsonProperty("properties")
	PropertyMap<String, Object> propiedades;
	@JsonDeserialize(using = GeometryDeserializer.class)
	@JsonProperty("geometry")
	Geometry geometria;
	String observacion;
	
	Integer sridOriginal;
	Double area;
	String colorCapa;
	String nombreCapa;
	Boolean seleccionado;
	public InfraestructuraEntity() {
		this.planManejo = new PlanManejoEntity();
	}
}

package pe.gob.serfor.mcsniffs.dto.planmanejo;

import java.util.Map;

import org.locationtech.jts.geom.Geometry;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Data;
import pe.gob.serfor.mcsniffs.dto.espacial.FeatureResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.AntecedenteResponse.PlanManejo;
import pe.gob.serfor.mcsniffs.entity.tipo.PropertyMap;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometryDeserializer;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometrySerializer;

@Data
public class InfraestructuraResponse {
	Integer id;
	PlanManejo planManejo;
	String codigo;
	String tipo;
	String nombre;
	FeatureResponse feature;
	String observacion;
	
	Integer sridOriginal;
	Boolean seleccionado;
	Double area;
	String colorCapa;
	String nombreCapa;
	public InfraestructuraResponse() {
		this.planManejo = new PlanManejo();
	}
	@Data
	public static class PlanManejo {
		Integer id;
	}
}

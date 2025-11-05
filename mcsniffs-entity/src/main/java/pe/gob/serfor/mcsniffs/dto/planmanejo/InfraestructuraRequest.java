package pe.gob.serfor.mcsniffs.dto.planmanejo;

import java.util.Map;

import org.locationtech.jts.geom.Geometry;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Data;
import pe.gob.serfor.mcsniffs.dto.espacial.FeatureRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.AntecedenteRequest.PlanManejo;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometryDeserializer;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometrySerializer;
@Data
public class InfraestructuraRequest {
	Integer id;
	PlanManejo planManejo;
	String codigo;
	String tipo;
	String nombre;
	FeatureRequest feature;
	String observacion;
	
	Integer sridOriginal;
	Double area;
	Boolean seleccionado;
	String colorCapa;
	String nombreCapa;
	Integer idUsuario;
	@Data
	public static class PlanManejo {
		Integer id;
	}
}

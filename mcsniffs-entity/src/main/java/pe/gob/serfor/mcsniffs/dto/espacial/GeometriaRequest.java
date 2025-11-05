package pe.gob.serfor.mcsniffs.dto.espacial;

import java.util.Map;

import org.locationtech.jts.geom.Geometry;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometryDeserializer;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometrySerializer;

@Data
public class GeometriaRequest {
	Integer id;
	Integer srid;
	Integer sridOriginal;
	@JsonProperty("geometry")
	@JsonAlias("geometria")
	@JsonSerialize(using = GeometrySerializer.class)
	@JsonDeserialize(using = GeometryDeserializer.class)
	Geometry geometry;
	@JsonProperty("properties")
	@JsonAlias("propiedades")
	Map<String, Object> properties;
	String tipoCapa;
	String color;
	String nombre;
	Double area;
	int idArchivo;
}

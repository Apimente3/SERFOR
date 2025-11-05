package pe.gob.serfor.mcsniffs.dto.espacial;

import java.util.Map;

import org.locationtech.jts.geom.Geometry;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometryDeserializer;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometrySerializer;
@Data
public class GeometriaResponse {
	Integer id;
	Integer srid;
	Integer sridOriginal;
	@JsonSerialize(using = GeometrySerializer.class)
	Geometry geometria;
	Map<String, Object> propiedades;
	String tipoCapa;
	String color;
	String nombre;
	Double area;
	
}

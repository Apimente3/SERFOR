package pe.gob.serfor.mcsniffs.dto.espacial;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.locationtech.jts.geom.Geometry;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometrySerializer;

@Data
public class EspacialResponse {
	
	Cabecera cabecera;
	Object geojson;
	List<Detalle> features;

	public EspacialResponse() {
		this.cabecera = new Cabecera();
		this.features = new ArrayList<>();
	}
	@Data
	public static class Cabecera{
		Integer srid;
		Integer sridOriginal;
		Double areaTotal;
		String nombreCapa;
		String colorCapa;
	}	
	@Data
	public static class Detalle {
		Integer sridOriginal;
		Integer srid;
		@JsonSerialize(using = GeometrySerializer.class)
		Geometry geometry;
		Map<String, Object> properties;
		Double area;
		public Detalle() {
			this.properties = new HashMap<>();
		}
	}
}

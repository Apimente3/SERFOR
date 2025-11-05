package pe.gob.serfor.mcsniffs.dto.espacial;

import java.util.Map;

import org.locationtech.jts.geom.Geometry;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometrySerializer;
@Data
public class FeatureResponse {
	@JsonSerialize(using = GeometrySerializer.class)
	Geometry geometry;
	Map<String, Object> properties;
}

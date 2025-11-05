package pe.gob.serfor.mcsniffs.dto.planmanejo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.locationtech.jts.geom.Geometry;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometrySerializer;

@Data
public class PlanManejoGeometriaResponse {
	
	Object geojson;
	Cabecera cabecera;
	List<Detalle> features;
	public PlanManejoGeometriaResponse() {
		this.cabecera = new Cabecera();
		this.features = new ArrayList<>();
	}
	
    
    
    @Data
    public static class Cabecera{
    	Integer idArchivo;
        String tipoCapa;
        
        String descripcion;
        String observacion;
        Boolean conforme;
        String detalle;
        String asunto;
        String acapite;
        String idsCatastro;
        
        Integer srid;
    	Integer sridOriginal;
    	Double areaTotal;
        String nombreCapa;
        String colorCapa;
    }
    @Data
    public static class Detalle{
    	Integer id;
    	Integer srid;
    	Integer sridOriginal;
    	@JsonSerialize(using = GeometrySerializer.class)
    	Geometry geometry;
    	Map<String, Object> properties;
    	String color;
    	String nombre;
    	Double area;
		Double longitud;
		String detalle;
    }
}

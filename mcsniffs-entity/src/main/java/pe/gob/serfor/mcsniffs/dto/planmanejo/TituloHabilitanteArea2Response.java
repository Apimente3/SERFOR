package pe.gob.serfor.mcsniffs.dto.planmanejo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.locationtech.jts.geom.Geometry;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Data;
import pe.gob.serfor.mcsniffs.dto.planmanejo.PlanManejoGeometriaResponse.Cabecera;
import pe.gob.serfor.mcsniffs.dto.planmanejo.PlanManejoGeometriaResponse.Detalle;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.DepartamentoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.DistritoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.ProvinciaDto;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometrySerializer;

@Data
public class TituloHabilitanteArea2Response {
	Object geojson;
	Cabecera cabecera;
	List<Detalle> features;
	public TituloHabilitanteArea2Response() {
		this.cabecera = new Cabecera();
		this.features = new ArrayList<>();
	}
	@Data
	public static class Cabecera{
		private Integer idPlanManejo;
		private Integer id;
	    private Integer[] ids;
	    private Integer idArchivo;
	    private Integer[] idArchivos;
	    private Double areaAprobadaTotal;
	    private Double[] areaAprobadas;
		private String tipoOrigen;
		private Integer idOrigen; 
		private Integer idUnidadAprovechamiento; 
		private String ubigeo; 
		private String estadoUa; 
		private String tipoGeometria;
	    private Double[] areas;
	    private Double areaTotal;
	    private String observaciones;
		String nombreCapa;
	    String colorCapa;
	    Integer srid;
	    Integer sridOriginal;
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
    	private Double areaAprobada;
		private String nombreTitular;
	}
}

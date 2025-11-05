package pe.gob.serfor.mcsniffs.dto.planmanejo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.locationtech.jts.geom.Geometry;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize.Inclusion;

import lombok.Data;
import pe.gob.serfor.mcsniffs.dto.espacial.GeometriaResponse;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometrySerializer;

@Data
public class InventarioForestalResponse {
	@JsonInclude(Include.NON_NULL)
	Object geojson;
	Cabecera cabecera;
	List<Detalle> features;

	public InventarioForestalResponse() {
		this.cabecera = new Cabecera();
		this.features = new ArrayList<>();
	}

	@Data
	public static class Cabecera {
		Integer idArchivo;
		String tipoCapa;
		String nombreCapa;
		String colorCapa;
		Double areaTotal;
		Integer srid;
		Integer sridOriginal;
	}

	@Data
	public static class Detalle {
		Integer id;
		String parcela;
		String unidadTrabajo;
		String unidadMedida;
		String faja;
		String numeroArbol;
		String codigo;
		String especie;
		Double dap;
		Double alturaComercial;
		Double volumen;
		String fuste;
		String categoria;
		String condicion;
		Double x;
		Double y;

		Integer idParcela;
		String nombreComun;
		String nombreCientifico;
		String nombreNativo;
		String observacion;
		Double diametro;
		String tipoProducto;
		String descripcion;
		Integer srid;
		Integer sridOriginal;
		@JsonSerialize(using = GeometrySerializer.class)
		Geometry geometry;
		Map<String, Object> properties;
		String color;
		String nombre;
		Double area;
		
		String tipoBosque;
		String tipoRecurso;
		Double cantidad;
		Double alturaTotal;
		Integer idNombreCientifico;
		public String getCategoria() {
			if(this.condicion==null) return "";
			if(this.condicion.equals("A"))
				return "Aprovechable";
			else if(this.condicion.equals("S"))
				return "Semillero";
			else
				return this.condicion;
		}
	}
}

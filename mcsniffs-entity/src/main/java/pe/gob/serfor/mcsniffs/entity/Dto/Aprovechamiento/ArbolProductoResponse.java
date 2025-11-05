package pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.locationtech.jts.geom.Geometry;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometrySerializer;

@Data
public class ArbolProductoResponse {
@JsonInclude(Include.NON_NULL)
	Object geojson;
	Cabecera cabecera;
	List<Detalle> features;

	public ArbolProductoResponse() {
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
		String nombreArchivo;
	}

	@Data
	public static class Detalle {
		Integer id;
		String parcela;
		String unidadTrabajo;
		String faja;
		String numeroArbol;
		String codigo;
		Double dap;
		Double alturaComercial;
		Double volumen;
		String fuste;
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
		
		Double cantidad;
		Double alturaTotal;
		Integer idNombreCientifico;
		String subTipoProducto;
		String lugarUbica;
		Double densidad;
		String codigoUnidadMedida;
		String unidadMedida;
	}
}

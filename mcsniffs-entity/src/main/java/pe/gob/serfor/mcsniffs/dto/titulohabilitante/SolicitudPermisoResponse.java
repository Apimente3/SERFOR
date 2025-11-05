package pe.gob.serfor.mcsniffs.dto.titulohabilitante;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.locationtech.jts.geom.Geometry;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometrySerializer;

@Data
public class SolicitudPermisoResponse {
	Integer id;
	String tipoActor;
	String tipoComunidadNativa;
	String ubigeo;
	String distritoTitular;
	String distritoRepresentante;
	String comunidadNativa;

	String codigoTH;
	String estadoTH;
	String codigoSituacion;
	String codigoProcedencia;
	String codigoModalidad;
	String estado;
	String tipo;
	
	String numeroTituloPropiedad;
	String numeroPartidaTituloPropiedad;	
	String numeroVigenciaPoder;		
	String numeroComprobantePago;		
	String tipoAprovechamiento;		
	String escalaAprovechamiento;
	
	
	double superficieTotal;
	boolean variosTitulares;
	List<Persona> personas;
	List<Geometria> geometrias;
	List<Documento> documentos;
	private Map<String, Object> geoJson;
	private List<Map<String, Object>> geoJsons;
	public SolicitudPermisoResponse() {
		this.personas = new ArrayList<>();
		this.geometrias = new ArrayList<>();
		this.documentos = new ArrayList<>();
	}
	@Data
	public static class Persona{
		String nombres;
		String apellidoPaterno;
		String apellidoMaterno;
		String tipoPersona;
		String numeroDocumento;
		String tipoDocumento;
		String correo;
		String direccion;
		String tipoRelacion;
		String ubigeo;
	}
	@Data
	public static class Geometria{
		Integer srid;
		@JsonSerialize(using = GeometrySerializer.class)
		Geometry geometria;
		Map<String, Object> propiedades;
		int sridOrginal;
		String nombre;
		String tipoCapa;
		Double area;
		Integer idArchivo;
	}
	@Data
	public static class Documento{
		String codigo;
		String nombre;
		String descripcion;
		
		int idArchivo;
	}
}

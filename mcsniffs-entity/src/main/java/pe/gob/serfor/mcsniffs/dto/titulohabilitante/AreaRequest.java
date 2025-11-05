package pe.gob.serfor.mcsniffs.dto.titulohabilitante;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.locationtech.jts.geom.Geometry;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Data;
import pe.gob.serfor.mcsniffs.dto.espacial.GeometriaRequest;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometryDeserializer;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometrySerializer;

@Data
public class AreaRequest {
	int id;
	Double areaTotal;
	List<DocumentoRequest> documentos;
	List<GeometriaRequest> geometrias;
	String ubigeo;
	String estado;
	int idSolicitudPermiso;
	Date fechaActual;
	Integer idUsuario;
	
}
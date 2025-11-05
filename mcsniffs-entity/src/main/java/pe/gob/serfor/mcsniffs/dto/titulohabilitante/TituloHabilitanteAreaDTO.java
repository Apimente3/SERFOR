package pe.gob.serfor.mcsniffs.dto.titulohabilitante;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import pe.gob.serfor.mcsniffs.dto.espacial.GeometriaRequest;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometriesDeserializer;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometriesSerializer;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometryDeserializer;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometrySerializer;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.locationtech.jts.geom.Geometry;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@Getter
@Setter
@ToString(callSuper = true)
public class TituloHabilitanteAreaDTO {

	private Integer idTitulohabilitante; // NU_ID_TITULOHABILITANTE int Unchecked
	private String nombreDepartamento; // TX_NOMBRE_DEPARTAMENTO varchar(100) Checked
	private Double superficieAprobada; // NU_SUPERFICIE_APROBADA numeric(18, 4) Checked
	private Integer idArchivo; // NU_SHAPEFILE_ASOCIADO int Checked
	private String tipoOrigen; // TX_TIPO_ORIGEN varchar(20) Checked
	private String tipoCapa;
	private Integer idOrigen; // NU_ID_ORIGEN int Checked
	private Integer idUnidadAprovechamiento; // NU_ID_UNIDAD_APROVECHAMIENTO int Checked
	private String ubigeo; // TX_UBIGEO varchar(20) Checked
	private String estadoUa; // TX_ESTADO_UA varchar(100) Checked
	private String estado; // TX_ESTADO char(5) Checked
	private Integer idUsuario; // NU_ID_USUARIO_REGISTRO int Checked
	private String observaciones; // TX_OBSERVACIONES varchar(500) Checked
	private List<GeometriaRequest> geometrias;

}

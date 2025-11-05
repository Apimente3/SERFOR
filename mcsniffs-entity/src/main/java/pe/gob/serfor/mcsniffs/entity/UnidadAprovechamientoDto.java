package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;

import org.locationtech.jts.geom.Geometry;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Getter;
import lombok.Setter;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometryDeserializer;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometrySerializer;

@Setter
@Getter
public class UnidadAprovechamientoDto extends AuditoriaEntity implements Serializable {
    private Integer idUnidadAprovechamiento;
    private String estadoUnidadAprovechamiento;
    private String codigoDistrito;
    private String superficie;
    private Integer idUnidadOfertable;
    private String opinionFavorable;
	@JsonProperty("geometry")
	@JsonAlias("geometria")
	@JsonSerialize(using = GeometrySerializer.class)
	@JsonDeserialize(using = GeometryDeserializer.class)
	Geometry geometry;    
}



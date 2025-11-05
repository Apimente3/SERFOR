package pe.gob.serfor.mcsniffs.service.types;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
@JsonNaming(PropertyNamingStrategy.LowerCaseStrategy.class)
public enum TipoFormato {
	//@JsonProperty("shapefile")
	SHAPEFILE(NombreTipo.SHAPEFILE),
	//@JsonProperty("geojson")
	//GEOJSON(NombreTipo.GEOJSON);
	GEODATABASE(NombreTipo.GEODATABASE);
	private final String _etiqueta;

	private TipoFormato(String label) {
		this._etiqueta = label;
	}

	@Override
	public String toString() {
		return this._etiqueta;
	}

	public class NombreTipo {
		public static final String SHAPEFILE = "SHAPEFILE";
		public static final String GEOJSON = "GEOJSON";
		public static final String KML = "KML";
		public static final String GEODATABASE="GEODATABASE";
	}

}

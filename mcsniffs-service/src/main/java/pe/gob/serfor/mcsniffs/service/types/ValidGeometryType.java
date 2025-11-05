package pe.gob.serfor.mcsniffs.service.types;

public enum ValidGeometryType {
	// @JsonProperty("shapefile")
	POINT(TypeName.POINT), MULTIPOINT(TypeName.MULTIPOINT), POLYGON(TypeName.POLYGON),
	MULTIPOLYGON(TypeName.MULTIPOLYGON), LINESTRING(TypeName.LINESTRING), MULTILINESTRING(TypeName.MULTILINESTRING),
	GEOMETRYCOLLECTION(TypeName.GEOMETRYCOLLECTION), POINTANDMULTIPOINT(TypeName.POINTANDMULTIPOINT),
	LINESTRINGANDMULTILINESTRING(TypeName.LINESTRINGANDMULTILINESTRING),
	POLYGONANDMULTIPOLYGON(TypeName.POLYGONANDMULTIPOLYGON);

	private final String _label;

	private ValidGeometryType(String label) {
		this._label = label;
	}

	@Override
	public String toString() {
		return this._label;
	}

	public class TypeName {
		public static final String POINT = "POINT";
		public static final String MULTIPOINT = "MULTIPOINT";
		public static final String POLYGON = "POLYGON";
		public static final String MULTIPOLYGON = "MULTIPOLYGON";
		public static final String LINESTRING = "LINESTRING";
		public static final String MULTILINESTRING = "MULTILINESTRING";
		public static final String GEOMETRYCOLLECTION = "GEOMETRYCOLLECTION";
		public static final String POINTANDMULTIPOINT = "POINTANDMULTIPOINT";
		public static final String LINESTRINGANDMULTILINESTRING = "LINESTRINGANDMULTILINESTRING";
		public static final String POLYGONANDMULTIPOLYGON = "POLYGONANDMULTIPOLYGON";

	}
}

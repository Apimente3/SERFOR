package pe.gob.serfor.mcsniffs.service.types;



public enum GeometryType {
	// @JsonProperty("shapefile")
		POINT(TypeName.POINT), MULTIPOINT(TypeName.MULTIPOINT), POLYGON(TypeName.POLYGON),
		MULTIPOLYGON(TypeName.MULTIPOLYGON), LINESTRING(TypeName.LINESTRING), MULTILINESTRING(TypeName.MULTILINESTRING),
		GEOMETRYCOLLECTION(TypeName.GEOMETRYCOLLECTION);

		private final String _label;

		private GeometryType(String label) {
			this._label = label;
		}

		@Override
		public String toString() {
			return this._label;
		}

		class TypeName {
			private TypeName() {
				
			}
			public static final String POINT = "POINT";
			public static final String MULTIPOINT = "MULTIPOINT";
			public static final String POLYGON = "POLYGON";
			public static final String MULTIPOLYGON = "MULTIPOLYGON";
			public static final String LINESTRING = "LINESTRING";
			public static final String MULTILINESTRING = "MULTILINESTRING";
			public static final String GEOMETRYCOLLECTION = "GEOMETRYCOLLECTION";

		}
}

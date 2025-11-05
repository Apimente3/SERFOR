package pe.gob.serfor.mcsniffs.service.types;



public enum EsriGeometryType {
	// @JsonProperty("shapefile")
		POINT(TypeName.POINT), MULTIPOINT(TypeName.MULTIPOINT), POLYGON(TypeName.POLYGON),
		POLYLINE(TypeName.POLYLINE), ENVELOPE(TypeName.ENVELOPE), PATCH(TypeName.PATCH);

		private final String _label;

		private EsriGeometryType(String label) {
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
			public static final String POLYLINE = "POLYLINE";
			public static final String ENVELOPE = "ENVELOPE";
			public static final String PATCH = "PATCH";

		}
}

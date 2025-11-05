package pe.gob.serfor.mcsniffs.service.types;

public enum SpatialRelationshipType {
	INTERSECT(TypeName.INTERSECT),
	DISJOINT(TypeName.DISJOINT);

		private final String _label;

		private SpatialRelationshipType(String label) {
			this._label = label;
		}

		@Override
		public String toString() {
			return this._label;
		}

		public class TypeName {
			public static final String INTERSECT = "INTERSECT";
			public static final String DISJOINT = "DISJOINT";

		}
}

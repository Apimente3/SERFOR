package pe.gob.serfor.mcsniffs.service.types;

public enum ValidSpatialReferenceType {
	PROJECTEDSYSTEM(TypeName.PROJECTEDSYSTEM), GEOGRAPHICSYSTEM(TypeName.GEOGRAPHICSYSTEM),
	PROJECTEDGEOGRAPHICSYSTEM(TypeName.PROJECTEDGEOGRAPHICSYSTEM), ANY(TypeName.ANY);

	private final String _label;

	private ValidSpatialReferenceType(String label) {
		this._label = label;
	}

	@Override
	public String toString() {
		return this._label;
	}

	class TypeName {
		private TypeName() {

		}

		public static final String PROJECTEDSYSTEM = "PROJECTEDSYSTEM";
		public static final String GEOGRAPHICSYSTEM = "GEOGRAPHICSYSTEM";
		public static final String PROJECTEDGEOGRAPHICSYSTEM = "PROJECTEDGEOGRAPHICSYSTEM";
		public static final String ANY = "ANY";

	}
}

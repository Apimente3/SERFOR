package pe.gob.serfor.mcsniffs.service.util;

import java.util.HashMap;

public class SpatialReference {
	public static class ProjectedSystem {
		private static HashMap<Integer, String> items = new HashMap<>();
		static {
			ProjectedSystem.items.put(32717, "WGS_1984_UTM_Zone_17S");
			ProjectedSystem.items.put(32718, "WGS_1984_UTM_Zone_18S");
			ProjectedSystem.items.put(32719, "WGS_1984_UTM_Zone_19S");
		}

		public static HashMap<Integer, String> getItems() {
			return items;
		}

		public static String getValues() {
			return String.join(", ", items.values());
		}
	}

	public static class GeographicSystem {
		private static HashMap<Integer, String> items = new HashMap<>();
		static {
			GeographicSystem.items.put(436, "WGS_1984");
		}

		public static HashMap<Integer, String> getItems() {
			return items;
		}

		public static String getValues() {
			return String.join(", ", items.values());
		}
	}

	public static class ProjectedGeographicSystem {
		private static HashMap<Integer, String> items = new HashMap<>();
		static {
			ProjectedGeographicSystem.items.put(32717, "WGS_1984_UTM_Zone_17S");
			ProjectedGeographicSystem.items.put(32718, "WGS_1984_UTM_Zone_18S");
			ProjectedGeographicSystem.items.put(32719, "WGS_1984_UTM_Zone_19S");
			ProjectedGeographicSystem.items.put(436, "WGS_1984");
		}

		public static HashMap<Integer, String> getItems() {
			return items;
		}

		public static String getValues() {
			return String.join(", ", items.values());
		}
	}

}

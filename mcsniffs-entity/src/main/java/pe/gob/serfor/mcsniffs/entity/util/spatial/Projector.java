package pe.gob.serfor.mcsniffs.entity.util.spatial;

import java.util.ArrayList;
import java.util.List;

import org.geotools.geometry.jts.JTS;
import org.geotools.referencing.ReferencingFactoryFinder;
import org.locationtech.jts.geom.Geometry;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.CoordinateOperation;
import org.opengis.referencing.operation.CoordinateOperationFactory;
import org.opengis.referencing.operation.MathTransform;

import lombok.Data;
import lombok.experimental.Accessors;

public final class Projector {
	private static List<SpatialReferenceSystem> _items = new ArrayList<>();
	static {
		Projector._items.add(new SpatialReferenceSystem(4326, "EPSG", 4326, "WGS 84",
				"+proj=longlat +ellps=WGS84 +datum=WGS84 +no_defs",
				"GEOGCS[\"GCS_WGS_1984\",DATUM[\"D_WGS_1984\",SPHEROID[\"WGS_1984\",6378137.0,298.257223563]],PRIMEM[\"Greenwich\",0.0],UNIT[\"Degree\",0.0174532925199433],AUTHORITY[\"EPSG\",4326]]",
				"GEOGCS[\"GCS_WGS_1984\",DATUM[\"D_WGS_1984\",SPHEROID[\"WGS_1984\",6378137.0,298.257223563]],PRIMEM[\"Greenwich\",0.0],UNIT[\"Degree\",0.0174532925199433],AUTHORITY[\"EPSG\",4326]]"));
		Projector._items.add(new SpatialReferenceSystem(32717, "EPSG", 32717, "WGS 84 / UTM zone 17S",
				"+proj=utm +zone=17 +south +ellps=WGS84 +datum=WGS84 +units=m +no_defs",
				"PROJCS[\"WGS 84 / UTM zone 17S\",GEOGCS[\"WGS 84\",DATUM[\"WGS_1984\",SPHEROID[\"WGS 84\",6378137,298.257223563,AUTHORITY[\"EPSG\",\"7030\"]],TOWGS84[0,0,0,0,0,0,0],AUTHORITY[\"EPSG\",\"6326\"]],PRIMEM[\"Greenwich\",0,AUTHORITY[\"EPSG\",\"8901\"]],UNIT[\"degree\",0.01745329251994328,AUTHORITY[\"EPSG\",\"9122\"]],AUTHORITY[\"EPSG\",\"4326\"]],PROJECTION[\"Transverse_Mercator\"],PARAMETER[\"latitude_of_origin\",0],PARAMETER[\"central_meridian\",-81],PARAMETER[\"scale_factor\",0.9996],PARAMETER[\"false_easting\",500000],PARAMETER[\"false_northing\",10000000],UNIT[\"metre\",1,AUTHORITY[\"EPSG\",\"9001\"]],AUTHORITY[\"EPSG\",\"32717\"]]",
				"PROJCS[\"WGS_1984_UTM_Zone_17S\",GEOGCS[\"GCS_WGS_1984\",DATUM[\"D_WGS_1984\",SPHEROID[\"WGS_1984\",6378137.0,298.257223563]],PRIMEM[\"Greenwich\",0.0],UNIT[\"Degree\",0.0174532925199433]],PROJECTION[\"Transverse_Mercator\"],PARAMETER[\"False_Easting\",500000.0],PARAMETER[\"False_Northing\",10000000.0],PARAMETER[\"Central_Meridian\",-81.0],PARAMETER[\"Scale_Factor\",0.9996],PARAMETER[\"Latitude_Of_Origin\",0.0],UNIT[\"Meter\",1.0],AUTHORITY[\"EPSG\",32717]]"));
		Projector._items.add(new SpatialReferenceSystem(32718, "EPSG", 32718, "WGS 84 / UTM zone 18S",
				"+proj=utm +zone=18 +south +ellps=WGS84 +datum=WGS84 +units=m +no_defs",
				"PROJCS[\"WGS_1984_UTM_Zone_18S\",GEOGCS[\"GCS_WGS_1984\",DATUM[\"D_WGS_1984\",SPHEROID[\"WGS_1984\",6378137.0,298.257223563]],PRIMEM[\"Greenwich\",0.0],UNIT[\"Degree\",0.0174532925199433]],PROJECTION[\"Transverse_Mercator\"],PARAMETER[\"False_Easting\",500000.0],PARAMETER[\"False_Northing\",10000000.0],PARAMETER[\"Central_Meridian\",-75.0],PARAMETER[\"Scale_Factor\",0.9996],PARAMETER[\"Latitude_Of_Origin\",0.0],UNIT[\"Meter\",1.0],AUTHORITY[\"EPSG\",32718]]",
				"PROJCS[\"WGS_1984_UTM_Zone_18S\",GEOGCS[\"GCS_WGS_1984\",DATUM[\"D_WGS_1984\",SPHEROID[\"WGS_1984\",6378137.0,298.257223563]],PRIMEM[\"Greenwich\",0.0],UNIT[\"Degree\",0.0174532925199433]],PROJECTION[\"Transverse_Mercator\"],PARAMETER[\"False_Easting\",500000.0],PARAMETER[\"False_Northing\",10000000.0],PARAMETER[\"Central_Meridian\",-75.0],PARAMETER[\"Scale_Factor\",0.9996],PARAMETER[\"Latitude_Of_Origin\",0.0],UNIT[\"Meter\",1.0],AUTHORITY[\"EPSG\",32718]]"));
		Projector._items.add(new SpatialReferenceSystem(32719, "EPSG", 32719, "WGS 84 / UTM zone 19S",
				"+proj=utm +zone=19 +south +ellps=WGS84 +datum=WGS84 +units=m +no_defs",
				"PROJCS[\"WGS 84 / UTM zone 19S\",GEOGCS[\"WGS 84\",DATUM[\"WGS_1984\",SPHEROID[\"WGS 84\",6378137,298.257223563,AUTHORITY[\"EPSG\",\"7030\"]],TOWGS84[0,0,0,0,0,0,0],AUTHORITY[\"EPSG\",\"6326\"]],PRIMEM[\"Greenwich\",0,AUTHORITY[\"EPSG\",\"8901\"]],UNIT[\"degree\",0.01745329251994328,AUTHORITY[\"EPSG\",\"9122\"]],AUTHORITY[\"EPSG\",\"4326\"]],PROJECTION[\"Transverse_Mercator\"],PARAMETER[\"latitude_of_origin\",0],PARAMETER[\"central_meridian\",-69],PARAMETER[\"scale_factor\",0.9996],PARAMETER[\"false_easting\",500000],PARAMETER[\"false_northing\",10000000],UNIT[\"metre\",1,AUTHORITY[\"EPSG\",\"9001\"]],AUTHORITY[\"EPSG\",\"32719\"]]",
				"PROJCS[\"WGS_1984_UTM_Zone_19S\",GEOGCS[\"GCS_WGS_1984\",DATUM[\"D_WGS_1984\",SPHEROID[\"WGS_1984\",6378137.0,298.257223563]],PRIMEM[\"Greenwich\",0.0],UNIT[\"Degree\",0.0174532925199433]],PROJECTION[\"Transverse_Mercator\"],PARAMETER[\"False_Easting\",500000.0],PARAMETER[\"False_Northing\",10000000.0],PARAMETER[\"Central_Meridian\",-69.0],PARAMETER[\"Scale_Factor\",0.9996],PARAMETER[\"Latitude_Of_Origin\",0.0],UNIT[\"Meter\",1.0],AUTHORITY[\"EPSG\",32719]]"));
	}

	public static Geometry execute(Geometry geometry, int targetSrid) throws Exception {
		if (geometry == null)
			return geometry;
		final int targetSrid2 = (targetSrid == 0) ? geometry.getSRID() : targetSrid;
		if (geometry.getSRID() == targetSrid)
			return geometry;
		String sourceWkt = Projector._items.stream().filter(t -> t.getSrid().equals(geometry.getSRID())).findFirst()
				.get().getSrTextEsri();
		if (sourceWkt.equals(""))
			throw new Exception("source srid not valid");
		String targetWkt = Projector._items.stream().filter(t -> t.getSrid() == targetSrid2).findFirst().get()
				.getSrTextEsri();
		if (targetWkt.equals(""))
			throw new Exception("target srid not valid");
		CoordinateReferenceSystem sourceCRS = ReferencingFactoryFinder
				.getCRSFactory(null).createFromWKT(sourceWkt);
		CoordinateReferenceSystem targetCRS = ReferencingFactoryFinder
				.getCRSFactory(null).createFromWKT(targetWkt);
		CoordinateOperationFactory factory = ReferencingFactoryFinder
				.getCoordinateOperationFactory(null);

		// CoordinateReferenceSystem targetCRS2 = CRS.parseWKT("");
		// MathTransform transform2 = CRS.findMathTransform(sourceCRS,
		// targetCRS, true);

		CoordinateOperation operation = factory.createOperation(sourceCRS,
				targetCRS);
		MathTransform transform = operation.getMathTransform();
		// System.out.println(geometry.toText());
		Geometry g = JTS.transform(geometry, transform);
		g.setSRID(targetSrid);
		// JTS.makeValid(g, false);
		// System.out.println(g.toText());
		return g;

	}

	@Accessors(prefix = "_")
	@Data
	static class SpatialReferenceSystem {
		private Integer _srid;
		private String _authorityName;
		private Integer _authoritySrid;
		private String _refSysName;
		private String _proj4Text;
		private String _srText;
		private String _srTextEsri;

		public SpatialReferenceSystem(int srid, String authorityName, Integer authoritySrid, String refSysName,
				String proj4Text, String srText, String srTextEsri) {
			this._srid = srid;
			this._authorityName = authorityName;
			this._authoritySrid = authoritySrid;
			this._refSysName = refSysName;
			this._proj4Text = proj4Text;
			this._srText = srText;
			this._srTextEsri = srTextEsri;
		}
	}
}

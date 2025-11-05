package pe.gob.serfor.mcsniffs.service.util;

import java.util.Collection;
import java.util.Iterator;

import org.geotools.geojson.GeoJSON;
import org.geotools.geometry.jts.JTSFactoryFinder;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.LinearRing;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.operation.buffer.BufferOp;
import org.locationtech.jts.operation.buffer.BufferParameters;
import org.locationtech.jts.operation.polygonize.Polygonizer;

import pe.gob.serfor.mcsniffs.entity.util.spatial.Projector;

public class GeometriaUtil {
	public static Double calcularArea(Geometry geometria) {
		return geometria.getArea();
	}

	public static Geometry proyectar(Geometry geometria, int sridSalida) throws Exception {
		return Projector.execute(geometria, sridSalida);
	}

	public static Geometry simplify(Geometry geometry) {
		GeoJSON g = new GeoJSON();
		GeometryFactory factory = JTSFactoryFinder.getGeometryFactory();
		Geometry union = null;
		for (int i = 0; i < geometry.getNumGeometries(); i++) {
			Polygon polygon = (Polygon) geometry.getGeometryN(i);
			LinearRing linearRing = polygon.getExteriorRing();
			if (union == null)
				union = factory.createPolygon(linearRing);
			else
				union = union.union(factory.createPolygon(linearRing));
		}
		return deflate(inflate(union));
	}

	private static Geometry deflate(Geometry geometry) {
		BufferParameters bufferParameters = new BufferParameters();
		bufferParameters.setEndCapStyle(BufferParameters.CAP_ROUND);
		bufferParameters.setJoinStyle(BufferParameters.JOIN_MITRE);
		Geometry buffered = BufferOp.bufferOp(geometry, -.0001, bufferParameters);
		buffered.setUserData(geometry.getUserData());
		return buffered;
	}

	private static Geometry inflate(Geometry geometry) {
		BufferParameters bufferParameters = new BufferParameters();
		bufferParameters.setEndCapStyle(BufferParameters.CAP_ROUND);
		bufferParameters.setJoinStyle(BufferParameters.JOIN_MITRE);
		Geometry buffered = BufferOp.bufferOp(geometry, .0001, bufferParameters);
		buffered.setUserData(geometry.getUserData());
		return buffered;
	}
}

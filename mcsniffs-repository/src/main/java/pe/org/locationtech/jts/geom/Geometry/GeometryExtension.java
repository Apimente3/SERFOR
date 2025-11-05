package pe.org.locationtech.jts.geom.Geometry;

import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.WKBWriter;

public class GeometryExtension {
    public static byte[] toBytes(/*@This*/ Geometry thiz) {
        if (thiz == null)
            return null;
        WKBWriter wkb = new WKBWriter();
        byte[] geometryWkb = wkb.write(thiz);
        return geometryWkb;
    }
}

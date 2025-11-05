package pe.gob.serfor.mcsniffs.service.types;

import lombok.Data;
@Data
public class EsriGeometry {
	private SpatialReference spatialReference;
	private Object Rings;
	private Object Paths;
	private double x;
	private double y;
	String type;
	public EsriGeometry() {
		this.spatialReference = new EsriGeometry.SpatialReference();
	}
	
	@Data
	public static class SpatialReference  {
		int latestWkid;
		int wkid;
	}
}

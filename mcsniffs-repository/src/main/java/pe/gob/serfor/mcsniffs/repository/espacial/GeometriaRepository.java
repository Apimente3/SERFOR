package pe.gob.serfor.mcsniffs.repository.espacial;

import javax.sql.DataSource;

import org.locationtech.jts.geom.Geometry;
public interface GeometriaRepository {
	Geometry topologia(DataSource ds,Geometry geometria1, Geometry geometria2, String relacion) throws Exception;
}

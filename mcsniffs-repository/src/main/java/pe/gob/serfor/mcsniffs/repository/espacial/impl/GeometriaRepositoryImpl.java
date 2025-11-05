package pe.gob.serfor.mcsniffs.repository.espacial.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.geotools.geometry.jts.JTSFactoryFinder;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKBReader;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import lombok.experimental.ExtensionMethod;
import pe.gob.serfor.mcsniffs.repository.BaseRepository;
import pe.gob.serfor.mcsniffs.repository.espacial.GeometriaRepository;
import pe.org.locationtech.jts.geom.Geometry.GeometryExtension;

@ExtensionMethod({ GeometryExtension.class })
@Repository
public class GeometriaRepositoryImpl extends BaseRepository implements GeometriaRepository {

	@Override
	public Geometry topologia(DataSource ds,Geometry geometria1,Geometry geometria2, String relacion) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("geometria1", geometria1.toBytes());
			parametros.put("geometria2", geometria2.toBytes());
			parametros.put("srid", geometria1.getSRID());
			parametros.put("relacion", relacion);
			return (Geometry) super.findValue(ds, "dbo.geometria_topologia", parametros,new RowMapper<Geometry>() {
				@Override
				public Geometry mapRow(ResultSet rs, int rowNum) throws SQLException {
					var bytes = rs.getBytes("geometria");
					var srid = rs.getInt("srid");
					GeometryFactory factoria = JTSFactoryFinder.getGeometryFactory();
					WKBReader reader = new WKBReader(factoria);
					Geometry geometria = null;
					try {
						geometria = reader.read(bytes);
						if (geometria != null)
							geometria.setSRID(srid);
					} catch (ParseException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					return geometria;
				}			
			});
		} catch (Exception ex) {
			throw ex;
		}
	}

}
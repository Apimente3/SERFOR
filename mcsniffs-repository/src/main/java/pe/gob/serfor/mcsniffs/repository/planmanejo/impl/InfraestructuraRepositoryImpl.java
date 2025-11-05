package pe.gob.serfor.mcsniffs.repository.planmanejo.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.locationtech.jts.geom.Geometry;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import lombok.experimental.ExtensionMethod;
import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.InfraestructuraEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.InventarioForestalEntity;
import pe.gob.serfor.mcsniffs.entity.tipo.PropertyMap;
import pe.gob.serfor.mcsniffs.repository.BaseRepository;
import pe.gob.serfor.mcsniffs.repository.planmanejo.InfraestructuraRepository;
import pe.org.locationtech.jts.geom.Geometry.GeometryExtension;
@ExtensionMethod({ GeometryExtension.class })
@Repository
public class InfraestructuraRepositoryImpl extends BaseRepository<InfraestructuraEntity> implements InfraestructuraRepository {

	@Override
	public DMLEntity inac(DataSource ds, InfraestructuraEntity item) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", item.getId());
			parametros.put("idplanmanejo", item.getPlanManejo().getId());
			parametros.put("codigo", item.getCodigo());
			parametros.put("tipo", item.getTipo());
			parametros.put("nombre", item.getNombre());			
			parametros.put("sridOriginal", item.getSridOriginal());
			parametros.put("area", item.getArea());
			parametros.put("propiedades", item.getPropiedades().toString());
			parametros.put("nombrecapa", item.getNombreCapa());
			parametros.put("colorcapa", item.getColorCapa());
			parametros.put("observacion", item.getObservacion());
			parametros.put("seleccionado", item.getSeleccionado());
			parametros.put("geometria", item.getGeometria().toBytes());
			parametros.put("propiedad", item.getPropiedades().toString());
			parametros.put("srid", item.getGeometria().getSRID());
			parametros.put("fechaActual", item.getFechaActual());
			parametros.put("idUsuario", item.getIdUsuario());
			return this.upsert(ds, "planmanejo.pa_infraestructura_inac", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity eliminar(DataSource ds, Integer id, Integer idUsuario, LocalDate fechaActual) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", id);
			parametros.put("fechaActual", fechaActual);
			parametros.put("idUsuario", idUsuario);
			return this.delete(ds, "planmanejo.pa_infraestructura_eliminar", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<InfraestructuraEntity> encontrarPor(DataSource ds, Integer idPlanManejo, String codigo) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idplanmanejo", idPlanManejo);
			parametros.put("codigo", codigo);
			var self = this;
			return this.findBy(ds, "planmanejo.pa_infraestructura_encontrarpor", parametros, new RowMapper<InfraestructuraEntity>() {
				@Override
				public InfraestructuraEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
					var bytes = rs.getBytes("geometria");
					var srid = rs.getInt("srid");
					Geometry geometria = self.buildGeometry(bytes, srid);
					InfraestructuraEntity item = new InfraestructuraEntity();
					item.setId(rs.getInt("id"));
					item.getPlanManejo().setId(rs.getInt("idplanmanejo"));
					item.setCodigo(rs.getString("codigo"));
					item.setTipo(rs.getString("tipo"));
					item.setNombre(rs.getString("nombre"));
					item.setObservacion(rs.getString("observacion"));
					item.setSridOriginal(rs.getInt("sridoriginal"));
					item.setSeleccionado(rs.getBoolean("seleccionado"));
					item.setPropiedades(PropertyMap.from(rs.getString("propiedades")));
					/*item.setArea(rs.getDouble("area"));
					
					item.setNombreCapa(rs.getString("nombrecapa"));
					item.setColorCapa(rs.getString("nombrecapa"));*/
					item.setIdUsuario(rs.getInt("idusuario"));
					item.setGeometria(geometria);
					return item;
				}
				});
		} catch (Exception ex) {
			throw ex;
		}
	}

}

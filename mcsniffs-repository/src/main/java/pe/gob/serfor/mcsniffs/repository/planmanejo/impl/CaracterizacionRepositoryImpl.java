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

import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.CaracterizacionEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.InfraestructuraEntity;
import pe.gob.serfor.mcsniffs.repository.BaseRepository;
import pe.gob.serfor.mcsniffs.repository.planmanejo.CaracterizacionRepository;
@Repository
public class CaracterizacionRepositoryImpl extends BaseRepository<CaracterizacionEntity> implements CaracterizacionRepository {

	@Override
	public DMLEntity inac(DataSource ds, CaracterizacionEntity item) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", item.getId());
			parametros.put("idplanmanejo", item.getPlanManejo().getId());
			parametros.put("codigo", item.getCodigo());
			parametros.put("nombre", item.getNombre());
			parametros.put("seleccionado", item.getSeleccionado());
			parametros.put("detalle", item.getDetalle());
			parametros.put("idpadre", item.getPadre().getId());
			parametros.put("fechaActual", item.getFechaActual());
			parametros.put("idUsuario", item.getIdUsuario());
			return this.upsert(ds, "planmanejo.pa_caracterizacion_inac", parametros);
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
			return this.delete(ds, "planmanejo.pa_caracterizacion_eliminar", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<CaracterizacionEntity> encontrarPor(DataSource ds, Integer idPlanManejo, String codigo) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idplanmanejo", idPlanManejo);
			parametros.put("codigo", codigo);
			var self = this;
			return this.findBy(ds, "planmanejo.pa_caracterizacion_encontrarpor", parametros, new RowMapper<CaracterizacionEntity>() {
				@Override
				public CaracterizacionEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
					CaracterizacionEntity item = new CaracterizacionEntity();
					item.setPadre(new CaracterizacionEntity());
					item.setId(rs.getInt("id"));
					item.getPlanManejo().setId(rs.getInt("idplanmanejo"));
					item.setCodigo(rs.getString("codigo"));
					item.setNombre(rs.getString("nombre"));
					item.setSeleccionado(rs.getBoolean("seleccionado"));
					item.setDetalle(rs.getString("detalle"));
					item.getPadre().setId(rs.getInt("idpadre"));
					item.setIdUsuario(rs.getInt("idusuario"));
					return item;
				}
				});
		} catch (Exception ex) {
			throw ex;
		}
	}

}

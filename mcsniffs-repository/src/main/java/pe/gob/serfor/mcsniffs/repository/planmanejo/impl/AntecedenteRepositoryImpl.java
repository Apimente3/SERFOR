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
import pe.gob.serfor.mcsniffs.entity.planmanejo.AntecedenteEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.CaracterizacionEntity;
import pe.gob.serfor.mcsniffs.repository.BaseRepository;
import pe.gob.serfor.mcsniffs.repository.planmanejo.AntecedenteRepository;

@Repository
public class AntecedenteRepositoryImpl extends BaseRepository<AntecedenteEntity> implements AntecedenteRepository {

	@Override
	public DMLEntity inac(DataSource ds, AntecedenteEntity item) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", item.getId());
			parametros.put("idplanmanejo", item.getPlanManejo().getId());
			parametros.put("tipo", item.getTipo());
			parametros.put("codigo", item.getCodigo());
			parametros.put("especies", item.getEspeciesString());
//			parametros.put("observacion", item.getObservacion());
//			parametros.put("conflicto", item.getConflicto());
//			parametros.put("propuestasolucion", item.getPropuestaSolucion());
			parametros.put("observacion", item.getObservacionesString());
			parametros.put("conflicto", item.getConflictosString());
			parametros.put("propuestasolucion", item.getPropuestaSolucionString());
			parametros.put("fechaActual", item.getFechaActual());
			parametros.put("idUsuario", item.getIdUsuario());
			return this.upsert(ds, "planmanejo.pa_antecedente_inac", parametros);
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
			return this.delete(ds, "planmanejo.pa_antecedente_eliminar", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<AntecedenteEntity> encontrarPor(DataSource ds, Integer idPlanManejo, String codigo) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idplanmanejo", idPlanManejo);
			parametros.put("codigo", codigo);
			var self = this;
			return this.findBy(ds, "planmanejo.pa_antecedente_encontrarpor", parametros, new RowMapper<AntecedenteEntity>() {
				@Override
				public AntecedenteEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
					AntecedenteEntity item = new AntecedenteEntity();
					item.setId(rs.getInt("id"));
					item.getPlanManejo().setId(rs.getInt("idplanmanejo"));
					item.setTipo(rs.getString("tipo"));
					item.setCodigo(rs.getString("codigo"));
//					item.setObservacion(rs.getString("observacion"));
//					item.setConflicto(rs.getString("conflicto"));
//					item.setPropuestaSolucion(rs.getString("propuestasolucion"));
					item.setObservacionesString(rs.getString("observacion"));
					item.setConflictosString(rs.getString("conflicto"));
					item.setPropuestaSolucionString(rs.getString("propuestasolucion"));
					item.setEspeciesString(rs.getString("especie"));
					item.setIdUsuario(rs.getInt("idusuario"));
					return item;
				}
				});
		} catch (Exception ex) {
			throw ex;
		}
	}

}

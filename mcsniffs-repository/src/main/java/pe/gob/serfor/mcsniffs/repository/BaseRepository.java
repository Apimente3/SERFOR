package pe.gob.serfor.mcsniffs.repository;

import java.io.Serializable;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import javax.sql.DataSource;

import org.geotools.geometry.jts.JTSFactoryFinder;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKBReader;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.jdbc.core.support.JdbcDaoSupport;

import pe.gob.serfor.mcsniffs.entity.BaseEntity;
import pe.gob.serfor.mcsniffs.entity.DMLEntity;

public abstract class BaseRepository<TEntity extends BaseEntity> {

	protected DMLEntity insert(DataSource ds, String storedProcedure, Map<String, Object> parameters) throws Exception {
		return this.upsert(ds, storedProcedure, parameters);
	}

	protected DMLEntity update(DataSource ds, String storedProcedure, Map<String, Object> parameters) throws Exception {
		return this.upsert(ds, storedProcedure, parameters);
	}

	protected DMLEntity delete(DataSource ds, String storedProcedure, Map<String, Object> parameters) throws Exception {
		return this.upsert(ds, storedProcedure, parameters);
	}

	protected DMLEntity upsert(DataSource ds, String storedProcedure, Map<String, Object> parameters) throws Exception {
		Map<String, Object> results = this._configProcedure(ds, storedProcedure, parameters, null);
		List<DMLEntity> items = (List<DMLEntity>) results.get("list");
		DMLEntity item = new DMLEntity();
		item.setSuccess(false);
		if (items.size() > 0) {
			item = items.get(0);
			item.setSuccess(true);
		}
		return item;
	}

	protected TEntity findOne(DataSource ds, String storedProcedure, Map<String, Object> parameters,
			RowMapper<TEntity> mapper) throws Exception {
		Map<String, Object> results = this._configProcedure(ds, storedProcedure, parameters, mapper);
		List<TEntity> items = (List<TEntity>) results.get("list");
		TEntity item = null;
		if (items.size() > 0) {
			item = items.get(0);
		}
		return item;
	}

	protected <TEntity2 extends BaseEntity> TEntity2 findOtherOne(DataSource ds, String storedProcedure,
			Map<String, Object> parameters, RowMapper<TEntity2> mapper) throws Exception {
		Map<String, Object> results = this._configProcedure(ds, storedProcedure, parameters, mapper);
		List<TEntity2> items = (List<TEntity2>) results.get("list");
		TEntity2 item = null;
		if (items.size() > 0) {
			item = items.get(0);
		}
		return item;
	}

	protected List<TEntity> findBy(DataSource ds, String storedProcedure, Map<String, Object> parameters,
			RowMapper<TEntity> mapper) throws Exception {
		Map<String, Object> results = this._configProcedure(ds, storedProcedure, parameters, mapper);
		List<TEntity> items = (List<TEntity>) results.get("list");
		return items;
	}

	protected <TEntity2 extends BaseEntity> List<TEntity2> findOtherBy(DataSource ds, String storedProcedure,
			Map<String, Object> parameters, RowMapper<TEntity2> mapper) throws Exception {
		Map<String, Object> results = this._configProcedure(ds, storedProcedure, parameters, mapper);
		List<TEntity2> items = (List<TEntity2>) results.get("list");
		return items;
	}

	protected <TEntity2 extends BaseEntity> List<TEntity2> findAll(DataSource ds, String storedProcedure,
			RowMapper<TEntity2> mapper) throws Exception {
		Map<String, Object> parameters = new HashMap<>();
		Map<String, Object> results = this._configProcedure(ds, storedProcedure, parameters, mapper);
		@SuppressWarnings("unchecked")
		List<TEntity2> items = (List<TEntity2>) results.get("list");
		return items;
	}

	protected Object findValue(DataSource ds, String storedProcedure, Map<String, Object> parameters) throws Exception {
		Map<String, Object> results = this._configProcedure(ds, storedProcedure, parameters, new RowMapper<Object>() {
			@Override
			public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
				return rs.getObject(1);
			}
		});
		List<Object> items = (List<Object>) results.get("list");
		Object value = null;
		if (items.size() > 0) {
			value = items.get(0);
		}
		return value;
	}

	protected <T> T findValue(DataSource ds, String storedProcedure, Map<String, Object> parameters,
			RowMapper<T> mapper) throws Exception {
		Map<String, Object> results = this._configProcedure(ds, storedProcedure, parameters, mapper);
		List<T> items = (List<T>) results.get("list");
		T value = null;
		if (items.size() > 0) {
			value = items.get(0);
		}
		return value;
	}
	protected <T> List<T> findValues(DataSource ds, String storedProcedure, Map<String, Object> parameters,
			RowMapper<T> mapper) throws Exception {
		Map<String, Object> results = this._configProcedure(ds, storedProcedure, parameters, mapper);
		List<T> items = (List<T>) results.get("list");		
		return items;
	}
	private Map<String, Object> _configProcedure(DataSource ds, String storedProcedure, Map<String, Object> parameters,
			RowMapper<?> mapper) throws Exception {
		if (mapper == null)
			mapper = new RowMapper<DMLEntity>() {
				@Override
				public DMLEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
					DMLEntity item = new DMLEntity();
					if (rs.getMetaData().getColumnCount() <= 2) {
						item.setId(rs.getInt("id"));
						item.setRowsAffected(null);
					}else {
						item.getError().setNumber(rs.getInt("ErrorNumero"));
						item.getError().setSeverity(rs.getString("ErrorSeveridad"));
						item.getError().setState(rs.getString("ErrorEstado"));
						item.getError().setProcedure(rs.getString("ErrorProcedimiento"));
						item.getError().setLine(rs.getInt("ErrorLinea"));
						item.getError().setMessage(rs.getString("ErrorMensaje"));
					}
					return item;
				}

			};
		String[] partes = storedProcedure.split(Pattern.quote("."));
		JdbcTemplate jdbcTemplate = new JdbcTemplate(ds);
		jdbcTemplate.setResultsMapCaseInsensitive(true);
		SimpleJdbcCall jdbc = new SimpleJdbcCall(jdbcTemplate);
		jdbc.withSchemaName(partes[0]);
		jdbc.withProcedureName(partes[1]);
		if (mapper != null)
			jdbc.returningResultSet("list", mapper);
		SqlParameterSource sqlParameters = new MapSqlParameterSource(parameters);
		Map<String, Object> results = jdbc.execute(sqlParameters);
		return results;
	}

	protected Geometry buildGeometry(byte[] bytes, int srid) {
		GeometryFactory factoria = JTSFactoryFinder.getGeometryFactory();
		WKBReader reader = new WKBReader(factoria);
		Geometry geometry = null;
		try {
			geometry = reader.read(bytes);
			if (geometry != null)
				geometry.setSRID(srid);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return geometry;
	}
}

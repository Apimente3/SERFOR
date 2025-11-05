package pe.gob.serfor.mcsniffs.repository.impl.aprovechamiento;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.sql.Types;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.locationtech.jts.geom.Geometry;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ParameterizedPreparedStatementSetter;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import lombok.experimental.ExtensionMethod;
import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.Aprovechamiento.ArbolProductoDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.Aprovechamiento.ArbolProductoEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.InventarioForestalEntity;
import pe.gob.serfor.mcsniffs.entity.tipo.PropertyMap;
import pe.gob.serfor.mcsniffs.repository.BaseRepository;
import pe.gob.serfor.mcsniffs.repository.aprovechamiento.ArbolProductoRepository;
import pe.org.locationtech.jts.geom.Geometry.GeometryExtension;

@ExtensionMethod({ GeometryExtension.class })
@Repository("ArbolProductoRepository")
@Qualifier("ArbolProductoRepository")
public class ArbolProductoRepositoryImpl extends BaseRepository<ArbolProductoEntity>
		implements ArbolProductoRepository {

	@Override
	public DMLEntity inac(DataSource ds, ArbolProductoEntity item) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("IdArbolProducto", item.getId());
			parametros.put("IdUsuarioRegistro", item.getIdUsuario());
			parametros.put("IdPlanManejo", item.getPlanManejo().getId());
			parametros.put("CodigoMetodocarga", "" + item.getCodigoMetodoCarga());
			parametros.put("IdArchivo", item.getIdArchivo());
			return this.upsert(ds, "Aprovechamiento.pa_ArbolProducto_InsertarActualizar", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity eliminar(DataSource ds, Integer idArchivo, Integer idUsuario) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("IdArchivo", idArchivo);
			parametros.put("IdUsuario", idUsuario);
			return this.delete(ds, "Aprovechamiento.pa_ArbolProducto_eliminar", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity insertarDetalleLote(DataSource ds, Integer id,
			List<ArbolProductoDetalleEntity> items) throws Exception {
		Integer tamanioLote = 500;
		try {
			ds.getConnection().setClientInfo("rewriteBatchedStatements", "true");
			JdbcTemplate jdbcTemplate = new JdbcTemplate(ds);
			jdbcTemplate.setResultsMapCaseInsensitive(true);
			int[][] ids = jdbcTemplate.batchUpdate(
					"{call Aprovechamiento.pa_ArbolProductoDetalle_Insertar(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)}",
					items, tamanioLote,
					new ParameterizedPreparedStatementSetter<ArbolProductoDetalleEntity>() {
						public void setValues(PreparedStatement ps,
								ArbolProductoDetalleEntity item) throws SQLException {
							ps.setInt(1, id);
							ps.setObject(2, item.getIdParcela(), Types.INTEGER);
							ps.setString(3, item.getParcela());
							ps.setObject(4, item.getUnidadTrabajo(), Types.VARCHAR);
							ps.setObject(5, item.getFaja(), Types.VARCHAR);
							ps.setObject(6, item.getIdNombreComun(), Types.INTEGER);
							ps.setObject(7, item.getIdNombreCientifico(), Types.INTEGER);
							ps.setString(8, item.getNombreComun());
							ps.setString(9, item.getNombreCientifico());
							ps.setString(10, item.getNombreNativo());
							ps.setString(11, item.getNombreComercial());
							ps.setString(12, item.getNombreAlterno());
							ps.setString(13, item.getFamilia());
							ps.setString(14, item.getDescripcion());
							ps.setString(15, item.getNumeroArbol());
							ps.setString(16, item.getCodigoArbol());
							ps.setString(17, item.getCodigoArbolMc());
							ps.setObject(18, item.getDmc(), Types.DOUBLE);
							ps.setObject(19, item.getDap(), Types.DOUBLE);
							ps.setObject(20, item.getAlturaComercial(), Types.DOUBLE);
							ps.setObject(21, item.getAlturalTotal(), Types.DOUBLE);
							ps.setString(22, item.getCodigoCalidadFuste());
							ps.setString(23, item.getCalidadFuste());
							ps.setObject(24, item.getVolumen(), Types.DOUBLE);
							ps.setObject(25, item.getFactorForma(), Types.DOUBLE);
							ps.setObject(26, item.getIdCondicionArbol(), Types.INTEGER);
							ps.setString(27, item.getCondicionArbol());
							ps.setString(28, item.getCodigoEstadoFitoSanitario());
							ps.setString(29, item.getEstadoFitoSanitario());
							ps.setString(30, item.getZona());
							ps.setObject(31, item.getX(), Types.DOUBLE);
							ps.setObject(32, item.getY(), Types.DOUBLE);
							ps.setObject(33, item.getCodigoEstadoArbol());
							ps.setObject(34, item.getCantidad(), Types.DOUBLE);
							ps.setString(35, item.getCodigoUnidadMedida());
							ps.setString(36, item.getProductoTipo());
							ps.setDate(37, item.getFechaTala() == null ? null
									: new java.sql.Date(Date
											.from(item.getFechaTala().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
							ps.setObject(38, item.getVolumenTala(), Types.DOUBLE);
							ps.setDate(39, item.getFechaTrozado() == null ? null
									: new java.sql.Date(Date.from(
											item.getFechaTrozado().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
							ps.setObject(40, item.getVolumenTrozado(), Types.DOUBLE);
							ps.setString(41, item.getNota());
							ps.setString(42, item.getImagen());
							ps.setString(43, item.getAudio());
							ps.setBytes(44, item.getGeometria().getGeometria().toBytes());
							ps.setInt(45,
									item.getGeometria().getGeometria() != null
											? item.getGeometria().getGeometria().getSRID()
											: 0);
							ps.setInt(46,
									item.getGeometria().getSridOriginal() != null
											? item.getGeometria().getSridOriginal()
											: 0);
							ps.setDouble(47,
									item.getGeometria().getArea() != null ? item.getGeometria().getSridOriginal() : 0);
							ps.setString(48,
									item.getGeometria().getPropiedades() != null
											? item.getGeometria().getPropiedades().toString()
											: "");
							ps.setString(49,
									item.getGeometria().getTipoCapa() != null ? item.getGeometria().getTipoCapa() : "");
							ps.setString(50,
									item.getGeometria().getNombre() != null ? item.getGeometria().getNombre() : "");
							ps.setString(51,
									item.getGeometria().getColor() != null ? item.getGeometria().getColor() : "");
							ps.setString(52, item.getUnidadMedida());
							ps.setString(53, item.getSubProductoTipo());
							ps.setString(54, item.getLugarUbica());
							ps.setObject(55, item.getDensidad(), Types.DOUBLE);
							ps.setInt(56, item.getIdUsuario());
							ps.setDate(57, new java.sql.Date(
									Date.from(item.getFechaActual().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
							ps.setString(58, item.getObservacion());
						}
					});
			int[] ids2 = Arrays.stream(ids).flatMapToInt(Arrays::stream).toArray();
			DMLEntity respuesta = new DMLEntity();
			respuesta.setIds(ids2);
			return respuesta;
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity insertarDetalleLoteSincronizado(DataSource ds, Integer id,
			List<ArbolProductoDetalleEntity> items) throws Exception {
		Integer tamanioLote = 500;
		try {
			ds.getConnection().setClientInfo("rewriteBatchedStatements", "true");
			JdbcTemplate jdbcTemplate = new JdbcTemplate(ds);
			jdbcTemplate.setResultsMapCaseInsensitive(true);
			int[][] ids = jdbcTemplate.batchUpdate(
					"{call Aprovechamiento.pa_ArbolProductoDetalle_InsertarSincronizado(?,?,?)}",
					items, tamanioLote,
					new ParameterizedPreparedStatementSetter<ArbolProductoDetalleEntity>() {
						public void setValues(PreparedStatement ps,
								ArbolProductoDetalleEntity item) throws SQLException {
							ps.setInt(1, id);
							ps.setInt(2, item.getId());
							ps.setInt(3, item.getIdUsuario());
						}
					});
			int[] ids2 = Arrays.stream(ids).flatMapToInt(Arrays::stream).toArray();
			DMLEntity respuesta = new DMLEntity();
			respuesta.setIds(ids2);
			return respuesta;
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<ArbolProductoEntity> listarArbolAprovechar(DataSource ds, ArbolProductoEntity item)
			throws Exception {
		Map<String, Object> parametros = new HashMap<>();
		try {
			parametros.put("IdPlanManejo", item.getPlanManejo().getId());
			parametros.put("TipoProducto", item.getTipoProducto());
			var self = this;
			return super.findBy(ds, "Aprovechamiento.pa_ArbolProducto_Listar", parametros,
					new RowMapper<ArbolProductoEntity>() {

						@Override
						public ArbolProductoEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							var bytes = rs.getBytes("geometria");
							var srid = rs.getInt("srid");

							Geometry geometria = self.buildGeometry(bytes, srid);
							ArbolProductoEntity item = new ArbolProductoEntity();
							item.setId(rs.getInt("id"));
							item.getDetalle().setId(rs.getInt("detalleid"));
							item.getDetalle().setParcela(rs.getString("parcela"));
							item.getDetalle().setFaja(rs.getString("faja"));
							item.getDetalle().setNumeroArbol(rs.getString("numeroarbol"));
							item.getDetalle().setCodigoArbol(rs.getString("codigo"));
							item.getDetalle().setDap(rs.getDouble("dap"));
							item.getDetalle().setAlturaComercial(rs.getDouble("alturacomercial"));
							item.getDetalle().setVolumen(rs.getDouble("volumen"));
							item.getDetalle().setCalidadFuste(rs.getString("fuste"));
							item.getDetalle().setX(rs.getDouble("x"));
							item.getDetalle().setY(rs.getDouble("y"));
							item.getDetalle().setCondicionArbol(rs.getString("condicion"));
							item.getDetalle().setNombreComun(rs.getString("nombrecomun"));
							item.getDetalle().setNombreCientifico(rs.getString("nombrecientifico"));
							item.getDetalle().setDescripcion(rs.getString("descripcion"));
							item.getDetalle().setObservacion(rs.getString("observacion"));
							item.getDetalle().getGeometria().setGeometria(geometria);
							item.getDetalle().getGeometria().setSridOriginal(rs.getInt("sridoriginal"));
							item.getDetalle().getGeometria().setTipoCapa(rs.getString("tipogeometria"));
							item.getDetalle().getGeometria()
									.setPropiedades(PropertyMap.from(rs.getString("propiedades")));
							item.getDetalle().getGeometria().setNombre(rs.getString("nombrecapa"));
							item.getDetalle().getGeometria().setColor(rs.getString("colorCapa"));
							item.getDetalle().getGeometria().setArea(rs.getDouble("area"));
							item.getDetalle().setUnidadMedida(rs.getString("unidadMedida"));
							item.getDetalle().setSubProductoTipo(rs.getString("subProductoTipo"));
							item.getDetalle().setLugarUbica("lugarUbica");
							item.getDetalle().setDensidad(rs.getDouble("densidad"));
							item.setIdArchivo(rs.getInt("idArchivo"));
							item.setNombreArchivo(rs.getString("nombreArchivo"));
							return item;
						}

					});
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<ArbolProductoEntity> listarArbolAprovecharResumen(DataSource ds, ArbolProductoEntity item)
			throws Exception {
		Map<String, Object> parametros = new HashMap<>();
		try {
			parametros.put("IdPlanManejo", item.getPlanManejo().getId());
			parametros.put("TipoProducto", item.getTipoProducto());
			return super.findBy(ds, "Aprovechamiento.pa_ArbolProducto_ListarResumen", parametros,
					new RowMapper<ArbolProductoEntity>() {
						@Override
						public ArbolProductoEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							ArbolProductoEntity item = new ArbolProductoEntity();
							item.getDetalle().setNombreComun(rs.getString("nombreComun"));
							item.getDetalle().setNombreCientifico(rs.getString("nombreCientifico"));
							item.getDetalle().setVolumen(rs.getDouble("volumen"));
							item.getDetalle().setCantidad(rs.getDouble("cantidad"));
							return item;
						}
					});
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity eliminarArbolDetalle(DataSource ds, Integer idPlanManejo, Integer idUsuario) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("IdPlanManejo", idPlanManejo);
			parametros.put("IdUsuario", idUsuario);
			return this.delete(ds, "Aprovechamiento.pa_ArbolProducto_eliminar", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}
}

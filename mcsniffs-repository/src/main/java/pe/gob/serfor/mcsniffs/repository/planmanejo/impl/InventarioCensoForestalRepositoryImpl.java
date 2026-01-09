package pe.gob.serfor.mcsniffs.repository.planmanejo.impl;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.sql.Types;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.ParameterMode;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;

import org.locationtech.jts.geom.Geometry;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ParameterizedPreparedStatementSetter;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.StopWatch;

import lombok.experimental.ExtensionMethod;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioCensoForestalRptResponse;
import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.InventarioCensoForestalDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionUmfEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.InventarioForestalEntity;
import pe.gob.serfor.mcsniffs.entity.tipo.PropertyMap;
import pe.gob.serfor.mcsniffs.repository.BaseRepository;
import pe.gob.serfor.mcsniffs.repository.planmanejo.InventarioCensoForestalRepository;
import pe.org.locationtech.jts.geom.Geometry.GeometryExtension;

@ExtensionMethod({ GeometryExtension.class })
@Repository("InventarioCensoForestalRepositoryNuevo")
@Qualifier("InventarioCensoForestalRepositoryNuevo")
public class InventarioCensoForestalRepositoryImpl extends BaseRepository<InventarioForestalEntity>
		implements InventarioCensoForestalRepository {



	@Override
	public DMLEntity inac(DataSource ds, InventarioForestalEntity item) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idInvenCensoForestal", item.getId());
			parametros.put("idUsuarioRegistro", item.getIdUsuario());
			parametros.put("codigoGeneral", item.getCorrelativo());
			parametros.put("subCodigoGeneral", item.getTipoRegistro());
			parametros.put("idPlanManejo", item.getPlanManejo().getId());
			parametros.put("intenCosecha", item.getIntensidad());
			parametros.put("porceSemill", item.getPorSemillero());
			parametros.put("porceAprove", item.getPorAprovechamiento());
			parametros.put("dcmPromedio", item.getDcmPromedio());
			parametros.put("ticIncremento", item.getTicIncremento());
			parametros.put("codigoMetodocarga", "" + item.getMetodologiaCarga());
			parametros.put("idArchivo", item.getIdArchivo());
			return this.upsert(ds, "PlanManejo.pa_InventarioCensoForestal_inac", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity insertarDetalleLote(DataSource ds, Integer id,
			List<InventarioForestalEntity.InventarioForestalDetalleEntity> items) throws Exception {
		try {
			ds.getConnection().setClientInfo("rewriteBatchedStatements", "true");
			JdbcTemplate jdbcTemplate = new JdbcTemplate(ds);
			jdbcTemplate.setQueryTimeout(7200);
			jdbcTemplate.setResultsMapCaseInsensitive(true);
			int[] ids = jdbcTemplate.batchUpdate(
					"{call planmanejo.inventarioforestal_insertardetalle(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)}",
					new BatchPreparedStatementSetter() {

						public void setValues(PreparedStatement ps, int i) throws SQLException {
							InventarioForestalEntity.InventarioForestalDetalleEntity item = items.get(i);
							ps.setInt(1, id);
							ps.setObject(2, item.getIdParcela(), Types.INTEGER);
							ps.setString(3, item.getParcela());
							ps.setObject(4, item.getIdBloque(), Types.INTEGER);
							ps.setString(5, item.getBloque());
							ps.setObject(6, item.getUnidadTrabajo(), Types.VARCHAR);
							ps.setObject(7, item.getFaja(), Types.VARCHAR);
							ps.setObject(8, item.getIdTipoBosque(), Types.INTEGER);
							ps.setString(9, item.getTipoRecurso());
							ps.setObject(10, item.getIdNombreComun(), Types.INTEGER);
							ps.setObject(11, item.getIdNombreCientifico(), Types.INTEGER);
							ps.setString(12, item.getNombreComun());
							ps.setString(13, item.getNombreCientifico());
							ps.setString(14, item.getNombreNativo());
							ps.setString(15, item.getNombreComercial());
							ps.setString(16, item.getNombreAlterno());
							ps.setString(17, item.getFamilia());
							ps.setString(18, item.getDescripcion());
							ps.setString(19, item.getNumeroArbol());
							ps.setString(20, item.getCodigoArbol());
							ps.setString(21, item.getCodigoArbolMc());
							ps.setObject(22, item.getDmc(), Types.DOUBLE);
							ps.setObject(23, item.getDmcPropuesto(), Types.DOUBLE);
							ps.setObject(24, item.getDap(), Types.DOUBLE);
							ps.setObject(25, item.getAlturaComercial(), Types.DOUBLE);
							ps.setObject(26, item.getAlturalTotal(), Types.DOUBLE);
							ps.setString(27, item.getCodigoCalidadFuste());
							ps.setString(28, item.getCalidadFuste());
							ps.setObject(29, item.getVolumen(), Types.DOUBLE);
							ps.setObject(30, item.getFactorForma(), Types.DOUBLE);
							ps.setObject(31, item.getCategoriaDiametrica(), Types.DOUBLE);
							ps.setObject(32, item.getIdCategoriaVegetacion(), Types.INTEGER);
							ps.setString(33, item.getCategoriaVegetacion());
							ps.setObject(34, item.getIdCondicionArbol(), Types.INTEGER);
							ps.setString(35, item.getCondicionArbol());
							ps.setObject(36, item.getMortandad(), Types.BOOLEAN);
							ps.setString(37, item.getCodigoEstadoFitoSanitario());
							ps.setString(38, item.getEstadoFitoSanitario());
							ps.setString(39, item.getZona());
							ps.setObject(40, item.getX(), Types.DOUBLE);
							ps.setObject(41, item.getY(), Types.DOUBLE);
							ps.setString(42, item.getCategoria());
							ps.setString(43, item.getCodigoEstadoArbol());
							ps.setObject(44, item.getCantidad(), Types.DOUBLE);
							ps.setString(45, item.getUnidadMedida());
							ps.setString(46, item.getTipoProducto());
							ps.setDate(47, item.getFechaTala() == null ? null
									: new java.sql.Date(Date
											.from(item.getFechaTala().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
							ps.setObject(48, item.getVolumenTala(), Types.DOUBLE);
							ps.setDate(49, item.getFechaTrozado() == null ? null
									: new java.sql.Date(Date.from(
											item.getFechaTrozado().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
							ps.setObject(50, item.getVolumenTrozado(), Types.DOUBLE);
							ps.setString(51, item.getNota());
							ps.setString(52, item.getImagen());
							ps.setString(53, item.getAudio());
							ps.setObject(54, item.getAreaBasal(), Types.DOUBLE);
							ps.setObject(55, item.getAreaArboles(), Types.DOUBLE);
							ps.setObject(56, item.getAreaBasal2(), Types.DOUBLE);
							ps.setObject(57, item.getVolumen2(), Types.DOUBLE);
							ps.setString(58, item.getTipoBosque());
							ps.setBytes(59, item.getGeometria().getGeometria().toBytes());
							ps.setInt(60, item.getGeometria().getGeometria().getSRID());
							ps.setInt(61, item.getGeometria().getSridOriginal());
							ps.setDouble(62, item.getGeometria().getArea());
							ps.setString(63, item.getGeometria().getPropiedades().toString());
							ps.setString(64, item.getGeometria().getTipoCapa());
							ps.setString(65, item.getGeometria().getNombre());
							ps.setString(66, item.getGeometria().getColor());
							ps.setInt(67, item.getIdUsuario());
							ps.setDate(68, new java.sql.Date(
									Date.from(item.getFechaActual().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
						}

						public int getBatchSize() {
							return items.size();
						}

					});
			ds.getConnection().setClientInfo("rewriteBatchedStatements", "false");
			DMLEntity respuesta = new DMLEntity();
			respuesta.setIds(ids);
			return respuesta;
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity insertarDetalleLote2(DataSource ds, Integer id,
			List<InventarioForestalEntity.InventarioForestalDetalleEntity> items)  throws Exception{
		Integer tamanioLote = 500;
		try {
			ds.getConnection().setClientInfo("rewriteBatchedStatements", "true");
			JdbcTemplate jdbcTemplate = new JdbcTemplate(ds);
			jdbcTemplate.setResultsMapCaseInsensitive(true);
			int[][] ids = jdbcTemplate.batchUpdate(
					"{call planmanejo.inventarioforestal_insertardetalle(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)}",
					items, tamanioLote,
					new ParameterizedPreparedStatementSetter<InventarioForestalEntity.InventarioForestalDetalleEntity>() {
						public void setValues(PreparedStatement ps,
								InventarioForestalEntity.InventarioForestalDetalleEntity item) throws SQLException {
							ps.setInt(1, id);
							ps.setObject(2, item.getIdParcela(), Types.INTEGER);
							ps.setString(3, item.getParcela());
							ps.setObject(4, item.getIdBloque(), Types.INTEGER);
							ps.setString(5, item.getBloque());
							ps.setObject(6, item.getUnidadTrabajo(), Types.VARCHAR);
							ps.setObject(7, item.getFaja(), Types.VARCHAR);
							ps.setObject(8, item.getIdTipoBosque(), Types.INTEGER);
							ps.setString(9, item.getTipoRecurso());
							ps.setObject(10, item.getIdNombreComun(), Types.INTEGER);
							ps.setObject(11, item.getIdNombreCientifico(), Types.INTEGER);
							ps.setString(12, item.getNombreComun());
							ps.setString(13, item.getNombreCientifico());
							ps.setString(14, item.getNombreNativo());
							ps.setString(15, item.getNombreComercial());
							ps.setString(16, item.getNombreAlterno());
							ps.setString(17, item.getFamilia());
							ps.setString(18, item.getDescripcion());
							ps.setString(19, item.getNumeroArbol());
							ps.setString(20, item.getCodigoArbol());
							ps.setString(21, item.getCodigoArbolMc());
							ps.setObject(22, item.getDmc(), Types.DOUBLE);
							ps.setObject(23, item.getDmcPropuesto(), Types.DOUBLE);
							ps.setObject(24, item.getDap(), Types.DOUBLE);
							ps.setObject(25, item.getAlturaComercial(), Types.DOUBLE);
							ps.setObject(26, item.getAlturalTotal(), Types.DOUBLE);
							ps.setString(27, item.getCodigoCalidadFuste());
							ps.setString(28, item.getCalidadFuste());
							ps.setObject(29, item.getVolumen(), Types.DOUBLE);
							ps.setObject(30, item.getFactorForma(), Types.DOUBLE);
							ps.setObject(31, item.getCategoriaDiametrica(), Types.DOUBLE);
							ps.setObject(32, item.getIdCategoriaVegetacion(), Types.INTEGER);
							ps.setString(33, item.getCategoriaVegetacion());
							ps.setObject(34, item.getIdCondicionArbol(), Types.INTEGER);
							ps.setString(35, item.getCondicionArbol());
							ps.setObject(36, item.getMortandad(), Types.BOOLEAN);
							ps.setString(37, item.getCodigoEstadoFitoSanitario());
							ps.setString(38, item.getEstadoFitoSanitario());
							ps.setString(39, item.getZona());
							ps.setObject(40, item.getX(), Types.DOUBLE);
							ps.setObject(41, item.getY(), Types.DOUBLE);
							ps.setString(42, item.getCategoria());
							ps.setString(43, item.getCodigoEstadoArbol());
							ps.setObject(44, item.getCantidad(), Types.DOUBLE);
							ps.setString(45, item.getUnidadMedida());
							ps.setString(46, item.getTipoProducto());
							ps.setDate(47, item.getFechaTala() == null ? null
									: new java.sql.Date(Date
											.from(item.getFechaTala().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
							ps.setObject(48, item.getVolumenTala(), Types.DOUBLE);
							ps.setDate(49, item.getFechaTrozado() == null ? null
									: new java.sql.Date(Date.from(
											item.getFechaTrozado().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
							ps.setObject(50, item.getVolumenTrozado(), Types.DOUBLE);
							ps.setString(51, item.getNota());
							ps.setString(52, item.getImagen());
							ps.setString(53, item.getAudio());
							ps.setObject(54, item.getAreaBasal(), Types.DOUBLE);
							ps.setObject(55, item.getAreaArboles(), Types.DOUBLE);
							ps.setObject(56, item.getAreaBasal2(), Types.DOUBLE);
							ps.setObject(57, item.getVolumen2(), Types.DOUBLE);
							ps.setString(58, item.getTipoBosque());
							ps.setBytes(59, item.getGeometria().getGeometria().toBytes());
							ps.setInt(60, item.getGeometria().getGeometria().getSRID());
							ps.setInt(61, item.getGeometria().getSridOriginal());
							ps.setDouble(62, item.getGeometria().getArea());
							ps.setString(63, item.getGeometria().getPropiedades().toString());
							ps.setString(64, item.getGeometria().getTipoCapa());
							ps.setString(65, item.getGeometria().getNombre());
							ps.setString(66, item.getGeometria().getColor());
							ps.setInt(67, item.getIdUsuario());
							ps.setDate(68, new java.sql.Date(
									Date.from(item.getFechaActual().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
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
	public DMLEntity insertarDetalleLoteSinGeometria(DataSource ds, Integer id, List<InventarioForestalEntity.InventarioForestalDetalleEntity> items) throws Exception {
		Integer tamanioLote = 500;
		try {
			ds.getConnection().setClientInfo("rewriteBatchedStatements", "true");
			JdbcTemplate jdbcTemplate = new JdbcTemplate(ds);
			jdbcTemplate.setResultsMapCaseInsensitive(true);
			int[][] ids = jdbcTemplate.batchUpdate(
					"{call planmanejo.inventarioforestal_insertardetalle(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)}",
					items, tamanioLote,
					new ParameterizedPreparedStatementSetter<InventarioForestalEntity.InventarioForestalDetalleEntity>() {
						public void setValues(PreparedStatement ps,
											  InventarioForestalEntity.InventarioForestalDetalleEntity item) throws SQLException {
							ps.setInt(1, id);
							ps.setObject(2, item.getIdParcela(), Types.INTEGER);
							ps.setString(3, item.getParcela());
							ps.setObject(4, item.getIdBloque(), Types.INTEGER);
							ps.setString(5, item.getBloque());
							ps.setObject(6, item.getUnidadTrabajo(), Types.VARCHAR);
							ps.setObject(7, item.getFaja(), Types.VARCHAR);
							ps.setObject(8, item.getIdTipoBosque(), Types.INTEGER);
							ps.setString(9, item.getTipoRecurso());
							ps.setObject(10, item.getIdNombreComun(), Types.INTEGER);
							ps.setObject(11, item.getIdNombreCientifico(), Types.INTEGER);
							ps.setString(12, item.getNombreComun());
							ps.setString(13, item.getNombreCientifico());
							ps.setString(14, item.getNombreNativo());
							ps.setString(15, item.getNombreComercial());
							ps.setString(16, item.getNombreAlterno());
							ps.setString(17, item.getFamilia());
							ps.setString(18, item.getDescripcion());
							ps.setString(19, item.getNumeroArbol());
							ps.setString(20, item.getCodigoArbol());
							ps.setString(21, item.getCodigoArbolMc());
							ps.setObject(22, item.getDmc(), Types.DOUBLE);
							ps.setObject(23, item.getDmcPropuesto(), Types.DOUBLE);
							ps.setObject(24, item.getDap(), Types.DOUBLE);
							ps.setObject(25, item.getAlturaComercial(), Types.DOUBLE);
							ps.setObject(26, item.getAlturalTotal(), Types.DOUBLE);
							ps.setString(27, item.getCodigoCalidadFuste());
							ps.setString(28, item.getCalidadFuste());
							ps.setObject(29, item.getVolumen(), Types.DOUBLE);
							ps.setObject(30, item.getFactorForma(), Types.DOUBLE);
							ps.setObject(31, item.getCategoriaDiametrica(), Types.DOUBLE);
							ps.setObject(32, item.getIdCategoriaVegetacion(), Types.INTEGER);
							ps.setString(33, item.getCategoriaVegetacion());
							ps.setObject(34, item.getIdCondicionArbol(), Types.INTEGER);
							ps.setString(35, item.getCondicionArbol());
							ps.setObject(36, item.getMortandad(), Types.BOOLEAN);
							ps.setString(37, item.getCodigoEstadoFitoSanitario());
							ps.setString(38, item.getEstadoFitoSanitario());
							ps.setString(39, item.getZona());
							ps.setObject(40, item.getX(), Types.DOUBLE);
							ps.setObject(41, item.getY(), Types.DOUBLE);
							ps.setString(42, item.getCategoria());
							ps.setString(43, item.getCodigoEstadoArbol());
							ps.setObject(44, item.getCantidad(), Types.DOUBLE);
							ps.setString(45, item.getUnidadMedida());
							ps.setString(46, item.getTipoProducto());
							ps.setDate(47, item.getFechaTala() == null ? null
									: new java.sql.Date(Date
									.from(item.getFechaTala().atStartOfDay(ZoneId.systemDefault()).toInstant())
									.getTime()));
							ps.setObject(48, item.getVolumenTala(), Types.DOUBLE);
							ps.setDate(49, item.getFechaTrozado() == null ? null
									: new java.sql.Date(Date.from(
											item.getFechaTrozado().atStartOfDay(ZoneId.systemDefault()).toInstant())
									.getTime()));
							ps.setObject(50, item.getVolumenTrozado(), Types.DOUBLE);
							ps.setString(51, item.getNota());
							ps.setString(52, item.getImagen());
							ps.setString(53, item.getAudio());
							ps.setObject(54, item.getAreaBasal(), Types.DOUBLE);
							ps.setObject(55, item.getAreaArboles(), Types.DOUBLE);
							ps.setObject(56, item.getAreaBasal2(), Types.DOUBLE);
							ps.setObject(57, item.getVolumen2(), Types.DOUBLE);
							ps.setString(58, item.getTipoBosque());
//							ps.setBytes(59, item.getGeometria().getGeometria().toBytes());
						//	ps.setInt(60, item.getGeometria().getGeometria().getSRID());
//							ps.setInt(61, item.getGeometria().getSridOriginal());
//							ps.setDouble(62, item.getGeometria().getArea());
//							ps.setString(63, item.getGeometria().getPropiedades().toString());
//							ps.setString(64, item.getGeometria().getTipoCapa());
//							ps.setString(65, item.getGeometria().getNombre());
//							ps.setString(66, item.getGeometria().getColor());
							ps.setNull(59, java.sql.Types.BINARY);
							ps.setNull(60, java.sql.Types.INTEGER);
							ps.setNull(61, java.sql.Types.INTEGER);
							ps.setNull(62, java.sql.Types.DOUBLE);
							ps.setNull(63, java.sql.Types.VARCHAR);
							ps.setNull(64, java.sql.Types.VARCHAR);
							ps.setNull(65, java.sql.Types.VARCHAR);
							ps.setNull(66, java.sql.Types.VARCHAR);
							ps.setInt(67, item.getIdUsuario());
							ps.setDate(68, new java.sql.Date(
									Date.from(item.getFechaActual().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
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
	public DMLEntity insertarDetalleLote2DEMA(DataSource ds, Integer id,
			List<InventarioForestalEntity.InventarioForestalDetalleEntity> items
			, String codigotipo)  throws Exception{
		Integer tamanioLote = 500;
		try {
			ds.getConnection().setClientInfo("rewriteBatchedStatements", "true");
			JdbcTemplate jdbcTemplate = new JdbcTemplate(ds);
			jdbcTemplate.setResultsMapCaseInsensitive(true);
			int[][] ids = jdbcTemplate.batchUpdate(
					"{call planmanejo.inventarioforestal_insertardetalle(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)}",
					items, tamanioLote,
					new ParameterizedPreparedStatementSetter<InventarioForestalEntity.InventarioForestalDetalleEntity>() {
						public void setValues(PreparedStatement ps,
								InventarioForestalEntity.InventarioForestalDetalleEntity item) throws SQLException {
							ps.setInt(1, id);
							ps.setObject(2, item.getIdParcela(), Types.INTEGER);
							ps.setString(3, item.getParcela());
							ps.setObject(4, item.getIdBloque(), Types.INTEGER);
							ps.setString(5, item.getBloque());
							ps.setObject(6, item.getUnidadTrabajo(), Types.VARCHAR);
							ps.setObject(7, item.getFaja(), Types.VARCHAR);
							ps.setObject(8, item.getIdTipoBosque(), Types.INTEGER);
							ps.setObject(9, item.getTipoRecurso(), Types.VARCHAR);//codigotipo
							ps.setObject(10, item.getIdNombreComun(), Types.INTEGER);
							ps.setObject(11, item.getIdNombreCientifico(), Types.INTEGER);
							ps.setString(12, item.getNombreComun());
							ps.setString(13, item.getNombreCientifico());
							ps.setString(14, item.getNombreNativo());
							ps.setString(15, item.getNombreComercial());
							ps.setString(16, item.getNombreAlterno());
							ps.setString(17, item.getFamilia());
							ps.setString(18, item.getDescripcion());
							ps.setString(19, item.getNumeroArbol());
							ps.setString(20, item.getCodigoArbol());
							ps.setString(21, item.getCodigoArbolMc());
							ps.setObject(22, item.getDmc(), Types.DOUBLE);
							ps.setObject(23, item.getDmcPropuesto(), Types.DOUBLE);
							ps.setObject(24, item.getDap(), Types.DOUBLE);
							ps.setObject(25, item.getAlturaComercial(), Types.DOUBLE);
							ps.setObject(26, item.getAlturalTotal(), Types.DOUBLE);
							ps.setString(27, item.getCodigoCalidadFuste());
							ps.setString(28, item.getCalidadFuste());
							ps.setObject(29, item.getVolumen(), Types.DOUBLE);
							ps.setObject(30, item.getFactorForma(), Types.DOUBLE);
							ps.setObject(31, item.getCategoriaDiametrica(), Types.DOUBLE);
							ps.setObject(32, item.getIdCategoriaVegetacion(), Types.INTEGER);
							ps.setString(33, item.getCategoriaVegetacion());
							ps.setObject(34, item.getIdCondicionArbol(), Types.INTEGER);
							ps.setString(35, item.getCondicionArbol());
							ps.setObject(36, item.getMortandad(), Types.BOOLEAN);
							ps.setString(37, item.getCodigoEstadoFitoSanitario());
							ps.setString(38, item.getEstadoFitoSanitario());
							ps.setString(39, item.getZona());
							ps.setObject(40, item.getX(), Types.DOUBLE);
							ps.setObject(41, item.getY(), Types.DOUBLE);
							ps.setString(42, item.getCategoria());
							ps.setString(43, item.getCodigoEstadoArbol());
							ps.setObject(44, item.getCantidad(), Types.DOUBLE);
							ps.setString(45, item.getUnidadMedida());
							ps.setString(46, item.getTipoProducto());
							ps.setDate(47, item.getFechaTala() == null ? null
									: new java.sql.Date(Date
											.from(item.getFechaTala().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
							ps.setObject(48, item.getVolumenTala(), Types.DOUBLE);
							ps.setDate(49, item.getFechaTrozado() == null ? null
									: new java.sql.Date(Date.from(
											item.getFechaTrozado().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
							ps.setObject(50, item.getVolumenTrozado(), Types.DOUBLE);
							ps.setString(51, item.getNota());
							ps.setString(52, item.getImagen());
							ps.setString(53, item.getAudio());
							ps.setObject(54, item.getAreaBasal(), Types.DOUBLE);
							ps.setObject(55, item.getAreaArboles(), Types.DOUBLE);
							ps.setObject(56, item.getAreaBasal2(), Types.DOUBLE);
							ps.setObject(57, item.getVolumen2(), Types.DOUBLE);
							ps.setString(58, item.getTipoBosque());
							ps.setBytes(59, item.getGeometria().getGeometria().toBytes());
							ps.setInt(60, item.getGeometria().getGeometria()!=null?item.getGeometria().getGeometria().getSRID():0);
							ps.setInt(61, item.getGeometria().getSridOriginal()!=null?item.getGeometria().getSridOriginal():0);
							ps.setDouble(62, item.getGeometria().getArea()!=null?item.getGeometria().getSridOriginal():0);
							ps.setString(63, item.getGeometria().getPropiedades()!=null?item.getGeometria().getPropiedades().toString():"");
							ps.setString(64, item.getGeometria().getTipoCapa()!=null?item.getGeometria().getTipoCapa():"");
							ps.setString(65, item.getGeometria().getNombre()!=null?item.getGeometria().getNombre():"");
							ps.setString(66, item.getGeometria().getColor()!=null?item.getGeometria().getColor():"");
							ps.setInt(67, item.getIdUsuario());
							ps.setDate(68, new java.sql.Date(
									Date.from(item.getFechaActual().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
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


	public DMLEntity insertarLote3(DataSource ds, List<InventarioForestalEntity> items) {
		NamedParameterJdbcTemplate jdbcTemplate = new NamedParameterJdbcTemplate(ds);

		StopWatch timer = new StopWatch();
		String sql = "UPDATE `USER` SET USERNAME=:name, UPDATEDTIME=:updatedAt WHERE ID=:id";

		List<MapSqlParameterSource> params = new ArrayList<>();
		for (InventarioForestalEntity u : items) {
			MapSqlParameterSource source = new MapSqlParameterSource();
			// source.addValue("name", u.getIdBloque().toString());
			params.add(source);
		}
		timer.start();
		jdbcTemplate.batchUpdate(sql, params.toArray(MapSqlParameterSource[]::new));
		timer.stop();
		return null;
	}

	@Override
	public List<InventarioForestalEntity> encontrarPor(DataSource ds, InventarioForestalEntity item) throws Exception {
		Map<String, Object> parametros = new HashMap<>();
		try {
			parametros.put("idPlanManejo", item.getPlanManejo().getId());
			parametros.put("tipoPlan", item.getCorrelativo());
			parametros.put("tipo", item.getTipoRegistro());
			parametros.put("tiporecurso", item.getDetalle().getTipoRecurso());
			parametros.put("unidadMedidaResumen", item.getDetalle().getUnidadMedida());
			parametros.put("congeometria", true);
			var self = this;
			return super.findBy(ds, "planmanejo.inventarioforestal_encontrarpor", parametros,
					new RowMapper<InventarioForestalEntity>() {

						@Override
						public InventarioForestalEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							var bytes = rs.getBytes("geometria");
							var srid = rs.getInt("srid");

							Geometry geometria = self.buildGeometry(bytes, srid);
							InventarioForestalEntity item = new InventarioForestalEntity();
							item.setId(rs.getInt("id"));
							item.setIdArchivo(rs.getInt("idarchivo"));
							item.getDetalle().setId(rs.getInt("detalleid"));
							item.getDetalle().setParcela(rs.getString("parcela"));
							item.getDetalle().setUnidadTrabajo(rs.getString("unidadtrabajo"));
							item.getDetalle().setFaja(rs.getString("faja"));
							item.getDetalle().setNumeroArbol(rs.getString("numeroarbol"));
							item.getDetalle().setCodigoArbol(rs.getString("codigo"));
							item.getDetalle().setEspecie(rs.getString("especie"));
							item.getDetalle().setDap(rs.getDouble("dap"));
							item.getDetalle().setAlturaComercial(rs.getDouble("alturacomercial"));
							item.getDetalle().setVolumen(rs.getDouble("volumen"));
							item.getDetalle().setCalidadFuste(rs.getString("fuste"));
							item.getDetalle().setCategoria(rs.getString("categoria"));
							item.getDetalle().setCondicionArbol(rs.getString("condicion"));
							item.getDetalle().setIdParcela(rs.getInt("idparcela"));
							item.getDetalle().setNombreComun(rs.getString("nombrecomun"));
							item.getDetalle().setNombreCientifico(rs.getString("nombrecientifico"));
							item.getDetalle().setNombreNativo(rs.getString("nombrenativo"));
							item.getDetalle().setObservacion(rs.getString("observacion"));
							item.getDetalle().setDiametro(rs.getDouble("diametro"));
							item.getDetalle().setTipoProducto(rs.getString("tipoproducto"));							
							item.getDetalle().getGeometria().setGeometria(geometria);
							item.getDetalle().getGeometria().setSridOriginal(rs.getInt("sridoriginal"));
							item.getDetalle().getGeometria().setTipoCapa(rs.getString("tipogeometria"));
							item.getDetalle().setTipoRecurso(rs.getString("tiporecurso"));
							item.getDetalle().setAlturalTotal(rs.getDouble("alturatotal"));
							item.getDetalle().setTipoBosque(rs.getString("tipobosque"));
							item.getDetalle().setCantidad(rs.getDouble("cantidad"));
							item.getDetalle().setIdNombreCientifico(rs.getInt("idnombrecientifico"));
							item.getDetalle().getGeometria().setPropiedades(PropertyMap.from(rs.getString("propiedades")));
							item.getDetalle().getGeometria().setNombre(rs.getString("nombrecapa"));
							item.getDetalle().getGeometria().setColor(rs.getString("colorCapa"));
							item.getDetalle().getGeometria().setArea(rs.getDouble("area"));
							item.getDetalle().setX(rs.getDouble("x"));
							item.getDetalle().setY(rs.getDouble("y"));

							return item;
						}
					});
		} catch (Exception ex) {
			throw ex;
		}
	}
	@Override
	public List<InventarioForestalEntity> encontrarDataPor(DataSource ds, InventarioForestalEntity item) throws Exception {
		Map<String, Object> parametros = new HashMap<>();
		try {
			parametros.put("idPlanManejo", item.getPlanManejo().getId());
			parametros.put("tipoPlan", item.getCorrelativo());
			parametros.put("tipo", item.getTipoRegistro());
			parametros.put("tiporecurso", item.getDetalle().getTipoRecurso());
			parametros.put("unidadMedidaResumen", item.getDetalle().getUnidadMedida());
			parametros.put("congeometria", false);
			var self = this;
			return super.findBy(ds, "planmanejo.inventarioforestal_encontrarpor", parametros,
					new RowMapper<InventarioForestalEntity>() {

						@Override
						public InventarioForestalEntity mapRow(ResultSet rs, int rowNum) throws SQLException {							
							InventarioForestalEntity item = new InventarioForestalEntity();
							item.setId(rs.getInt("id"));
							item.setIdArchivo(rs.getInt("idarchivo"));
							item.getDetalle().setId(rs.getInt("detalleid"));
							item.getDetalle().setParcela(rs.getString("parcela"));
							item.getDetalle().setUnidadTrabajo(rs.getString("unidadtrabajo"));
							item.getDetalle().setFaja(rs.getString("faja"));
							item.getDetalle().setNumeroArbol(rs.getString("numeroarbol"));
							item.getDetalle().setCodigoArbol(rs.getString("codigo"));
							item.getDetalle().setEspecie(rs.getString("especie"));
							item.getDetalle().setDap(rs.getDouble("dap"));
							item.getDetalle().setAlturaComercial(rs.getDouble("alturacomercial"));
							item.getDetalle().setVolumen(rs.getDouble("volumen"));
							item.getDetalle().setCalidadFuste(rs.getString("fuste"));
							item.getDetalle().setCategoria(rs.getString("categoria"));
							item.getDetalle().setCondicionArbol(rs.getString("condicion"));
							item.getDetalle().setIdParcela(rs.getInt("idparcela"));
							item.getDetalle().setNombreComun(rs.getString("nombrecomun"));													
							item.getDetalle().setNombreCientifico(rs.getString("nombrecientifico"));
							item.getDetalle().setNombreNativo(rs.getString("nombrenativo"));
							item.getDetalle().setObservacion(rs.getString("observacion"));
							item.getDetalle().setDiametro(rs.getDouble("diametro"));
							item.getDetalle().setTipoProducto(rs.getString("tipoproducto"));							
							item.getDetalle().setX(rs.getDouble("x"));
							item.getDetalle().setY(rs.getDouble("y"));
							item.getDetalle().getGeometria().setTipoCapa(rs.getString("tipogeometria"));
							
							item.getDetalle().setTipoRecurso(rs.getString("tiporecurso"));
							item.getDetalle().setAlturalTotal(rs.getDouble("alturatotal"));
							item.getDetalle().setTipoBosque(rs.getString("tipobosque"));
							item.getDetalle().setCantidad(rs.getDouble("cantidad"));
							item.getDetalle().setIdNombreCientifico(rs.getInt("idnombrecientifico"));
							item.getDetalle().setUnidadMedida(rs.getString("unidadmedida"));
							return item;
						}

					});
		} catch (Exception ex) {
			throw ex;
		}
	}

		@Override
	public DMLEntity insertarDetalleInventarioPorLote(DataSource ds, Integer idUsuario,
			List<InventarioForestalEntity.InventarioForestalDetalleEntity> items, Integer idPlanManejo)  throws Exception{
		Integer tamanioLote = 500;
		try {
			ds.getConnection().setClientInfo("rewriteBatchedStatements", "true");
			JdbcTemplate jdbcTemplate = new JdbcTemplate(ds);
			jdbcTemplate.setResultsMapCaseInsensitive(true);
			int[][] ids = jdbcTemplate.batchUpdate(
					"{call planmanejo.inventarioforestal_insertardetalle2(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)}",
					items, tamanioLote,
					new ParameterizedPreparedStatementSetter<InventarioForestalEntity.InventarioForestalDetalleEntity>() {
						public void setValues(PreparedStatement ps,
						InventarioForestalEntity.InventarioForestalDetalleEntity item) throws SQLException {
							ps.setInt(1, item.getIdInventarioCensoForestal());
							ps.setObject(2, item.getIdParcela(), Types.INTEGER);
							ps.setString(3, item.getParcela());
							ps.setObject(4, item.getIdBloque(), Types.INTEGER);
							ps.setString(5, item.getBloque());
							ps.setObject(6, item.getUnidadTrabajo(), Types.VARCHAR);
							ps.setObject(7, item.getFaja(), Types.VARCHAR);
							ps.setObject(8, item.getIdTipoBosque(), Types.INTEGER);
							ps.setObject(9, item.getTipoRecurso(), Types.VARCHAR);
							ps.setObject(10, item.getIdNombreComun(), Types.INTEGER);
							ps.setObject(11, item.getIdNombreCientifico(), Types.INTEGER);
							ps.setString(12, item.getNombreComun());
							ps.setString(13, item.getNombreCientifico());
							ps.setString(14, item.getNombreNativo());
							ps.setString(15, item.getNombreComercial());
							ps.setString(16, item.getNombreAlterno());
							ps.setString(17, item.getFamilia());
							ps.setString(18, item.getDescripcion());
							ps.setString(19, item.getNumeroArbol());
							ps.setString(20, item.getCodigoArbol());
							ps.setString(21, item.getCodigoArbolMc());
							ps.setObject(22, item.getDmc(), Types.DOUBLE);
							ps.setObject(23, item.getDmcPropuesto(), Types.DOUBLE);
							ps.setObject(24, item.getDap(), Types.DOUBLE);
							ps.setObject(25, item.getAlturaComercial(), Types.DOUBLE);
							ps.setObject(26, item.getAlturalTotal(), Types.DOUBLE);
							ps.setString(27, item.getCodigoCalidadFuste());
							ps.setString(28, item.getCalidadFuste());
							ps.setObject(29, item.getVolumen(), Types.DOUBLE);
							ps.setObject(30, item.getFactorForma(), Types.DOUBLE);
							ps.setObject(31, item.getCategoriaDiametrica(), Types.DOUBLE);
							ps.setObject(32, item.getIdCategoriaVegetacion(), Types.INTEGER);
							ps.setString(33, item.getCategoriaVegetacion());
							ps.setObject(34, item.getIdCondicionArbol(), Types.INTEGER);
							ps.setString(35, item.getCondicionArbol());
							ps.setObject(36, item.getMortandad(), Types.BOOLEAN);
							ps.setString(37, item.getCodigoEstadoFitoSanitario());
							ps.setString(38, item.getEstadoFitoSanitario());
							ps.setString(39, item.getZona());
							ps.setObject(40, item.getX(), Types.DOUBLE);
							ps.setObject(41, item.getY(), Types.DOUBLE);
							ps.setString(42, item.getCategoria());
							ps.setString(43, item.getCodigoEstadoArbol());
							ps.setObject(44, item.getCantidad(), Types.DOUBLE);
							ps.setString(45, item.getUnidadMedida());
							ps.setString(46, item.getProductoTipo());
							ps.setDate(47, item.getFechaTala() == null ? null
									: new java.sql.Date(Date
											.from(item.getFechaTala().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
							ps.setObject(48, item.getVolumenTala(), Types.DOUBLE);
							ps.setDate(49, item.getFechaTrozado() == null ? null
									: new java.sql.Date(Date.from(
											item.getFechaTrozado().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
							ps.setObject(50, item.getVolumenTrozado(), Types.DOUBLE);
							ps.setString(51, item.getNota());
							ps.setString(52, item.getImagen());
							ps.setString(53, item.getAudio());
							ps.setObject(54, item.getAreaBasal(), Types.DOUBLE);
							ps.setObject(55, item.getAreaArboles(), Types.DOUBLE);
							ps.setObject(56, item.getAreaBasal2(), Types.DOUBLE);
							ps.setObject(57, item.getVolumen2(), Types.DOUBLE);

							ps.setString(58, item.getTipoBosque());
							ps.setInt(59, idUsuario);
							ps.setDate(60, new java.sql.Date(
									Date.from(item.getFechaActual().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
							ps.setInt(61,idPlanManejo);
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
	public DMLEntity insertarDetalleInventarioPorLoteCNCC(DataSource ds, Integer idUsuario,
			List<InventarioForestalEntity.InventarioForestalDetalleEntity> items, Integer idPlanManejo)  throws Exception{
		Integer tamanioLote = 500;
		try {
			ds.getConnection().setClientInfo("rewriteBatchedStatements", "true");
			JdbcTemplate jdbcTemplate = new JdbcTemplate(ds);
			jdbcTemplate.setResultsMapCaseInsensitive(true);
			int[][] ids = jdbcTemplate.batchUpdate(
					"{call planmanejo.inventarioforestal_insertardetalleCNCC(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)}",
					items, tamanioLote,
					new ParameterizedPreparedStatementSetter<InventarioForestalEntity.InventarioForestalDetalleEntity>() {
						public void setValues(PreparedStatement ps,
						InventarioForestalEntity.InventarioForestalDetalleEntity item) throws SQLException {
							ps.setInt(1, item.getIdInventarioCensoForestal());
							ps.setObject(2, item.getIdParcela(), Types.INTEGER);
							ps.setString(3, item.getParcela());
							ps.setObject(4, item.getIdBloque(), Types.INTEGER);
							ps.setString(5, item.getBloque());
							ps.setObject(6, item.getUnidadTrabajo(), Types.VARCHAR);
							ps.setObject(7, item.getFaja(), Types.VARCHAR);
							ps.setObject(8, item.getIdTipoBosque(), Types.INTEGER);
							ps.setObject(9, item.getTipoRecurso(), Types.VARCHAR);
							ps.setObject(10, item.getIdNombreComun(), Types.INTEGER);
							ps.setObject(11, item.getIdNombreCientifico(), Types.INTEGER);
							ps.setString(12, item.getNombreComun());
							ps.setString(13, item.getNombreCientifico());
							ps.setString(14, item.getNombreNativo());
							ps.setString(15, item.getNombreComercial());
							ps.setString(16, item.getNombreAlterno());
							ps.setString(17, item.getFamilia());
							ps.setString(18, item.getDescripcion());
							ps.setString(19, item.getNumeroArbol());
							ps.setString(20, item.getCodigoArbol());
							ps.setString(21, item.getCodigoArbolMc());
							ps.setObject(22, item.getDmc(), Types.DOUBLE);
							ps.setObject(23, item.getDmcPropuesto(), Types.DOUBLE);
							ps.setObject(24, item.getDap(), Types.DOUBLE);
							ps.setObject(25, item.getAlturaComercial(), Types.DOUBLE);
							ps.setObject(26, item.getAlturalTotal(), Types.DOUBLE);
							ps.setString(27, item.getCodigoCalidadFuste());
							ps.setString(28, item.getCalidadFuste());
							ps.setObject(29, item.getVolumen(), Types.DOUBLE);
							ps.setObject(30, item.getFactorForma(), Types.DOUBLE);
							ps.setObject(31, item.getCategoriaDiametrica(), Types.DOUBLE);
							ps.setObject(32, item.getIdCategoriaVegetacion(), Types.INTEGER);
							ps.setString(33, item.getCategoriaVegetacion());
							ps.setObject(34, item.getIdCondicionArbol(), Types.INTEGER);
							ps.setString(35, item.getCondicionArbol());
							ps.setObject(36, item.getMortandad(), Types.BOOLEAN);
							ps.setString(37, item.getCodigoEstadoFitoSanitario());
							ps.setString(38, item.getEstadoFitoSanitario());
							ps.setString(39, item.getZona());
							ps.setObject(40, item.getX(), Types.DOUBLE);
							ps.setObject(41, item.getY(), Types.DOUBLE);
							ps.setString(42, item.getCategoria());
							ps.setString(43, item.getCodigoEstadoArbol());
							ps.setObject(44, item.getCantidad(), Types.DOUBLE);
							ps.setString(45, item.getUnidadMedida());
							ps.setString(46, item.getProductoTipo());
							ps.setDate(47, item.getFechaTala() == null ? null
									: new java.sql.Date(Date
											.from(item.getFechaTala().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
							ps.setObject(48, item.getVolumenTala(), Types.DOUBLE);
							ps.setDate(49, item.getFechaTrozado() == null ? null
									: new java.sql.Date(Date.from(
											item.getFechaTrozado().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
							ps.setObject(50, item.getVolumenTrozado(), Types.DOUBLE);
							ps.setString(51, item.getNota());
							ps.setString(52, item.getImagen());
							ps.setString(53, item.getAudio());
							ps.setObject(54, item.getAreaBasal(), Types.DOUBLE);
							ps.setObject(55, item.getAreaArboles(), Types.DOUBLE);
							ps.setObject(56, item.getAreaBasal2(), Types.DOUBLE);
							ps.setObject(57, item.getVolumen2(), Types.DOUBLE);

							ps.setString(58, item.getTipoBosque());
							ps.setInt(59, idUsuario);
							ps.setDate(60, new java.sql.Date(
									Date.from(item.getFechaActual().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
							ps.setInt(61,idPlanManejo);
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
	public List<InventarioForestalEntity> listarAprovechamientoForestal(DataSource ds, Integer idPlanManejo) throws Exception {
		Map<String, Object> parametros = new HashMap<>();
		try {
			parametros.put("idPlanManejo", idPlanManejo);
			return super.findBy(ds, "planmanejo.inventarioforestal_listarPorIdPlanManejo", parametros,
					new RowMapper<InventarioForestalEntity>() {

						@Override
						public InventarioForestalEntity mapRow(ResultSet rs, int rowNum) throws SQLException {							
							InventarioForestalEntity item = new InventarioForestalEntity();
							item.setId(rs.getInt("id"));
							item.getDetalle().setId(rs.getInt("detalleId"));
							item.getDetalle().setVolumen(rs.getDouble("volumen"));
							item.getDetalle().setCondicionArbol(rs.getString("condicion"));
							item.setTipoRegistro(rs.getString("tipoRegistro"));
							item.getDetalle().setUnidadMedida(rs.getString("unidadMedida"));
							return item;
						}

					});
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<InventarioForestalEntity> obtenerVolumenUnidad(DataSource ds, Integer idPlanManejo,String tipoRegistro) throws Exception {
		Map<String, Object> parametros = new HashMap<>();
		try {
			parametros.put("idPlanManejo", idPlanManejo);
			parametros.put("tipoRegistro", tipoRegistro);
			return super.findBy(ds, "planmanejo.inventarioforestal_ObtenerVolumenUnidad", parametros,
					new RowMapper<InventarioForestalEntity>() {

						@Override
						public InventarioForestalEntity mapRow(ResultSet rs, int rowNum) throws SQLException {							
							InventarioForestalEntity item = new InventarioForestalEntity();
							item.getDetalle().setDescripcion(rs.getString("volumenUnidad"));
							return item;
						}
					});
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<InventarioForestalEntity> obtenerBloqueByUM(DataSource ds, Integer idPlanManejo,String nroUnidadMuestreo) throws Exception {
		Map<String, Object> parametros = new HashMap<>();
		try {
			parametros.put("idPlanManejo", idPlanManejo);
			parametros.put("nroUnidadMuestreo", nroUnidadMuestreo);
			return super.findBy(ds, "planmanejo.planManejoGeometria_ObtenerBloqueByUM", parametros,
					new RowMapper<InventarioForestalEntity>() {

						@Override
						public InventarioForestalEntity mapRow(ResultSet rs, int rowNum) throws SQLException {							
							InventarioForestalEntity item = new InventarioForestalEntity();
							item.getDetalle().setBloque(rs.getString("bloque"));
							return item;
						}
					});
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity insertarDetalleNoMaderablePorLote(DataSource ds, Integer id,
			List<InventarioForestalEntity.InventarioForestalDetalleEntity> items)  throws Exception{
		Integer tamanioLote = 500;
		try {
			ds.getConnection().setClientInfo("rewriteBatchedStatements", "true");
			JdbcTemplate jdbcTemplate = new JdbcTemplate(ds);
			jdbcTemplate.setResultsMapCaseInsensitive(true);
			int[][] ids = jdbcTemplate.batchUpdate(
					"{call planmanejo.inventarioforestalnm_insertardetalle(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)}",
					items, tamanioLote,
					new ParameterizedPreparedStatementSetter<InventarioForestalEntity.InventarioForestalDetalleEntity>() {
						public void setValues(PreparedStatement ps,
								InventarioForestalEntity.InventarioForestalDetalleEntity item) throws SQLException {
							ps.setInt(1, item.getIdInventarioCensoForestal());
							ps.setObject(2, item.getIdParcela(), Types.INTEGER);
							ps.setString(3, item.getParcela());
							ps.setObject(4, item.getUnidadTrabajo(), Types.VARCHAR);
							ps.setObject(5, item.getFaja(), Types.VARCHAR);
							ps.setString(6, item.getNumeroArbol());
							ps.setString(7, item.getCodigoArbol());
							ps.setString(8, item.getCodigoArbolMc());
							ps.setObject(9, item.getIdNombreComun(), Types.INTEGER);
							ps.setObject(10, item.getIdNombreCientifico(), Types.INTEGER);
							ps.setString(11, item.getNombreComun());
							ps.setString(12, item.getNombreCientifico());
							ps.setString(13, item.getNombreNativo());
							ps.setString(14, item.getFamilia());
							ps.setString(15, item.getProductoTipo());
							ps.setString(16, item.getUnidadMedida());
							ps.setObject(17, item.getCantidad(), Types.DOUBLE);
							ps.setObject(18, item.getIdCondicionArbol(), Types.INTEGER);
							ps.setString(19, item.getCondicionArbol());
							ps.setString(20, item.getDescripcion());
							ps.setInt(21, id);
							ps.setDate(22, new java.sql.Date(
									Date.from(item.getFechaActual().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
							ps.setObject(23, item.getX(), Types.DOUBLE);      // Coordenada Este
							ps.setObject(24, item.getY(), Types.DOUBLE);      // Coordenada Norte
							ps.setString(25, item.getZona());                // Zona UTM (17, 18, 19)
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
	public DMLEntity actualizarObservacion(DataSource ds, InventarioForestalEntity.InventarioForestalDetalleEntity item) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("IdInvenCensoForestalDetalle", item.getId());
			parametros.put("IdUsuario", item.getIdUsuario());
			parametros.put("Observacion", item.getObservacion());
			return this.update(ds, "PlanManejo.pa_InventarioCensoForestal_ActualizarObservacion", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}


	@Override
	public DMLEntity insertarDetalleInventarioPorLote2(DataSource ds, Integer idUsuario,
													  List<InventarioForestalEntity.InventarioForestalDetalleEntity> items, Integer idPlanManejo)  throws Exception{
		Integer tamanioLote = 500;
		try {
			ds.getConnection().setClientInfo("rewriteBatchedStatements", "true");
			JdbcTemplate jdbcTemplate = new JdbcTemplate(ds);
			jdbcTemplate.setResultsMapCaseInsensitive(true);
			int[][] ids = jdbcTemplate.batchUpdate(
					"{call planmanejo.inventarioforestal_insertardetalle_singeometria(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)}",
					items, tamanioLote,
					new ParameterizedPreparedStatementSetter<InventarioForestalEntity.InventarioForestalDetalleEntity>() {
						public void setValues(PreparedStatement ps,
											  InventarioForestalEntity.InventarioForestalDetalleEntity item) throws SQLException {
							ps.setInt(1, item.getIdInventarioCensoForestal());
							ps.setObject(2, item.getIdParcela(), Types.INTEGER);
							ps.setString(3, item.getParcela());
							ps.setObject(4, item.getIdBloque(), Types.INTEGER);
							ps.setString(5, item.getBloque());
							ps.setObject(6, item.getUnidadTrabajo(), Types.VARCHAR);
							ps.setObject(7, item.getFaja(), Types.VARCHAR);
							ps.setObject(8, item.getIdTipoBosque(), Types.INTEGER);
							ps.setObject(9, item.getTipoRecurso(), Types.VARCHAR);
							ps.setObject(10, item.getIdNombreComun(), Types.INTEGER);
							ps.setObject(11, item.getIdNombreCientifico(), Types.INTEGER);
							ps.setString(12, item.getNombreComun());
							ps.setString(13, item.getNombreCientifico());
							ps.setString(14, item.getNombreNativo());
							ps.setString(15, item.getNombreComercial());
							ps.setString(16, item.getNombreAlterno());
							ps.setString(17, item.getFamilia());
							ps.setString(18, item.getDescripcion());
							ps.setString(19, item.getNumeroArbol());
							ps.setString(20, item.getCodigoArbol());
							ps.setString(21, item.getCodigoArbolMc());
							ps.setObject(22, item.getDmc(), Types.DOUBLE);
							ps.setObject(23, item.getDmcPropuesto(), Types.DOUBLE);
							ps.setObject(24, item.getDap(), Types.DOUBLE);
							ps.setObject(25, item.getAlturaComercial(), Types.DOUBLE);
							ps.setObject(26, item.getAlturalTotal(), Types.DOUBLE);
							ps.setString(27, item.getCodigoCalidadFuste());
							ps.setString(28, item.getCalidadFuste());
							ps.setObject(29, item.getVolumen(), Types.DOUBLE);
							ps.setObject(30, item.getFactorForma(), Types.DOUBLE);
							ps.setObject(31, item.getCategoriaDiametrica(), Types.DOUBLE);
							ps.setObject(32, item.getIdCategoriaVegetacion(), Types.INTEGER);
							ps.setString(33, item.getCategoriaVegetacion());
							ps.setObject(34, item.getIdCondicionArbol(), Types.INTEGER);
							ps.setString(35, item.getCondicionArbol());
							ps.setObject(36, item.getMortandad(), Types.BOOLEAN);
							ps.setString(37, item.getCodigoEstadoFitoSanitario());
							ps.setString(38, item.getEstadoFitoSanitario());
							ps.setString(39, item.getZona());
							ps.setObject(40, item.getX(), Types.DOUBLE);
							ps.setObject(41, item.getY(), Types.DOUBLE);
							ps.setString(42, item.getCategoria());
							ps.setString(43, item.getCodigoEstadoArbol());
							ps.setObject(44, item.getCantidad(), Types.DOUBLE);
							ps.setString(45, item.getUnidadMedida());
							ps.setString(46, item.getProductoTipo());
							ps.setDate(47, item.getFechaTala() == null ? null
									: new java.sql.Date(Date
									.from(item.getFechaTala().atStartOfDay(ZoneId.systemDefault()).toInstant())
									.getTime()));
							ps.setObject(48, item.getVolumenTala(), Types.DOUBLE);
							ps.setDate(49, item.getFechaTrozado() == null ? null
									: new java.sql.Date(Date.from(
											item.getFechaTrozado().atStartOfDay(ZoneId.systemDefault()).toInstant())
									.getTime()));
							ps.setObject(50, item.getVolumenTrozado(), Types.DOUBLE);
							ps.setString(51, item.getNota());
							ps.setString(52, item.getImagen());
							ps.setString(53, item.getAudio());
							ps.setObject(54, item.getAreaBasal(), Types.DOUBLE);
							ps.setObject(55, item.getAreaArboles(), Types.DOUBLE);
							ps.setObject(56, item.getAreaBasal2(), Types.DOUBLE);
							ps.setObject(57, item.getVolumen2(), Types.DOUBLE);

							ps.setString(58, item.getTipoBosque());
							ps.setInt(59, idUsuario);
							ps.setDate(60, new java.sql.Date(
									Date.from(item.getFechaActual().atStartOfDay(ZoneId.systemDefault()).toInstant())
											.getTime()));
							ps.setInt(61,idPlanManejo);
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


}

package pe.gob.serfor.mcsniffs.repository.titulohabilitante.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.geotools.geometry.jts.JTSFactoryFinder;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKBReader;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import lombok.experimental.ExtensionMethod;
import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.DepartamentoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.DistritoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.ProvinciaDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Dropdown.item;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.tipo.PropertyMap;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.RemitirTituloHabilitanteEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.TituloHabilitanteAreaEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.TituloHabilitanteEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.RemitirTituloHabilitanteEntity.GeometriaBloque;
import pe.gob.serfor.mcsniffs.repository.BaseRepository;
import pe.gob.serfor.mcsniffs.repository.titulohabilitante.TituloHabilitanteRepository;
import pe.org.locationtech.jts.geom.Geometry.GeometryExtension;

@ExtensionMethod({ GeometryExtension.class })
@Repository("TituloHabilitanteRepositoryNuevo")
@Qualifier("TituloHabilitanteRepositoryNuevo")
public class TituloHabilitanteRepositoryImpl extends BaseRepository<TituloHabilitanteEntity>
		implements TituloHabilitanteRepository {
	@Override
	public DMLEntity actualizarUbigeo(DataSource ds, TituloHabilitanteEntity item) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", item.getId());
			parametros.put("ubigeo", item.getUbigeo().getCodigo());
			parametros.put("departamento", item.getDepartamento());
			parametros.put("provincia", item.getProvincia());
			parametros.put("distrito", item.getDistrito());
			parametros.put("superficietotal", item.getSuperficieTotal());
			parametros.put("idusuario", item.getIdUsuario());
			parametros.put("fechaactual", item.getFechaActual());
			return this.upsert(ds, "TituloHabilitante.pa_TituloHabilitante_actualizarubigeo", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity inacGeometria(DataSource ds, TituloHabilitanteAreaEntity item) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idtitulohabilitantearea", item.getIdTitulohabilitanteArea());
			parametros.put("idtitulohabilitante", item.getIdTitulohabilitante());
			parametros.put("nombredepartamento", item.getNombreDepartamento());
			parametros.put("area", item.getGeometria().getArea());
			parametros.put("areaaprobada", item.getSuperficieAprobada());
			parametros.put("geometria", item.getGeometria().getGeometria().toBytes());
			parametros.put("idArchivoShapefile", item.getIdArchivo());
			parametros.put("tipoOrigen", item.getTipoOrigen());
			parametros.put("idOrigen", item.getIdOrigen());
			parametros.put("idaprovechamiento", item.getIdUnidadAprovechamiento());
			parametros.put("ubigeo", item.getUbigeo());
			parametros.put("nombrecapa", item.getGeometria().getNombre());
			parametros.put("propiedades", item.getGeometria().getPropiedades().toString());
			parametros.put("estadoua", item.getEstadoUa());
			parametros.put("estado", item.getEstado());
			parametros.put("observaciones", item.getObservaciones());
			parametros.put("srid", item.getGeometria().getGeometria().getSRID());
			parametros.put("sridOriginal", item.getGeometria().getSridOriginal());
			parametros.put("colorCapa", item.getGeometria().getColor());
			parametros.put("fechaactual", item.getFechaActual());
			parametros.put("idUsuario", item.getIdUsuario());
			parametros.put("tipocapa", item.getGeometria().getTipoCapa());
			return this.upsert(ds, "TituloHabilitante.pa_TituloHabilitanteArea_inacgeometria", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity eliminarGeometrias(DataSource ds, TituloHabilitanteAreaEntity item, String tipoCapa) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idtitulohabilitante", item.getIdTitulohabilitante());
			parametros.put("tipocapa", tipoCapa);
			return this.insert(ds, "TituloHabilitante.pa_TituloHabilitanteArea_Eliminarportipocapa", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<TituloHabilitanteAreaEntity> encontrarGeometrias(DataSource ds, Integer id) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idtitulohabilitante", id);
			var self = this;
			return super.findOtherBy(ds, "TituloHabilitante.pa_TituloHabilitanteArea_ListarPorTHID", parametros,
					new RowMapper<TituloHabilitanteAreaEntity>() {

						@Override
						public TituloHabilitanteAreaEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							var bytes = rs.getBytes("geometria");
							var srid = rs.getInt("srid");

							Geometry geometria = self.buildGeometry(bytes, srid);
							TituloHabilitanteAreaEntity item = new TituloHabilitanteAreaEntity();
							item.setIdTitulohabilitanteArea(rs.getInt("idtitulohabilitantearea"));
							item.setIdTitulohabilitante(rs.getInt("idtitulohabilitante"));
							item.setNombreDepartamento(rs.getString("nombredepartamento"));
							item.setSuperficieAprobada(rs.getDouble("areaaprobada"));
							item.setIdArchivo(rs.getInt("idarchivoshapefile"));
							item.setTipoOrigen(rs.getString("tipoorigen"));
							item.setIdOrigen(rs.getInt("idorigen"));
							item.setIdUnidadAprovechamiento(rs.getInt("idaprovechamiento"));
							item.setUbigeo(rs.getString("ubigeo"));
							item.setEstadoUa(rs.getString("estadoua"));
							item.setEstado(rs.getString("estado"));
							item.setObservaciones(rs.getString("observaciones"));
							item.getGeometria().setId(item.getIdTitulohabilitanteArea());
							item.getGeometria().setGeometria(geometria);
							item.getGeometria().setArea(rs.getDouble("area"));
							item.getGeometria().setNombre(rs.getString("nombre"));
							item.getGeometria().setPropiedades(PropertyMap.from(rs.getString("propiedades")));
							item.getGeometria().setTipoCapa(rs.getString("tipocapa"));
							item.getGeometria().setSridOriginal(rs.getInt("sridoriginal"));
							return item;
						}

					});

		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public Boolean encontrarSuperposicion(DataSource ds, TituloHabilitanteAreaEntity item) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", item.getIdTitulohabilitante());
			parametros.put("tipocapa", item.getGeometria().getTipoCapa());
			parametros.put("geometria", item.getGeometria().getGeometria().toBytes());
			parametros.put("srid", item.getGeometria().getGeometria().getSRID());
			Object valor = this.findValue(ds, "TituloHabilitante.pa_TituloHabilitanteArea_encontrarsuperposicion",
					parametros);
			return (valor == null || valor.equals(0)) ? false : true;
		} catch (Exception ex) {
			throw ex;
		}
	}


	@Override
	public List<TituloHabilitanteAreaEntity> listarGeometria(DataSource ds, String idsContrato) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idsTituloHabilitante", idsContrato);
			var self = this;
			return super.findOtherBy(ds, "TituloHabilitante.pa_TituloHabilitanteArea_ListarGeometrias", parametros,
					new RowMapper<TituloHabilitanteAreaEntity>() {

						@Override
						public TituloHabilitanteAreaEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							var bytes = rs.getBytes("geometria");
							var srid = rs.getInt("srid");

							Geometry geometria = self.buildGeometry(bytes, srid);
							TituloHabilitanteAreaEntity item = new TituloHabilitanteAreaEntity();
							item.setIdTitulohabilitanteArea(rs.getInt("idTituloHabilitanteArea"));
							item.setIdTitulohabilitante(rs.getInt("idTituloHabilitante"));
							item.setTitulohabilitante(rs.getString("tituloHabilitante"));
							item.setSuperficie(rs.getDouble("areaHA"));
							item.setSuperficieAprobada(rs.getDouble("areaAprobada"));
							item.setIdArchivo(rs.getInt("idArchivo"));
							item.setTipoOrigen(rs.getString("tipoOrigen"));
							item.setIdOrigen(rs.getInt("idOrigen"));
							item.setIdUnidadAprovechamiento(rs.getInt("idUA"));
							item.setUbigeo(rs.getString("ubigeo"));
							item.setEstadoUa(rs.getString("estadoUA"));
							item.setObservaciones(rs.getString("observaciones"));
							item.getGeometria().setId(item.getIdTitulohabilitanteArea());
							item.getGeometria().setGeometria(geometria);
							item.getGeometria().setArea(rs.getDouble("areaHA"));
							item.getGeometria().setNombre(rs.getString("nombreCapa"));
							item.getGeometria().setPropiedades(PropertyMap.from(rs.getString("propiedades")));
							item.getGeometria().setTipoCapa(rs.getString("tipoCapa"));
							item.getGeometria().setSridOriginal(rs.getInt("sridOriginal"));
							item.getGeometria().setSridProyectada(rs.getInt("srid"));
							DistritoDto itemDist = new DistritoDto();
							itemDist.setCodigo(rs.getString("codigoDistrito"));
							itemDist.setNombre(rs.getString("nombreDistrito"));
							item.setDistrito(itemDist);
							ProvinciaDto itemProv = new ProvinciaDto();
							itemProv.setCodigo(rs.getString("codigoProvinia"));
							itemProv.setNombre(rs.getString("nombreProvincia"));
							item.setProvincia(itemProv);
							DepartamentoDto itemDep = new DepartamentoDto();
							itemDep.setCodigo(rs.getString("codigoDepartamento"));
							itemDep.setNombre(rs.getString("nombreDepartamento"));
							item.setDepartamento(itemDep);
							return item;
						}

					});

		} catch (Exception ex) {
			throw ex;
		}
	}
	public List<Geometry> encontrarGeometriasPorId(DataSource ds, Integer id) throws Exception{
		Map<String, Object> parametros = new HashMap<>();
		parametros.put("id", id);
		var self = this;
		return this.findValues(ds, "titulohabilitante.titulohabilitante_encontrargeometriasporid", parametros, new RowMapper<Geometry>(){

			@Override
			public Geometry mapRow(ResultSet rs, int rowNum) throws SQLException {
				var bytes = rs.getBytes("geometria");
				var srid = rs.getInt("srid");
				Geometry geometria = self.buildGeometry(bytes, srid);
				return geometria;
			}
			
		});
	}
	@Override
	public DMLEntity actualizarVertice(DataSource ds, GeometriaEntity item) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", item.getId());
			parametros.put("vertices", item.getVerticesSerializado());
			parametros.put("idusuario", item.getIdUsuario());
			parametros.put("fechaactual", item.getFechaActual());
			return this.update(ds, "titulohabilitante.pa_titulohabilitantearea_actualizarvertice", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<GeometriaEntity> encontrarVerticesPor(DataSource ds, Integer id, String tipoGeometria)
			throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", id);
			parametros.put("tipoGeometria", tipoGeometria);
			var self = this;
			return super.findOtherBy(ds, "titulohabilitante.pa_titulohabilitantearea_encontrarverticespor", parametros,
					new RowMapper<GeometriaEntity>() {

						@Override
						public GeometriaEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							var bytes = rs.getBytes("geometria");
							var srid = rs.getInt("srid");

							Geometry geometria = self.buildGeometry(bytes, srid);
							GeometriaEntity item = new GeometriaEntity();
							item.setGeometria(geometria);
							item.setId(rs.getInt("id"));
							item.setArea(rs.getDouble("area"));
							item.setVertices(rs.getString("vertices"));
							item.setSridOriginal(rs.getInt("sridoriginal"));
							return item;
						}
					});

		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public GeometriaEntity encontrarVertice(DataSource ds, Integer id) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", id);
			var self = this;
			return super.findOtherOne(ds, "titulohabilitante.pa_titulohabilitantearea_encontrarvertice", parametros,
					new RowMapper<GeometriaEntity>() {
						@Override
						public GeometriaEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							GeometriaEntity item = new GeometriaEntity();
							item.setId(rs.getInt("id"));
							item.setArea(rs.getDouble("area"));
							item.setVertices(rs.getString("vertices"));
							item.setSridOriginal(rs.getInt("sridoriginal"));
							return item;
						}
					});

		} catch (Exception ex) {
			throw ex;
		}
	}
	@Override
	public List<GeometriaEntity> encontrarVerticesPorPlanManejo(DataSource ds, Integer id, String tipoGeometria)
			throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", id);
			parametros.put("tipoGeometria", tipoGeometria);
			var self = this;
			return super.findOtherBy(ds, "titulohabilitante.pa_titulohabilitantearea_encontrarverticesporplanmanejo", parametros,
					new RowMapper<GeometriaEntity>() {

						@Override
						public GeometriaEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							var bytes = rs.getBytes("geometria");
							var srid = rs.getInt("srid");

							Geometry geometria = self.buildGeometry(bytes, srid);
							GeometriaEntity item = new GeometriaEntity();
							item.setGeometria(geometria);
							item.setId(rs.getInt("id"));
							item.setArea(rs.getDouble("area"));
							item.setVertices(rs.getString("vertices"));
							item.setSridOriginal(rs.getInt("sridoriginal"));
							return item;
						}
					});

		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<RemitirTituloHabilitanteEntity> obtenerTHparaGeoforestal(DataSource ds, Integer idPlanManejo) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idPlanManejo", idPlanManejo);
			var self = this;
			return super.findOtherBy(ds, "TituloHabilitante.pa_TituloHabilitante_ObtenerPorIdPlanManejo", parametros,
					new RowMapper<RemitirTituloHabilitanteEntity>() {

						@Override
						public RemitirTituloHabilitanteEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							var bytes = rs.getBytes("geometria");
							var srid = rs.getInt("srid");

							Geometry geometria = self.buildGeometry(bytes, srid);
							RemitirTituloHabilitanteEntity item = new RemitirTituloHabilitanteEntity();
							item.setTipoProcesoTH(rs.getInt("tipoProcesoTH"));
							item.setCategoriaTH(rs.getString("categoriaTH"));
							item.setIdBloque(rs.getInt("idBloque"));
							item.setPubObjectid(rs.getInt("pubObjectid"));
							item.setProdObjectid(rs.getInt("prodObjectid"));
							item.setFuente(rs.getString("fuente"));
							item.setDocreg(rs.getString("docreg"));
							item.setFecreg(rs.getDate("fecreg"));
							item.setObserv(rs.getString("observ"));
							item.setZona(rs.getInt("zona"));
							item.setOrigen(rs.getInt("origen"));
							item.setTipcon(rs.getInt("tipcon"));
							item.setContra(rs.getString("contra"));
							item.setFecont(rs.getDate("fecont"));
							item.setAdenda(rs.getInt("adenda"));
							item.setNumreg(rs.getString("numreg"));
							item.setNomtit(rs.getString("nombreTitular"));
							item.setNomrel(rs.getString("nomreprelegal"));
							item.setNumruc(rs.getString("rumruc"));
							item.setTipdoc(rs.getInt("tipodoc"));
							item.setNrodoc(rs.getString("nrodoc"));
							item.setEspeci(rs.getString("especi"));
							item.setConcur(rs.getInt("concur"));
							item.setProcot(rs.getInt("procot"));
							item.setSupsig(rs.getDouble("supsig"));
							item.setSupapr(rs.getDouble("supapr"));
							item.setVolapr(rs.getDouble("volapr"));
							item.setCuenca(rs.getString("cuenca"));
							item.setSector(rs.getString("sector"));
							item.setNomdis(rs.getString("codigoDistrito"));
							item.setNompro(rs.getString("codigoProvincia"));
							item.setNomdep(rs.getString("codigoDepartamento"));
							item.setAutfor(rs.getString("autfor"));
							item.setProduc(rs.getInt("produc"));
							item.setFecini(rs.getDate("fechaInicioTH"));
							item.setFecter(rs.getDate("fechaFinTH"));
							item.setDocleg(rs.getString("docleg"));
							item.setFecleg(rs.getDate("fecleg"));
							item.setCerfor(rs.getInt("cerfor"));
							item.setFinali(rs.getInt("finali"));
							item.setSituac(rs.getInt("situac"));
							item.setResaut(rs.getString("resaut"));
							item.setEstmod(rs.getInt("estmod"));
							item.setFecmod(rs.getDate("fecmod"));
							item.setSupsus(rs.getDouble("supsus"));
							item.setRessus(rs.getString("ressus"));
							item.setEstcon(rs.getInt("estcon"));
							item.setFeccon(rs.getDate("feccon"));
							item.setEstosi(rs.getInt("estosi"));
							item.setFecosi(rs.getDate("fecosi"));
							item.setEstade(rs.getInt("estade"));
							item.setObjcon(rs.getInt("objcon"));
							item.setAderef(rs.getInt("aderef"));
							item.setNrotur(rs.getInt("nrotur"));
							item.setPagoda(rs.getDouble("pagoda"));
							item.setTipago(rs.getInt("tipago"));
							item.setNropar(rs.getString("nropar"));
							item.setAnotor(rs.getString("anotor"));
							GeometriaBloque geom = new GeometriaBloque();
							geom.setGeometria(geometria);
							item.setGeometriaBloque(geom);
							return item;
						}

					});

		} catch (Exception ex) {
			throw ex;
		}
	}
	@Override
	public DMLEntity actualizarPropiedad(DataSource ds, GeometriaEntity item) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", item.getId());
			parametros.put("propiedades", item.getPropiedades().toString());
			parametros.put("idusuario", item.getIdUsuario());
			parametros.put("fechaactual", item.getFechaActual());
			return this.update(ds, "TituloHabilitante.pa_TituloHabilitanteArea_actualizarpropiedades", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}
}

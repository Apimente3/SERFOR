package pe.gob.serfor.mcsniffs.repository.planmanejo.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.locationtech.jts.geom.Geometry;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import lombok.experimental.ExtensionMethod;
import pe.gob.serfor.mcsniffs.dto.planmanejo.GeometriaEspacialRequest;
import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.TipoBosqueEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.DepartamentoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.DistritoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.ProvinciaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.OrdenamientoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaParcelaCortaDto;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.DocumentoDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.tipo.PropertyMap;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.TituloHabilitanteAreaEntity;
import pe.gob.serfor.mcsniffs.repository.BaseRepository;
import pe.gob.serfor.mcsniffs.repository.planmanejo.PlanManejoGeometriaRepository;
import pe.org.locationtech.jts.geom.Geometry.GeometryExtension;

@ExtensionMethod({ GeometryExtension.class })
@Repository("PlanManejoGeometriaRepositoryNuevo")
@Qualifier("PlanManejoGeometriaRepositoryNuevo")
public class PlanManejoGeometriaRepositoryImpl extends BaseRepository<PlanManejoGeometriaEntity>
		implements PlanManejoGeometriaRepository {

	@Override
	public DMLEntity registrarGeometria(DataSource ds, PlanManejoGeometriaEntity item, GeometriaEntity itemGeometria)
			throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", item.getIdPlanManejoGeometria());
			parametros.put("idPlanManejo", item.getIdPlanManejo());
			parametros.put("idArchivo",
					item.getDocumentos().isEmpty() == false && item.getDocumentos().get(0).getIdArchivo() != null
							? item.getDocumentos().get(0).getIdArchivo()
							: 0);
			parametros.put("tipoGeometria", item.getTipoGeometria());
			parametros.put("codigoGeometria", item.getCodigoGeometria());
			parametros.put("codigoSeccion", item.getCodigoSeccion());
			parametros.put("codigoSubSeccion", item.getCodigoSubSeccion());
			parametros.put("geometria", itemGeometria.getGeometria().toBytes());
			parametros.put("srid", itemGeometria.getGeometria().getSRID());
			parametros.put("sridOriginal", itemGeometria.getSridOriginal());
			parametros.put("area", itemGeometria.getArea());
			parametros.put("propiedades", itemGeometria.getPropiedades().toString());
			parametros.put("nombre", itemGeometria.getNombre());
			parametros.put("colorCapa", itemGeometria.getColor());
			parametros.put("idUsuarioRegistro", itemGeometria.getIdUsuario());
			return this.insert(ds, "PlanManejo.pa_PlanManejoGeometriaEspacial_Registrar", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity actualizarVertice(DataSource ds, GeometriaEntity item) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", item.getId());
			parametros.put("vertices", item.getVerticesSerializado());
			parametros.put("idusuario", item.getIdUsuario());
			parametros.put("fechaactual", item.getFechaActual());
			parametros.put("tipo", item.getTipo());
			return this.update(ds, "PlanManejo.pa_PlanManejoGeometria_actualizarvertice", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<GeometriaEntity> encontrarVerticesPor(DataSource ds, Integer idPlanManejo, String tipoGeometria)
			throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idPlanManejo", idPlanManejo);
			parametros.put("tipoGeometria", tipoGeometria);
			var self = this;
			return super.findOtherBy(ds, "PlanManejo.pa_PlanManejogeometria_encontrarverticespor", parametros,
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
							item.setPropiedades(PropertyMap.from(rs.getString("propiedades")));
							return item;
						}
					});

		} catch (Exception ex) {
			throw ex;
		}
	}
	@Override
	public List<GeometriaEntity> encontrarVerticesPorPropiedad(DataSource ds, Integer idPlanManejo, String tipoGeometria, String clavePropiedad, String valoresPropiedad)
			throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idPlanManejo", idPlanManejo);
			parametros.put("tipoGeometria", tipoGeometria);
			parametros.put("clavepropiedad", clavePropiedad);
			parametros.put("valorespropiedad", valoresPropiedad);
			var self = this;
			return super.findOtherBy(ds, "PlanManejo.pa_PlanManejogeometria_encontrarverticesporpropiedad", parametros,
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
							item.setPropiedades(PropertyMap.from(rs.getString("propiedades")));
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
			return super.findOtherOne(ds, "PlanManejo.pa_PlanManejogeometria_encontrarvertice", parametros,
					new RowMapper<GeometriaEntity>() {
						@Override
						public GeometriaEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							GeometriaEntity item = new GeometriaEntity();
							item.setId(rs.getInt("id"));
							item.setArea(rs.getDouble("area"));
							item.setVertices(rs.getString("vertices"));
							item.setSridOriginal(rs.getInt("sridoriginal"));
							item.setPropiedades(PropertyMap.from(rs.getString("propiedades")));
							return item;
						}
					});

		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity registrarDocumentoDetalle(DataSource ds, PlanManejoGeometriaEntity item,
			DocumentoDetalleEntity itemDetalle) throws Exception {

		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", itemDetalle.getId());
			parametros.put("codigoTipoPlan", itemDetalle.getCodigoTipoPlan());
			parametros.put("codigoSubTipoPlan", itemDetalle.getSubCodigoTipoPlan());
			parametros.put("descripcion", itemDetalle.getDescripcion());
			parametros.put("idPlanManejo", item.getIdPlanManejo());
			parametros.put("idArchivo", itemDetalle.getIdArchivo());
			parametros.put("idUsuarioRegistro", item.getIdUsuario());
			return this.insert(ds, "PlanManejo.pa_PlanManejoArchivoDetalle_Registrar", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<PlanManejoGeometriaEntity> listarGeometriaEspacial(DataSource ds, GeometriaEspacialRequest item)
			throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idPlanManejo", item.getIdPlanManejo());
			parametros.put("tipoGeometria", item.getTipoGeometria());
			parametros.put("codigoGeometria", item.getCodigoGeometria());
			parametros.put("codigoSeccion", item.getCodigoSeccion());
			parametros.put("codigoSubSeccion", item.getCodigoSubSeccion());
			var self = this;
			return super.findOtherBy(ds, "PlanManejo.pa_PlanManejoGeometria_ListarGeometriaEspacial", parametros,
					new RowMapper<PlanManejoGeometriaEntity>() {

						@Override
						public PlanManejoGeometriaEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							var bytes = rs.getBytes("geometria");
							var srid = rs.getInt("srid");

							Geometry geometria = self.buildGeometry(bytes, srid);
							PlanManejoGeometriaEntity item = new PlanManejoGeometriaEntity();
							item.setIdPlanManejoGeometria(rs.getInt("idPlanManejoGeometria"));
							item.setIdPlanManejoGeometriaPadre(rs.getInt("idPlanManejoGeometriaPadre"));
							item.setIdPlanManejo(rs.getInt("idPlanManejo"));
							item.setIdArchivo(rs.getInt("idArchivo"));
							item.setTipoGeometria(rs.getString("tipoGeometria"));
							item.setCodigoGeometria(rs.getString("codigoGeometria"));
							item.setCodigoSeccion(rs.getString("codigoSeccion"));
							item.setCodigoSubSeccion(rs.getString("codigoSubSeccion"));
							GeometriaEntity geometria2 = new GeometriaEntity();
							geometria2.setId(item.getIdPlanManejoGeometria());
							geometria2.setGeometria(geometria);
							geometria2.setArea(rs.getDouble("area"));
							geometria2.setNombre(rs.getString("nombreCapa"));
							geometria2.setColor(rs.getString("colorCapa"));
							geometria2.setPropiedades(PropertyMap.from(rs.getString("propiedades")));
							geometria2.setSridOriginal(rs.getInt("sridOriginal"));
							geometria2.setTipoCapa(rs.getString("tipoGeometria"));
							geometria2.setIdArchivo(rs.getInt("idArchivo"));
							geometria2.setPadre(new GeometriaEntity());
							geometria2.getPadre().setId(rs.getInt("idPlanManejoGeometriaPadre"));
							item.setGeometria(geometria2);
							item.setDescripcion(rs.getString("descripcionArchivo"));
							item.setObservacion(rs.getString("observacionArchivo"));
							item.setConforme(rs.getBoolean("conformeArchivo"));
							item.setDetalle(rs.getString("detalleArchivo"));
							item.setAsunto(rs.getString("asuntoArchivo"));
							item.setAcapite(rs.getString("acapiteArchivo"));
							item.setColorCapa(geometria2.getColor());
							item.setNombreCapa(geometria2.getNombre());
							item.setSuperficie(geometria2.getArea());
							return item;
						}

					});

		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<PlanManejoGeometriaParcelaCortaDto> listarParcelaCortabyContrato(DataSource ds, Integer idContrato,
			Integer idPlanManejo) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idContrato", idContrato);
			parametros.put("idPlanManejo", idPlanManejo);
			var self = this;
			return super.findOtherBy(ds, "PlanManejo.pa_PlanManejoGeometria_ListarParcelaCortaByContrato", parametros,
					new RowMapper<PlanManejoGeometriaParcelaCortaDto>() {

						@Override
						public PlanManejoGeometriaParcelaCortaDto mapRow(ResultSet rs, int rowNum) throws SQLException {
							var bytes = rs.getBytes("geometria");
							var srid = rs.getInt("srid");

							Geometry geometria = self.buildGeometry(bytes, srid);
							PlanManejoGeometriaParcelaCortaDto item = new PlanManejoGeometriaParcelaCortaDto();
							item.setIdPlanManejoGeometria(rs.getInt("idPlanManejoGeometria"));
							item.setIdPlanManejo(rs.getInt("idPlanManejo"));
							item.setNombreCapa(rs.getString("nombreCapa"));
							item.setBloqueQuinquenal(rs.getString("bloqueQuinquenal"));
							item.setParcelaCorta(rs.getString("parcelaCorta"));
							item.setSeleccionado(rs.getString("seleccionado"));
							GeometriaEntity geometria2 = new GeometriaEntity();
							geometria2.setId(item.getIdPlanManejoGeometria());
							geometria2.setGeometria(geometria);
							geometria2.setArea(rs.getDouble("area"));
							geometria2.setNombre(rs.getString("nombreCapa"));
							geometria2.setColor(rs.getString("colorCapa"));
							geometria2.setPropiedades(PropertyMap.from(rs.getString("propiedades")));
							geometria2.setSridOriginal(rs.getInt("sridOriginal"));
							item.setGeometria(geometria2);
							return item;
						}

					});

		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<TipoBosqueEntity> listarTipoBosque(DataSource ds, Integer idPlanManejo, String codigoSeccion,
			String codigoSubSeccion, Integer idPlanManejoGeometria) throws Exception {
		try {

			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idPlanManejo", idPlanManejo);
			parametros.put("codigoSeccion", codigoSeccion);
			parametros.put("codigoSubSeccion", codigoSubSeccion);
			parametros.put("idPlanManejoGeometria", idPlanManejoGeometria);
			var self = this;
			return super.findOtherBy(ds, "PlanManejo.pa_PlanManejoGeometria_ListarTipoBosque", parametros,
					new RowMapper<TipoBosqueEntity>() {

						@Override
						public TipoBosqueEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							var bytes = rs.getBytes("geometria");
							var bytes2 = rs.getBytes("geometriaIntersectada");
							var srid = rs.getInt("srid");
							Geometry geometria = self.buildGeometry(bytes, srid);
							Geometry geometriaIntersectada = self.buildGeometry(bytes2, srid);
							TipoBosqueEntity item = new TipoBosqueEntity();
							item.setId(rs.getInt("idPlanManejoGeometria"));
							item.setDescripcion(rs.getString("descripcion"));
							item.setArea(rs.getDouble("area"));
							GeometriaEntity geometria2 = new GeometriaEntity();
							geometria2.setId(item.getId());
							geometria2.setGeometria(geometria);
							geometria2.setArea(rs.getDouble("area"));
							geometria2.setNombre(rs.getString("nombreCapa"));
							geometria2.setPropiedades(PropertyMap.from(rs.getString("propiedades")));
							item.setGeometria(geometria2);
							GeometriaEntity geometriaIntersec = new GeometriaEntity();
							geometriaIntersec.setId(item.getId());
							geometriaIntersec.setGeometria(geometriaIntersectada);
							geometriaIntersec.setArea(rs.getDouble("area"));
							geometriaIntersec.setNombre(rs.getString("nombreCapa"));
							geometriaIntersec.setPropiedades(PropertyMap.from(rs.getString("propiedades")));
							item.setGeometriaIntersectada(geometriaIntersec);
							return item;
						}

					});

		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<OrdenamientoDto> listarGeometriaPorIdyTipoGeometria(DataSource ds, Integer idPlanManejo, Integer idPlanManejoGeometria,String tipoGeometria) throws Exception {
		try {

			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idPlanManejo", idPlanManejo);
			parametros.put("idPlanManejoGeometria", idPlanManejoGeometria);
			parametros.put("tipoGeometria", tipoGeometria);
			var self = this;
			return super.findOtherBy(ds, "PlanManejo.pa_PlanManejoGeometria_ListarIdyTipo", parametros,
					new RowMapper<OrdenamientoDto>() {

						@Override
						public OrdenamientoDto mapRow(ResultSet rs, int rowNum) throws SQLException {
							var bytes = rs.getBytes("geometria");
							var bytes2 = rs.getBytes("geometriaIntersectada");
							var srid = rs.getInt("srid");
							Geometry geometria = self.buildGeometry(bytes, srid);
							Geometry geometriaIntersectada = self.buildGeometry(bytes2, srid);
							OrdenamientoDto item = new OrdenamientoDto();
							item.setIdPlanManejoGeometria(rs.getInt("idPlanManejoGeometria"));
							item.setNombreCapa(rs.getString("nombreCapa"));
							item.setColorCapa(rs.getString("colorCapa"));
							item.setArea(rs.getDouble("area"));
							GeometriaEntity geometria2 = new GeometriaEntity();
							geometria2.setId(item.getIdPlanManejoGeometria());
							geometria2.setGeometria(geometria);
							geometria2.setArea(rs.getDouble("area"));
							geometria2.setNombre(rs.getString("nombreCapa"));
							geometria2.setPropiedades(PropertyMap.from(rs.getString("propiedades")));
							item.setGeometria(geometria2);
							GeometriaEntity geometriaIntersec = new GeometriaEntity();
							geometriaIntersec.setId(item.getIdPlanManejoGeometria());
							geometriaIntersec.setGeometria(geometriaIntersectada);
							geometriaIntersec.setArea(rs.getDouble("area"));
							geometriaIntersec.setNombre(rs.getString("nombreCapa"));
							geometriaIntersec.setPropiedades(PropertyMap.from(rs.getString("propiedades")));
							item.setGeometriaIntersectada(geometriaIntersec);
							return item;
						}
					});

		} catch (Exception ex) {
			throw ex;
		}
	}
	@Override
	public List<TituloHabilitanteAreaEntity> encontrarGeometriasTH(DataSource ds, Integer id) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idplanmanejo", id);
			var self = this;
			return super.findOtherBy(ds, "PlanManejo.planmanejo_encontrargeometriasth", parametros,
					new RowMapper<TituloHabilitanteAreaEntity>() {

						@Override
						public TituloHabilitanteAreaEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							var bytes = rs.getBytes("geometria");
							var srid = rs.getInt("srid");

							Geometry geometria = self.buildGeometry(bytes, srid);
							TituloHabilitanteAreaEntity item = new TituloHabilitanteAreaEntity();
							item.setIdPlanManejo(rs.getInt("idplanmanejo"));
							item.setIdTitulohabilitanteArea(rs.getInt("idTituloHabilitanteArea"));
							item.setIdTitulohabilitante(rs.getInt("idTituloHabilitante"));
							item.setSuperficie(rs.getDouble("area"));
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
							item.getGeometria().setArea(rs.getDouble("area"));
							item.getGeometria().setNombre(rs.getString("nombreCapa"));
							item.getGeometria().setPropiedades(PropertyMap.from(rs.getString("propiedades")));
							item.getGeometria().setTipoCapa(rs.getString("tipoCapa"));
							item.getGeometria().setSridOriginal(rs.getInt("sridOriginal"));
							item.getGeometria().setNombreTitular(rs.getString("nombreTitular"));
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
	@Override
	public List<PlanManejoGeometriaEntity> encontrarGeometrias(DataSource ds, GeometriaEspacialRequest item)
			throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idPlanManejo", item.getIdPlanManejo());
			parametros.put("tipoGeometria", item.getTipoGeometria());
			var self = this;
			return super.findOtherBy(ds, "PlanManejo.pa_PlanManejoGeometria_encontrargeometrias", parametros,
					new RowMapper<PlanManejoGeometriaEntity>() {

						@Override
						public PlanManejoGeometriaEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							var bytes = rs.getBytes("geometria");
							var srid = rs.getInt("srid");

							Geometry geometria = self.buildGeometry(bytes, srid);
							PlanManejoGeometriaEntity item = new PlanManejoGeometriaEntity();
							item.setIdPlanManejoGeometria(rs.getInt("idPlanManejoGeometria"));
							item.setIdPlanManejoGeometriaPadre(rs.getInt("idPlanManejoGeometriaPadre"));
							item.setIdPlanManejo(rs.getInt("idPlanManejo"));
							item.setIdArchivo(rs.getInt("idArchivo"));
							item.setTipoGeometria(rs.getString("tipoGeometria"));							
							GeometriaEntity geometria2 = new GeometriaEntity();
							geometria2.setId(item.getIdPlanManejoGeometria());
							geometria2.setGeometria(geometria);
							geometria2.setArea(rs.getDouble("area"));
							geometria2.setNombre(rs.getString("nombreCapa"));
							geometria2.setColor(rs.getString("colorCapa"));
							geometria2.setPropiedades(PropertyMap.from(rs.getString("propiedades")));
							geometria2.setSridOriginal(rs.getInt("sridOriginal"));
							geometria2.setTipoCapa(rs.getString("tipoGeometria"));
							geometria2.setIdArchivo(rs.getInt("idArchivo"));
							geometria2.setDetalle(rs.getString("catastro"));
							geometria2.setPadre(new GeometriaEntity());
							geometria2.setLongitud(geometria.getLength());
							item.setGeometria(geometria2);							
							item.setColorCapa(geometria2.getColor());
							item.setNombreCapa(geometria2.getNombre());
							item.setSuperficie(geometria2.getArea());
							item.setLongitud(geometria2.getLongitud());							
							return item;
						}

					});

		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<PlanManejoGeometriaEntity> encontrarGeometriasOrdenamiento(DataSource ds, GeometriaEspacialRequest item)
			throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idPlanManejo", item.getIdPlanManejo());
			parametros.put("tipoGeometria", item.getTipoGeometria());
			var self = this;
			return super.findOtherBy(ds, "PlanManejo.pa_PlanManejoGeometria_encontrargeometriasOrdenamiento", parametros,
					new RowMapper<PlanManejoGeometriaEntity>() {

						@Override
						public PlanManejoGeometriaEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							var bytes = rs.getBytes("geometria");
							var srid = rs.getInt("srid");

							Geometry geometria = self.buildGeometry(bytes, srid);
							PlanManejoGeometriaEntity item = new PlanManejoGeometriaEntity();
							item.setIdPlanManejoGeometria(rs.getInt("idPlanManejoGeometria"));
							item.setIdPlanManejoGeometriaPadre(rs.getInt("idPlanManejoGeometriaPadre"));
							item.setIdPlanManejo(rs.getInt("idPlanManejo"));
							item.setIdArchivo(rs.getInt("idArchivo"));
							item.setTipoGeometria(rs.getString("tipoGeometria"));							
							GeometriaEntity geometria2 = new GeometriaEntity();
							geometria2.setId(item.getIdPlanManejoGeometria());
							geometria2.setGeometria(geometria);
							geometria2.setArea(rs.getDouble("area"));
							geometria2.setNombre(rs.getString("nombreCapa"));
							geometria2.setColor(rs.getString("colorCapa"));
							geometria2.setPropiedades(PropertyMap.from(rs.getString("propiedades")));
							geometria2.setSridOriginal(rs.getInt("sridOriginal"));
							geometria2.setTipoCapa(rs.getString("tipoGeometria"));
							geometria2.setIdArchivo(rs.getInt("idArchivo"));
							geometria2.setPadre(new GeometriaEntity());
							item.setGeometria(geometria2);							
							item.setColorCapa(geometria2.getColor());
							item.setNombreCapa(geometria2.getNombre());
							item.setSuperficie(geometria2.getArea());
							return item;
						}

					});

		} catch (Exception ex) {
			throw ex;
		}
	}
	@Override
	public List<PlanManejoGeometriaEntity> encontrarGeometriasOrdenamientoPadre(DataSource ds, GeometriaEspacialRequest item)
			throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idPlanManejo", item.getIdPlanManejo());
			parametros.put("tipoGeometria", item.getTipoGeometria());
			var self = this;
			return super.findOtherBy(ds, "PlanManejo.pa_PlanManejoGeometria_encontrargeometriasOrdenamientoPadre", parametros,
					new RowMapper<PlanManejoGeometriaEntity>() {

						@Override
						public PlanManejoGeometriaEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							var bytes = rs.getBytes("geometria");
							var srid = rs.getInt("srid");

							Geometry geometria = self.buildGeometry(bytes, srid);
							PlanManejoGeometriaEntity item = new PlanManejoGeometriaEntity();
							item.setIdPlanManejoGeometria(rs.getInt("idPlanManejoGeometria"));
							item.setIdPlanManejoGeometriaPadre(rs.getInt("idPlanManejoGeometriaPadre"));
							item.setIdPlanManejo(rs.getInt("idPlanManejo"));
							item.setIdArchivo(rs.getInt("idArchivo"));
							item.setTipoGeometria(rs.getString("tipoGeometria"));							
							GeometriaEntity geometria2 = new GeometriaEntity();
							geometria2.setId(item.getIdPlanManejoGeometria());
							geometria2.setGeometria(geometria);
							geometria2.setArea(rs.getDouble("area"));
							geometria2.setNombre(rs.getString("nombreCapa"));
							geometria2.setColor(rs.getString("colorCapa"));
							geometria2.setPropiedades(PropertyMap.from(rs.getString("propiedades")));
							geometria2.setSridOriginal(rs.getInt("sridOriginal"));
							geometria2.setTipoCapa(rs.getString("tipoGeometria"));
							geometria2.setIdArchivo(rs.getInt("idArchivo"));
							geometria2.setPadre(new GeometriaEntity());
							item.setGeometria(geometria2);							
							item.setColorCapa(geometria2.getColor());
							item.setNombreCapa(geometria2.getNombre());
							item.setSuperficie(geometria2.getArea());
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
			return this.update(ds, "PlanManejo.pa_PlanManejogeometria_actualizarpropiedades", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity guardarZonificacionUMF(DataSource ds, GeometriaEntity item) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", item.getId());
			parametros.put("idPlanManejo", item.getIdPlanManejo());
			parametros.put("propiedades", item.getPropiedades().toString());
			parametros.put("idusuario", item.getIdUsuario());
			parametros.put("fechaactual", item.getFechaActual());
			return this.update(ds, "PlanManejo.pa_PlanManejo_guardarZonificacionUMF", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<GeometriaEntity> encontrarZonificacionUMF(DataSource ds, GeometriaEspacialRequest item)
			throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("idPlanManejo", item.getIdPlanManejo());
			var self = this;
			return super.findOtherBy(ds, "PlanManejo.pa_PlanManejo_encontrarZonificacionUMF", parametros,
					new RowMapper<GeometriaEntity>() {

						@Override
						public GeometriaEntity mapRow(ResultSet rs, int rowNum) throws SQLException {

							GeometriaEntity geometria = new GeometriaEntity();
							geometria.setId(rs.getInt("id"));
							geometria.setIdPlanManejo(rs.getInt("idPlanManejo"));
							geometria.setPropiedades(PropertyMap.from(rs.getString("propiedades")));
							return geometria;
						}

					});

		} catch (Exception ex) {
			throw ex;
		}
	}
}

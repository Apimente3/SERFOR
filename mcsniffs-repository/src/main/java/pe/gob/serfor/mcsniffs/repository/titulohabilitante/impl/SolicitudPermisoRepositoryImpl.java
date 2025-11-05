package pe.gob.serfor.mcsniffs.repository.titulohabilitante.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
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
import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.tipo.PropertyMap;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.AreaEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.DocumentoEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.PersonaEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.SolicitudPermisoEntity;
import pe.gob.serfor.mcsniffs.repository.BaseRepository;
import pe.gob.serfor.mcsniffs.repository.titulohabilitante.SolicitudPermisoRepository;
import pe.org.locationtech.jts.geom.Geometry.GeometryExtension;

@ExtensionMethod({ GeometryExtension.class })
@Repository
public class SolicitudPermisoRepositoryImpl extends BaseRepository<SolicitudPermisoEntity>
		implements SolicitudPermisoRepository {
	private Map<String, Object> configurarParametros(SolicitudPermisoEntity item) {
		Map<String, Object> parametros = new HashMap<>();
		parametros.put("id", item.getId());
		parametros.put("tipoActor", item.getTipoActor());
		parametros.put("tipoComunidadNativa", item.getTipoComunidadNativa());
		parametros.put("ubigeo", item.getUbigeo());
		parametros.put("comunidadNativa", item.getComunidadNativa());
		parametros.put("codigoTH", item.getCodigoTH());
		parametros.put("estadoTH", item.getEstadoTH());
		parametros.put("codigoSituacion", item.getCodigoSituacion());
		parametros.put("codigoProcedencia", item.getCodigoProcedencia());
		parametros.put("codigoModalidad", item.getCodigoModalidad());
		parametros.put("tipo", item.getCodigoModalidad());
		parametros.put("estado", item.getEstado());
		parametros.put("fechaActual", item.getFechaActual());
		parametros.put("idUsuario", item.getIdUsuario());
		parametros.put("variosTitulares",item.getVariosTitulares());
		parametros.put("idAutoridadForestal",item.getIdAutoridadForestal());
		parametros.put("idAutoridadForestalDependencia",item.getIdAutoridadForestalDependencia());
		return parametros;
	}

	@Override
	public DMLEntity insertar(DataSource ds, SolicitudPermisoEntity item) throws Exception {
		try {
			Map<String, Object> parametros = this.configurarParametros(item);
			return this.insert(ds, "titulohabilitante.pa_solicitudpermiso_insertar", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity actualizar(DataSource ds, SolicitudPermisoEntity item) throws Exception {
		try {
			Map<String, Object> parametros = this.configurarParametros(item);
			return this.update(ds, "titulohabilitante.pa_solicitudpermiso_actualizar", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity actualizarSolicitado(DataSource ds, SolicitudPermisoEntity item) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", item.getId());
			parametros.put("numeroTituloPropiedad", item.getNumeroTituloPropiedad());
			parametros.put("numeroPartidaTituloPropiedad", item.getNumeroPartidaTituloPropiedad());
			parametros.put("numeroVigenciaPoder", item.getNumeroVigenciaPoder());
			parametros.put("numeroComprobantePago", item.getNumeroComprobantePago());
			parametros.put("tipoAprovechamiento", item.getTipoAprovechamiento());
			parametros.put("escalaAprovechamiento", item.getEscalaAprovechamiento());
			parametros.put("fechaActual", item.getFechaActual());
			parametros.put("idUsuario", item.getIdUsuario());
			return this.update(ds, "titulohabilitante.pa_solicitudpermiso_actualizarsolicitado", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity actualizarArea(DataSource ds, AreaEntity item) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", item.getId());
			parametros.put("superficieTotal", item.getSuperficieTotal());
			parametros.put("ubigeo", item.getUbigeo());
			parametros.put("departamento", item.getDepartamento());
			parametros.put("provincia", item.getProvincia());
			parametros.put("distrito", item.getDistrito());
			parametros.put("fechaActual", item.getFechaActual());
			parametros.put("idUsuario", item.getIdUsuario());
			return this.update(ds, "titulohabilitante.pa_solicitudpermiso_actualizararea", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity eliminar(DataSource ds, SolicitudPermisoEntity item) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", item.getId());
			parametros.put("estado", item.getEstado());
			parametros.put("fechaActual", item.getFechaActual());
			parametros.put("idUsuario", item.getIdUsuario());
			return this.delete(ds, "titulohabilitante.pa_solicitudpermiso_eliminar", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<SolicitudPermisoEntity> buscar(DataSource ds, Integer tamanioPagina, Integer pagina, String tipoPermiso,
			String tipoPersona, String nombres, Integer id, String estadoSolicitud) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("tamanioPagina", tamanioPagina);
			parametros.put("pagina", pagina);
			parametros.put("tipoPermiso", tipoPermiso);
			parametros.put("tipoPersona", tipoPersona);
			parametros.put("nombres", nombres);
			parametros.put("id", id);
			parametros.put("estadoSolicitud", estadoSolicitud);
			return this.findBy(ds, "titulohabilitante.pa_solicitudpermiso_buscar", parametros,
					new RowMapper<SolicitudPermisoEntity>() {

						@Override
						public SolicitudPermisoEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							// TODO Auto-generated method stub
							return null;
						}

					});
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public SolicitudPermisoEntity obtener(DataSource ds, Integer id) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", id);
			return this.findOne(ds, "titulohabilitante.pa_solicitudpermiso_obtener", parametros,
					new RowMapper<SolicitudPermisoEntity>() {

						@Override
						public SolicitudPermisoEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							SolicitudPermisoEntity item = new SolicitudPermisoEntity();
							item.setId(rs.getInt("id"));
							item.setCodigoTH(rs.getString("codigoth"));
							item.setEstadoTH(rs.getString("estadoth"));
							item.setCodigoSituacion(rs.getString("codigoSituacion"));
							item.setCodigoProcedencia(rs.getString("codigoProcedencia"));
							item.setCodigoModalidad(rs.getString("codigoModalidad"));
							item.setEstado(rs.getString("estado"));
							item.setTipoActor(rs.getString("tipoactor"));
							item.setComunidadNativa(rs.getString("comunidadnativa"));
							item.setTipoComunidadNativa(rs.getString("tipocomunidadnativa"));
							item.setTipo(rs.getString("tipo"));
							item.setUbigeo(rs.getString("ubigeo"));

							item.setNumeroTituloPropiedad(rs.getString("numeroTituloPropiedad"));
							item.setNumeroPartidaTituloPropiedad(rs.getString("numeroPartidaTituloPropiedad"));
							item.setNumeroVigenciaPoder(rs.getString("numeroVigenciaPoder"));
							item.setNumeroComprobantePago(rs.getString("numeroComprobantePago"));
							item.setTipoAprovechamiento(rs.getString("tipoAprovechamiento"));
							item.setEscalaAprovechamiento(rs.getString("escalaAprovechamiento"));

							item.setSuperficieTotal(rs.getDouble("superficietotal"));
							item.setVariosTitulares(rs.getBoolean("variostitulares"));

							return item;
						}

					});
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity inacPersonaPorRelacion(DataSource ds, Integer idSolicitudPermiso, PersonaEntity item)
			throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", item.getId());
			parametros.put("nombres", item.getNombres());
			parametros.put("apellidoPaterno", item.getApellidoPaterno());
			parametros.put("apellidoMaterno", item.getApellidoMaterno());
			parametros.put("correo", item.getCorreo());
			parametros.put("direccion", item.getDireccion());
			parametros.put("tipopersona", item.getTipoPersona());
			parametros.put("numeroDocumento", item.getNumeroDocumento());
			parametros.put("tipoDocumento", item.getTipoDocumento());
			parametros.put("tipoRelacion", item.getTipoRelacion());
			parametros.put("idsolicitudpermiso", idSolicitudPermiso);
			parametros.put("estado", item.getEstado());
			parametros.put("fechaActual", item.getFechaActual());
			parametros.put("idUsuario", item.getIdUsuario());
			parametros.put("ubigeo", item.getUbigeo());
			parametros.put("departamento", item.getDepartamento());
			parametros.put("provincia", item.getProvincia());
			parametros.put("distrito", item.getDistrito());
			return this.upsert(ds, "titulohabilitante.pa_solicitudpermiso_inacpersona", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<PersonaEntity> buscarPersonas(DataSource ds, Integer id) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", id);
			return super.findOtherBy(ds, "titulohabilitante.pa_solicitudpermiso_buscarpersonas", parametros,
					new RowMapper<PersonaEntity>() {
						@Override
						public PersonaEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							PersonaEntity item = new PersonaEntity();
							item.setNombres(rs.getString("nombres"));
							item.setApellidoPaterno(rs.getString("apellidoPaterno"));
							item.setApellidoMaterno(rs.getString("apellidoMaterno"));
							item.setCorreo(rs.getString("correo"));
							item.setDireccion(rs.getString("direccion"));
							item.setTipoPersona(rs.getString("tipopersona"));
							item.setNumeroDocumento(rs.getString("numeroDocumento"));
							item.setTipoDocumento(rs.getString("tipoDocumento"));
							item.setTipoRelacion(rs.getString("tipoRelacion"));
							item.setUbigeo(rs.getString("ubigeo"));
							return item;
						}
					});
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity eliminarPersona(DataSource ds, Integer id) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", id);
			return this.delete(ds, "titulohabilitante.pa_solicitudpermiso_eliminarpersona", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity eliminarPersonas(DataSource ds, Integer id) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", id);
			return this.delete(ds, "titulohabilitante.pa_solicitudpermiso_eliminarpersonas", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity inacDocumentoPorCodigo(DataSource ds, Integer idSolicitudPermiso, DocumentoEntity item,
			Boolean esUnico) throws Exception {
		String procedimientoAlmacenado = esUnico == true ? "titulohabilitante.pa_solicitudpermiso_inacdocumento"
				: "titulohabilitante.pa_solicitudpermiso_insertardocumento";
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", item.getId());
			parametros.put("codigo", item.getCodigo());
			parametros.put("descripcion", item.getDescripcion());
			parametros.put("idArchivo", item.getIdArchivo());
			parametros.put("idSolicitudPermiso", idSolicitudPermiso);
			parametros.put("estado", item.getEstado());
			parametros.put("fechaActual", item.getFechaActual());
			parametros.put("idUsuario", item.getIdUsuario());
			return this.upsert(ds, procedimientoAlmacenado, parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity eliminarDocumento(DataSource ds, Integer id) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", id);
			return this.delete(ds, "titulohabilitante.pa_solicitudpermiso_eliminardocumento", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}
	@Override
	public DMLEntity eliminarPersona(DataSource ds, String numeroDocumento) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("numeroDocumento", numeroDocumento);
			return this.delete(ds, "titulohabilitante.pa_solicitudpermiso_eliminarpersonapornrodocumento", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity eliminarDocumentos(DataSource ds, Integer id) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", id);
			return this.delete(ds, "titulohabilitante.pa_solicitudpermiso_eliminardocumentos", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<DocumentoEntity> buscarDocumentos(DataSource ds, Integer id) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", id);
			return this.findOtherBy(ds, "titulohabilitante.pa_solicitudpermiso_buscardocumentos", parametros,
					new RowMapper<DocumentoEntity>() {
						@Override
						public DocumentoEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
							DocumentoEntity item = new DocumentoEntity();
							item.setCodigo(rs.getString("codigo"));
							item.setNombre(rs.getString("nombre"));
							item.setDescripcion(rs.getString("descripcion"));
							item.setIdArchivo(rs.getInt("idarchivo"));
							return item;
						}

					});
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity insertarGeometria(DataSource ds, Integer idSolicitudPermiso, GeometriaEntity item)
			throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", item.getId());
			parametros.put("geometria", item.getGeometria().toBytes());
			parametros.put("srid", item.getGeometria().getSRID());
			parametros.put("sridOriginal", item.getSridOriginal());
			parametros.put("propiedades", item.getPropiedades().toString());
			parametros.put("nombre", item.getNombre());
			parametros.put("tipogeometria", item.getTipoCapa());
			parametros.put("idSolicitudPermiso", idSolicitudPermiso);
			parametros.put("estado", item.getEstado());
			parametros.put("fechaActual", item.getFechaActual());
			parametros.put("idUsuario", item.getIdUsuario());
			parametros.put("area", item.getArea());
			parametros.put("idArchivo", item.getIdArchivo());
			return this.insert(ds, "titulohabilitante.pa_solicitudpermiso_insertargeometria", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity eliminarGeometria(DataSource ds, Integer id) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", id);
			return this.delete(ds, "titulohabilitante.pa_solicitudpermiso_eliminargeometria", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public DMLEntity eliminarGeometrias(DataSource ds, Integer id) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", id);
			return this.delete(ds, "titulohabilitante.pa_solicitudpermiso_eliminargeometrias", parametros);
		} catch (Exception ex) {
			throw ex;
		}
	}

	@Override
	public List<GeometriaEntity> buscarGeometrias(DataSource ds, Integer id) throws Exception {
		try {
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("id", id);
			return this.findOtherBy(ds, "titulohabilitante.pa_solicitudpermiso_buscargeometrias", parametros,
					new RowMapper<GeometriaEntity>() {

						@Override
						public GeometriaEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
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

							GeometriaEntity item = new GeometriaEntity();
							item.setGeometria(geometria);
							item.setSridOriginal(rs.getInt("sridoriginal"));
							item.setPropiedades(PropertyMap.from(rs.getString("propiedades")));
							item.setNombre(rs.getString("nombre"));
							item.setTipoCapa(rs.getString("tipocapa"));
							item.setArea(rs.getDouble("area"));
							item.setIdArchivo(rs.getInt("idArchivo"));
							return item;
						}

					});
		} catch (Exception ex) {
			throw ex;
		}
	}

}

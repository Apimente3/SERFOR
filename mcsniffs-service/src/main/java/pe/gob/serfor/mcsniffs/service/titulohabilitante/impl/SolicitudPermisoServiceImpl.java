package pe.gob.serfor.mcsniffs.service.titulohabilitante.impl;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.google.gson.Gson;
import org.apache.logging.log4j.LogManager;
import org.geotools.geometry.jts.Geometries;
import org.json.JSONObject;
import org.locationtech.jts.geom.Geometry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import pe.gob.serfor.mcsniffs.dto.titulohabilitante.AreaRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.DocumentoRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.EliminarRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.SolicitadoRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.SolicitanteRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.SolicitudPermisoResponse;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;
import pe.gob.serfor.mcsniffs.entity.CoreCentral.UbigeoRequest;
import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.tipo.PropertyMap;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.AreaEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.DocumentoEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.PersonaEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.SolicitudPermisoEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.TituloHabilitanteAreaEntity;
import pe.gob.serfor.mcsniffs.repository.TituloHabilitanteRepository;
import pe.gob.serfor.mcsniffs.repository.titulohabilitante.SolicitudPermisoRepository;
import pe.gob.serfor.mcsniffs.service.ServicioExternoService;
import pe.gob.serfor.mcsniffs.service.impl.BaseService;
import pe.gob.serfor.mcsniffs.service.titulohabilitante.SolicitudPermisoService;

@Service
public class SolicitudPermisoServiceImpl extends BaseService implements SolicitudPermisoService {
	private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(SolicitudPermisoServiceImpl.class);
	@Autowired
	private SolicitudPermisoRepository repositorio;
	@Value("${spring.urlMcsniffsCoreCentral}")
	private String urlCoreCentral;
	@Autowired
	private ServicioExternoService serExt;

	@Override
	public ResultClassEntity guardar(SolicitanteRequest dto,String token) {
		ResultClassEntity resultado = new ResultClassEntity();
		UbigeoRequest request = new UbigeoRequest();
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			SolicitudPermisoEntity item = BaseEntity.<SolicitudPermisoEntity>fromObject(dto);
			DMLEntity respuesta = null;
			// item.setEstado("A");

			if (item.getId() > 0) {
				respuesta = repositorio.actualizar(dataSource, item);
			} else {
				respuesta = repositorio.insertar(dataSource, item);
			}
			if (respuesta.getId() > 0) {
				if (item.getPersonas() != null && item.getPersonas().isEmpty() == false) {
					for (PersonaEntity t : item.getPersonas()) {
						t.setEstado(item.getEstado());
						t.setFechaActual(item.getFechaActual());
						t.setIdUsuario(item.getIdUsuario());

						//t.setUbigeo(item.getUbigeo());
						if(t.getUbigeo().length()>0)
						{
							request.setUbigeo(t.getUbigeo());
							Gson gson = new Gson();
							ResultEntity responseApiExt = serExt.ejecutarServicio(urlCoreCentral+"coreCentral/ubigeoObtenerDetalle", gson.toJson(request), token);
							JSONObject json_transform = new JSONObject(responseApiExt.getMessage());
							t.setDepartamento(json_transform.getJSONObject("data").get("nomDepartamento").toString());
							t.setProvincia(json_transform.getJSONObject("data").get("nomProvincia").toString());
							t.setDistrito(json_transform.getJSONObject("data").get("nomDistrito").toString());
						}
						repositorio.inacPersonaPorRelacion(dataSource, respuesta.getId(), t);
					}
				}
			}
			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			resultado.setData(respuesta);
			resultado.setMessage("Se ha guardado correctamente la solicitud de permiso");
		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al guardar la solicitud de permiso");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	@Override
	public ResultClassEntity actualizarSolicitado(SolicitadoRequest dto) {
		ResultClassEntity resultado = new ResultClassEntity();
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			SolicitudPermisoEntity item = BaseEntity.<SolicitudPermisoEntity>fromObject(dto);
			item.setEstado("A");

			DMLEntity respuesta = repositorio.actualizarSolicitado(dataSource, item);
			if (respuesta.getId() > 0) {
				if (item.getPersonas() != null && item.getPersonas().isEmpty() == false) {
					for (PersonaEntity t : item.getPersonas()) {
						t.setEstado(item.getEstado());
						t.setFechaActual(item.getFechaActual());
						t.setIdUsuario(item.getIdUsuario());
						repositorio.inacPersonaPorRelacion(dataSource, respuesta.getId(), t);
					}
				}
				if (item.getDocumentos() != null && item.getDocumentos().isEmpty() == false) {
					for (DocumentoEntity t : item.getDocumentos()) {
						t.setDescripcion("");
						t.setEstado(item.getEstado());
						t.setFechaActual(item.getFechaActual());
						t.setIdUsuario(item.getIdUsuario());
						repositorio.inacDocumentoPorCodigo(dataSource, respuesta.getId(), t, true);
					}
				}

			}
			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			resultado.setData(respuesta);
			resultado.setMessage("Se ha actualizado correctamente la solicitud de permiso");
		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al actualizar la solicitud de permiso");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	@Override
	public ResultClassEntity actualizarArea(AreaRequest dto, String token) {
		ResultClassEntity resultado = new ResultClassEntity();
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		UbigeoRequest request = new UbigeoRequest();
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			AreaEntity item = BaseEntity.<AreaEntity>fromObject(dto);
			item.setSuperficieTotal(item.getGeometrias().stream().mapToDouble(t -> t.getArea()).sum());
			//item.setUbigeo(dto.getUbigeo());
			item.setEstado("A");
			item.setFechaActual(Date.from(Instant.now()));
			if(item.getUbigeo().length()>0)
			{
				request.setUbigeo(item.getUbigeo());
				Gson gson = new Gson();
				ResultEntity responseApiExt = serExt.ejecutarServicio(urlCoreCentral+"coreCentral/ubigeoObtenerDetalle", gson.toJson(request), token);
				JSONObject json_transform = new JSONObject(responseApiExt.getMessage());
				item.setDepartamento(json_transform.getJSONObject("data").get("nomDepartamento").toString());
				item.setProvincia(json_transform.getJSONObject("data").get("nomProvincia").toString());
				item.setDistrito(json_transform.getJSONObject("data").get("nomDistrito").toString());
			}

			DMLEntity respuesta = repositorio.actualizarArea(dataSource, item);
			if (respuesta.getId() > 0) {
				repositorio.eliminarGeometrias(dataSource, item.getId());
				if (item.getGeometrias() != null && item.getGeometrias().isEmpty() == false) {
					int srid = dto.getGeometrias().get(0).getSrid();
					for (GeometriaEntity t : item.getGeometrias()) {
						Geometries tipo = Geometries.get(t.getGeometria());
						if (tipo == Geometries.MULTIPOLYGON || tipo == Geometries.MULTILINESTRING)
							if (t.getGeometria().getNumGeometries() == 1) {
								t.setGeometria(t.getGeometria().getGeometryN(0));
							}
						t.getGeometria().setSRID(srid);
						t.setEstado(item.getEstado());
						t.setIdUsuario(item.getIdUsuario());
						repositorio.insertarGeometria(dataSource, respuesta.getId(), t);
					}
				}
				if (item.getDocumentos() != null && item.getDocumentos().isEmpty() == false) {
					for (DocumentoEntity t : item.getDocumentos()) {
						t.setDescripcion("");
						t.setEstado(item.getEstado());
						t.setIdUsuario(item.getIdUsuario());
						repositorio.inacDocumentoPorCodigo(dataSource, respuesta.getId(), t, true);
					}
				}
			}
			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			resultado.setData(respuesta);
			resultado.setMessage("Se ha actualizado correctamente la solicitud de permiso");
		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al actualizar la solicitud de permiso");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	@Override
	public ResultClassEntity eliminar(EliminarRequest dto) {
		ResultClassEntity resultado = new ResultClassEntity();
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			SolicitudPermisoEntity item = BaseEntity.<SolicitudPermisoEntity>fromObject(dto);
			item.setEstado("A");
			DMLEntity respuesta = repositorio.eliminar(dataSource, item);
			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			resultado.setData(respuesta);
			resultado.setMessage("Se ha eliminado correctamente el documento");
		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al eliminar la el documento");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	@Override
	public ResultClassEntity eliminarGeometrias(Integer id) {
		ResultClassEntity resultado = new ResultClassEntity();
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			DMLEntity respuesta = repositorio.eliminarGeometrias(dataSource, id);
			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			resultado.setData(respuesta);
			resultado.setMessage("Se ha eliminar correctamente el área");
		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al eliminar el área");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	@Override
	public ResultClassEntity insertarDocumento(DocumentoRequest dto) {
		ResultClassEntity resultado = new ResultClassEntity();
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			DocumentoEntity item = BaseEntity.<DocumentoEntity>fromObject(dto);
			item.setEstado("A");
			int idSolicitudPermiso = dto.getIdSolicitudPermiso();
			DMLEntity respuesta = repositorio.inacDocumentoPorCodigo(dataSource, idSolicitudPermiso, item, false);
			respuesta.setId(idSolicitudPermiso);
			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			resultado.setData(respuesta);
			resultado.setMessage("Se ha guardado correctamente el documento");
		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al guardar el documento");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	@Override
	public ResultClassEntity eliminarDocumento(Integer id) {
		ResultClassEntity resultado = new ResultClassEntity();
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			DMLEntity respuesta = repositorio.eliminarDocumento(dataSource, id);
			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			resultado.setData(respuesta);
			resultado.setMessage("Se ha eliminar correctamente el documento");
		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al eliminar la el documento");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	@Override
	public ResultClassEntity eliminarPersona(String numeroDocumento) {
		ResultClassEntity resultado = new ResultClassEntity();
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			DMLEntity respuesta = repositorio.eliminarPersona(dataSource, numeroDocumento);
			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			resultado.setData(respuesta);
			resultado.setMessage("Se ha eliminar correctamente el titular");
		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al eliminar el titular");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	@Override
	public ResultClassEntity buscar(Integer tamanioPagina, Integer pagina, String tipoPermiso, String tipoPersona,
			String nombres, Integer id, String estadoSolicitud) {
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			List<SolicitudPermisoEntity> items = repositorio.buscar(dataSource, tamanioPagina, pagina, tipoPermiso,
					tipoPersona, nombres, id, estadoSolicitud);
			resultado.setSuccess(true);
			resultado.setData(items);
			resultado.setMessage("Se ha buscado correctamente la solicitud de permiso");
		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al buscar las solicitudes de permiso");
		}
		return resultado;
	}

	@Override
	public ResultClassEntity encontrarDocumentos(Integer id) {
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			List<DocumentoEntity> itemsDocumentos = this.repositorio.buscarDocumentos(dataSource, id);
			resultado.setSuccess(true);
			resultado.setData(itemsDocumentos);
		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al obtener los documentos de la solicitud de permiso");
		}
		return resultado;
	}

	@Override
	public ResultClassEntity obtener(Integer id) {
		ResultClassEntity resultado = new ResultClassEntity();
		try {

			SolicitudPermisoEntity item = repositorio.obtener(dataSource, id);
			SolicitudPermisoResponse dto = new SolicitudPermisoResponse();
			if (item != null) {
				List<PersonaEntity> itemsPersonas = this.repositorio.buscarPersonas(dataSource, id);
				List<GeometriaEntity> itemsGeometrias = this.repositorio.buscarGeometrias(dataSource, id);
				List<DocumentoEntity> itemsDocumentos = this.repositorio.buscarDocumentos(dataSource, id);
				dto.setId(item.getId());
				dto.setCodigoTH(item.getCodigoTH());
				dto.setEstadoTH(item.getEstadoTH());
				dto.setCodigoSituacion(item.getCodigoSituacion());
				dto.setCodigoProcedencia(item.getCodigoProcedencia());
				dto.setCodigoModalidad(item.getCodigoModalidad());
				dto.setEstado(item.getEstado().trim());
				dto.setTipoActor(item.getTipoActor());
				dto.setTipoComunidadNativa(item.getTipoComunidadNativa());
				dto.setComunidadNativa(item.getComunidadNativa());
				dto.setTipo(item.getTipo());
				dto.setUbigeo(item.getUbigeo());

				dto.setNumeroTituloPropiedad(item.getNumeroTituloPropiedad());
				dto.setNumeroPartidaTituloPropiedad(item.getNumeroPartidaTituloPropiedad());
				dto.setNumeroVigenciaPoder(item.getNumeroVigenciaPoder());
				dto.setNumeroComprobantePago(item.getNumeroComprobantePago());
				dto.setTipoAprovechamiento(item.getTipoAprovechamiento());
				dto.setEscalaAprovechamiento(item.getEscalaAprovechamiento());

				dto.setSuperficieTotal(item.getSuperficieTotal());
				dto.setVariosTitulares(item.getVariosTitulares());
				itemsPersonas.forEach(t -> {
					var itemPersona = new SolicitudPermisoResponse.Persona();
					itemPersona.setNombres(t.getNombres());
					itemPersona.setApellidoPaterno(t.getApellidoPaterno());
					itemPersona.setApellidoMaterno(t.getApellidoMaterno());
					itemPersona.setCorreo(t.getCorreo());
					itemPersona.setDireccion(t.getDireccion());
					itemPersona.setTipoPersona(t.getTipoPersona());
					itemPersona.setNumeroDocumento(t.getNumeroDocumento());
					itemPersona.setTipoDocumento(t.getTipoDocumento());
					itemPersona.setTipoRelacion(t.getTipoRelacion());
					itemPersona.setUbigeo(t.getUbigeo());
					dto.getPersonas().add(itemPersona);
				});
				itemsDocumentos.forEach(t -> {
					var itemDocumento = new SolicitudPermisoResponse.Documento();
					itemDocumento.setCodigo(t.getCodigo());
					itemDocumento.setNombre(t.getNombre());
					itemDocumento.setDescripcion(t.getDescripcion());
					itemDocumento.setIdArchivo(t.getIdArchivo());
					dto.getDocumentos().add(itemDocumento);
				});
				itemsGeometrias.forEach(t -> {
					var itemGeometria = new SolicitudPermisoResponse.Geometria();
					itemGeometria.setGeometria(t.getGeometria());
					itemGeometria.setSrid(t.getGeometria().getSRID());
					itemGeometria.setPropiedades(t.getPropiedades());
					itemGeometria.setSridOrginal(t.getSridOriginal());
					itemGeometria.setNombre(t.getNombre());
					itemGeometria.setTipoCapa(t.getTipoCapa());
					itemGeometria.setArea(t.getArea());
					itemGeometria.setIdArchivo(t.getIdArchivo());
					dto.getGeometrias().add(itemGeometria);
				});
				int sridMapa = TituloHabilitanteServiceImpl.SRIDMAPA;
				List<Map<String, Object>> listaGeojson = new ArrayList<>();;
				if (itemsGeometrias.isEmpty() == false) {
					Map<String, List<GeometriaEntity>> grupos = itemsGeometrias.stream()
							.collect(Collectors.groupingBy(t -> t.getTipoCapa()));
					for (Map.Entry<String, List<GeometriaEntity>> grupo : grupos.entrySet()) {

						PropertyMap<String, Object> propiedades = grupo.getValue().get(0).getPropiedades();
						Set<String> propiedadesClaves = null;
						if (propiedades != null)
							propiedadesClaves = grupo.getValue().get(0).getPropiedades().keySet();
						int sridBd = grupo.getValue().get(0).getGeometria().getSRID();
						Map<String, Object> data = this.crearFeatureCollection(grupo.getValue(), propiedadesClaves,
								sridBd,
								sridMapa);
						data.put("tipoCapa", grupo.getValue().get(0).getTipoCapa());
						listaGeojson.add(data);
					}
				}
				dto.setGeoJsons(listaGeojson);
				resultado.setSuccess(true);
				resultado.setData(dto);
				resultado.setMessage("Se ha obtenido correctamente la solicitud de permiso");
			} else {
				resultado.setMessage("No se pudo obtener el detalle de esta solicitud");
				resultado.setSuccess(false);
			}

		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al obtener la solicitud de permiso");
		}
		return resultado;
	}

}

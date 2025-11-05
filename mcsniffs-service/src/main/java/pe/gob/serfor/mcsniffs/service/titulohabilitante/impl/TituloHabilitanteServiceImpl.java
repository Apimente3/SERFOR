package pe.gob.serfor.mcsniffs.service.titulohabilitante.impl;

import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import com.google.gson.Gson;
import org.apache.logging.log4j.LogManager;
import org.geotools.data.DataUtilities;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.feature.DefaultFeatureCollection;
import org.geotools.feature.simple.SimpleFeatureBuilder;
import org.geotools.feature.simple.SimpleFeatureTypeBuilder;
import org.geotools.geojson.feature.FeatureJSON;
import org.geotools.geojson.geom.GeometryJSON;
import org.geotools.geometry.jts.Geometries;
import org.geotools.geometry.jts.GeometryBuilder;
import org.geotools.referencing.CRS;
import org.geotools.referencing.crs.DefaultGeographicCRS;
import org.json.JSONObject;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.MultiPoint;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Point;
import org.opengis.feature.simple.SimpleFeature;
import org.opengis.feature.simple.SimpleFeatureType;
import org.opengis.feature.type.FeatureType;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import com.fasterxml.jackson.databind.ObjectMapper;

import pe.gob.serfor.mcsniffs.dto.espacial.GeometriaRequest;
import pe.gob.serfor.mcsniffs.dto.espacial.GeometriaResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.PropiedadRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.TituloHabilitanteArea2Response;
import pe.gob.serfor.mcsniffs.dto.planmanejo.VerticeRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.VerticeResponse;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.AreaRequest;
import pe.gob.serfor.mcsniffs.dto.titulohabilitante.TituloHabilitanteAreaDTO;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;
import pe.gob.serfor.mcsniffs.entity.CoreCentral.UbigeoRequest;
import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Contrato.ContratoArchivoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.GeoForestal.RemitirTituloHabilitanteDto;
import pe.gob.serfor.mcsniffs.entity.Dto.GeoForestal.TituloHabilitanteDto;
import pe.gob.serfor.mcsniffs.entity.Dto.GeoForestal.TituloHabilitanteDto.GeometriaBloque;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.DepartamentoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.DistritoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MaestraExterna.ProvinciaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteAreaResponse;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.tipo.PropertyMap;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.AreaEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.DocumentoEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.RemitirTituloHabilitanteEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.SolicitudPermisoEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.TituloHabilitanteAreaEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.TituloHabilitanteEntity;
import pe.gob.serfor.mcsniffs.entity.util.spatial.Projector;
import pe.gob.serfor.mcsniffs.repository.titulohabilitante.TituloHabilitanteRepository;
import pe.gob.serfor.mcsniffs.service.ServicioExternoService;
import pe.gob.serfor.mcsniffs.service.impl.BaseService;
import pe.gob.serfor.mcsniffs.service.planmanejo.impl.PlanManejoGeometriaServiceImpl;
import pe.gob.serfor.mcsniffs.service.titulohabilitante.TituloHabilitanteService;



@Service("TituloHabilitanteServiceNuevo")
@Qualifier("TituloHabilitanteServiceNuevo")
public class TituloHabilitanteServiceImpl extends BaseService implements TituloHabilitanteService {
	private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(TituloHabilitanteServiceImpl.class);

	@Value("${spring.urlMcsniffsCoreCentral}")
	private String urlCoreCentral;

	@Autowired
	private ServicioExternoService serExt;

	@Autowired
	private TituloHabilitanteRepository repositorio;

	@Override
	public ResultClassEntity guardarGeometria(TituloHabilitanteAreaDTO dto, String token) {
		ResultClassEntity resultado = new ResultClassEntity();
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		int srid = 0;
		try {
			if (dto.getGeometrias().size() > 0)
				srid = dto.getGeometrias().get(0).getSrid();

			TituloHabilitanteAreaEntity item = BaseEntity.<TituloHabilitanteAreaEntity>fromObject(dto);
			List<Integer> ids = new ArrayList<>();
			boolean valido = false;
			boolean seSuperpone = false;
			boolean esAreaUMF = false;
			for (GeometriaEntity t : item.getGeometrias()) {
				t.getGeometria().setSRID(srid);
				item.setGeometria(t);
				seSuperpone = this.repositorio.encontrarSuperposicion(dataSource, item);
				if (seSuperpone == true)
					break;
			}
			if (seSuperpone == true) {
				resultado.setSuccess(false);
				resultado.setMessage("El area ya esta siendo utilizada en otro titulo habilitante");
				return resultado;
			}

			if (item.getGeometrias().isEmpty() == false) {
				if (item.getGeometrias().get(0).getGeometria().getGeometryType().toUpperCase().equals("POINT")) {
					List<Geometry> geometriasAreas = this.repositorio.encontrarGeometriasPorId(dataSource,
							item.getIdTitulohabilitante());
					GeometryFactory gf = new GeometryFactory();
					MultiPoint geometriaVertice = gf
							.createMultiPoint(item.getGeometrias().stream().map(t -> t.getGeometria())
									.collect(Collectors.toList()).toArray(new Point[item.getGeometrias().size()]));
					geometriaVertice.setSRID(srid);
					for (Geometry g : geometriasAreas) {
						g.setSRID(srid);
						valido = geometriaVertice.intersects(g);
						if (valido == true)
							break;
					}
					if (valido == false) {
						resultado.setSuccess(false);
						resultado.setMessage("Hay vértices que no estan dentro del área");
						return resultado;
					}
				}
			}
			/*
			 * for (GeometriaEntity t : item.getGeometriasVertices()) {
			 * t.getGeometria().setSRID(srid); for (GeometriaEntity p :
			 * item.getGeometrias()) { p.getGeometria().setSRID(srid); valido =
			 * t.getGeometria().intersects(p.getGeometria()); if (valido == true) break; }
			 * if (valido == false) { ids.add(0); } } if (ids.isEmpty() == false) {
			 * resultado.setSuccess(false); resultado.setMessage("Hay " + ids.size() +
			 * " puntos fuera del area"); return resultado; }
			 */
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			item.setEstado("A");
			repositorio.eliminarGeometrias(dataSource, item, dto.getTipoCapa());
			boolean esVertice = false;
			if (item.getGeometrias() != null) {
				for (GeometriaEntity t : item.getGeometrias()) {
					if (t.getTipoCapa().equals("TPAREAUMF")){ esAreaUMF=true;}
					Geometries tipo = Geometries.get(t.getGeometria());
					if (tipo == Geometries.POINT)
						esVertice = true;
					if (tipo == Geometries.MULTIPOLYGON || tipo == Geometries.MULTILINESTRING
							|| tipo == Geometries.MULTIPOINT)
						if (t.getGeometria().getNumGeometries() == 1) {
							t.setGeometria(t.getGeometria().getGeometryN(0));
						}
					t.getGeometria().setSRID(srid);
					item.setIdTitulohabilitanteArea(t.getId());
					item.setGeometria(t);
					repositorio.inacGeometria(dataSource, item);
				}
			}
			if(esAreaUMF){
				TituloHabilitanteEntity item2 = new TituloHabilitanteEntity();
				item2.setIdUsuario(item.getIdTitulohabilitante());
				item2.getUbigeo().setCodigo(item.getUbigeo());
				item2.setSuperficieTotal(item.getSuperficieAprobada());
				item2.setIdUsuario(item.getIdUsuario());
				item2.setId(item.getIdTitulohabilitante());

				UbigeoRequest request = new UbigeoRequest();
				request.setUbigeo(item.getUbigeo());

				Gson gson = new Gson();
				ResultEntity responseApiExt = serExt.ejecutarServicio(urlCoreCentral+"coreCentral/ubigeoObtenerDetalle", gson.toJson(request), token);
				JSONObject json_transform = new JSONObject(responseApiExt.getMessage());

				item2.setDepartamento(json_transform.getJSONObject("data").get("nomDepartamento").toString());
				item2.setProvincia(json_transform.getJSONObject("data").get("nomProvincia").toString());
				item2.setDistrito(json_transform.getJSONObject("data").get("nomDistrito").toString());
				this.repositorio.actualizarUbigeo(dataSource, item2);
			}

			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			resultado.setData(dto.getIdTitulohabilitante());
			if (esVertice == false) {
				if(esAreaUMF){

				}else{
					resultado.setMessage("Se ha actualizado correctamente el área de la Comunidad/Predio");
				}
			}
			else {
				if (!dto.getGeometrias().isEmpty()) {
					resultado.setMessage("Se ha actualizado correctamente los vértices del título habilitante");
				} else {
					resultado.setMessage("No se registró los vértices del Titulo Habilitante.");
					resultado.setSuccess(false);
				}
			}

		} catch (Exception ex) {
			log.error("TituloHabilitante - guardarGeometrias", ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al actualizar el area del titulo habilitante");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	@Override
	public ResultClassEntity<?> encontrarDetalleGeometrias(Integer id) {
		return this.encontrarGeometrias(IntStream.of(id).toArray(), false);
	}

	@Override
	public ResultClassEntity<ContratoArchivoDto> listarGeometria(String idsContrato) {
		ResultClassEntity resultado = new ResultClassEntity();
		try {
			List<TituloHabilitanteAreaResponse> dtos = new ArrayList<>();
			List<TituloHabilitanteAreaEntity> items = repositorio.listarGeometria(dataSource, idsContrato);

			if (items.isEmpty() == false) {
				for (TituloHabilitanteAreaEntity item : items) {
					TituloHabilitanteAreaResponse dto = new TituloHabilitanteAreaResponse();
					dto.setIdTitulohabilitanteArea(item.getIdTitulohabilitanteArea());
					dto.setIdTitulohabilitante(item.getIdTitulohabilitante());
					dto.setTituloHabilitante(item.getTitulohabilitante());
					dto.setSuperficie(item.getSuperficie());
					dto.setSuperficieAprobada(item.getSuperficieAprobada());
					dto.setIdArchivo(item.getIdArchivo());
					dto.setIdOrigen(item.getIdOrigen());
					dto.setTipoOrigen(item.getTipoOrigen());
					dto.setIdUnidadAprovechamiento(item.getIdUnidadAprovechamiento());
					dto.setUbigeo(item.getUbigeo());
					dto.setEstadoUa(item.getEstadoUa());
					dto.setTipoGeometria(item.getGeometria().getTipoCapa());
					dto.setSridOriginal(item.getGeometria().getSridOriginal());
					dto.setSridProyectada(item.getGeometria().getSridProyectada());
					int sridMapa = TituloHabilitanteServiceImpl.SRIDMAPA;
					if (item.getGeometria() != null) {
						List<GeometriaEntity> itemsGeometria = new ArrayList<>();
						itemsGeometria.add(item.getGeometria());
						PropertyMap<String, Object> propiedades = item.getGeometria().getPropiedades();
						Set<String> propiedadesClaves = null;
						if (propiedades != null)
							propiedadesClaves = item.getGeometria().getPropiedades().keySet();
						int sridBd = item.getGeometria().getGeometria().getSRID();
						Map<String, Object> data = this.crearFeatureCollection(itemsGeometria, propiedadesClaves,
								sridBd, sridMapa);
						dto.setGeoJson(data);
					}
					DistritoDto itemDist = new DistritoDto();
					itemDist.setCodigo(item.getDistrito().getCodigo());
					itemDist.setNombre(item.getDistrito().getNombre());
					dto.setDistrito(itemDist);
					ProvinciaDto itemProv = new ProvinciaDto();
					itemProv.setCodigo(item.getProvincia().getCodigo());
					itemProv.setNombre(item.getProvincia().getNombre());
					dto.setProvincia(itemProv);
					DepartamentoDto itemDep = new DepartamentoDto();
					itemDep.setCodigo(item.getDepartamento().getCodigo());
					itemDep.setNombre(item.getProvincia().getNombre());
					dto.setDepartamento(itemDep);
					dtos.add(dto);
				}
				resultado.setData(dtos);
				resultado.setSuccess(true);
				resultado.setMessage("Se ha listado correctamente las geometrias");

			} else {
				resultado.setSuccess(true);
				resultado.setMessage("No se encontró las geometrias.");
				return resultado;
			}

		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al obtener el area");
		}
		return resultado;
	}

	@Override
	public ResultClassEntity<?> encontrarGeometrias(int[] ids, Boolean independiente) {
		ResultClassEntity resultado = new ResultClassEntity<>();
		try {
			String ids2 = String.join(",", Arrays.stream(ids).mapToObj(String::valueOf).toArray(String[]::new));
			independiente = independiente == null ? false : independiente;
			int sridMapa = PlanManejoGeometriaServiceImpl.SRIDMAPA;
			int sridBd = PlanManejoGeometriaServiceImpl.SRIDBD;
			List<TituloHabilitanteAreaEntity> items = repositorio.listarGeometria(dataSource, ids2);

			if (items.isEmpty() == false) {
				Map<Object, Object> dtos = new HashMap<>();
				if (independiente == true) {
					Map<Integer, List<TituloHabilitanteAreaEntity>> gruposTitulo = items.stream()
							.collect(Collectors.groupingBy(t -> t.getIdTitulohabilitante()));

					for (Map.Entry<Integer, List<TituloHabilitanteAreaEntity>> grupoTitulo : gruposTitulo.entrySet()) {
						Map<String, Object> dtosGrupo = new HashMap<>();
						dtosGrupo.put("id", grupoTitulo.getKey());
						DistritoDto itemDist = new DistritoDto();
						itemDist.setCodigo(grupoTitulo.getValue().get(0).getDistrito().getCodigo());
						itemDist.setNombre(grupoTitulo.getValue().get(0).getDistrito().getNombre());
						dtosGrupo.put("distrito", itemDist);
						ProvinciaDto itemProv = new ProvinciaDto();
						itemProv.setCodigo(grupoTitulo.getValue().get(0).getProvincia().getCodigo());
						itemProv.setNombre(grupoTitulo.getValue().get(0).getProvincia().getNombre());
						dtosGrupo.put("provincia", itemProv);
						DepartamentoDto itemDep = new DepartamentoDto();
						itemDep.setCodigo(grupoTitulo.getValue().get(0).getDepartamento().getCodigo());
						itemDep.setNombre(grupoTitulo.getValue().get(0).getDepartamento().getNombre());
						dtosGrupo.put("departamento", itemDep);
						Map<String, List<TituloHabilitanteAreaEntity>> grupos = grupoTitulo.getValue().stream()
								.collect(Collectors.groupingBy(t -> t.getGeometria().getTipoCapa()));
						for (Map.Entry<String, List<TituloHabilitanteAreaEntity>> grupo : grupos.entrySet()) {
							TituloHabilitanteArea2Response dto = new TituloHabilitanteArea2Response();
							dto.getCabecera().setId(grupo.getValue().get(0).getIdTitulohabilitante());
							dto.getCabecera().setAreaAprobadaTotal(grupo.getValue().stream()
									.map(t -> t.getSuperficieAprobada()).reduce(0D, (a, b) -> a + b));
							dto.getCabecera().setIdOrigen(grupo.getValue().get(0).getIdOrigen());
							dto.getCabecera().setTipoOrigen(grupo.getValue().get(0).getTipoOrigen());
							dto.getCabecera()
									.setIdUnidadAprovechamiento(grupo.getValue().get(0).getIdUnidadAprovechamiento());
							dto.getCabecera().setUbigeo(grupo.getValue().get(0).getUbigeo());
							dto.getCabecera().setEstadoUa(grupo.getValue().get(0).getEstadoUa());
							dto.getCabecera().setObservaciones(grupo.getValue().get(0).getObservaciones());
							dto.getCabecera().setColorCapa(grupo.getValue().get(0).getGeometria().getColor());
							dto.getCabecera().setNombreCapa(grupo.getValue().get(0).getGeometria().getNombre());
							dto.getCabecera().setIdArchivo(grupo.getValue().get(0).getIdArchivo());
							dto.getCabecera().setTipoGeometria(grupo.getKey());
							dto.getCabecera().setSridOriginal(grupo.getValue().get(0).getGeometria().getSridOriginal());
							dto.getCabecera().setSrid(sridBd);
							dto.getCabecera().setAreaTotal(
									grupo.getValue().stream().map(t -> t.getSuperficie()).reduce(0D, (a, b) -> a + b));
							List<GeometriaEntity> itemsGeometria = grupo.getValue().stream()
									.filter(t -> t.getGeometria() != null).map(t -> t.getGeometria())
									.collect(Collectors.toList());
							for (GeometriaEntity t : itemsGeometria) {
								TituloHabilitanteArea2Response.Detalle dtoDetalle = new TituloHabilitanteArea2Response.Detalle();
								dtoDetalle.setId(t.getId());
								dtoDetalle.setArea(t.getArea());
								dtoDetalle.setProperties(t.getPropiedades());
								dtoDetalle.setGeometry(t.getGeometria());
								dtoDetalle.setSrid(t.getGeometria().getSRID());
								dtoDetalle.setSridOriginal(t.getSridOriginal());
								dtoDetalle.setColor(t.getColor());
								dtoDetalle.setNombre(t.getNombre());
								dto.getFeatures().add(dtoDetalle);
							}
							PropertyMap<String, Object> propiedades = itemsGeometria.get(0).getPropiedades();
							Set<String> propiedadesClaves = null;
							if (propiedades != null)
								propiedadesClaves = propiedades.keySet();
							Object geoJson = this.crearGeoJson(itemsGeometria, propiedadesClaves, sridMapa);
							dto.setGeojson(geoJson);
							dtosGrupo.put(grupo.getKey(), dto);
						}
						dtos.put(grupoTitulo.getKey(), dtosGrupo);
					}
				} else {
					DistritoDto itemDist = new DistritoDto();
					itemDist.setCodigo(items.get(0).getDistrito().getCodigo());
					itemDist.setNombre(items.get(0).getDistrito().getNombre());
					dtos.put("distrito", itemDist);
					ProvinciaDto itemProv = new ProvinciaDto();
					itemProv.setCodigo(items.get(0).getProvincia().getCodigo());
					itemProv.setNombre(items.get(0).getProvincia().getNombre());
					dtos.put("provincia", itemProv);
					DepartamentoDto itemDep = new DepartamentoDto();
					itemDep.setCodigo(items.get(0).getDepartamento().getCodigo());
					itemDep.setNombre(items.get(0).getDepartamento().getNombre());
					dtos.put("departamento", itemDep);
					Map<String, List<TituloHabilitanteAreaEntity>> grupos = items.stream()
							.collect(Collectors.groupingBy(t -> t.getGeometria().getTipoCapa()));
					dtos.put("id", items.get(0).getIdTitulohabilitante());
					for (Map.Entry<String, List<TituloHabilitanteAreaEntity>> grupo : grupos.entrySet()) {
						TituloHabilitanteArea2Response dto = new TituloHabilitanteArea2Response();

						dto.getCabecera().setAreaAprobadaTotal(grupo.getValue().stream()
								.map(t -> t.getSuperficieAprobada()).reduce(0D, (a, b) -> a + b));
						dto.getCabecera().setIdOrigen(grupo.getValue().get(0).getIdOrigen());
						dto.getCabecera().setTipoOrigen(grupo.getValue().get(0).getTipoOrigen());
						dto.getCabecera()
								.setIdUnidadAprovechamiento(grupo.getValue().get(0).getIdUnidadAprovechamiento());
						dto.getCabecera().setUbigeo(grupo.getValue().get(0).getUbigeo());
						dto.getCabecera().setEstadoUa(grupo.getValue().get(0).getEstadoUa());
						dto.getCabecera().setObservaciones(grupo.getValue().get(0).getObservaciones());
						dto.getCabecera().setColorCapa(grupo.getValue().get(0).getGeometria().getColor());
						dto.getCabecera().setNombreCapa(grupo.getValue().get(0).getGeometria().getNombre());
						dto.getCabecera().setIdArchivo(grupo.getValue().get(0).getIdArchivo());
						dto.getCabecera().setTipoGeometria(grupo.getKey());
						dto.getCabecera().setSridOriginal(grupo.getValue().get(0).getGeometria().getSridOriginal());
						dto.getCabecera().setSrid(sridBd);
						dto.getCabecera().setAreaTotal(
								grupo.getValue().stream().map(t -> t.getSuperficie()).reduce(0D, (a, b) -> a + b));
						List<GeometriaEntity> itemsGeometria = grupo.getValue().stream()
								.filter(t -> t.getGeometria() != null).map(t -> t.getGeometria())
								.collect(Collectors.toList());
						for (GeometriaEntity t : itemsGeometria) {
							TituloHabilitanteArea2Response.Detalle dtoDetalle = new TituloHabilitanteArea2Response.Detalle();
							dtoDetalle.setId(t.getId());
							dtoDetalle.setArea(t.getArea());
							dtoDetalle.setProperties(t.getPropiedades());
							dtoDetalle.setGeometry(t.getGeometria());
							dtoDetalle.setSrid(t.getGeometria().getSRID());
							dtoDetalle.setSridOriginal(t.getSridOriginal());
							dtoDetalle.setColor(t.getColor());
							dtoDetalle.setNombre(t.getNombre());
							dto.getFeatures().add(dtoDetalle);
						}
						PropertyMap<String, Object> propiedades = itemsGeometria.get(0).getPropiedades();
						Set<String> propiedadesClaves = null;
						if (propiedades != null)
							propiedadesClaves = propiedades.keySet();
						Object geoJson = this.crearGeoJson(itemsGeometria, propiedadesClaves, sridMapa);
						dto.setGeojson(geoJson);
						dtos.put(grupo.getKey(), dto);
					}
				}
				resultado.setSuccess(true);
				resultado.setData(dtos);
				resultado.setMessage("Se ha obtenido correctamente la data");
			} else {
				resultado.setSuccess(false);
				resultado.setMessage("No existen geometrías cargadas");
			}

		} catch (Exception ex) {
			log.error("tituloHabilitante- encontrarGeometrias" + "Ocurrió un error : " + ex.getMessage());
			resultado.setSuccess(false);
			resultado.setMessage("Error al obtener el area");
		}
		return resultado;
	}

	/**
	 * @autor: Joguer Tacas Misaico / 2023-08-25
	 * @modificado:
	 * @descripción: {Actualizar vértices}
	 * @param:idPlanManejo
	 * @param:tipoGeometria
	 */
	@Override
	public ResultClassEntity actualizarVertices(List<VerticeRequest> dtos) {
		ResultClassEntity resultado = new ResultClassEntity();
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		ObjectMapper om = new ObjectMapper();
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			GeometriaEntity[] items = new GeometriaEntity[dtos.size()];
			int i = 0;
			for (VerticeRequest dto : dtos) {
				// String text = Arrays.deepToString(dto.getVertices().toArray(new
				// Object[dto.getVertices().size()]));
				items[i] = new GeometriaEntity();
				items[i].setId(dto.getId());
				items[i].setIdUsuario(dto.getIdUsuario());
				items[i].setVertices(dto.getVertices());
				i++;
			}
			for (GeometriaEntity item : items) {
				this.repositorio.actualizarVertice(dataSource, item);
			}
			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			// resultado.setData(dtos);
			resultado.setMessage("Se ha registrado correctamente los vértices");
		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al registrar plan manejo geometria.");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	/**
	 * @autor: Joguer Tacas Misaico / 2023-08-25
	 * @modificado:
	 * @descripción: {Lista los vértices}
	 * @param:idPlanManejo
	 * @param:tipoGeometria
	 */
	@Override
	public ResultClassEntity encontrarVerticesPor(Integer idPlanManejo, String tipoGeometria) {
		ResultClassEntity resultado = new ResultClassEntity();
		try {

			List<GeometriaEntity> items = repositorio.encontrarVerticesPor(dataSource, idPlanManejo, tipoGeometria);
			List<VerticeResponse> dtos = new ArrayList<>();
			GeometryJSON gjson = new GeometryJSON(15);
			FeatureJSON json = new FeatureJSON(gjson);
			ByteArrayOutputStream outputStream = null;
			ObjectMapper om = new ObjectMapper();
			if (items.isEmpty() == false) {
				for (GeometriaEntity item : items) {
					VerticeResponse dto = new VerticeResponse();
					if (item.getVertices() == null || item.getVertices().isEmpty()) {
						String claves = "";
						if (item.getPropiedades() != null)
							for (String key : item.getPropiedades().keySet()) {
								claves += "," + key + ":String";
							}
						if (item.getSridOriginal() == 0)
							item.setSridOriginal(item.getGeometria().getSRID());
						Geometry geometria = Projector.execute(item.getGeometria(), item.getSridOriginal());
						GeometryFactory gf = new GeometryFactory();
						SimpleFeatureType tipo = DataUtilities.createType("vertices",
								"the_geom:Point,FID:String,srid:Integer,sridOriginal:Integer,area:Double" + claves);
						for (Coordinate coordenada : geometria.getCoordinates()) {
							SimpleFeatureBuilder builder = new SimpleFeatureBuilder(tipo);
							Point punto = gf.createPoint(coordenada);
							punto.setSRID(geometria.getSRID());
							for (String key : item.getPropiedades().keySet()) {
								builder.set(key, item.getPropiedades().get(key));
							}
							builder.set("the_geom", punto);
							builder.set("srid", geometria.getSRID());
							builder.set("sridOriginal", item.getGeometria().getSRID());
							// builder.set("area", 0);
							SimpleFeature feature = builder.buildFeature("fid");
							// json = new FeatureJSON(gjson);
							outputStream = new ByteArrayOutputStream();
							json.writeFeature(feature, outputStream);
							Object o = om.readValue(outputStream.toByteArray(), Object.class);
							dto.getVertices().add(o);

						}
					} else
						dto.setVertices(item.getVertices());
					dto.setId(item.getId());
					dto.setArea(item.getArea());
					dtos.add(dto);
				}
			}
			resultado.setSuccess(true);
			resultado.setData(dtos);
			resultado.setMessage("Se ha obtenido correctamente los vértices");
		} catch (Exception e) {
			log.error(e);
			resultado.setSuccess(false);
			resultado.setMessage("Error al listar plan manejo geometria.");
		}
		return resultado;
	}

	/**
	 * @autor: Joguer Tacas Misaico / 2023-08-25
	 * @modificado:
	 * @descripción: {Obtener vértices de una geometria}
	 * @param:id
	 */
	@Override
	public ResultClassEntity encontrarVertice(Integer id) {
		ResultClassEntity resultado = new ResultClassEntity();
		try {

			GeometriaEntity item = repositorio.encontrarVertice(dataSource, id);
			if (item != null) {
				VerticeResponse dto = new VerticeResponse();
				// dto.setVertices(item.getVertices());
				dto.setId(item.getId());
				dto.setArea(item.getArea());
				resultado.setSuccess(true);
				resultado.setData(dto);
				resultado.setMessage("Se ha obtenido correctamente el vértice");
			} else {
				resultado.setSuccess(false);
				resultado.setMessage("No se ha encontrado el vértice");
			}

		} catch (Exception e) {
			log.error(e);
			resultado.setSuccess(false);
			resultado.setMessage("Error al listar plan manejo geometria.");
		}
		return resultado;
	}

	/**
	 * @autor: Joguer Tacas Misaico / 2023-08-25
	 * @modificado:
	 * @descripción: {Lista los vértices}
	 * @param:idPlanManejo
	 * @param:tipoGeometria
	 */
	@Override
	public ResultClassEntity encontrarVerticesPorPlanManejo(Integer id, String tipoGeometria) {
		ResultClassEntity resultado = new ResultClassEntity();
		try {

			List<GeometriaEntity> items = repositorio.encontrarVerticesPorPlanManejo(dataSource, id, tipoGeometria);
			List<VerticeResponse> dtos = new ArrayList<>();
			GeometryJSON gjson = new GeometryJSON(15);
			FeatureJSON json = new FeatureJSON(gjson);
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			ObjectMapper om = new ObjectMapper();
			List<Object> l = null;
			if (items.isEmpty() == false) {
				for (GeometriaEntity item : items) {
					VerticeResponse dto = new VerticeResponse();
					if (item.getVertices() == null || item.getVertices().isEmpty()) {
						Geometry geometria = Projector.execute(item.getGeometria(), item.getSridOriginal());
						GeometryFactory gf = new GeometryFactory();
						SimpleFeatureType tipo = DataUtilities.createType("vertice",
								"the_geom:Point,FID:String,srid:Integer,sridOriginal:Integer,area:Double");
						for (Coordinate coordenada : geometria.getCoordinates()) {
							SimpleFeatureBuilder builder = new SimpleFeatureBuilder(tipo);
							Point punto = gf.createPoint(coordenada);
							punto.setSRID(geometria.getSRID());
							builder.set("the_geom", punto);
							builder.set("srid", geometria.getSRID());
							builder.set("sridOriginal", item.getGeometria().getSRID());
							builder.set("area", 0);
							SimpleFeature feature = builder.buildFeature("fid");
							outputStream = new ByteArrayOutputStream();
							json.writeFeature(feature, outputStream);
							Object o = om.readValue(outputStream.toByteArray(), Object.class);
							dto.getVertices().add(o);

						}
					} else
						dto.setVertices(item.getVertices());
					dto.setId(item.getId());
					dto.setArea(item.getArea());
					dtos.add(dto);
				}
			}
			resultado.setSuccess(true);
			resultado.setData(dtos);
			resultado.setMessage("Se ha obtenido correctamente los vértices");
		} catch (Exception e) {
			log.error(e);
			resultado.setSuccess(false);
			resultado.setMessage("Error al listar plan manejo geometria.");
		}
		return resultado;
	}

	@Override
	public ResultClassEntity<?> obtenerTHparaGeoforestal(int idPlanManejo) {
		ResultClassEntity resultado = new ResultClassEntity<>();
		try {
			RemitirTituloHabilitanteDto response = new RemitirTituloHabilitanteDto();
			List<RemitirTituloHabilitanteEntity> items = repositorio.obtenerTHparaGeoforestal(dataSource, idPlanManejo);
			response.setAccion(0);
			response.setTipoProcesoTH(2);
			response.setMotivoEnvio("Registro de TH desde Gestiona Forestal");
			if (items.isEmpty() == false) {
				List<TituloHabilitanteDto> ths = new ArrayList<>();
				for (RemitirTituloHabilitanteEntity item : items) {
					if (item.getGeometriaBloque().getGeometria() != null) {
						TituloHabilitanteDto th = new TituloHabilitanteDto();
						th.setTipoProcesoTH(item.getTipoProcesoTH());
						th.setCategoriaTH(item.getCategoriaTH());
						th.setIdBloque(item.getIdBloque());
						th.setPubObjectid(item.getPubObjectid());
						th.setProdObjectid(item.getProdObjectid());
						th.setFuente(item.getFuente());
						th.setDocreg(item.getDocreg());
						th.setFecreg(item.getFecreg());
						th.setObserv(item.getObserv());
						th.setZona(getZone(item.getZona()));
						th.setOrigen(item.getOrigen());
						th.setTipcon(item.getTipcon());
						th.setContra(item.getContra());
						th.setFecont(item.getFecont());
						th.setAdenda(item.getAdenda());
						th.setNumreg(item.getNumreg());
						th.setNomtit(item.getNomtit());
						th.setNomrel(item.getNomrel());
						th.setNumruc(item.getNumruc());
						th.setTipdoc(item.getTipdoc());
						th.setNrodoc(item.getNrodoc());
						th.setEspeci(item.getEspeci());
						th.setConcur(item.getConcur());
						th.setProcot(item.getProcot());
						th.setSupsig(item.getGeometriaBloque().getGeometria().getArea()/10000);
						th.setSupapr(item.getSupapr() / 10000);
						th.setVolapr(item.getVolapr());
						th.setCuenca(item.getCuenca());
						th.setSector(item.getSector());
						th.setNomdis(item.getNomdis());
						th.setNompro(item.getNompro());
						th.setNomdep(item.getNomdep());
						th.setAutfor(item.getAutfor());
						th.setProduc(item.getProduc());
						th.setFecini(item.getFecini());
						th.setFecter(item.getFecter());
						th.setDocleg(item.getDocleg());
						th.setFecleg(item.getFecleg());
						th.setCerfor(item.getCerfor());
						th.setFinali(item.getFinali());
						th.setSituac(item.getSituac());
						th.setResaut(item.getResaut());
						th.setEstmod(item.getEstmod());
						th.setFecmod(item.getFecmod());
						th.setSupsus(item.getSupsus());
						th.setRessus(item.getRessus());
						th.setEstcon(item.getEstcon());
						th.setFeccon(item.getFeccon());
						th.setEstosi(item.getEstosi());
						th.setFecosi(item.getFecosi());
						th.setEstade(item.getEstade());
						th.setObjcon(item.getObjcon());
						th.setAderef(item.getAderef());
						th.setNrotur(item.getNrotur());
						th.setPagoda(item.getPagoda());
						th.setTipago(item.getTipago());
						th.setNropar(item.getNropar());
						th.setAnotor(item.getAnotor());
						th.setPerime(item.getGeometriaBloque().getGeometria().getLength());
						GeometriaBloque geom = new GeometriaBloque();
						geom.setIdServicioWeb(0);
						geom.setTipoProcesoTH(2);
						geom.setSuperficieAprobada(item.getSupapr());
						geom.setZona(getZone(item.getZona()));
						geom.setGeometria(item.getGeometriaBloque().getGeometria());
						th.setGeometriaBloque(geom);
						ths.add(th);
					}
					response.setTitulohabilitante(ths);
				}
				resultado.setData(response);
				resultado.setSuccess(true);
				resultado.setMessage("Se ha listado correctamente");

			} else {
				resultado.setSuccess(true);
				resultado.setMessage("No se encontró registros para el Plan.");
				return resultado;
			}

		} catch (Exception ex) {
			log.error("tituloHabilitante- encontrarGeometrias" + "Ocurrió un error : " + ex.getMessage());
			resultado.setSuccess(false);
			resultado.setMessage("Error al obtener el Título Habilitante para remitir a Serfor");
		}
		return resultado;
	}

	/**
	 * @autor: Joguer Tacas Misaico / 2024-01-07
	 * @modificado:
	 * @descripción: {Actualizar propiedades}
	 * @param:idPlanManejo
	 * @param:tipoGeometria
	 */
	@Override
	public ResultClassEntity actualizarPropiedades(List<PropiedadRequest> dtos) {
		ResultClassEntity resultado = new ResultClassEntity();
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		ObjectMapper om = new ObjectMapper();
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			GeometriaEntity[] items = new GeometriaEntity[dtos.size()];
			int i = 0;
			for (PropiedadRequest dto : dtos) {
				items[i] = new GeometriaEntity();
				items[i].setId(dto.getId());
				items[i].setIdUsuario(dto.getIdUsuario());
				items[i].setPropiedades(dto.getPropiedades());
				i++;
			}
			for (GeometriaEntity item : items) {
				this.repositorio.actualizarPropiedad(dataSource, item);
			}
			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			resultado.setMessage("Se ha actualziado correctamente las propiedades");
		} catch (Exception ex) {
			log.error(ex);
			resultado.setSuccess(false);
			resultado.setMessage("Error al actualizar las propiedades.");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	private Integer getZone(Integer srid){
		Integer zona = 0;
		switch (srid){
			case 32718: 
				zona = 18;
				break;
			case 32717: 
				zona = 17;
				break;
			case 32719: 
				zona = 19;
				break;
			default:
				zona = 18;
		}
		return zona;
	}
}

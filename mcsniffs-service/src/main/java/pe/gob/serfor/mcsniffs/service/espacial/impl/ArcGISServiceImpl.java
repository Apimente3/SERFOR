package pe.gob.serfor.mcsniffs.service.espacial.impl;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.lang.reflect.Array;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;
import java.util.zip.GZIPInputStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.geotools.data.DataUtilities;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.feature.DefaultFeatureCollection;
import org.geotools.feature.FeatureCollection;
import org.geotools.feature.FeatureIterator;
import org.geotools.feature.NameImpl;
import org.geotools.feature.simple.SimpleFeatureBuilder;
import org.geotools.feature.simple.SimpleFeatureTypeBuilder;
import org.geotools.feature.type.GeometryDescriptorImpl;
import org.geotools.geojson.feature.FeatureJSON;
import org.geotools.geojson.geom.GeometryJSON;
import org.geotools.geometry.jts.Geometries;
import org.geotools.geometry.jts.JTS;
import org.geotools.geometry.jts.JTSFactoryFinder;
import org.geotools.referencing.CRS;
import org.geotools.referencing.crs.DefaultGeographicCRS;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.MultiPoint;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.io.WKTWriter;
import org.opengis.feature.Property;
import org.opengis.feature.simple.SimpleFeature;
import org.opengis.feature.simple.SimpleFeatureType;
import org.opengis.feature.type.AttributeDescriptor;
import org.opengis.feature.type.GeometryDescriptor;
import org.opengis.feature.type.GeometryType;
import org.opengis.feature.type.PropertyDescriptor;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import pe.gob.serfor.mcsniffs.dto.espacial.EspacialResponse;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.util.spatial.Projector;
import pe.gob.serfor.mcsniffs.repository.espacial.GeometriaRepository;
import pe.gob.serfor.mcsniffs.service.espacial.ArcGISService;
import pe.gob.serfor.mcsniffs.service.impl.BaseService;
import pe.gob.serfor.mcsniffs.service.types.EsriGeometry;
import pe.gob.serfor.mcsniffs.service.types.SpatialRelationshipType;
import pe.gob.serfor.mcsniffs.service.util.GeometriaUtil;
import org.geotools.feature.type.GeometryTypeImpl;

@Service
public class ArcGISServiceImpl extends BaseService implements ArcGISService {
	private static final Logger log = LogManager.getLogger(ArcGISServiceImpl.class);
	private String urlBosque = "https://geo.serfor.gob.pe/geoservicios/rest/services/Integracion/Int_IDE_MINAM_COBVEG/MapServer/0/query";
	private String urlContrato = "https://geo.serfor.gob.pe/geoservicios/rest/services/Integracion/Int_MA/MapServer/";
	@Autowired
	private GeometriaRepository repositorio;

	@Override
	public ResultClassEntity<Object> encontrarTiposBosquePor2(Geometry[] geometrias, Integer srid,Integer sridOriginal) throws Exception {
		ResultClassEntity<Object> respuesta = new ResultClassEntity<>();
		respuesta.setSuccess(true);
		int sridBd = GeometriaServiceImpl.SRIDBD;
		int sridMapa = GeometriaServiceImpl.SRIDMAPA;
		ObjectMapper om = new ObjectMapper();
		try {
			GeometryJSON gjson = new GeometryJSON(15);
			FeatureJSON json = new FeatureJSON(gjson);

			EspacialResponse dto = new EspacialResponse();

			DefaultFeatureCollection collectionMapa = null;
			SimpleFeatureType tipoFeatureMapa = null;
			SimpleFeatureType tipoFeatureServicio = null;
			AttributeDescriptor[] atributos = null;
			String[] jsons = new String[geometrias.length];
			int i = 0;
			for (Geometry geometria : geometrias) {
				geometria.setSRID(srid);
				geometria = Projector.execute(geometria, sridBd);
				geometrias[i] = geometria;
				String dataServicio = this.consultarServicio(urlBosque, null, geometria, sridBd, om);
				jsons[i] = dataServicio;
				i++;
			}
			i = 0;
			Double areaTotal = 0D;
			FeatureCollection coleccion = null;
			for (String dataServicio : jsons) {
				if (dataServicio.startsWith("{\"error\"")) {
					JsonNode node = om.readTree(dataServicio);
					respuesta.setMessage(node.get("error").get("message").textValue());
					respuesta.setSuccess(false);
					break;
				} else {
					Geometry geometria = geometrias[i];
					if (tipoFeatureServicio == null) {
						try (Reader stringReader = new StringReader(dataServicio)) {
							tipoFeatureServicio = json.readFeatureCollectionSchema(stringReader, false);
						}
						SimpleFeatureTypeBuilder builder = new SimpleFeatureTypeBuilder();
						builder.init(tipoFeatureServicio);

						int k = 0;
						for (PropertyDescriptor pd : tipoFeatureServicio.getDescriptors()) {
							if (pd instanceof GeometryDescriptor) {
								GeometryType at = new GeometryTypeImpl(pd.getName(), MultiPolygon.class,
										tipoFeatureServicio.getCoordinateReferenceSystem(), false, false,
										Collections.emptyList(), null, null);
								GeometryDescriptor descriptor = new GeometryDescriptorImpl(at, pd.getName(),
										pd.getMinOccurs(), pd.getMaxOccurs(),
										pd.isNillable(), null);
								builder.set(k, descriptor);
								break;
							}
							k++;
						}
						tipoFeatureServicio = builder.buildFeatureType();
						json.setFeatureType(tipoFeatureServicio);

						atributos = tipoFeatureServicio.getDescriptors().stream()
								.filter(t -> t instanceof AttributeDescriptor)
								.filter(t -> !(t instanceof GeometryDescriptor)).map(t -> (AttributeDescriptor) t)
								.filter(t -> !t.getLocalName().equalsIgnoreCase("OBJECTID")
										&& !t.getLocalName().equalsIgnoreCase("FID"))
								.collect(Collectors.toList()).toArray(new AttributeDescriptor[0]);
						CoordinateReferenceSystem crsMapa = DefaultGeographicCRS.WGS84;
						tipoFeatureMapa = this.crearFeatureType(crsMapa, atributos, MultiPolygon.class);
						collectionMapa = new DefaultFeatureCollection("internal", tipoFeatureMapa);
					}
					try (Reader stringReader = new StringReader(dataServicio)) {
						coleccion = json.readFeatureCollection(stringReader);
					}
					CoordinateReferenceSystem crs = coleccion.getSchema().getCoordinateReferenceSystem();
					srid = CRS.lookupEpsgCode(crs, false);

					try (FeatureIterator<SimpleFeature> featuresIterator = coleccion.features()) {
						int j = 0;
						while (featuresIterator.hasNext()) {
							SimpleFeature f = featuresIterator.next();
							Geometry geometriaServicio = (Geometry) f.getDefaultGeometryProperty().getValue();
							if (geometriaServicio.isEmpty() == true)
								continue;
							geometriaServicio.setSRID(srid);
							Geometry geometriaIntersectada = this.repositorio.topologia(dataSource, geometria,
									geometriaServicio, SpatialRelationshipType.INTERSECT.toString());
									Geometry geometriaOriginal = Projector.execute(geometriaIntersectada, sridOriginal);
							double area = geometriaOriginal.getArea();
							areaTotal += area;
							SimpleFeatureBuilder featureBuilderMapa = new SimpleFeatureBuilder(tipoFeatureMapa);
							for (AttributeDescriptor k : atributos) {
								Object attribute = f.getAttribute(k.getLocalName());
								if (!(attribute instanceof Geometry)) {
									featureBuilderMapa.add(attribute);
								}
							}
							featureBuilderMapa.set("sridOriginal", sridOriginal);
							featureBuilderMapa.set("srid", sridMapa);
							featureBuilderMapa.set("area", area);

							Geometry geometriaIntersectadaMapa = Projector.execute(geometriaIntersectada, sridMapa);
							SimpleFeature feature = featureBuilderMapa.buildFeature(null);
							feature.setDefaultGeometry(geometriaIntersectadaMapa);
							collectionMapa.add(feature);

							EspacialResponse.Detalle dtoDetalle = new EspacialResponse.Detalle();
							dtoDetalle.setSrid(sridBd);
							dtoDetalle.setSridOriginal(sridOriginal);
							dtoDetalle.setArea(area);
							dtoDetalle.setGeometry(geometriaIntersectada);
							for (Property p : feature.getProperties()) {
								if (p.getValue() instanceof Geometry)
									continue;
								dtoDetalle.getProperties().put(p.getName().getLocalPart(), p.getValue());
							}
							dto.getFeatures().add(dtoDetalle);

							j++;
						}
						featuresIterator.close();
					}
				}
				i++;
			}

			if (respuesta.getSuccess() == false)
				return respuesta;
			dto.getCabecera().setSrid(srid);
			dto.getCabecera().setSridOriginal(srid);
			dto.getCabecera().setAreaTotal(areaTotal);
			dto.getCabecera().setColorCapa(this.getRandomColor());
			if (collectionMapa.size() > 0) {
				ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
				json.writeFeatureCollection(collectionMapa, outputStream);
				Object geojson = om.readValue(outputStream.toString(StandardCharsets.UTF_8).getBytes(), Object.class);
				dto.setGeojson(geojson);
				respuesta.setData(dto);
			} else {
				respuesta.setMessage("No se ha encontrado los tipos de bosque en el área");
				respuesta.setSuccess(false);
			}

		} catch (

		Exception ex) {
			log.error("ArcGISServiceImpl", ex);
			respuesta.setSuccess(false);
			respuesta.setMessage("Error al consultar servicio externo");
		}
		return respuesta;
	}

	@Override
	public ResultClassEntity<Object> encontrarTiposBosquePor(Geometry geometria, Integer srid) throws Exception {
		ResultClassEntity<Object> respuesta = new ResultClassEntity<>();
		respuesta.setSuccess(true);
		int sridBd = GeometriaServiceImpl.SRIDBD;
		int sridMapa = GeometriaServiceImpl.SRIDMAPA;
		try {
			geometria.setSRID(srid);
			final Geometry geometriaOriginalBd = Projector.execute(geometria, sridBd);
			ObjectMapper om = new ObjectMapper();
			om.setSerializationInclusion(Include.NON_NULL);
			EsriGeometry geometriaEsri = this.parsearCoordenadas(geometriaOriginalBd, om);
			String json = om.writeValueAsString(geometriaEsri);
			var parametros = new HashMap<String, Object>() {
				{
					put("geometry", json);
					put("geometryType", geometriaEsri.getType());
					put("inSR", geometriaOriginalBd.getSRID());
					put("spatialRel", "esriSpatialRelIntersects");
					put("returnGeometry", true);
					put("outSR", geometriaOriginalBd.getSRID());
					put("outFields", "*");
					put("f", "geojson");
					// put("resultRecordCount", 10);
					put("where", "1=1");
				}
			};
			String dataConsulta = null;// om.writeValueAsString(parametros);

			StringBuilder formBodyBuilder = new StringBuilder();
			for (Map.Entry<String, Object> singleEntry : parametros.entrySet()) {
				if (formBodyBuilder.length() > 0) {
					formBodyBuilder.append("&");
				}
				formBodyBuilder.append(URLEncoder.encode(singleEntry.getKey(), StandardCharsets.UTF_8));
				formBodyBuilder.append("=");
				formBodyBuilder.append(URLEncoder.encode(singleEntry.getValue().toString(), StandardCharsets.UTF_8));
			}
			dataConsulta = formBodyBuilder.toString();

			HttpClient client = HttpClient.newHttpClient();
			HttpRequest request = HttpRequest.newBuilder().header("Content-Type", "application/x-www-form-urlencoded")
					.uri(URI.create(urlBosque)).POST(HttpRequest.BodyPublishers.ofString(dataConsulta)).build();
			HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

			String dataServicio = response.body();
			if (dataServicio.startsWith("{\"error\"")) {
				JsonNode node = om.readTree(dataServicio);
				respuesta.setMessage(node.get("error").get("message").textValue());
				respuesta.setSuccess(false);
			} else {
				FeatureJSON featureJson = new FeatureJSON();
				FeatureCollection collection = null;
				try (Reader stringReader = new StringReader(dataServicio)) {
					collection = featureJson.readFeatureCollection(stringReader);
				}
				CoordinateReferenceSystem crs = collection.getSchema().getCoordinateReferenceSystem();
				srid = CRS.lookupEpsgCode(crs, false);
				AttributeDescriptor[] atributos = collection.getSchema().getDescriptors().stream()
						.filter(t -> t instanceof AttributeDescriptor).filter(t -> !(t instanceof GeometryDescriptor))
						.map(t -> (AttributeDescriptor) t).collect(Collectors.toList())
						.toArray(new AttributeDescriptor[0]);

				CoordinateReferenceSystem crsBd = CRS.decode("EPSG:" + sridBd);
				SimpleFeatureType tipoFeatureBd = this.crearFeatureType(crsBd, atributos);
				DefaultFeatureCollection collectionBd = new DefaultFeatureCollection("internal", tipoFeatureBd);

				CoordinateReferenceSystem crsMapa = DefaultGeographicCRS.WGS84;
				SimpleFeatureType tipoFeatureMapa = this.crearFeatureType(crsMapa, atributos);
				DefaultFeatureCollection collectionMapa = new DefaultFeatureCollection("internal", tipoFeatureMapa);

				try (FeatureIterator<SimpleFeature> featuresIterator = collection.features()) {
					while (featuresIterator.hasNext()) {
						SimpleFeature f = featuresIterator.next();
						SimpleFeatureBuilder featureBuilderBd = new SimpleFeatureBuilder(tipoFeatureBd);
						SimpleFeatureBuilder featureBuilderMapa = new SimpleFeatureBuilder(tipoFeatureMapa);
						for (int i = 0; i < atributos.length; i++) {
							Object attribute = f.getAttribute(i);
							if (!(attribute instanceof Geometry)) {
								featureBuilderBd.add(attribute);
								featureBuilderMapa.add(attribute);
							}
						}
						Geometry geometriaBd = (Geometry) f.getDefaultGeometryProperty().getValue();
						geometriaBd.setSRID(srid);
						Geometry geometriaIntersectadaBd = this.repositorio.topologia(dataSource, geometriaOriginalBd,
								geometriaBd, SpatialRelationshipType.INTERSECT.toString());
						Geometry geometriaIntersectadaMapa = Projector.execute(geometriaIntersectadaBd, sridMapa);
						double area = geometriaIntersectadaBd.getArea();

						featureBuilderBd.set("sridOriginal", srid);
						featureBuilderBd.set("srid", geometriaIntersectadaBd.getSRID());
						featureBuilderBd.set("area", area);

						featureBuilderMapa.set("sridOriginal", srid);
						featureBuilderMapa.set("srid", geometriaIntersectadaMapa.getSRID());
						featureBuilderMapa.set("area", area);

						SimpleFeature featureBd = featureBuilderBd.buildFeature(null);
						featureBd.setDefaultGeometry(geometriaIntersectadaBd);

						SimpleFeature featureMapa = featureBuilderMapa.buildFeature(null);
						featureMapa.setDefaultGeometry(geometriaIntersectadaMapa);

						collectionBd.add(featureBd);
						collectionMapa.add(featureMapa);
					}
					featuresIterator.close();
				}

				if (collectionBd.size() > 0) {
					ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
					Map<String, Object> data = new HashMap<>();

					featureJson.writeFeatureCollection(collectionBd, outputStream);
					Object bd = om.readValue(outputStream.toByteArray(), Object.class);
					data.put("bd", bd);

					outputStream = new ByteArrayOutputStream();

					featureJson.writeFeatureCollection(collectionMapa, outputStream);
					Object mapa = om.readValue(outputStream.toByteArray(), Object.class);
					data.put("mapa", mapa);
					respuesta.setData(data);
				} else {
					respuesta.setMessage("No se ha encontrado los tipos de bosque en el área");
					respuesta.setSuccess(false);
				}

			}

		} catch (Exception ex) {
			log.error("ArcGISServiceImpl", ex);
			respuesta.setSuccess(false);
			respuesta.setMessage("Error al consultar servicio externo");
		}
		return respuesta;
	}

	private String consultarServicio(String url, String where, Geometry geometria, int sridSalida, ObjectMapper om)
			throws Exception {
		// geometria.setSRID(srid);
		try{
		EsriGeometry geometriaEsri = null;
		Integer sridBD = null;
		String tipoGeometria = null;
		if (geometria != null) {
			final Geometry geometriaOriginalBd = Projector.execute(geometria, sridSalida);
			sridBD = geometriaOriginalBd.getSRID();
			om.setSerializationInclusion(Include.NON_NULL);
			geometriaEsri = this.parsearCoordenadas(geometriaOriginalBd, om);
			tipoGeometria = geometriaEsri.getType();
		}
		if (where == null || where.equals(""))
			where = "1=1";
		String json = geometriaEsri == null ? null : om.writeValueAsString(geometriaEsri);
		var parametros = new HashMap<String, Object>();
		parametros.put("geometry", json);
		parametros.put("geometryType", tipoGeometria);
		parametros.put("inSR", sridBD);
		parametros.put("spatialRel", "esriSpatialRelIntersects");
		parametros.put("returnGeometry", true);
		parametros.put("outSR", sridSalida);
		parametros.put("outFields", "*");
		parametros.put("f", "geojson");
		// parametros.put("resultRecordCount", 10);
		parametros.put("where", where);

		StringBuilder formBodyBuilder = new StringBuilder();
		for (Map.Entry<String, Object> singleEntry : parametros.entrySet()) {
			var value = URLEncoder.encode(singleEntry.getValue() == null ? ""
					: singleEntry.getValue().toString(), StandardCharsets.UTF_8);
			if (formBodyBuilder.length() > 0) {
				formBodyBuilder.append("&");
			}
			formBodyBuilder.append(URLEncoder.encode(singleEntry.getKey(), StandardCharsets.UTF_8));
			formBodyBuilder.append("=");
			formBodyBuilder.append(value);
		}
		String dataConsulta = formBodyBuilder.toString();

		HttpClient client = HttpClient.newHttpClient();
		HttpRequest request = HttpRequest.newBuilder().header("Content-Type", "application/x-www-form-urlencoded")
				.uri(URI.create(url)).POST(HttpRequest.BodyPublishers.ofString(dataConsulta)).build();
		// HttpResponse<String> response = client.send(request,
		// HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
		// String dataServicio = response.body();
		// return dataServicio;

		HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
		Reader in = new BufferedReader(new InputStreamReader(response.body(), StandardCharsets.UTF_8));

		StringBuilder sb = new StringBuilder();
		for (int c; (c = in.read()) >= 0;)
			sb.append((char) c);

		String content = sb.toString();
		return content;
		} catch (Exception ex) {
			log.error("consultarServicio", ex);
			return null;
		}
	}

	@Override
	public ResultClassEntity<Object> encontrarTiposBosquePor(Geometry[] geometrias, Integer srid) throws Exception {
		ResultClassEntity<Object> respuesta = new ResultClassEntity<>();
		respuesta.setSuccess(true);
		int sridBd = GeometriaServiceImpl.SRIDBD;
		int sridMapa = GeometriaServiceImpl.SRIDMAPA;
		ObjectMapper om = new ObjectMapper();
		try {
			FeatureJSON featureJson = new FeatureJSON();
			DefaultFeatureCollection collectionBd = null;
			DefaultFeatureCollection collectionMapa = null;
			SimpleFeatureType tipoFeatureBd = null;
			SimpleFeatureType tipoFeatureMapa = null;
			AttributeDescriptor[] atributos = null;
			String[] jsons = new String[geometrias.length];
			int i = 0;
			for (Geometry geometria : geometrias) {
				geometria.setSRID(srid);
				geometria = Projector.execute(geometria, sridBd);
				geometrias[i] = geometria;
				String dataServicio = this.consultarServicio(urlContrato, null, geometria, sridBd, om);
				jsons[i] = dataServicio;
				i++;
			}
			i = 0;
			for (String dataServicio : jsons) {
				if (dataServicio.startsWith("{\"error\"")) {
					JsonNode node = om.readTree(dataServicio);
					respuesta.setMessage(node.get("error").get("message").textValue());
					respuesta.setSuccess(false);
					break;
				} else {
					Geometry geometria = geometrias[i];
					FeatureCollection coleccion = null;
					try (Reader stringReader = new StringReader(dataServicio)) {
						coleccion = featureJson.readFeatureCollection(stringReader);
					}
					CoordinateReferenceSystem crs = coleccion.getSchema().getCoordinateReferenceSystem();
					srid = CRS.lookupEpsgCode(crs, false);

					if (collectionBd == null) {
						atributos = coleccion.getSchema().getDescriptors().stream()
								.filter(t -> t instanceof AttributeDescriptor)
								.filter(t -> !(t instanceof GeometryDescriptor)).map(t -> (AttributeDescriptor) t)
								.filter(t -> !t.getLocalName().equalsIgnoreCase("OBJECTID")
										&& !t.getLocalName().equalsIgnoreCase("FID"))
								.collect(Collectors.toList()).toArray(new AttributeDescriptor[0]);
						CoordinateReferenceSystem crsBd = CRS.decode("EPSG:" + sridBd);
						tipoFeatureBd = this.crearFeatureType(crsBd, atributos);
						collectionBd = new DefaultFeatureCollection("internal", tipoFeatureBd);

						CoordinateReferenceSystem crsMapa = DefaultGeographicCRS.WGS84;
						tipoFeatureMapa = this.crearFeatureType(crsMapa, atributos);
						collectionMapa = new DefaultFeatureCollection("internal", tipoFeatureMapa);
					}
					try (FeatureIterator<SimpleFeature> featuresIterator = coleccion.features()) {
						int j = 0;
						while (featuresIterator.hasNext()) {
							SimpleFeature f = featuresIterator.next();
							SimpleFeatureBuilder featureBuilderBd = new SimpleFeatureBuilder(tipoFeatureBd);
							SimpleFeatureBuilder featureBuilderMapa = new SimpleFeatureBuilder(tipoFeatureMapa);
							for (AttributeDescriptor k : atributos) {
								Object attribute = f.getAttribute(k.getLocalName());
								if (!(attribute instanceof Geometry)) {
									featureBuilderBd.add(attribute);
									featureBuilderMapa.add(attribute);
								}
							}
							Geometry geometriaBd = (Geometry) f.getDefaultGeometryProperty().getValue();
							geometriaBd.setSRID(srid);
							Geometry geometriaIntersectadaBd = this.repositorio.topologia(dataSource, geometria,
									geometriaBd, SpatialRelationshipType.INTERSECT.toString());
							Geometry geometriaIntersectadaMapa = Projector.execute(geometriaIntersectadaBd, sridMapa);
							double area = geometriaIntersectadaBd.getArea();

							featureBuilderBd.set("sridOriginal", srid);
							featureBuilderBd.set("srid", geometriaIntersectadaBd.getSRID());
							featureBuilderBd.set("area", area);

							featureBuilderMapa.set("sridOriginal", srid);
							featureBuilderMapa.set("srid", geometriaIntersectadaMapa.getSRID());
							featureBuilderMapa.set("area", area);

							SimpleFeature featureBd = featureBuilderBd.buildFeature(null);
							featureBd.setDefaultGeometry(geometriaIntersectadaBd);

							SimpleFeature featureMapa = featureBuilderMapa.buildFeature(null);
							featureMapa.setDefaultGeometry(geometriaIntersectadaMapa);

							collectionBd.add(featureBd);
							collectionMapa.add(featureMapa);
							j++;
						}
						featuresIterator.close();
					}
				}
				i++;
			}
			if (respuesta.getSuccess() == false)
				return respuesta;
			if (collectionBd.size() > 0) {
				Map<String, Object> data = new HashMap<>();

				ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
				featureJson.writeFeatureCollection(collectionBd, outputStream);
				Object bd = om.readValue(outputStream.toByteArray(), Object.class);
				data.put("bd", bd);

				outputStream = new ByteArrayOutputStream();
				featureJson.writeFeatureCollection(collectionMapa, outputStream);
				Object mapa = om.readValue(outputStream.toByteArray(), Object.class);
				data.put("mapa", mapa);

				respuesta.setData(data);
			} else {
				respuesta.setMessage("No se ha encontrado los tipos de bosque en el área");
				respuesta.setSuccess(false);
			}

		} catch (

		Exception ex) {
			log.error("ArcGISServiceImpl", ex);
			respuesta.setSuccess(false);
			respuesta.setMessage("Error al consultar servicio externo");
		}
		return respuesta;
	}

	private EsriGeometry parsearCoordenadas(Geometry geometria, ObjectMapper om) throws IOException {
		StringWriter dataGeometria = new StringWriter();
		GeometryJSON g = new GeometryJSON();
		g.write(geometria, dataGeometria);

		JsonNode node = om.readTree(dataGeometria.toString());
		EsriGeometry geometriaEsri = new EsriGeometry();
		Geometries tipo = Geometries.get(geometria);
		if (tipo == Geometries.MULTIPOLYGON || tipo == Geometries.POLYGON) {
			double[][][] coordenadasEsri = null;
			if (tipo == Geometries.MULTIPOLYGON) {
				double[][][][] coordenadas = om.readValue(node.get("coordinates").toString(), double[][][][].class);
				coordenadasEsri = coordenadas[0];

				coordenadasEsri = Arrays.copyOf(coordenadasEsri, coordenadas.length);
				int i = 0;
				for (double[][][] c : coordenadas) {
					if (i > 0)
						coordenadasEsri[i] = coordenadas[i][0];
					i++;
				}
			} else {
				coordenadasEsri = om.readValue(node.get("coordinates").toString(), double[][][].class);
			}
			geometriaEsri.setRings(coordenadasEsri);
			geometriaEsri.setType("esriGeometryPolygon");

		} else if (tipo == Geometries.MULTILINESTRING || tipo == Geometries.LINESTRING) {
			double[][][] coordenadasEsri = null;
			if (tipo == Geometries.MULTILINESTRING) {
				coordenadasEsri = coordenadasEsri = om.readValue(node.get("coordinates").toString(),
						double[][][].class);
			} else {
				double[][] coordenadas = om.readValue(node.get("coordinates").toString(), double[][].class);
				coordenadasEsri = new double[][][] { coordenadas };
			}
		} else if (tipo == Geometries.MULTIPOINT || tipo == Geometries.POINT) {
			double[][] coordenadasEsri = null;
			if (tipo == Geometries.MULTIPOINT) {
				coordenadasEsri = om.readValue(node.get("coordinates").toString(), double[][].class);
			} else {
				// coordenadasEsri = om.readValue(node.get("coordinates").toString(),
				// double[].class);
			}
		}
		geometriaEsri.getSpatialReference().setLatestWkid(geometria.getSRID());
		geometriaEsri.getSpatialReference().setWkid(geometria.getSRID());
		return geometriaEsri;
	}

	@Override
	public ResultClassEntity<Object> econtrarContratoPor(String codigo, String tipo) throws Exception {
		ResultClassEntity<Object> respuesta = new ResultClassEntity<>();
		respuesta.setSuccess(true);
		int sridBd = GeometriaServiceImpl.SRIDBD;
		int sridMapa = GeometriaServiceImpl.SRIDMAPA;
		ObjectMapper om = new ObjectMapper();
		try {
			var idCapa = "6";
			if (tipo.equals("concesiones")) {
				idCapa = "6";
			} else if (tipo.equals("permisos")) {
				idCapa = "8";
			}
			var url = this.urlContrato + idCapa + "/query/";
			FeatureJSON json = new FeatureJSON();
			EspacialResponse dto = new EspacialResponse();

			AttributeDescriptor[] atributos = null;
			FeatureCollection coleccion = null;
			String dataServicio = this.consultarServicio(url, "CONTRA='" + codigo + "'", null, sridBd, om);
			if (dataServicio.startsWith("{\"error\"")) {
				JsonNode node = om.readTree(dataServicio);
				respuesta.setMessage(node.get("error").get("message").textValue());
				respuesta.setSuccess(false);
				return respuesta;
			} else {
				try (Reader stringReader = new StringReader(dataServicio)) {
					coleccion = json.readFeatureCollection(stringReader);
				}
				CoordinateReferenceSystem crs = coleccion.getSchema().getCoordinateReferenceSystem();
				int srid = CRS.lookupEpsgCode(crs, false);
				atributos = coleccion.getSchema().getDescriptors().stream()
						.filter(t -> t instanceof AttributeDescriptor)
						.filter(t -> !(t instanceof GeometryDescriptor)).map(t -> (AttributeDescriptor) t)
						.filter(t -> !t.getLocalName().equalsIgnoreCase("OBJECTID")
								&& !t.getLocalName().equalsIgnoreCase("FID"))
						.collect(Collectors.toList()).toArray(new AttributeDescriptor[0]);

				CoordinateReferenceSystem crsMapa = DefaultGeographicCRS.WGS84;
				SimpleFeatureType tipoFeatureMapa = this.crearFeatureType(crsMapa, atributos);
				DefaultFeatureCollection collectionMapa = new DefaultFeatureCollection("internal", tipoFeatureMapa);
				Double areaTotal = 0D;
				try (FeatureIterator<SimpleFeature> featuresIterator = coleccion.features()) {
					int j = 0;
					while (featuresIterator.hasNext()) {
						SimpleFeature f = featuresIterator.next();
						Geometry geometria = (Geometry) f.getDefaultGeometryProperty().getValue();
						if (geometria.isEmpty() == true)
							continue;
						geometria.setSRID(srid);
						SimpleFeatureBuilder featureBuilderMapa = new SimpleFeatureBuilder(tipoFeatureMapa);
						for (AttributeDescriptor k : atributos) {
							Object attribute = f.getAttribute(k.getLocalName());

							if (!(attribute instanceof Geometry)) {
								featureBuilderMapa.add(attribute);
							}
						}
						featureBuilderMapa.set("sridOriginal", srid);
						featureBuilderMapa.set("srid", sridMapa);

						Geometry geometriaMapa = Projector.execute(geometria, sridMapa);
						SimpleFeature feature = featureBuilderMapa.buildFeature(null);
						String zonaUTM = feature.getProperty("ZONUTM").getValue().toString();
						Integer sridOriginal = this.encontrarSridFromZona(zonaUTM);
						Geometry geometriaOriginal = Projector.execute(geometria, sridOriginal);

						areaTotal += geometriaOriginal.getArea();
						feature.setDefaultGeometry(geometriaMapa);
						collectionMapa.add(feature);

						EspacialResponse.Detalle dtoDetalle = new EspacialResponse.Detalle();
						dtoDetalle.setSrid(sridBd);
						dtoDetalle.setSridOriginal(sridOriginal);
						dtoDetalle.setArea(geometriaOriginal.getArea());
						dtoDetalle.setGeometry(geometria);
						for (Property p : feature.getProperties()) {
							if (p.getValue() instanceof Geometry)
								continue;
							dtoDetalle.getProperties().put(p.getName().getLocalPart(), p.getValue());
						}
						dto.getFeatures().add(dtoDetalle);

						j++;
					}
					featuresIterator.close();
				}
				dto.getCabecera().setSrid(srid);
				dto.getCabecera().setSridOriginal(srid);
				dto.getCabecera().setAreaTotal(areaTotal);
				dto.getCabecera().setColorCapa(this.getRandomColor());
				if (collectionMapa.size() > 0) {
					ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
					json.writeFeatureCollection(collectionMapa, outputStream);
					Object geojson = om.readValue(outputStream.toString(StandardCharsets.UTF_8).getBytes(), Object.class);
					dto.setGeojson(geojson);
					respuesta.setData(dto);
				} else {
					respuesta.setMessage("No se ha encontrado los tipos de bosque en el área");
					respuesta.setSuccess(false);
				}
			}
		} catch (Exception ex) {
			log.error("ArcGISServiceImpl", ex);
			respuesta.setSuccess(false);
			respuesta.setMessage("Error al consultar servicio externo");
		}
		return respuesta;
	}
	
	private Integer encontrarSridFromZona(String zona) {
		if (zona.equals("17"))
			return 32717;
		else if (zona.equals("18"))
			return 32718;
		else if (zona.equals("19"))
			return 32719;
		else
			return 32718;
	}
}

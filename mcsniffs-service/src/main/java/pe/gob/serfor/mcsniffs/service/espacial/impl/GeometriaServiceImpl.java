package pe.gob.serfor.mcsniffs.service.espacial.impl;

import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FilenameFilter;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Serializable;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.gdal.gdal.gdalJNI;
import org.geotools.data.DataStore;
import org.geotools.data.DataStoreFinder;
import org.geotools.data.DataUtilities;
import org.geotools.data.DefaultTransaction;
import org.geotools.data.FeatureStore;
import org.geotools.data.FileDataStore;
import org.geotools.data.FileDataStoreFinder;
import org.geotools.data.Query;
import org.geotools.data.Transaction;
import org.geotools.data.collection.ListFeatureCollection;
import org.geotools.data.ogr.OGRDataStore;
import org.geotools.data.ogr.OGRDataStoreFactory;
import org.geotools.data.ogr.jni.JniOGRDataStoreFactory;
import org.geotools.data.shapefile.ShapefileDataStore;
import org.geotools.data.shapefile.ShapefileDataStoreFactory;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.data.simple.SimpleFeatureIterator;
import org.geotools.data.simple.SimpleFeatureSource;
import org.geotools.data.simple.SimpleFeatureStore;
import org.geotools.feature.AttributeTypeBuilder;
import org.geotools.feature.FeatureCollection;
import org.geotools.feature.FeatureIterator;
import org.geotools.feature.NameImpl;
import org.geotools.feature.simple.SimpleFeatureBuilder;
import org.geotools.feature.simple.SimpleFeatureTypeBuilder;
import org.geotools.feature.simple.SimpleFeatureTypeImpl;
import org.geotools.feature.type.GeometryDescriptorImpl;
import org.geotools.feature.type.GeometryTypeImpl;
import org.geotools.geojson.feature.FeatureJSON;
import org.geotools.geojson.geom.GeometryJSON;
import org.geotools.referencing.CRS;
import org.geotools.util.URLs;
import org.locationtech.jts.geom.Geometry;
import org.opengis.feature.Feature;
import org.opengis.feature.Property;
import org.opengis.feature.simple.SimpleFeature;
import org.opengis.feature.simple.SimpleFeatureType;
import org.opengis.feature.type.AttributeDescriptor;
import org.opengis.feature.type.AttributeType;
import org.opengis.feature.type.GeometryDescriptor;
import org.opengis.feature.type.PropertyDescriptor;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;

import pe.gob.serfor.mcsniffs.dto.espacial.EspacialResponse;
import pe.gob.serfor.mcsniffs.dto.espacial.FeatureRequest;
import pe.gob.serfor.mcsniffs.dto.espacial.FeatureResponse;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.util.spatial.Projector;
import pe.gob.serfor.mcsniffs.repository.espacial.GeometriaRepository;
import pe.gob.serfor.mcsniffs.service.espacial.GeometriaService;
import pe.gob.serfor.mcsniffs.service.impl.BaseService;
import pe.gob.serfor.mcsniffs.service.types.GeometryType;
import pe.gob.serfor.mcsniffs.service.types.SpatialRelationshipType;
import pe.gob.serfor.mcsniffs.service.types.TipoFormato;
import pe.gob.serfor.mcsniffs.service.types.ValidGeometryType;
import pe.gob.serfor.mcsniffs.service.types.ValidSpatialReferenceType;
import pe.gob.serfor.mcsniffs.service.util.SpatialReference;
import pe.gob.serfor.mcsniffs.service.util.GeometriaUtil;

@Service
public class GeometriaServiceImpl extends BaseService implements GeometriaService {
	private static final Logger log = LogManager.getLogger(GeometriaServiceImpl.class);
	@Autowired
	private GeometriaRepository repositorio;

	/**
	 * @autor: Joguer Tacas Misaico [2023-03-28]
	 * @modificado:
	 * @descripción: {Parsear un archivo espacial}
	 * @param: MultipartFile
	 * @param: TipoFormato
	 * @param: Integer
	 */
	@Override
	public ResultClassEntity<Object> procesarArchivo2(MultipartFile archivo, TipoFormato tipoFormato,
			Integer sridSalida) throws Exception {
		ShapefileDataStore dataStore = null;
		File file = null;
		int sridMapa = GeometriaServiceImpl.SRIDMAPA;
		int sridBd = GeometriaServiceImpl.SRIDBD;
		ResultClassEntity<Object> response = new ResultClassEntity<>();
		try {
			file = this.unCompress(archivo, null);
			if (!this._existeExtensiones(Paths.get(file.getPath()), new String[] { ".shp", ".dbf", ".shx", ".prj" })) {
				response.setMessage(
						"El archivo shapefile comprimido .ZIP debe contener como mínimo los archivos .shp, .shx, .dbf, .prj");
				response.setSuccess(false);
				return response;
			}
			File[] files = file.listFiles((dir1, name) -> name.endsWith(".shp"));
			file = files[0];
			dataStore = new ShapefileDataStore(file.toURI().toURL());// FileDataStoreFinder.getDataStore(file);
			dataStore.setCharset(StandardCharsets.UTF_8);
			SimpleFeatureSource source = dataStore.getFeatureSource();
			EspacialResponse dto = this.crearRespuesta(source, sridBd, sridMapa, sridSalida);
			response.setData(dto);
			response.setSuccess(true);
			return response;
		} catch (Exception ex) {
			log.error("GeometriaServiceImpl", ex);
			response.setSuccess(false);
			response.setMessage("Error al leer el archivo");
			return response;
		} finally {
			System.gc();
			if (dataStore != null) {
				dataStore.dispose();
				if (file.exists())
					file.delete();
			}
		}
	}

	private EspacialResponse crearRespuesta(SimpleFeatureSource source, Integer sridBd, Integer sridMapa,
			Integer sridSalida) throws Exception {
		SimpleFeatureCollection collection = source.getFeatures();
		SimpleFeatureType tipoFeature = source.getSchema();
		CoordinateReferenceSystem crs = tipoFeature.getCoordinateReferenceSystem();
		int srid = CRS.lookupEpsgCode(crs, false);
		tipoFeature = this._obtenerTipoFeature(tipoFeature, srid, sridMapa);
		FeatureJSON json = new FeatureJSON();
		EspacialResponse dto = new EspacialResponse();
		dto.getCabecera().setColorCapa(this.getRandomColor());
		try (FeatureIterator<SimpleFeature> featuresIterator = collection.features()) {
			Double areaTotal = 0D;
			List<SimpleFeature> features = new ArrayList<>();
			dto.getCabecera().setSrid(sridSalida);
			dto.getCabecera().setSridOriginal(srid);
			while (featuresIterator.hasNext()) {
				SimpleFeature f = featuresIterator.next();
				Geometry geometry = (Geometry) f.getDefaultGeometryProperty().getValue();
				if (geometry.isEmpty() == true)
					continue;
				geometry.setSRID(srid);
				double area = geometry.getArea();
				areaTotal += area;
				SimpleFeatureBuilder featureBuilder = new SimpleFeatureBuilder(tipoFeature);
				for (int i = 0; i < f.getAttributes().size(); i++) {
					Object attribute = f.getAttribute(i);
					featureBuilder.add(attribute);
				}
				featureBuilder.set("sridOriginal", srid);
				featureBuilder.set("srid", sridBd);
				featureBuilder.set("area", area);
				SimpleFeature feature = featureBuilder.buildFeature(null);
				Geometry geometriaMapa = Projector.execute(geometry, sridMapa);
				feature.setDefaultGeometry(geometriaMapa);
				features.add(feature);
				geometry = Projector.execute(geometry, sridSalida);
				EspacialResponse.Detalle dtoDetalle = new EspacialResponse.Detalle();
				dtoDetalle.setSrid(sridSalida);
				dtoDetalle.setSridOriginal(srid);
				dtoDetalle.setArea(area);
				dtoDetalle.setGeometry(geometry);
				for (Property p : feature.getProperties()) {
					if (p.getValue() instanceof Geometry)
						continue;
					dtoDetalle.getProperties().put(p.getName().getLocalPart(), p.getValue());
				}
				dto.getFeatures().add(dtoDetalle);
			}
			dto.getCabecera().setAreaTotal(areaTotal);
			featuresIterator.close();
			collection = DataUtilities.collection(features);
		}
		ObjectMapper om = new ObjectMapper();
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		json.writeFeatureCollection(collection, outputStream);
		Object geojson = om.readValue(outputStream.toByteArray(), Object.class);
		dto.setGeojson(geojson);
		return dto;
	}

	/**
	 * @autor: Joguer Tacas Misaico [2023-08-01]
	 * @modificado:
	 * @descripción: {Parsear un archivo espacial}
	 * @param: MultipartFile
	 * @param: TipoFormato
	 * @param: Integer
	 */
	@Override
	public ResultClassEntity<Object> procesarArchivo(MultipartFile archivo, TipoFormato tipoFormato, Integer sridSalida)
			throws Exception {
		ShapefileDataStore dataStore = null;
		File file = null;
		ResultClassEntity<Object> response = new ResultClassEntity<>();
		int sridMapa = GeometriaServiceImpl.SRIDMAPA;
		try {
			file = this.unCompress(archivo, null);
			if (!this._existeExtensiones(Paths.get(file.getPath()), new String[] { ".shp", ".dbf", ".shx", ".prj" })) {
				response.setMessage(
						"El archivo shapefile comprimido .ZIP debe contener como mínimo los archivos .shp, .shx, .dbf, .prj");
				response.setSuccess(false);
				return response;
			}
			File[] files = file.listFiles((dir1, name) -> name.endsWith(".shp"));
			File fileShp = files[0];
			dataStore = new ShapefileDataStore(fileShp.toURI().toURL());// FileDataStoreFinder.getDataStore(fileShp);
			dataStore.setCharset(StandardCharsets.UTF_8);
			SimpleFeatureSource source = dataStore.getFeatureSource();

			SimpleFeatureType tipoFeatureBd = source.getSchema();
			CoordinateReferenceSystem crs = tipoFeatureBd.getCoordinateReferenceSystem();
			int srid = CRS.lookupEpsgCode(crs, false);
			tipoFeatureBd = this._obtenerTipoFeature(tipoFeatureBd, srid, sridSalida);
			SimpleFeatureType tipoFeatureMapa = this._obtenerTipoFeature(tipoFeatureBd, srid, sridMapa);
			SimpleFeatureCollection collectionBd = source.getFeatures();
			SimpleFeatureCollection collectionMapa = source.getFeatures();
			try (FeatureIterator<SimpleFeature> featuresIterator = collectionBd.features()) {

				List<SimpleFeature> featuresBd = new ArrayList<>();
				List<SimpleFeature> featuresMapa = new ArrayList<>();
				while (featuresIterator.hasNext()) {
					SimpleFeature f = featuresIterator.next();
					Geometry geometry = (Geometry) f.getDefaultGeometryProperty().getValue();
					if (geometry.isEmpty() == true)
						continue;
					geometry.setSRID(srid);
					double area = geometry.getArea();
					double longitud = geometry.getLength();
					SimpleFeatureBuilder featureBuilderBd = new SimpleFeatureBuilder(tipoFeatureBd);
					SimpleFeatureBuilder featureBuilderMapa = new SimpleFeatureBuilder(tipoFeatureMapa);
					for (int i = 0; i < f.getAttributes().size(); i++) {
						Object attribute = f.getAttribute(i);
						featureBuilderBd.add(attribute);
						featureBuilderMapa.add(attribute);
					}

					featureBuilderBd.set("sridOriginal", srid);
					featureBuilderBd.set("srid", (sridSalida == 0 || sridSalida == srid) ? srid : sridSalida);
					featureBuilderBd.set("area", area);
					featureBuilderBd.set("longitud",longitud);

					featureBuilderMapa.set("sridOriginal", srid);
					featureBuilderMapa.set("srid", sridMapa);
					featureBuilderMapa.set("area", area);
					featureBuilderMapa.set("longitud", longitud);

					if (sridSalida > 0) {
						geometry = Projector.execute(geometry, sridSalida);
					}
					SimpleFeature featureBd = featureBuilderBd.buildFeature(null);
					featureBd.setDefaultGeometry(geometry);
					featuresBd.add(featureBd);

					SimpleFeature featureMapa = featureBuilderMapa.buildFeature(null);
					geometry = Projector.execute(geometry, sridMapa);
					featureMapa.setDefaultGeometry(geometry);
					featuresMapa.add(featureMapa);

				}
				featuresIterator.close();
				collectionBd = DataUtilities.collection(featuresBd);
				collectionMapa = DataUtilities.collection(featuresMapa);
			}

			FeatureJSON featureJson = new FeatureJSON();
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

			if (collectionMapa.size() > 0) {
				Map<String, Object> data = new HashMap<>();

				ObjectMapper om = new ObjectMapper();
				featureJson.writeFeatureCollection(collectionBd, outputStream);
				Object bd = om.readValue(outputStream.toString(), Object.class);
				data.put("bd", bd);

				outputStream = new ByteArrayOutputStream();
				featureJson.writeFeatureCollection(collectionMapa, outputStream);
				Object mapa = om.readValue(outputStream.toString(), Object.class);
				data.put("mapa", mapa);

				response.setData(data);
			} else {
				featureJson.writeFeatureCollection(collectionBd, outputStream);
				response.setData(outputStream.toByteArray());
			}
			if (collectionMapa.size() == 0) {
				response.setSuccess(false);
				response.setMessage("El shapefile esta vacio");
			} else
				response.setSuccess(true);
			return response;
		} catch (Exception ex) {
			log.error("GeometriaServiceImpl", ex);
			response.setSuccess(false);
			response.setMessage("Error al leer el archivo");
			return response;
		} finally {
			System.gc();
			if (dataStore != null) {
				dataStore.dispose();
				if (file.exists())
					file.delete();
			}
		}
	}

	@Override
	public ResultClassEntity<Object> procesarArchivoEspacial(MultipartFile archivo, TipoFormato tipoFormato,
			ValidSpatialReferenceType tipoSistemaReferencial, ValidGeometryType tipoValido, Integer sridSalida,
			Boolean validarContenido) throws Exception {
		ShapefileDataStore dataStore = null;
		File file = null;
		int sridMapa = GeometriaServiceImpl.SRIDMAPA;
		ResultClassEntity<Object> response = new ResultClassEntity<>();
		try {
			file = this.unCompress(archivo, null);
			if (validarContenido == true) {
				if (!this._existeExtensiones(Paths.get(file.getPath()),
						new String[] { ".shp", ".dbf", ".shx", ".prj" })) {
					response.setMessage(
							"El archivo shapefile comprimido .ZIP debe contener como mínimo los archivos .shp, .shx, .dbf, .prj");
					response.setSuccess(false);
					return response;
				}
			}
			File[] files = file.listFiles((dir1, name) -> name.endsWith(".shp"));
			file = files[0];
			dataStore = new ShapefileDataStore(file.toURI().toURL());// FileDataStoreFinder.getDataStore(file);
			dataStore.setCharset(StandardCharsets.UTF_8);
			SimpleFeatureSource source = dataStore.getFeatureSource();

			SimpleFeatureType tipoFeature = source.getSchema();

			CoordinateReferenceSystem crs = tipoFeature.getCoordinateReferenceSystem();
			String tipoGeometria = tipoFeature.getGeometryDescriptor().getType().getName().toString().toUpperCase();
			int srid = CRS.lookupEpsgCode(crs, false);

			String mensaje = this.tipoReferenciaEspacialValido(tipoSistemaReferencial, srid);
			if (!mensaje.equals("")) {
				response.setMessage(mensaje);
				response.setSuccess(false);
				return response;
			}
			mensaje = this.tipoValido(tipoValido, tipoGeometria);
			if (!mensaje.equals("")) {
				response.setMessage(mensaje);
				response.setSuccess(false);
				return response;
			}

			tipoFeature = this._obtenerTipoFeature(tipoFeature, srid, sridSalida);
			SimpleFeatureType tipoFeatureMapa = this._obtenerTipoFeature(tipoFeature, srid, sridMapa);
			SimpleFeatureCollection collectionBd = source.getFeatures();
			SimpleFeatureCollection collectionMapa = source.getFeatures();
			try (FeatureIterator<SimpleFeature> featuresIterator = collectionBd.features()) {

				List<SimpleFeature> featuresBd = new ArrayList<>();
				List<SimpleFeature> featuresMapa = new ArrayList<>();
				while (featuresIterator.hasNext()) {
					SimpleFeature f = featuresIterator.next();
					SimpleFeatureBuilder featureBuilderBd = new SimpleFeatureBuilder(tipoFeature);
					SimpleFeatureBuilder featureBuilderMapa = new SimpleFeatureBuilder(tipoFeatureMapa);
					for (int i = 0; i < f.getAttributes().size(); i++) {
						Object attribute = f.getAttribute(i);
						featureBuilderBd.add(attribute);
						featureBuilderMapa.add(attribute);
					}
					Geometry geometry = (Geometry) f.getDefaultGeometryProperty().getValue();
					geometry.setSRID(srid);
					double area = geometry.getArea();
					featureBuilderBd.set("sridOriginal", srid);
					featureBuilderBd.set("srid", (sridSalida == 0 || sridSalida == srid) ? srid : sridSalida);
					featureBuilderBd.set("area", area);

					featureBuilderMapa.set("sridOriginal", srid);
					featureBuilderMapa.set("srid", sridMapa);
					featureBuilderMapa.set("area", area);

					if (sridSalida > 0) {
						geometry = Projector.execute(geometry, sridSalida);
					}
					SimpleFeature featureBd = featureBuilderBd.buildFeature(null);
					featureBd.setDefaultGeometry(geometry);
					featuresBd.add(featureBd);

					SimpleFeature featureMapa = featureBuilderMapa.buildFeature(null);
					geometry = Projector.execute(geometry, sridMapa);
					featureMapa.setDefaultGeometry(geometry);
					featuresMapa.add(featureMapa);

				}
				featuresIterator.close();
				collectionBd = DataUtilities.collection(featuresBd);
				collectionMapa = DataUtilities.collection(featuresMapa);
			}

			FeatureJSON featureJson = new FeatureJSON();
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

			if (collectionMapa.size() > 0) {
				Map<String, Object> data = new HashMap<>();

				ObjectMapper om = new ObjectMapper();
				featureJson.writeFeatureCollection(collectionBd, outputStream);
				Object bd = om.readValue(outputStream.toString(), Object.class);
				data.put("bd", bd);

				outputStream = new ByteArrayOutputStream();
				featureJson.writeFeatureCollection(collectionMapa, outputStream);
				Object mapa = om.readValue(outputStream.toString(), Object.class);
				data.put("mapa", mapa);

				response.setData(data);
			} else {
				featureJson.writeFeatureCollection(collectionBd, outputStream);
				response.setData(outputStream.toByteArray());
			}
			response.setSuccess(true);
			return response;
		} catch (Exception ex) {
			log.error("GeometriaServiceImpl", ex);
			response.setSuccess(false);
			response.setMessage("Error al leer el archivo");
			return response;
		} finally {
			System.gc();
			if (dataStore != null)
				dataStore.dispose();
			Path pathToBeDeleted = Paths.get(file.getPath());
			Files.walk(pathToBeDeleted).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
		}
	}

	public ResultClassEntity<Object> proyectarGeojson(FeatureCollection data, Integer sridSalida) throws Exception {
		ResultClassEntity<Object> response = new ResultClassEntity<>();
		FeatureJSON featureJson = new FeatureJSON();
		try {
			CoordinateReferenceSystem crs = data.getSchema().getCoordinateReferenceSystem();
			int srid = CRS.lookupEpsgCode(crs, false);
			SimpleFeatureType tipoFeature = this._obtenerTipoFeature((SimpleFeatureType) data.getSchema(), srid,
					sridSalida);
			try (FeatureIterator<SimpleFeature> featuresIterator = data.features()) {
				List<SimpleFeature> features = new ArrayList<>();
				while (featuresIterator.hasNext()) {
					SimpleFeature f = featuresIterator.next();
					SimpleFeature feature = SimpleFeatureBuilder.retype(f, tipoFeature);
					Geometry geometry = (Geometry) f.getDefaultGeometryProperty().getValue();
					geometry.setSRID(srid);
					geometry = Projector.execute(geometry, sridSalida);
					double area = geometry.getArea();
					feature.setDefaultGeometry(geometry);
					feature.getProperty("sridOriginal").setValue(srid);
					feature.getProperty("srid").setValue((sridSalida == 0 || sridSalida == srid) ? srid : sridSalida);
					feature.getProperty("area").setValue(area);
					features.add(feature);
				}
				featuresIterator.close();
				data = DataUtilities.collection(features);
			}
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			featureJson.writeFeatureCollection(data, outputStream);
			response.setData(outputStream.toByteArray());
			response.setSuccess(true);

		} catch (Exception ex) {
			log.error("GeometriaServiceImpl", ex);
			response.setSuccess(false);
			response.setMessage("Error al proyectar");

		}
		return response;

	}

	@Override
	public ResultClassEntity<byte[]> geoJson2Shapefile(FeatureCollection data) throws Exception {
		ResultClassEntity<byte[]> response = new ResultClassEntity<>();
		String nombreDirectorio = System.getProperty("java.io.tmpdir") + System.getProperty("file.separator")
				+ UUID.randomUUID().toString();
		File directorio = new File(nombreDirectorio);
		try {
			// Path path = Paths.get(nombreDirectorio);
			// Files.createDirectories(path);
			directorio.mkdir();
			File shpFile = File.createTempFile("shapefile", ".shp", directorio);// path.toFile()
			shpFile.deleteOnExit();

			Map<String, Serializable> params = new HashMap<String, Serializable>();
			params.put("url", shpFile.toURI().toURL());
			params.put("create spatial index", Boolean.TRUE);

			SimpleFeatureType typeIn = (SimpleFeatureType) data.getSchema();
			SimpleFeatureTypeBuilder builder = new SimpleFeatureTypeBuilder();
			builder.init(typeIn);
			builder.setAttributes((AttributeDescriptor[]) null);
			builder.setDefaultGeometry("the_geom");
			for (PropertyDescriptor pd : typeIn.getDescriptors()) {
				if (!(pd instanceof AttributeDescriptor)) {
					continue;
				}
				AttributeDescriptor ad = (AttributeDescriptor) pd;
				if (ad instanceof GeometryDescriptor) {
					GeometryDescriptor old = (GeometryDescriptor) ad;
					AttributeTypeBuilder b = new AttributeTypeBuilder();
					b.init(old);
					b.setName("the_geom");
					if(data.getSchema().getCoordinateReferenceSystem()==null)
					{
					String sridJson="";
						try (FeatureIterator featureIterator = data.features()) {
							while (featureIterator.hasNext()) {
								Feature feature = featureIterator.next();
								sridJson = feature.getProperty("sridOriginal").getValue().toString();
							}
						}
						b.setCRS(CRS.decode("EPSG:" + sridJson));
					}
					else{
						b.setCRS(data.getSchema().getCoordinateReferenceSystem());
					}
					ad = b.buildDescriptor("the_geom");
				}
				builder.add(ad);
			}
			SimpleFeatureType typeOut = builder.buildFeatureType();
			DataStore ds = DataStoreFinder.getDataStore(params);
			ds.createSchema(typeOut);
			String[] typeNames = ds.getTypeNames();
			String typeName = typeNames[0];
			SimpleFeatureSource featureSource = ds.getFeatureSource(typeName);
			if (featureSource instanceof SimpleFeatureStore) {
				List<SimpleFeature> features = new ArrayList<>();
				// retype the features
				try (FeatureIterator<SimpleFeature> iterator = data.features()) {
					while (iterator.hasNext()) {
						SimpleFeature f = iterator.next();
						SimpleFeature feature = DataUtilities.reType(typeOut, f, true);
						feature.setAttribute(typeOut.getGeometryDescriptor().getName(),
								f.getAttribute(typeIn.getGeometryDescriptor().getName()));
						features.add(feature);
					}
				}

				data = new ListFeatureCollection(typeOut, features);
				Transaction transaction = new DefaultTransaction("create");
				SimpleFeatureStore fds = (SimpleFeatureStore) featureSource;
				fds.setTransaction(transaction);
				try {
					fds.addFeatures(data);
					transaction.commit();
					// ds.dispose();
				} catch (Exception ex) {
					ex.printStackTrace();
					transaction.rollback();
				} finally {
					transaction.close();
				}
				File archivoZip = this.compress(nombreDirectorio, "shapefile");
				try (InputStream input = new FileInputStream(archivoZip)) {
					int byteReads;
					try (ByteArrayOutputStream output = new ByteArrayOutputStream(1024)) {
						while ((byteReads = input.read()) != -1) {
							output.write(byteReads);
						}
						response.setData(output.toByteArray());
					}
				}
			}
			response.setSuccess(true);
		} catch (Exception ex) {
			log.error("GeometriaServiceImpl", ex);
			response.setSuccess(false);
			response.setMessage("Error al generar el shapefile");

		} finally {
			if (directorio != null && directorio.exists()) {
				File[] archivos = directorio.listFiles();
				if (archivos != null) {
					for (File archivo : archivos) {
						archivo.delete();
					}
				}
				directorio.delete();
			}
		}
		return response;
		// OutputStream os = new FileOutputStream(temp);
	}

	@Override
	public ResultClassEntity<Double> calcularArea(Geometry geometria, int srid) throws Exception {
		ResultClassEntity<Double> response = new ResultClassEntity<>();
		try {
			Double area = GeometriaUtil.calcularArea(geometria);
			response.setSuccess(true);
			response.setData(area);
		} catch (Exception ex) {
			log.error("GeometriaServiceImpl", ex);
			response.setSuccess(false);
			response.setMessage("Error al leer el archivo");

		}
		return response;
	}

	@Override
	public ResultClassEntity<Double[]> calcularArea(Geometry[] geometrias, int srid) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ResultClassEntity<Geometry> proyectarGeometria(Geometry geometria, int srid, int sridSalida)
			throws Exception {
		ResultClassEntity<Geometry> response = new ResultClassEntity<>();
		try {
			geometria.setSRID(srid);
			geometria = GeometriaUtil.proyectar(geometria, sridSalida);
			response.setData(geometria);
			response.setSuccess(true);
		} catch (Exception ex) {
			log.error("GeometriaServiceImpl", ex);
			response.setSuccess(false);
			response.setMessage("Error al leer el archivo");
		}
		return response;
	}

	@Override
	public ResultClassEntity<Geometry[]> proyectarGeometrias(Geometry[] geometrias, int srid, int sridSalida)
			throws Exception {
		ResultClassEntity<Geometry[]> response = new ResultClassEntity<>();
		try {
			int i = 0;
			for (Geometry geometria : geometrias) {
				geometria.setSRID(srid);
				geometria = GeometriaUtil.proyectar(geometria, sridSalida);
				geometrias[i] = geometria;
				i++;
			}
			response.setData(geometrias);
			response.setSuccess(true);
		} catch (Exception ex) {
			log.error("GeometriaServiceImpl", ex);
			response.setSuccess(false);
			response.setMessage("Error al leer el archivo");
		}
		return response;
	}

	@Override
	public ResultClassEntity<Boolean> validacionTopologica(Geometry geometria1, Geometry geometria2, int srid,
			SpatialRelationshipType tipo) throws Exception {
		ResultClassEntity<Boolean> response = new ResultClassEntity<>();
		try {
			geometria1.setSRID(srid);
			geometria2.setSRID(srid);
			Boolean intersecta = false;
			switch (tipo) {
				case INTERSECT:
					intersecta = geometria1.intersects(geometria2);
					break;
				default:
					intersecta = false;
			}
			if (intersecta == false) {
				response.setMessage("El área no se intersecta");
				response.setSuccess(false);
			} else {
				response.setMessage("El área se intersecta");
				response.setSuccess(true);
			}
			response.setData(intersecta);

		} catch (Exception ex) {
			log.error("GeometriaServiceImpl", ex);
			response.setSuccess(false);
			response.setMessage("Error al leer el archivo");
		}
		return response;
	}

	@Override
	public ResultClassEntity<Boolean[]> validacionTopologica(Geometry geometria, Geometry[] geometrias, int srid,
			SpatialRelationshipType tipo) throws Exception {
		ResultClassEntity<Boolean[]> response = new ResultClassEntity<>();
		List<Boolean> items = new ArrayList<>();
		try {
			geometria.setSRID(srid);
			Boolean intersecta = false;
			for (Geometry g : geometrias) {
				g.setSRID(srid);
				switch (tipo) {
					case INTERSECT:
						intersecta = g.intersects(geometria);
						break;
					default:
						intersecta = false;
				}
				items.add(intersecta);
			}
			if (items.stream().filter(t -> t == true).collect(Collectors.toList()).isEmpty()) {
				response.setMessage("El área no se intersecta");
				response.setSuccess(false);
			} else {
				response.setMessage("El área se intersecta");
				response.setSuccess(true);
			}
			response.setData(items.toArray(Boolean[]::new));

		} catch (Exception ex) {
			log.error("GeometriaServiceImpl", ex);
			response.setSuccess(false);
			response.setMessage("Error al leer el archivo");
		}
		return response;
	}

	@Override
	public ResultClassEntity<Boolean[]> validacionTopologicas(Geometry[] geometrias1, Geometry[] geometrias2, int srid,
			SpatialRelationshipType tipo) throws Exception {
		ResultClassEntity<Boolean[]> response = new ResultClassEntity<>();
		List<Boolean> items = new ArrayList<>();
		try {

			Boolean intersecta = false;

			List<Geometry> geometrias = Arrays.asList(geometrias1).stream().map(t -> {
				t.setSRID(srid);
				return t;
			}).collect(Collectors.toList());
			for (Geometry g2 : geometrias2) {
				g2.setSRID(srid);
				switch (tipo) {
					case INTERSECT:
						intersecta = geometrias.stream().map(t -> t.intersects(g2)).filter(t -> t == true)
								.collect(Collectors.toList()).size() > 0;
						break;
					default:
						intersecta = false;
				}
				items.add(intersecta);
			}
			if (items.stream().filter(t -> t == true).collect(Collectors.toList()).size() > 0) {
				response.setMessage("Las geometrías se intersectan");
				response.setSuccess(true);
			} else {
				response.setMessage("Las geometrías no se intersectan");
				response.setSuccess(false);
			}
			response.setData(items.toArray(Boolean[]::new));

		} catch (Exception ex) {
			log.error("GeometriaServiceImpl - validacionTopologicas", ex);
			response.setSuccess(false);
			response.setMessage("Error al ejecutar la validacion topológica");
		}
		return response;
	}

	@Override
	public ResultClassEntity<Geometry> obtenerInterseccion(Geometry geometria1, Geometry geometria2, int srid,
			SpatialRelationshipType tipo) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ResultClassEntity<Geometry[]> obtenerIntersecciones(Geometry geometria, Geometry[] geometrias, int srid,
			SpatialRelationshipType tipo) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public ResultClassEntity<Geometry[]> obtenerIntersecciones(Geometry[] geometrias1, Geometry[] geometrias2,
			int srid,
			SpatialRelationshipType tipo) throws Exception {
		ResultClassEntity<Geometry[]> response = new ResultClassEntity<>();
		try {
			List<Geometry> items = new ArrayList<>();
			for (Geometry geometry1 : geometrias1) {
				geometry1.setSRID(srid);
				geometry1 = geometry1.buffer(0D);
				for (Geometry geometry2 : geometrias2) {
					geometry2.setSRID(srid);
					geometry2 = geometry2.buffer(0D);
					Geometry intersection = geometry1.intersection(geometry2);
					items.add(intersection);
				}
			}
			response.setData(items.toArray(new Geometry[0]));
		} catch (Exception ex) {
			log.error("GeometriaServiceImpl - obtenerIntersecciones", ex);
			response.setSuccess(false);
			response.setMessage("Error al ejecutar las intersecciones topológica");
		}
		return response;

	}

	@Override
	public ResultClassEntity<FeatureResponse[]> topologia(FeatureRequest[] features1, FeatureRequest[] features2,
			int srid,
			SpatialRelationshipType tipo) throws Exception {
		ResultClassEntity<FeatureResponse[]> response = new ResultClassEntity<>();
		try {
			List<FeatureResponse> items = new ArrayList<>();
			for (FeatureRequest feature1 : features1) {
				
				feature1.setGeometry(feature1.getGeometry().buffer(0D));
				feature1.getGeometry().setSRID(srid);
				for (FeatureRequest feature2 : features2) {					
					feature2.setGeometry(feature2.getGeometry().buffer(0D));
					feature2.getGeometry().setSRID(srid);
					Geometry intersection = feature1.getGeometry().intersection(feature2.getGeometry());
					if (!intersection.isEmpty()) {
						FeatureResponse feature = new FeatureResponse();
						feature.setGeometry(intersection);
						feature.setProperties(feature2.getProperties());
						feature.getProperties().replace("area", intersection.getArea());
						items.add(feature);
					}
				}
			}
			response.setSuccess(true);
			response.setData(items.toArray(new FeatureResponse[0]));
		} catch (Exception ex) {
			log.error("GeometriaServiceImpl - obtenerIntersecciones", ex);
			response.setSuccess(false);
			response.setMessage("Error al ejecutar las intersecciones topológica");
		}
		return response;

	}

	/**
	 * @autor: Joguer Tacas Misaico [2023-08-01]
	 * @modificado:
	 * @descripción: {Parsear un archivo espacial}
	 * @param: MultipartFile
	 * @param: TipoFormato
	 * @param: Integer
	 */
	@Override
	public ResultClassEntity<Object> procesarGdb(MultipartFile archivo, TipoFormato tipoFormato, String[] capas,
			Integer sridSalida) throws Exception {
		File gdb = null;
		int sridMapa = GeometriaServiceImpl.SRIDMAPA;
		int sridBd = GeometriaServiceImpl.SRIDBD;
		ResultClassEntity<Object> respuesta = new ResultClassEntity<>();
		respuesta.setSuccess(true);
		try {
			Boolean jniDisponible = gdalJNI.isAvailable();
			if (jniDisponible == false) {
				respuesta.setSuccess(jniDisponible);
				respuesta.setMessage("La librería gdal no está configurada adecuadamente");
				return respuesta;
			}
			String directoryName = System.getProperty("java.io.tmpdir") + File.separator + UUID.randomUUID().toString()
					+ ".gdb";
			gdb = this.unCompress(archivo, directoryName);
			Map<String, String> parametros = new HashMap<String, String>();
			parametros.put("DriverName", "OpenFileGDB");
			parametros.put("DatasourceName", gdb.getAbsolutePath());
			OGRDataStoreFactory factoria = new JniOGRDataStoreFactory();
			OGRDataStore dataStore = (OGRDataStore) factoria.createNewDataStore(parametros);
			if (capas == null || capas.length > 0) {
				capas = dataStore.getNames().stream().map(t -> t.getLocalPart()).collect(Collectors.toList())
						.toArray(new String[0]);
			}
			Map<String, Object> dtos = new HashMap<>();
			for (String capa : capas) {
				SimpleFeatureSource source = dataStore.getFeatureSource(capa);
				EspacialResponse dto = this.crearRespuesta(source, sridBd, sridMapa, sridSalida);
				dtos.put(capa, dto);
			}
			dataStore.dispose();
			if (dtos.size() == 1)
				respuesta.setData(dtos.get(capas[0]));
			else
				respuesta.setData(dtos);
			respuesta.setSuccess(true);

		} catch (Exception ex) {
			log.error("GeometriaServiceImpl - procesarGdb", ex);
			respuesta.setSuccess(false);
			respuesta.setMessage("Error al ejecutar el procesamiento del gdb");
		} finally {
			if (gdb != null && gdb.exists()) {
				File[] archivos = gdb.listFiles();
				if (archivos != null) {
					for (File a : archivos) {
						a.delete();
					}
				}
				gdb.delete();
			}
		}
		return respuesta;
	}


	@Override
	public ResultClassEntity<Object> procesarArchivoMultiple(MultipartFile archivo, TipoFormato tipoFormato,
			Integer sridSalida) throws Exception {
		ShapefileDataStore dataStore = null;
		File file = null;
		int sridMapa = GeometriaServiceImpl.SRIDMAPA;
		int sridBd = GeometriaServiceImpl.SRIDBD;
		ResultClassEntity<Object> response = new ResultClassEntity<>();
		try {
			file = this.unCompress(archivo, null);
			if (!this._existeExtensionesMultiple(Paths.get(file.getPath()), new String[] { ".shp", ".dbf", ".shx", ".prj" })) {
				response.setMessage(
						"El archivo shapefile comprimido .ZIP debe contener como mínimo los archivos .shp, .shx, .dbf, .prj");
				response.setSuccess(false);
				return response;
			}
			File[] files = file.listFiles((dir1, name) -> name.endsWith(".shp"));
			List<EspacialResponse> dtos = new ArrayList<>();
			for(File item : files){
				dataStore = new ShapefileDataStore(item.toURI().toURL());// FileDataStoreFinder.getDataStore(file);
				dataStore.setCharset(StandardCharsets.UTF_8);
				SimpleFeatureSource source = dataStore.getFeatureSource();
				EspacialResponse dto = this.crearRespuesta(source, sridBd, sridMapa, sridSalida);
				dtos.add(dto);
			}
			response.setData(dtos);
			response.setSuccess(true);
			return response;
		} catch (Exception ex) {
			log.error("GeometriaServiceImpl", ex);
			response.setSuccess(false);
			response.setMessage("Error al leer el archivo");
			return response;
		} finally {
			System.gc();
			if (dataStore != null) {
				dataStore.dispose();
				if (file.exists())
					file.delete();
			}
		}
	}

	private String tipoReferenciaEspacialValido(ValidSpatialReferenceType tipoValido, int srid) {
		String mensaje = "";
		if (tipoValido == ValidSpatialReferenceType.PROJECTEDSYSTEM) {
			String valor = SpatialReference.ProjectedSystem.getItems().get(srid);
			if (valor == null)
				mensaje = "Los sistemas referenciales válido son: " + SpatialReference.ProjectedSystem.getValues();
		} else if (tipoValido == ValidSpatialReferenceType.GEOGRAPHICSYSTEM) {
			String valor = SpatialReference.GeographicSystem.getItems().get(srid);
			if (valor == null)
				mensaje = "Los sistemas referenciales válido son: " + SpatialReference.GeographicSystem.getValues();
		} else if (tipoValido == ValidSpatialReferenceType.PROJECTEDGEOGRAPHICSYSTEM) {
			String valor = SpatialReference.ProjectedGeographicSystem.getItems().get(srid);
			if (valor == null)
				mensaje = "Los sistemas referenciales válido son: "
						+ SpatialReference.ProjectedGeographicSystem.getValues();

		} else {
			mensaje = ("");
		}
		return mensaje;
	}

	private String tipoValido(ValidGeometryType tipoValido, String tipoGeometria) {
		String mensaje = "";
		if (tipoValido == ValidGeometryType.POINT
				&& !tipoGeometria.equals(GeometryType.POINT.toString().toUpperCase())) {
			mensaje = ("El archivo a cargar debe ser de tipo punto");
		} else if (tipoValido == ValidGeometryType.POLYGON
				&& !tipoGeometria.equals(GeometryType.POLYGON.toString().toUpperCase())) {
			mensaje = ("El archivo a cargar debe ser de tipo polígono");
		} else if (tipoValido == ValidGeometryType.LINESTRING
				&& !tipoGeometria.equals(GeometryType.LINESTRING.toString().toUpperCase())) {
			mensaje = ("El archivo a cargar debe ser de tipo polilínea");
		} else if (tipoValido == ValidGeometryType.MULTIPOINT
				&& !tipoGeometria.equals(GeometryType.MULTIPOINT.toString().toUpperCase())) {
			mensaje = ("El archivo a cargar debe ser de tipo multipunto");
		} else if (tipoValido == ValidGeometryType.MULTILINESTRING
				&& !tipoGeometria.equals(GeometryType.MULTILINESTRING.toString().toUpperCase())) {
			mensaje = ("El archivo a cargar debe ser de tipo multipolilínea");
		} else if (tipoValido == ValidGeometryType.MULTIPOLYGON
				&& !tipoGeometria.equals(GeometryType.MULTIPOLYGON.toString().toUpperCase())) {
			mensaje = ("El archivo a cargar debe ser de tipo multipolígono");
		} else if (tipoValido == ValidGeometryType.POINTANDMULTIPOINT
				&& (!tipoGeometria.equals(GeometryType.POINT.toString().toUpperCase())
						&& !tipoGeometria.equals(GeometryType.MULTIPOINT.toString().toUpperCase()))) {
			mensaje = ("El archivo a cargar debe ser de tipo punto o multipunto");
		} else if (tipoValido == ValidGeometryType.POLYGONANDMULTIPOLYGON
				&& (tipoGeometria.equals(GeometryType.POLYGON.toString().toUpperCase()) == false
						&& tipoGeometria.equals(GeometryType.MULTIPOLYGON.toString().toUpperCase()) == false)) {
			mensaje = ("El archivo a cargar debe ser de tipo polígono o multipolígono");
		} else if (tipoValido == ValidGeometryType.LINESTRINGANDMULTILINESTRING
				&& (!tipoGeometria.equals(GeometryType.LINESTRING.toString().toUpperCase())
						&& !tipoGeometria.equals(GeometryType.MULTILINESTRING.toString().toUpperCase()))) {
			mensaje = ("“El archivo a cargar debe ser de tipo polilínea o multipolilínea");
		} else {
			mensaje = ("");
		}
		return mensaje;
	}

	private Boolean _existeExtension(File directory, String extension) {
		return directory.listFiles(new FilenameFilter() {
			@Override
			public boolean accept(File directory, String name) {
				return name.endsWith(extension);
			}
		}).length > 0;
	}

	private Boolean _existeExtensiones(Path path, String[] extensiones) throws Exception {
		List<String> items;
		try (Stream<Path> walk = Files.walk(path, 1)) {
			items = walk.filter(p -> !Files.isDirectory(p))
					// convert path to string
					.map(p -> p.toString().toLowerCase()).filter(f -> {
						Boolean existe = false;
						for (String extension : extensiones) {
							if (f.endsWith(extension)) {
								existe = true;
								break;
							}
						}
						return existe;
					}).collect(Collectors.toList());
		}
		return items.size() == 4;
	}

	private Boolean _existeExtensionesMultiple(Path path, String[] extensiones) throws Exception {
		List<String> items;
		try (Stream<Path> walk = Files.walk(path, 1)) {
			items = walk.filter(p -> !Files.isDirectory(p))
					// convert path to string
					.map(p -> p.toString().toLowerCase()).filter(f -> {
						Boolean existe = false;
						for (String extension : extensiones) {
							if (f.endsWith(extension)) {
								existe = true;
								break;
							}
						}
						return existe;
					}).collect(Collectors.toList());
		}
		return items.size() > 0;
	}

}

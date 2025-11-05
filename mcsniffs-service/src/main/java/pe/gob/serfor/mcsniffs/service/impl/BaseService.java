package pe.gob.serfor.mcsniffs.service.impl;

import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import javax.sql.DataSource;

import org.geotools.feature.AttributeTypeBuilder;
import org.geotools.feature.DefaultFeatureCollection;
import org.geotools.feature.simple.SimpleFeatureBuilder;
import org.geotools.feature.simple.SimpleFeatureTypeBuilder;
import org.geotools.geojson.feature.FeatureJSON;
import org.geotools.referencing.CRS;
import org.geotools.referencing.crs.DefaultGeographicCRS;
import org.locationtech.jts.geom.Geometry;
import org.opengis.feature.simple.SimpleFeature;
import org.opengis.feature.simple.SimpleFeatureType;
import org.opengis.feature.type.AttributeDescriptor;
import org.opengis.feature.type.GeometryDescriptor;
import org.opengis.feature.type.PropertyDescriptor;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;

import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.util.spatial.Projector;

public abstract class BaseService {
	protected static int SRIDMAPA = 4326;
	protected static int SRIDBD = 32718;
	@Autowired
	@Qualifier("dataSourceBDMCSNIFFS")
	protected DataSource dataSource;

	@Autowired
	protected PlatformTransactionManager transactionManager = null;

	protected Map<String, Object> crearFeatureCollection(List<GeometriaEntity> geometrias, Set<String> propiedades,
			int sridBd, int sridMapa) throws Exception {
		CoordinateReferenceSystem crsBd = CRS.decode("EPSG:" + sridBd);
		SimpleFeatureType featureTypeBd = this.crearFeatureType(crsBd, propiedades);
		DefaultFeatureCollection collectionBd = new DefaultFeatureCollection("internal", featureTypeBd);

		CoordinateReferenceSystem crsMapa = DefaultGeographicCRS.WGS84;
		SimpleFeatureType featureTypeMapa = this.crearFeatureType(crsMapa, propiedades);
		DefaultFeatureCollection collectionMapa = new DefaultFeatureCollection("internal", featureTypeMapa);
		int srid = 0;
		for (GeometriaEntity t : geometrias) {
			Geometry geometria = t.getGeometria();
			srid = geometria.getSRID();
			SimpleFeatureBuilder featureBuilder = new SimpleFeatureBuilder(featureTypeBd);
			featureBuilder.add(geometria);
			if (t.getPropiedades() != null) {
				for (String key : t.getPropiedades().keySet()) {
					featureBuilder.set(key, t.getPropiedades().get(key));
				}
			} else {
				featureBuilder.set("srid", srid);
				featureBuilder.set("sridOriginal", srid);
				featureBuilder.set("area", 0);
			}
			featureBuilder.set("nombreCapa", t.getNombre());
			featureBuilder.set("colorCapa", t.getColor());
			SimpleFeature featureBd = featureBuilder.buildFeature(null);

			geometria = Projector.execute(geometria, sridMapa);
			SimpleFeatureBuilder featureBuilderMapa = new SimpleFeatureBuilder(featureTypeMapa);
			featureBuilderMapa.add(geometria);
			if (t.getPropiedades() != null) {
				for (String key : t.getPropiedades().keySet()) {
					featureBuilderMapa.set(key, t.getPropiedades().get(key));
				}
			} else {
				featureBuilderMapa.set("srid", geometria.getSRID());
				featureBuilderMapa.set("sridOriginal", srid);
				featureBuilderMapa.set("area", 0);
			}
			featureBuilderMapa.set("nombreCapa", t.getNombre());
			featureBuilderMapa.set("colorCapa", t.getColor());
			SimpleFeature featureMapa = featureBuilderMapa.buildFeature(null);

			collectionBd.add(featureBd);
			collectionMapa.add(featureMapa);
		}
		FeatureJSON featureJson = new FeatureJSON();
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		Map<String, Object> data = new HashMap<>();

		ObjectMapper om = new ObjectMapper();
		featureJson.writeFeatureCollection(collectionBd, outputStream);
		Object bd = om.readValue(outputStream.toString(), Object.class);
		data.put("bd", bd);

		outputStream = new ByteArrayOutputStream();
		featureJson.writeFeatureCollection(collectionMapa, outputStream);
		Object mapa = om.readValue(outputStream.toString(), Object.class);
		data.put("mapa", mapa);
		return data;
	}

	protected Object crearGeoJson(List<GeometriaEntity> geometrias, Set<String> propiedades, int srid)
			throws Exception {

		// CoordinateReferenceSystem crsMapa = DefaultGeographicCRS.WGS84;
		CoordinateReferenceSystem crs = CRS.decode("EPSG:" + srid);
		SimpleFeatureType tipoFeature = this.crearFeatureType(crs, propiedades);
		DefaultFeatureCollection coleccion = new DefaultFeatureCollection("internal", tipoFeature);
		for (GeometriaEntity t : geometrias) {
			Geometry geometria = t.getGeometria();
			geometria = Projector.execute(geometria, srid);
			SimpleFeatureBuilder featureBuilder = new SimpleFeatureBuilder(tipoFeature);
			featureBuilder.add(geometria);
			if (t.getPropiedades() != null) {
				for (String key : t.getPropiedades().keySet()) {
					try {
						featureBuilder.set(key, t.getPropiedades().get(key));
					} catch (Exception ex) {
					}
				}
			} else {
				featureBuilder.set("srid", srid);
				featureBuilder.set("sridOriginal", srid);
				featureBuilder.set("area", 0);
			}
			featureBuilder.set("nombreCapa", t.getNombre());
			featureBuilder.set("colorCapa", t.getColor());
			SimpleFeature feature = featureBuilder.buildFeature(null);
			coleccion.add(feature);
		}
		FeatureJSON featureJson = new FeatureJSON();
		ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
		ObjectMapper om = new ObjectMapper();
		featureJson.writeFeatureCollection(coleccion, outputStream);
		Object bd = om.readValue(outputStream.toString(), Object.class);
		return bd;
	}

	private SimpleFeatureType crearFeatureType(CoordinateReferenceSystem crs, Set<String> propiedades) {
		SimpleFeatureTypeBuilder builder = new SimpleFeatureTypeBuilder();
		builder.setName("the_geom");
		builder.setCRS(crs);
		builder.add("geometry", Geometry.class);
		builder.add("nombreCapa", String.class);
		builder.add("colorCapa", String.class);
		if (propiedades != null) {
			for (String key : propiedades) {
				builder.add(key, String.class);
			}
		} else {
			builder.add("sridOriginal", Integer.class);
			builder.add("srid", Integer.class);
			builder.add("area", Double.class);
		}
		return builder.buildFeatureType();
	}

	protected SimpleFeatureType crearFeatureType(CoordinateReferenceSystem crs, AttributeDescriptor[] attributes) {
		return this.crearFeatureType(crs, attributes, Geometry.class);
	}
	protected SimpleFeatureType crearFeatureType(CoordinateReferenceSystem crs, AttributeDescriptor[] attributes, Class geometryClass) {
		SimpleFeatureTypeBuilder builder = new SimpleFeatureTypeBuilder();
		builder.setName("the_geom");
		builder.setCRS(crs);
		for (AttributeDescriptor attribute : attributes) {
			builder.add(attribute.getLocalName(), attribute.getType().getBinding());
		}
		builder.add("the_geom", geometryClass);
		builder.add("nombreCapa", String.class);
		builder.add("colorCapa", String.class);

		builder.add("sridOriginal", Integer.class);
		builder.add("srid", Integer.class);
		builder.add("area", Double.class);
		return builder.buildFeatureType();
	}
	protected SimpleFeatureType crearFeatureType(CoordinateReferenceSystem crs) {
		SimpleFeatureTypeBuilder builder = new SimpleFeatureTypeBuilder();
		builder.setName("the_geom");
		builder.setCRS(crs);
		builder.add("the_geom", Geometry.class);
		builder.add("nombreCapa", String.class);
		builder.add("colorCapa", String.class);
		builder.add("sridOriginal", Integer.class);
		builder.add("srid", Integer.class);
		builder.add("area", Double.class);
		builder.add("longitud", Double.class);
		return builder.buildFeatureType();
	}

	protected SimpleFeatureType _obtenerTipoFeature(SimpleFeatureType tipoFeature, int srid, int sridSalida)
			throws Exception {
		if (sridSalida > 0 && sridSalida != srid) {
			CoordinateReferenceSystem crs = CRS.decode("EPSG:" + sridSalida);
			SimpleFeatureTypeBuilder builder = new SimpleFeatureTypeBuilder();
			builder.init(tipoFeature);
			builder.setAttributes((AttributeDescriptor[]) null);
			builder.setDefaultGeometry("the_geom");
			for (PropertyDescriptor pd : tipoFeature.getDescriptors()) {
				if (!(pd instanceof AttributeDescriptor)) {
					continue;
				}
				AttributeDescriptor ad = (AttributeDescriptor) pd;
				if (ad instanceof GeometryDescriptor) {
					GeometryDescriptor old = (GeometryDescriptor) ad;
					AttributeTypeBuilder b = new AttributeTypeBuilder();
					b.init(old);
					b.setName("the_geom");
					b.setCRS(crs);
					ad = b.buildDescriptor("the_geom");
				}
				builder.add(ad);
			}
			builder.add("sridOriginal", Integer.class);
			builder.add("srid", Integer.class);
			builder.add("area", Double.class);
			builder.add("longitud", Double.class);
			tipoFeature = builder.buildFeatureType();
		} else {
			SimpleFeatureTypeBuilder builder = new SimpleFeatureTypeBuilder();
			builder.init(tipoFeature);
			builder.add("sridOriginal", Integer.class);
			builder.add("srid", Integer.class);
			builder.add("area", Double.class);
			builder.add("longitud", Double.class);
			tipoFeature = builder.buildFeatureType();
		}
		return tipoFeature;
	}

	protected String getRandomColor() {
		Random random = new Random();
		int nextInt = random.nextInt(0xffffff + 1);
		return String.format("#%06x", nextInt);
	}

	protected File compress(String nameInput, String nameOutput) throws IOException {
		File f = new File(nameInput);
		File[] files = f.listFiles();
		String zipName = nameInput + "/" + nameOutput + ".zip";
		final FileOutputStream fos = new FileOutputStream(zipName);
		ZipOutputStream zipOut = new ZipOutputStream(fos);

		for (File srcFile : files) {
			FileInputStream fis = new FileInputStream(srcFile);
			ZipEntry zipEntry = new ZipEntry(srcFile.getName());
			zipOut.putNextEntry(zipEntry);

			byte[] bytes = new byte[1024];
			int length;
			while ((length = fis.read(bytes)) >= 0) {
				zipOut.write(bytes, 0, length);
			}
			fis.close();
		}

		zipOut.close();
		fos.close();
		return new File(zipName);
	}

	protected File unCompress(MultipartFile file, String directoryName) throws Exception {
		/*
		 * URL zip = DataUtilities.fileToURL(new File("../../data/coast.zip")); URL
		 * shape = new URL("jar:"+zip+"!/110m_coastline.shp"); Map<String, URL> params =
		 * new HashMap<>(); params.put("url", shape); DataStore ds =
		 * DataStoreFinder.getDataStore(params );
		 */
		try {
			File directoryOutput = null;
			Charset cp866 = Charset.forName("CP866");
			try (ZipInputStream zipInput = new ZipInputStream(file.getInputStream(), cp866)) {
				if (directoryName == null || directoryName.equals(""))
					directoryName = System.getProperty("java.io.tmpdir") + File.separator
							+ UUID.randomUUID().toString();
				directoryOutput = new File(directoryName);
				if (!directoryOutput.exists() || !directoryOutput.isDirectory()) {
					directoryOutput.mkdir();
				}

				ZipEntry entry;
				while ((entry = zipInput.getNextEntry()) != null) {
					if (entry.getName().endsWith("/")) {
						continue;
					}
					/*
					 * if (!entryFile.isDirectory()) { if (entryFile.getParentFile() != null &&
					 * !entryFile.getParentFile().exists()) { entryFile.getParentFile().mkdirs(); }
					 * if (!entryFile.exists()) { entryFile.createNewFile(); }
					 */
					int size;
					byte[] buffer = new byte[2048];
					var name = entry.getName().substring(entry.getName().lastIndexOf("/") + 1);
					try (FileOutputStream fos = new FileOutputStream(directoryName + File.separator + name);
							BufferedOutputStream bos = new BufferedOutputStream(fos, buffer.length)) {
						while ((size = zipInput.read(buffer, 0, buffer.length)) != -1) {
							bos.write(buffer, 0, size);
						}
						bos.flush();
					}
					// }
				}
				return directoryOutput;
			}
		} catch (Exception ex) {
			throw new Exception(ex.getMessage());
		} finally {
			// if (fileInput.exists())
			// fileInput.delete();
		}
	}
}

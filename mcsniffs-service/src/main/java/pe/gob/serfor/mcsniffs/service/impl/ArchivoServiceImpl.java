package pe.gob.serfor.mcsniffs.service.impl;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.hssf.usermodel.HSSFDataFormat;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.*;
import org.geotools.data.DataUtilities;
import org.geotools.data.FileDataStore;
import org.geotools.data.FileDataStoreFinder;
import org.geotools.data.shapefile.ShapefileDataStore;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.data.simple.SimpleFeatureSource;
import org.geotools.feature.AttributeTypeBuilder;
import org.geotools.feature.FeatureCollection;
import org.geotools.feature.FeatureIterator;
import org.geotools.feature.simple.SimpleFeatureBuilder;
import org.geotools.feature.simple.SimpleFeatureTypeBuilder;
import org.geotools.geojson.feature.FeatureJSON;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.Geometry;
import org.opengis.feature.Property;
import org.opengis.feature.simple.SimpleFeature;
import org.opengis.feature.simple.SimpleFeatureType;
import org.opengis.feature.type.AttributeDescriptor;
import org.opengis.feature.type.GeometryDescriptor;
import org.opengis.feature.type.PropertyDescriptor;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.NoSuchAuthorityCodeException;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.CoreCentral.EspecieForestalEntity;
import pe.gob.serfor.mcsniffs.entity.util.spatial.Projector;
import pe.gob.serfor.mcsniffs.repository.ArchivoRepository;
import pe.gob.serfor.mcsniffs.repository.GenericoRepository;
import pe.gob.serfor.mcsniffs.repository.util.FileServerConexion;
import pe.gob.serfor.mcsniffs.service.ArchivoService;
import pe.gob.serfor.mcsniffs.service.types.GeometryType;
import pe.gob.serfor.mcsniffs.service.types.TipoFormato;
import pe.gob.serfor.mcsniffs.service.types.ValidGeometryType;
import pe.gob.serfor.mcsniffs.service.types.ValidSpatialReferenceType;
import pe.gob.serfor.mcsniffs.service.util.SpatialReference;

import static pe.gob.serfor.mcsniffs.service.util.models.FileUtils.encodeFileToBase64Binary;

@Service
public class ArchivoServiceImpl implements ArchivoService {

	@Autowired
	ArchivoRepository arRepo;

	@Autowired
	private FileServerConexion fileCn;

	@Autowired
	private GenericoRepository genericoRepository;

	@Value("${smb.file.server.path}")
	private String fileServerPath;
	private static final Logger log = LogManager.getLogger(ArchivoServiceImpl.class);

	@Override
	public ResultEntity<ArchivoEntity> registroArchivo(ArchivoEntity request) {
		return arRepo.registroArchivo(request);
	}

	/**
	 * @autor: JaquelineDB [26-08-2021]
	 * @modificado:
	 * @descripción: {listar los archivos}
	 * @param:ArchivoEntity
	 */
	@Override
	public ResultEntity<ArchivoEntity> listarArchivo(ArchivoEntity request) {
		return arRepo.listarArchivo(request);
	}

	/**
	 * @autor: JaquelineDB [26-08-2021]
	 * @modificado:
	 * @descripción: {obtener un archivo}
	 * @param:IdArchivo
	 */
	@Override
	public ResultClassEntity<ArchivoEntity> obtenerArchivo(Integer IdArchivo) {
		/*
		 * ResultEntity res = new ResultEntity(); ArchivoEntity item = new
		 * ArchivoEntity(); byte[] file =
		 * fileCn.loadFileAsResource(request.getNombreGenerado());
		 * 
		 * if(file!=null){ item.setFile(file); res.setIsSuccess(true);
		 * res.setMessage("Información encontrada"); }else{ res.setIsSuccess(false);
		 * res.setMessage("Informacion no encontrada"); } res.setItem(item);
		 */

		return arRepo.obtenerArchivo(IdArchivo);
	}

	/**
	 * @autor: Harry Coa [26-08-2021]
	 * @modificado:
	 * @descripción: {obtener un archivo}
	 * @param: idArchivo
	 */
	@Override
	public ResultClassEntity<ArchivoEntity> ObtenerArchivoGeneral(Integer idArchivo) throws Exception {
		return arRepo.ObtenerArchivoGeneral(idArchivo);
	}

	/**
	 * @autor: Harry Coa [26-08-2021]
	 * @modificado:
	 * @descripción: {eliminar un archivo}
	 * @param: idArchivo, idUsuario
	 */
	@Override
	public ResultClassEntity<Integer> EliminarArchivoGeneral(Integer idArchivo, Integer idUsuario) throws Exception {
		return arRepo.EliminarArchivoGeneral(idArchivo, idUsuario);
	}

	/**
	 * @autor: Rogel Maquera [27-08-2021]
	 * @modificado:
	 * @descripción: {registrar un archivo}
	 * @param: ArchivoEntity
	 */
	@Override
	public ResultClassEntity<Integer> RegistrarArchivoGeneral(MultipartFile file, Integer IdUsuarioCreacion,
			String TipoDocumento) throws Exception {

		ResultClassEntity<Integer> res = new ResultClassEntity();

		String nombreGenerado = fileCn.uploadFile(file);

		if (!nombreGenerado.equals("")) {
			ArchivoEntity archivo = new ArchivoEntity();
			archivo.setIdUsuarioRegistro(IdUsuarioCreacion);
			archivo.setTipoDocumento(TipoDocumento);
			archivo.setEstado("A");
			archivo.setRuta(
					fileServerPath + (!nombreGenerado.equals("") ? nombreGenerado : file.getOriginalFilename()));
			archivo.setExtension(file.getOriginalFilename().substring(file.getOriginalFilename().indexOf("."),
					file.getOriginalFilename().length()));
			archivo.setNombre(file.getOriginalFilename());
			archivo.setNombreGenerado((!nombreGenerado.equals("") ? nombreGenerado : file.getOriginalFilename()));

			log.info("ArchivoServiceImpl - RegistrarArchivoGeneral" + archivo.toString());
			return arRepo.RegistrarArchivoGeneral(archivo);

		} else {
			log.error("ArchivoServiceImpl - RegistrarArchivoGeneral occurrio un error: Archivo no Cargado");
			res.setMessage("Archivo no Cargado");
			res.setSuccess(false);
			return res;
		}

	}

	@Override
	public ResultClassEntity<Integer> registrarArchivoGeneralCod(MultipartFile file, Integer IdUsuarioCreacion,
			String TipoDocumento, String codigo) throws Exception {

		ResultClassEntity<Integer> res = new ResultClassEntity();

		ParametroEntity e = new ParametroEntity();
		e.setCodigo(codigo);
		List<ParametroEntity> listaParametro = genericoRepository.ListarPorFiltroParametro(e);

		String path = "";
		if (listaParametro != null && !listaParametro.isEmpty()) {
			path = listaParametro.get(0).getValorPrimario();
		}

		String nombreGenerado = fileCn.uploadFile(file);

		if (!nombreGenerado.equals("")) {
			ArchivoEntity archivo = new ArchivoEntity();
			archivo.setIdUsuarioRegistro(IdUsuarioCreacion);
			archivo.setTipoDocumento(TipoDocumento);
			archivo.setEstado("A");
			archivo.setRuta(fileServerPath);
			archivo.setExtension(file.getOriginalFilename().substring(file.getOriginalFilename().indexOf("."),
					file.getOriginalFilename().length()));
			archivo.setNombre(file.getOriginalFilename());
			archivo.setNombreGenerado((!nombreGenerado.equals("") ? nombreGenerado : file.getOriginalFilename()));

			log.info("ArchivoServiceImpl - RegistrarArchivoGeneral" + archivo.toString());
			return arRepo.RegistrarArchivoGeneral(archivo);

		} else {
			log.error("ArchivoServiceImpl - RegistrarArchivoGeneral occurrio un error: Archivo no Cargado");
			res.setMessage("Archivo no Cargado");
			res.setSuccess(false);
			return res;
		}

	}

	@Override
	public ResultClassEntity DescargarArchivoGeneral(ArchivoEntity param) {
		return arRepo.DescargarArchivoGeneral(param);
	}

	@Override
	public ResultClassEntity DescargarArchivoGeneralCod(ArchivoEntity param) {
		return arRepo.DescargarArchivoGeneralCod(param);
	}

	@Override
	public ResultClassEntity downloadFile(String name) {
		return arRepo.downloadFile(name);
	}

	@Override
	public ResultClassEntity eliminarArchivoGeometria(ArchivoEntity param) throws Exception {
		return arRepo.eliminarArchivoGeometria(param);
	}

	/**
	 * @autor: Joguer Tacas Misaico [2023-03-28]
	 * @modificado:
	 * @descripción: {Parsear un archivo espacial}
	 * @param: MultipartFile
	 * @param: TipoFormato
	 * @param: Integer
	 */
	@Override
	public ResultClassEntity<byte[]> procesarArchivoEspacial(MultipartFile archivo, TipoFormato tipoFormato,
			ValidSpatialReferenceType tipoSistemaReferencial, ValidGeometryType tipoValido, Integer sridSalida,
			Boolean validarContenido) throws Exception {
		ShapefileDataStore dataStore = null;
		File file = null;
		ResultClassEntity<byte[]> response = new ResultClassEntity<>();
		try {
			file = this._descomprimir(archivo);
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

			SimpleFeatureCollection collection = source.getFeatures();
			SimpleFeatureType tipoFeature = source.getSchema();

			CoordinateReferenceSystem crs = tipoFeature.getCoordinateReferenceSystem();
			int srid = CRS.lookupEpsgCode(crs, false);

			String tipoGeometria = tipoFeature.getGeometryDescriptor().getType().getName().toString().toUpperCase();
			tipoFeature = this._obtenerTipoFeature(tipoFeature, srid, sridSalida);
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
			try (FeatureIterator<SimpleFeature> featuresIterator = collection.features()) {
				List<SimpleFeature> features = new ArrayList<>();
				while (featuresIterator.hasNext()) {
					SimpleFeature f = featuresIterator.next();
					SimpleFeatureBuilder featureBuilder = new SimpleFeatureBuilder(tipoFeature);
					for (int i = 0; i < f.getAttributes().size(); i++) {
						Object attribute = f.getAttribute(i);
						featureBuilder.add(attribute);
					}
					Geometry geometry = (Geometry) f.getDefaultGeometryProperty().getValue();
					geometry.setSRID(srid);
					featureBuilder.set("sridOriginal", srid);
					featureBuilder.set("srid", (sridSalida == 0 || sridSalida == srid) ? srid : sridSalida);
					featureBuilder.set("area", geometry.getArea());
					SimpleFeature feature = featureBuilder.buildFeature(null);					
					geometry = Projector.execute(geometry, sridSalida);
					feature.setDefaultGeometry(geometry);
					features.add(feature);
				}
				collection = DataUtilities.collection(features);
			}
			FeatureJSON featureJson = new FeatureJSON();
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			featureJson.writeFeatureCollection(collection, outputStream);
			response.setData(outputStream.toByteArray());
			response.setSuccess(true);
			return response;
		} catch (Exception ex) {
			log.error("ArchivoServiceImpl", ex);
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

	private SimpleFeatureType _obtenerTipoFeature(SimpleFeatureType tipoFeature, int srid, int sridSalida)
			throws Exception {
		if (sridSalida > 0 && sridSalida != srid) {
			CoordinateReferenceSystem crs = CRS.decode("EPSG:" + sridSalida);
			SimpleFeatureTypeBuilder builder = new SimpleFeatureTypeBuilder();
			builder.init(tipoFeature);
			builder.setAttributes((AttributeDescriptor[]) null);
			for (PropertyDescriptor pd : tipoFeature.getDescriptors()) {
				if (!(pd instanceof AttributeDescriptor)) {
					continue;
				}
				AttributeDescriptor ad = (AttributeDescriptor) pd;
				if (ad instanceof GeometryDescriptor) {
					GeometryDescriptor old = (GeometryDescriptor) ad;
					AttributeTypeBuilder b = new AttributeTypeBuilder();
					b.init(old);
					b.setCRS(crs);
					ad = b.buildDescriptor(old.getLocalName());
				}
				builder.add(ad);
			}
			builder.add("sridOriginal", Integer.class);
			builder.add("srid", Integer.class);
			builder.add("area", Double.class);
			tipoFeature = builder.buildFeatureType();
		} else {
			SimpleFeatureTypeBuilder builder = new SimpleFeatureTypeBuilder();
			builder.init(tipoFeature);
			builder.add("sridOriginal", Integer.class);
			builder.add("srid", Integer.class);
			builder.add("area", Double.class);
			tipoFeature = builder.buildFeatureType();
		}
		return tipoFeature;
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
				&& (tipoGeometria.equals(GeometryType.POLYGON.toString().toUpperCase())==false
						&& tipoGeometria.equals(GeometryType.MULTIPOLYGON.toString().toUpperCase())==false
					)
				) {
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

	private File _descomprimir(MultipartFile file) {
		try {
			File directoryOutput = null;
			try (ZipInputStream zipInput = new ZipInputStream(file.getInputStream())) {
				String directoryName = System.getProperty("java.io.tmpdir") + File.separator
						+ UUID.randomUUID().toString();
				directoryOutput = new File(directoryName);
				if (!directoryOutput.exists() || !directoryOutput.isDirectory()) {
					directoryOutput.mkdir();
				}
				ZipEntry entry;
				while ((entry = zipInput.getNextEntry()) != null) {
					int size;
					byte[] buffer = new byte[2048];

					try (FileOutputStream fos = new FileOutputStream(directoryName + File.separator + entry.getName());
							BufferedOutputStream bos = new BufferedOutputStream(fos, buffer.length)) {
						while ((size = zipInput.read(buffer, 0, buffer.length)) != -1) {
							bos.write(buffer, 0, size);
						}
						bos.flush();
					}
				}
				return directoryOutput;
			}
		} catch (Exception ex) {
			throw new NullPointerException(ex.getMessage());
		} finally {
			// if (fileInput.exists())
			// fileInput.delete();
		}
	}

	@Override
	public ResultArchivoEntity template(List<EspecieForestalEntity> data) throws IOException {

		log.info("size dataListEspecies {}",data.size());
		byte[] base64File = getTemplateInventario(data);
		log.info("base64File {}",base64File);
		ResultArchivoEntity resultArchivoEntity = new ResultArchivoEntity();
		resultArchivoEntity.setArchivo(base64File);
		resultArchivoEntity.setCodigo(null);
		resultArchivoEntity.setContenTypeArchivo("application/octet-stream");
		resultArchivoEntity.setMessage("Se descargo la plantilla correctamente.");
		resultArchivoEntity.setIsSuccess(true);
		log.info("Descarga de Archivo", "Se descargo la plantilla correctamente.");

		resultArchivoEntity.setInformacion("plantilla_censo_20230412_v1.xlsx");
		resultArchivoEntity.setNombeArchivo("plantilla_censo_20230412_v1.xlsx");

		return resultArchivoEntity;
	}

	private byte[] getTemplateInventario(List<EspecieForestalEntity> data) throws IOException {
		Path path = Files.createTempFile("templateInventario", ".pdf");
		FileOutputStream fileOutputStream = new FileOutputStream(path.toString());
		XSSFWorkbook workbook = new XSSFWorkbook();
		log.info("Inicio primera hoja");

		/***************************** PRIMERA HOJA **********************************************/

		XSSFSheet sheet = workbook.createSheet("Censo");
		Font headerFont = workbook.createFont();
		headerFont.setColor(IndexedColors.WHITE.index);
		Font headerFont2 = workbook.createFont();
		headerFont2.setColor(IndexedColors.BLACK.index);
		Font headerFont3 = workbook.createFont();
		headerFont3.setColor(IndexedColors.BLACK.index);
		headerFont3.setBold(true);
		CellStyle _TextCellStyle = workbook.createCellStyle();
		_TextCellStyle.setDataFormat(HSSFDataFormat.getBuiltinFormat("@"));
		_TextCellStyle.setFont(headerFont3);


		// Background color
		XSSFCellStyle style1=workbook.createCellStyle();
		style1.setFillBackgroundColor(IndexedColors.BLUE.getIndex());
		style1.setFillPattern(FillPatternType.DIAMONDS);
		style1.setFont(headerFont);
		style1.setAlignment(HorizontalAlignment.CENTER);
		XSSFCellStyle style2=workbook.createCellStyle();
		style2.setFillBackgroundColor(IndexedColors.YELLOW.getIndex());
		style2.setFillPattern(FillPatternType.BIG_SPOTS);
		style2.setAlignment(HorizontalAlignment.CENTER);
		style2.setFont(headerFont2);
		XSSFCellStyle style3=workbook.createCellStyle();
		style3.setFillBackgroundColor(IndexedColors.RED.getIndex());
		style3.setFillPattern(FillPatternType.DIAMONDS);
		style3.setAlignment(HorizontalAlignment.CENTER);
		style3.setFont(headerFont);
		XSSFCellStyle style4=workbook.createCellStyle();
		style4.setFillBackgroundColor(IndexedColors.LIGHT_GREEN.getIndex());
		style4.setFillPattern(FillPatternType.DIAMONDS);
		style4.setAlignment(HorizontalAlignment.CENTER);
		style4.setFont(headerFont2);

		int i=0;
		XSSFRow headerRow = sheet.createRow(0);
		String[] headers = new String[] {" N °"," Parcela de Corta","Subparcela/ Sector/ Unidad de trabajo/ Frente de corta"," N° Faja ",
				" Nº Arbol/ Individuo "," Código de Árbol de Usuario "," Codigo de árbol MC-SNIFFS "," Nombre Científico/ especie","Código Especie","     Nombre Común/ Español    ",
				"      Nombre nativo     ","     Familia      ","        DMC       ","        GC      ","     DAP (cm)     "," Altura Comercial (m)","  Factor de Forma  "," Volumen (m3) ",
				"ID Calidad de Fuste","Calidad de Fuste","ID Estado fitoanitario","Estado Fitosanitario","ID Condición/ Tipo de árbol","Condición/ Tipo de árbol","    Este / X    ","    Norte / Y    ","    Zona UTM    ","     Observación     "};

		//_TextCellStyle.setFillForegroundColor(IndexedColors.GREY_50_PERCENT.index);
		// and solid fill pattern produces solid grey cell fill
		//_TextCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		//_TextCellStyle.setFont(headerFont);

		for (int z = 0; z < headers.length; z++) {
			XSSFCell cell=headerRow.createCell(z);
			cell.setCellValue(headers[z]);
			if(z==0 || (z>=5 && z<=7) || z==9 || (z>=11 && z<=13) || z==19 || z==21 || z==23 || z==26 ){
				cell.setCellStyle(style1);
			}else if((z>=1 && z<=4) || z==10 || (z>=14 && z<=16) || z==24 || z==25 || z==27){
				cell.setCellStyle(style2);
			}else if(z==8 || z==18 || z==20 || z==22){
				cell.setCellStyle(style3);
			}else if(z==17){
				cell.setCellStyle(style4);
			}
			//headerRow.setRowStyle(_TextCellStyle);
			sheet.setDefaultColumnStyle(z,_TextCellStyle);
			sheet.autoSizeColumn(z);
		}

		log.info("Inicio segunda hoja");
		/***************************** SEGUNDA HOJA **********************************************/
		XSSFSheet sheet2 = workbook.createSheet("Especies");

		//List<OfisisOrganization> organizationList =  ofisisOrganizationRepository.findAll();
		String[] headers2 = new String[] {"Especie", "Nombre Cientifico","Id Especie","Nombre Comun",
				"Id Nombre Comun", "Familia", "Dmc", "Gc"};


		Row headerRow2 = sheet2.createRow(0);
		for (int z = 0; z < headers2.length; z++) {
			headerRow2.createCell(z).setCellValue(headers2[z]);
			sheet2.autoSizeColumn(z);
		}

		AtomicInteger rowCount2 = new AtomicInteger(1);
		for (EspecieForestalEntity dto : data) {

			Row row = sheet2.createRow(rowCount2.getAndIncrement());
			for (int j = 0; j < headers2.length; j++) {
				sheet2.setDefaultColumnStyle(j,_TextCellStyle);
				Cell cell = row.createCell(j);
				cell.setCellValue(evaluateTemplateEspecies(headers2[j], dto));
				 sheet2.autoSizeColumn(j);
			}
		}

		workbook.write(fileOutputStream);
		log.info("path.toString() {} ",path.toString());
		return encodeFileToBase64Binary(path.toString());
	}

	public void changeCellBackgroundColor(Cell cell) {
		CellStyle cellStyle = cell.getCellStyle();
		if(cellStyle == null) {
			cellStyle = cell.getSheet().getWorkbook().createCellStyle();
		}
		cellStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
		cellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		cell.setCellStyle(cellStyle);
	}

	private String evaluateTemplateEspecies(String header, EspecieForestalEntity dto){
		switch (header){
			case "Especie":
				return dto.getEspecie();
			case "Nombre Cientifico":
				return dto.getNombreCientifico();
			case "Id Especie":
				return String.valueOf(dto.getIdEspecie());
			case "Nombre Comun":
				return dto.getNombreComun();
			case "Id Nombre Comun":
				return String.valueOf(dto.getIdNombreComun());
			case "Familia":
				return dto.getFamilia();
			case "Dmc":
				return String.valueOf(dto.getDmc());
			default:
				return "";
		}
	}

}

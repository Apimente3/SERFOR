package pe.gob.serfor.mcsniffs.service.espacial;

import org.geotools.feature.FeatureCollection;
import org.locationtech.jts.geom.Geometry;
import org.springframework.web.multipart.MultipartFile;

import pe.gob.serfor.mcsniffs.dto.espacial.FeatureRequest;
import pe.gob.serfor.mcsniffs.dto.espacial.FeatureResponse;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.service.types.SpatialRelationshipType;
import pe.gob.serfor.mcsniffs.service.types.TipoFormato;
import pe.gob.serfor.mcsniffs.service.types.ValidGeometryType;
import pe.gob.serfor.mcsniffs.service.types.ValidSpatialReferenceType;

public interface GeometriaService {
	ResultClassEntity<Object> procesarArchivo2(MultipartFile archivo, TipoFormato tipoFormato, Integer sridSalida)
			throws Exception;
	ResultClassEntity<Object> procesarArchivoMultiple(MultipartFile archivo, TipoFormato tipoFormato, Integer sridSalida)
			throws Exception;
	ResultClassEntity<Object> procesarArchivo(MultipartFile archivo, TipoFormato tipoFormato, Integer sridSalida)
			throws Exception;

	ResultClassEntity<Object> procesarArchivoEspacial(MultipartFile archivo, TipoFormato tipoFormato,
			ValidSpatialReferenceType tipoSistemaReferencial, ValidGeometryType tipoValido, Integer sridSalida,
			Boolean validarContenido) throws Exception;

	ResultClassEntity<Object> proyectarGeojson(FeatureCollection data, Integer sridSalida) throws Exception;

	ResultClassEntity<byte[]> geoJson2Shapefile(FeatureCollection data) throws Exception;

	ResultClassEntity<Double> calcularArea(Geometry geometria, int srid) throws Exception;

	ResultClassEntity<Double[]> calcularArea(Geometry[] geometrias, int srid) throws Exception;

	ResultClassEntity<Geometry> proyectarGeometria(Geometry geometria, int srid, int sridSalida) throws Exception;

	ResultClassEntity<Geometry[]> proyectarGeometrias(Geometry[] geometrias, int srid, int sridSalida) throws Exception;

	ResultClassEntity<Boolean> validacionTopologica(Geometry geometria1, Geometry geometria2, int srid,
			SpatialRelationshipType tipo) throws Exception;

	ResultClassEntity<Boolean[]> validacionTopologica(Geometry geometria, Geometry[] geometrias, int srid,
			SpatialRelationshipType tipo) throws Exception;

	ResultClassEntity<Boolean[]> validacionTopologicas(Geometry[] geometrias1, Geometry[] geometrias2, int srid,
			SpatialRelationshipType tipo) throws Exception;

	ResultClassEntity<Geometry> obtenerInterseccion(Geometry geometria1, Geometry geometria2, int srid,
			SpatialRelationshipType tipo) throws Exception;

	ResultClassEntity<Geometry[]> obtenerIntersecciones(Geometry geometria, Geometry[] geometrias, int srid,
			SpatialRelationshipType tipo) throws Exception;

	ResultClassEntity<Geometry[]> obtenerIntersecciones(Geometry[] geometrias, Geometry[] geometrias2, int srid,
			SpatialRelationshipType tipo) throws Exception;

	ResultClassEntity<Object> procesarGdb(MultipartFile archivo, TipoFormato tipoFormato, String[] capas,
			Integer sridSalida)
			throws Exception;

	ResultClassEntity<FeatureResponse[]> topologia(FeatureRequest[] features1, FeatureRequest[] features2, int srid,
			SpatialRelationshipType tipo) throws Exception;

}

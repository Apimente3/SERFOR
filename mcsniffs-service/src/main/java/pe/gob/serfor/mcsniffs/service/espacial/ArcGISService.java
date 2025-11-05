package pe.gob.serfor.mcsniffs.service.espacial;

import org.locationtech.jts.geom.Geometry;

import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface ArcGISService {
	ResultClassEntity<Object> encontrarTiposBosquePor(Geometry geometria, Integer sridSalida) throws Exception;
	ResultClassEntity<Object> encontrarTiposBosquePor(Geometry[] geometrias, Integer sridSalida) throws Exception;
	ResultClassEntity<Object> encontrarTiposBosquePor2(Geometry[] geometrias, Integer sridSalida, Integer sridOriginal) throws Exception;

	ResultClassEntity<Object> econtrarContratoPor(String codigo, String tipo) throws Exception;
}

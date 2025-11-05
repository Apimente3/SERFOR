package pe.gob.serfor.mcsniffs.repository.titulohabilitante;

import java.util.List;

import javax.sql.DataSource;

import org.locationtech.jts.geom.Geometry;

import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Contrato.ContratoArchivoDto;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.RemitirTituloHabilitanteEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.TituloHabilitanteAreaEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.TituloHabilitanteEntity;

public interface TituloHabilitanteRepository {
	DMLEntity actualizarUbigeo(DataSource ds, TituloHabilitanteEntity item) throws Exception;

	DMLEntity inacGeometria(DataSource ds, TituloHabilitanteAreaEntity item) throws Exception;

	DMLEntity eliminarGeometrias(DataSource ds, TituloHabilitanteAreaEntity item, String tipoCapa) throws Exception;

	List<TituloHabilitanteAreaEntity> encontrarGeometrias(DataSource ds, Integer id) throws Exception;

	Boolean encontrarSuperposicion(DataSource ds, TituloHabilitanteAreaEntity item) throws Exception;

	List<TituloHabilitanteAreaEntity> listarGeometria(DataSource ds, String idsContrato) throws Exception;

	List<Geometry> encontrarGeometriasPorId(DataSource ds, Integer id) throws Exception;

	DMLEntity actualizarVertice(DataSource ds, GeometriaEntity item) throws Exception;

	GeometriaEntity encontrarVertice(DataSource ds, Integer id) throws Exception;

	List<GeometriaEntity> encontrarVerticesPor(DataSource ds, Integer idPlanManejo, String tipoGeometria)
			throws Exception;
	List<GeometriaEntity> encontrarVerticesPorPlanManejo(DataSource ds, Integer id, String tipoGeometria)
			throws Exception;
	List<RemitirTituloHabilitanteEntity> obtenerTHparaGeoforestal(DataSource ds, Integer idPlanManejo) throws Exception;
	DMLEntity actualizarPropiedad(DataSource ds, GeometriaEntity item) throws Exception;;
}

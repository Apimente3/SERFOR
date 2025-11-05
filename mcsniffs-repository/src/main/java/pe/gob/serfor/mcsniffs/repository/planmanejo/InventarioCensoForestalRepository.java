package pe.gob.serfor.mcsniffs.repository.planmanejo;

import java.util.List;

import javax.sql.DataSource;

import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioCensoForestalRptResponse;
import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionUmfEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.InventarioForestalEntity;

public interface InventarioCensoForestalRepository {
	DMLEntity inac(DataSource ds,InventarioForestalEntity item) throws Exception;
	DMLEntity insertarDetalleLote(DataSource ds, Integer id, List<InventarioForestalEntity.InventarioForestalDetalleEntity> items) throws Exception;
	DMLEntity insertarDetalleLote2(DataSource ds, Integer id, List<InventarioForestalEntity.InventarioForestalDetalleEntity> items) throws Exception;

	//SIN GEOMETRIA

	DMLEntity insertarDetalleLoteSinGeometria(DataSource ds, Integer id, List<InventarioForestalEntity.InventarioForestalDetalleEntity> items) throws Exception;

	DMLEntity insertarDetalleLote2DEMA(DataSource ds, Integer id, List<InventarioForestalEntity.InventarioForestalDetalleEntity> items, String codigotipo) throws Exception;
	List<InventarioForestalEntity> encontrarPor(DataSource ds,InventarioForestalEntity item) throws Exception;
	List<InventarioForestalEntity> encontrarDataPor(DataSource ds,InventarioForestalEntity item) throws Exception;

	DMLEntity insertarDetalleInventarioPorLote(DataSource ds, Integer id, List<InventarioForestalEntity.InventarioForestalDetalleEntity> items,Integer idPlanManejo) throws Exception;
	DMLEntity insertarDetalleInventarioPorLoteCNCC(DataSource ds, Integer id, List<InventarioForestalEntity.InventarioForestalDetalleEntity> items,Integer idPlanManejo) throws Exception;
	List<InventarioForestalEntity> listarAprovechamientoForestal(DataSource ds,Integer idPlanManejo) throws Exception;
	List<InventarioForestalEntity>  obtenerVolumenUnidad(DataSource ds,Integer idPlanManejo, String tipoRegistro) throws Exception;
	List<InventarioForestalEntity>  obtenerBloqueByUM(DataSource ds,Integer idPlanManejo, String nroUnidadMuestreo) throws Exception;
	DMLEntity insertarDetalleNoMaderablePorLote(DataSource ds, Integer id, List<InventarioForestalEntity.InventarioForestalDetalleEntity> items) throws Exception;


	DMLEntity actualizarObservacion(DataSource ds,InventarioForestalEntity.InventarioForestalDetalleEntity item) throws Exception;

	// REPORTES

//	List<InventarioCensoForestalRptResponse> listarcensoinventarioresultado(DataSource ds, Integer id_plan_manejo) throws Exception;
//
//	List<InventarioCensoForestalRptResponse> listarcensoinventarioresumen(DataSource ds, Integer id_plan_manejo) throws Exception;

	DMLEntity insertarDetalleInventarioPorLote2(DataSource ds, Integer id, List<InventarioForestalEntity.InventarioForestalDetalleEntity> items,Integer idPlanManejo) throws Exception;
}


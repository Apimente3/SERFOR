package pe.gob.serfor.mcsniffs.repository.aprovechamiento;

import java.util.List;

import javax.sql.DataSource;

import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.Aprovechamiento.ArbolProductoDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.Aprovechamiento.ArbolProductoEntity;

public interface ArbolProductoRepository {
    DMLEntity inac(DataSource ds, ArbolProductoEntity item) throws Exception;
    DMLEntity insertarDetalleLote(DataSource ds, Integer id, List<ArbolProductoDetalleEntity> items) throws Exception;
    List<ArbolProductoEntity> listarArbolAprovechar(DataSource ds,ArbolProductoEntity item) throws Exception;
    List<ArbolProductoEntity> listarArbolAprovecharResumen(DataSource ds,ArbolProductoEntity item) throws Exception;
    DMLEntity eliminar(DataSource ds, Integer idArchivo, Integer idUsuario)  throws Exception;
    DMLEntity insertarDetalleLoteSincronizado(DataSource ds, Integer id, List<ArbolProductoDetalleEntity> items) throws Exception;
    DMLEntity eliminarArbolDetalle(DataSource ds, Integer idPlanManejo, Integer idUsuario)  throws Exception;
}

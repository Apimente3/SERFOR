package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.entity.CensoForestalDetalleDesktopEntity;
import pe.gob.serfor.mcsniffs.entity.CensoForestalDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.DescuentoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.DatosTHDto;

import java.sql.SQLException;
import java.util.List;

public interface CensoForestalDetalleRepository {
    ResultClassEntity RegistrarCensoForestalDetalle(CensoForestalDetalleEntity censoForestalEntity) throws Exception;
    ResultClassEntity actualizarCensoForestalDetalle(CensoForestalDetalleEntity param,Integer idCensoForestalDetalle) throws Exception;
    ResultClassEntity eliminarCensoForestalDetalle(Integer idUsuarioElimina,Integer idCensoForestalDetalle, Integer idPlanManejo) throws Exception;
    ResultClassEntity eliminarCensoForestalDetalleByIdPlanManejo(Integer idUsuarioElimina,Integer idPlanManejo) throws Exception;
    ResultClassEntity listarRecursosMaderablesCensoForestalDetalle(CensoForestalDetalleEntity request) throws Exception;
    ResultClassEntity listarRecursosDiferentesCensoForestalDetalle(CensoForestalDetalleEntity request) throws Exception;
    ResultClassEntity listarCensoForestalDetalleAnexo(CensoForestalDetalleEntity request) throws Exception;
    ResultClassEntity listarSincronizacionCensoForestalDetalle(CensoForestalDetalleEntity request) throws Exception;
    ResultClassEntity actualizarCensoForestalDetalleDesktop(CensoForestalDetalleDesktopEntity param) throws Exception;
    ResultClassEntity registrarCensoForestalDet(List<CensoForestalDetalleEntity> list) throws Exception;
    ResultClassEntity RegistrarCensoForestalDetalleMobile(CensoForestalDetalleEntity censoForestalEntity) throws Exception;
    ResultClassEntity actualizarJustificacion(CensoForestalDetalleEntity request) throws Exception;

}

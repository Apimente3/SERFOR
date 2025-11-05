package pe.gob.serfor.mcsniffs.repository.aprovechamiento;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ReingresoEvalBandejaDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;

public interface ReingresoEvalRepository {
Pageable<List<ReingresoEvalBandejaDto>> listarBandeja(String razonSocial, Integer idTipoPlan,Integer nroSolicitud,
    String codigoEstado,  String ubigeos,String nroDocumento,Page p) throws Exception;

}

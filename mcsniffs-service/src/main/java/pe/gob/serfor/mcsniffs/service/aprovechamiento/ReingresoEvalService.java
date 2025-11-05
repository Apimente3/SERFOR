package pe.gob.serfor.mcsniffs.service.aprovechamiento;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ReingresoEvalBandejaDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;

public interface ReingresoEvalService {
    Pageable<List<ReingresoEvalBandejaDto>> listarBandeja(String razonSocial,Integer idTipoPlan, Integer nroSolicitud, String codigoEstado,
            String ubigeos,String  nroDocumento, String perfil, Page page) throws Exception;
}

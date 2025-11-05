package pe.gob.serfor.mcsniffs.service;
import java.util.List;

import pe.gob.serfor.mcsniffs.entity.CensoForestalEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.ContratoTHDto;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Contrato.CensoForestalListarDto;
import pe.gob.serfor.mcsniffs.entity.Dto.VolumenComercialPromedio.VolumenComercialPromedioDetalleDto;

public interface CensoForestalListarService {

    ResultClassEntity<List<CensoForestalListarDto>> CensoForestalListar(CensoForestalListarDto dto) throws Exception;
    ResultClassEntity<List<ContratoTHDto>> listaTHContratoPorFiltro(ContratoTHDto data) throws Exception;
    ResultClassEntity actualizarPeriodoAprovechamiento(VolumenComercialPromedioDetalleDto request) throws Exception;
    ResultClassEntity<List<CensoForestalEntity>> ListarCensoForestalInv(Integer idPlanManejo, String codigo, String subCodigoGeneral, String subCodigoGeneralDet, Integer DapCmIni, Integer DapCmFin) throws Exception;
    
}

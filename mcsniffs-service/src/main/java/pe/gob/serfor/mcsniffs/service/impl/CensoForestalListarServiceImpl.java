package pe.gob.serfor.mcsniffs.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pe.gob.serfor.mcsniffs.entity.CensoForestalEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Contrato.CensoForestalListarDto;
import pe.gob.serfor.mcsniffs.entity.Dto.VolumenComercialPromedio.VolumenComercialPromedioDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ContratoTHDto;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.CensoForestalListarRepository;
import pe.gob.serfor.mcsniffs.repository.CensoForestalRepository;
import pe.gob.serfor.mcsniffs.service.CensoForestalListarService;

@Service("censoForestalListarService")
public class CensoForestalListarServiceImpl implements CensoForestalListarService {
    @Autowired
    
    private CensoForestalListarRepository censoForestalListarRepository;
    private CensoForestalRepository censoForestalRepository;
   
    @Override
    public ResultClassEntity<List<CensoForestalListarDto>> CensoForestalListar(CensoForestalListarDto dto) throws Exception {        
        
        List<CensoForestalListarDto> lista = censoForestalListarRepository.censoForestalListar(dto);
        ResultClassEntity result = new ResultClassEntity();
        result.setData(lista);
        result.setSuccess(true);
        result.setMessage(lista.size()>0?"Información encontrada":"No se encontró información");

        return  result;
    }

    @Override
    public ResultClassEntity<List<ContratoTHDto>> listaTHContratoPorFiltro(ContratoTHDto data) throws Exception {
        ResultClassEntity<List<ContratoTHDto>> result = new ResultClassEntity<>();

        List<ContratoTHDto> lista = censoForestalListarRepository.listaTHContratoPorFiltro(data);

        result.setData(lista);
        result.setSuccess(true);
        result.setMessage("Lista de contratos");
        result.setTotalRecord(lista==null ? 0 : lista.isEmpty() ? 0 : lista.get(0) ==null ? 0 : lista.get(0).getTotalRecord());
        return result;
    }
    @Override
    public  ResultClassEntity actualizarPeriodoAprovechamiento(VolumenComercialPromedioDetalleDto request) throws Exception {

        return censoForestalRepository.actualizarPeriodoAprovechamiento(request);
    }

    @Override
    public ResultClassEntity<List<CensoForestalEntity>> ListarCensoForestalInv(Integer idPlanManejo, String codigo, String subCodigoGeneral, String subCodigoGeneralDet, Integer DapCmIni, Integer DapCmFin)
            throws Exception {

        ResultClassEntity<List<CensoForestalEntity>> result = new ResultClassEntity<>();

        result.setData(censoForestalListarRepository.ListarCensoForestalInv(idPlanManejo,codigo,subCodigoGeneral,subCodigoGeneralDet,DapCmIni,DapCmFin));
        result.setSuccess(true);
        result.setMessage("Lista Censo Forestal Anexo2");

        return result;
    }

    
}


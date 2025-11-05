package pe.gob.serfor.mcsniffs.service.impl.aprovechamiento;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ReingresoEvalBandejaDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;
import pe.gob.serfor.mcsniffs.repository.aprovechamiento.ReingresoEvalRepository;
import pe.gob.serfor.mcsniffs.service.aprovechamiento.ReingresoEvalService;

@Service("ReingresoEvalService")
public class ReingresoEvalServiceImpl implements ReingresoEvalService {
@Autowired
    private ReingresoEvalRepository repository;

    @Override
    public Pageable<List<ReingresoEvalBandejaDto>> listarBandeja(String razonSocial,Integer idTipoPlan, Integer nroSolicitud, String codigoEstado, String ubigeos,String nroDocumento,String perfil, Page page ) throws Exception {

        return repository.listarBandeja(razonSocial,idTipoPlan, nroSolicitud, codigoEstado, ubigeos,nroDocumento ,page);
    }
}

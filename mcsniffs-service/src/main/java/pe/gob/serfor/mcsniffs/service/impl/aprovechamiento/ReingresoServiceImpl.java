package pe.gob.serfor.mcsniffs.service.impl.aprovechamiento;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ReingresoBandejaDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;
import pe.gob.serfor.mcsniffs.repository.aprovechamiento.ReingresoRepository;
import pe.gob.serfor.mcsniffs.service.aprovechamiento.ReingresoService;

@Service("ReingresoService")
public class ReingresoServiceImpl implements ReingresoService{

    @Autowired
    private ReingresoRepository repository;

    @Override
    public Pageable<List<ReingresoBandejaDto>> listarBandeja(Integer idPlanManejo,Integer idTipoPlan, Integer nroSolicitud, String codigoEstado, String ubigeos,String nroDocumento,String perfil,String contratos, Page page ) throws Exception {

        return repository.listarBandeja(idPlanManejo,idTipoPlan, nroSolicitud, codigoEstado, ubigeos,nroDocumento ,contratos,page);
    }
}

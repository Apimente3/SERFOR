package pe.gob.serfor.mcsniffs.service.impl;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.MedidaCautelar.MedidaCautelarDto;
import pe.gob.serfor.mcsniffs.repository.MedidaCautelarRepository;
import pe.gob.serfor.mcsniffs.service.MedidaCautelarService;

@Service("MedidaCautelarService")
public class MedidaCautelarServiceImpl implements MedidaCautelarService {

    private static final Logger log = LogManager.getLogger(MedidaCautelarServiceImpl.class);

    @Autowired
    private MedidaCautelarRepository repositoryMedidaCautelar;

    @Override
    public ResultClassEntity<List<MedidaCautelarDto>> listarMedidaCautelar(MedidaCautelarDto dto) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        List<MedidaCautelarDto> lista = repositoryMedidaCautelar.listarMedidaCautelar(dto);
        result.setData(lista);
        result.setSuccess(true);
        result.setMessage(lista.size()>0?"Información encontrada":"No se encontró información");
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultClassEntity registrarMedidaCautelar(MedidaCautelarDto dto) throws Exception {
        return  repositoryMedidaCautelar.registrarMedidaCautelar(dto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultClassEntity eliminarMedidaCautelar(MedidaCautelarDto dto) throws Exception{
        return  repositoryMedidaCautelar.eliminarMedidaCautelar(dto);
    }
}

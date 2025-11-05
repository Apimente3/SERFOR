package pe.gob.serfor.mcsniffs.service.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.gob.serfor.mcsniffs.entity.ListaTrozaEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.ListaTrozaRepository;
import pe.gob.serfor.mcsniffs.service.ListaTrozaService;

import java.util.List;

@Service("listaTrozaService")
public class ListaTrozaServiceImpl implements ListaTrozaService {

    private static final Logger log = LogManager.getLogger(ListaTrozaServiceImpl.class);

    @Autowired
    private ListaTrozaRepository listaTrozaRepository;

    @Override
    public ResultClassEntity listarListaTroza(ListaTrozaEntity obj) throws Exception {
        return listaTrozaRepository.listarListaTroza(obj);
    }

    @Override
    public ResultClassEntity registrarListaTroza(List<ListaTrozaEntity> items) throws Exception {
        return listaTrozaRepository.registrarListaTroza(items);
    }

    @Override
    public ResultClassEntity listarTrozaConsumida(ListaTrozaEntity obj) throws Exception {
        return listaTrozaRepository.listarTrozaConsumida(obj);
    }

    @Override
    public ResultClassEntity listarListaTrozaDetalle(ListaTrozaEntity obj) throws Exception {
        return listaTrozaRepository.listarListaTrozaDetalle(obj);
    }

}

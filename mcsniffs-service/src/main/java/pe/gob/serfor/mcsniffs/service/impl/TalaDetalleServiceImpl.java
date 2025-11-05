package pe.gob.serfor.mcsniffs.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.TalaDetalleEntity;

import pe.gob.serfor.mcsniffs.repository.TalaDetalleRepository;
import pe.gob.serfor.mcsniffs.service.TalaDetalleService;

import java.util.List;

@Service("TalaDetalleService")
public class TalaDetalleServiceImpl implements TalaDetalleService{

    @Autowired
    private TalaDetalleRepository repository;

    @Override
    public ResultClassEntity listarTalaDetalle(TalaDetalleEntity obj) throws Exception {
        return repository.listarTalaDetalle(obj);
    }
}

package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.entity.ListaProductoTerminadoEntity;
import pe.gob.serfor.mcsniffs.entity.ListaTrozaEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

import java.util.List;

public interface ListaTrozaService {

    ResultClassEntity listarListaTroza(ListaTrozaEntity obj) throws Exception;
    ResultClassEntity registrarListaTroza(List<ListaTrozaEntity> listaTrozaEntityList) throws Exception;
    
    ResultClassEntity listarTrozaConsumida(ListaTrozaEntity obj) throws Exception;
    ResultClassEntity listarListaTrozaDetalle(ListaTrozaEntity obj) throws Exception;
}

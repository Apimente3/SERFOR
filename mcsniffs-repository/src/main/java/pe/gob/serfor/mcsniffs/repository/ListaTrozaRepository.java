package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.entity.ListaProductoTerminadoEntity;
import pe.gob.serfor.mcsniffs.entity.ListaTrozaEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

import java.util.List;

public interface ListaTrozaRepository {
    ResultClassEntity listarListaTroza(ListaTrozaEntity obj);
    ResultClassEntity registrarListaTroza(List<ListaTrozaEntity> item) throws Exception;
    ResultClassEntity listarTrozaConsumida(ListaTrozaEntity obj);
    ResultClassEntity listarListaTrozaDetalle(ListaTrozaEntity obj);
}

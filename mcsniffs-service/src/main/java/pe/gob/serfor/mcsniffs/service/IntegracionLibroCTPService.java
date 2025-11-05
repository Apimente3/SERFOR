package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.dto.integracion.FiltroLopIngresos;
import pe.gob.serfor.mcsniffs.dto.integracion.FiltroLopProveedor;
import pe.gob.serfor.mcsniffs.dto.integracion.FiltroLoteCodigo;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface IntegracionLibroCTPService {

    ResultClassEntity consultarLopEstablecimientos(String token) throws Exception ;
    ResultClassEntity registrarLopProduccion(FiltroLopProveedor param, String token) throws Exception;

    ResultClassEntity registrarLopLote(FiltroLopProveedor param, String token) throws Exception;

    ResultClassEntity registrarLopIngreso(FiltroLopIngresos param, String token) throws Exception;

    ResultClassEntity registrarLopLoteCodigo(FiltroLoteCodigo param, String token) throws Exception;

    ResultClassEntity registrarLopProveedor(FiltroLopProveedor param, String token) throws Exception;

    ResultClassEntity registrarLopRegistro(FiltroLopProveedor param, String token) throws Exception;
}

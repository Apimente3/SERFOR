package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.dto.integracion.*;
import pe.gob.serfor.mcsniffs.dto.libroCTP.EstablecimientoResponse;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

import java.util.List;

public interface IntegracionLibroCTPRepository {
    public List<EstablecimientoResponse> consultarLopEstablecimientos() throws Exception ;
    ResultClassEntity registrarLopProduccion(LopProduccionResponse param) throws Exception;

    ResultClassEntity registrarLopLote(LopLoteResponse param) throws Exception;

    ResultClassEntity registrarLopIngreso(LopIngresoResponse param) throws Exception;

    ResultClassEntity registrarLopLoteCodigo(LopLoteCodigoResponse param) throws Exception;

    ResultClassEntity registrarLopProveedor(LopProveedorResponse param) throws Exception;

    ResultClassEntity registrarLopRegistro(LopRegistroResponse param) throws Exception;
}

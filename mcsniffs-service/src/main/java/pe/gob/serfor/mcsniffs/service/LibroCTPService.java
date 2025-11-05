package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.dto.libroCTP.LibroCTPRequest;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface LibroCTPService {
    ResultClassEntity consultarLibroCTPFormatoConsumo(LibroCTPRequest libroCTPRequest) throws Exception;

    ResultClassEntity consultarLibroCTPFormatoIngreso(LibroCTPRequest libroCTPRequest) throws Exception;

    ResultClassEntity consultarLibroCTPFormatoProduccion(LibroCTPRequest libroCTPRequest) throws Exception;

    ResultClassEntity consultarLibroCTPFormatoSalida(LibroCTPRequest libroCTPRequest) throws Exception;
}

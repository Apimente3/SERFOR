package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.dto.libroCTP.*;

import java.util.List;

public interface LibroCTPRepository {
    List<LibroCTPFormatoConsumoResponse> consultarLibroCTPFormatoConsumo(LibroCTPRequest param) throws Exception;

    List<LibroCTPFormatoIngresoResponse> consultarLibroCTPFormatoIngreso(LibroCTPRequest param) throws Exception;

    List<LibroCTPFormatoProduccionResponse> consultarLibroCTPFormatoProduccion(LibroCTPRequest param) throws Exception;

    List<LibroCTPFormatoSalidaResponse> consultarLibroCTPFormatoSalida(LibroCTPRequest param) throws Exception;
}

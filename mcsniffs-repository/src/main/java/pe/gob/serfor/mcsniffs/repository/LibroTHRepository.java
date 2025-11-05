package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.dto.libroTH.*;

import java.util.List;

public interface LibroTHRepository {
    List<LibroTHDespachoTrozasResponse> consultarLibroTHDespachoTrozas(LibroTHRequest param) throws Exception;

    List<LibroTHFormatoConsumoTrozasResponse> consultarLibroTHFormatoConsumoTrozas(LibroTHRequest param) throws Exception;

    List<LibroTHFormatoDespachoProductoResponse> consultarLibroTHFormatoDespachoProducto(LibroTHRequest param) throws Exception;

    List<LibroTHFormatoDespachoTrozasResponse> consultarLibroTHFormatoDespachoTrozas(LibroTHRequest param) throws Exception;

    List<LibroTHFormatoProductoTerminadoResponse> consultarLibroTHFormatoProductoTerminado(LibroTHRequest param) throws Exception;

    List<LibroTHFormatoTalaResponse> consultarLibroTHFormatoTala(LibroTHRequest param) throws Exception;

    List<LibroTHFormatoTrozadoResponse> consultarLibroTHFormatoTrozado(LibroTHRequest param) throws Exception;
}

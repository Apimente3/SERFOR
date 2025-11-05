package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.dto.libroTH.LibroTHRequest;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface LibroTHService {
    ResultClassEntity consultarLibroTHDespachoTrozas(LibroTHRequest libroTHRequest) throws Exception;

    ResultClassEntity consultarLibroTHFormatoConsumoTrozas(LibroTHRequest libroTHRequest) throws Exception;

    ResultClassEntity consultarLibroTHFormatoDespachoProducto(LibroTHRequest libroTHRequest) throws Exception;

    ResultClassEntity consultarLibroTHFormatoDespachoTrozas(LibroTHRequest libroTHRequest) throws Exception;

    ResultClassEntity consultarLibroTHFormatoProductoTerminado(LibroTHRequest libroTHRequest) throws Exception;

    ResultClassEntity consultarLibroTHFormatoTala(LibroTHRequest libroTHRequest) throws Exception;

    ResultClassEntity consultarLibroTHFormatoTrozado(LibroTHRequest libroTHRequest) throws Exception;
}

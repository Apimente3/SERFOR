package pe.gob.serfor.mcsniffs.service.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.gob.serfor.mcsniffs.dto.libroTH.LibroTHRequest;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.LibroTHRepository;
import pe.gob.serfor.mcsniffs.service.LibroTHService;

@Service
public class LibroTHServiceImpl implements LibroTHService {
    private static final Logger log = LogManager.getLogger(LibroTHServiceImpl.class);

    @Autowired
    LibroTHRepository libroTHRepository;

    @Override
    public ResultClassEntity consultarLibroTHDespachoTrozas(LibroTHRequest libroTHRequest) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        result.setData(libroTHRepository.consultarLibroTHDespachoTrozas(libroTHRequest));
        result.setSuccess(true);
        result.setMessage("Se lista la información LibroTHDespachoTrozas correctamente.");
        return result;
    }
    @Override
    public ResultClassEntity consultarLibroTHFormatoConsumoTrozas(LibroTHRequest libroTHRequest) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        result.setData(libroTHRepository.consultarLibroTHFormatoConsumoTrozas(libroTHRequest));
        result.setSuccess(true);
        result.setMessage("Se lista la información LibroTHFormatoConsumoTrozas correctamente.");
        return result;
    }
    @Override
    public ResultClassEntity consultarLibroTHFormatoDespachoProducto(LibroTHRequest libroTHRequest) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        result.setData(libroTHRepository.consultarLibroTHFormatoDespachoProducto(libroTHRequest));
        result.setSuccess(true);
        result.setMessage("Se lista la información LibroTHFormatoDespachoProducto correctamente.");
        return result;
    }

    @Override
    public ResultClassEntity consultarLibroTHFormatoDespachoTrozas(LibroTHRequest libroTHRequest) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        result.setData(libroTHRepository.consultarLibroTHFormatoDespachoTrozas(libroTHRequest));
        result.setSuccess(true);
        result.setMessage("Se lista la información LibroTHFormatoDespachoTrozas correctamente.");
        return result;
    }

    @Override
    public ResultClassEntity consultarLibroTHFormatoProductoTerminado(LibroTHRequest libroTHRequest) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        result.setData(libroTHRepository.consultarLibroTHFormatoProductoTerminado(libroTHRequest));
        result.setSuccess(true);
        result.setMessage("Se lista la información LibroTHFormatoProductoTerminado correctamente.");
        return result;
    }

    @Override
    public ResultClassEntity consultarLibroTHFormatoTala(LibroTHRequest libroTHRequest) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        result.setData(libroTHRepository.consultarLibroTHFormatoTala(libroTHRequest));
        result.setSuccess(true);
        result.setMessage("Se lista la información LibroTHFormatoTala correctamente.");
        return result;
    }

    @Override
    public ResultClassEntity consultarLibroTHFormatoTrozado(LibroTHRequest libroTHRequest) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        result.setData(libroTHRepository.consultarLibroTHFormatoTrozado(libroTHRequest));
        result.setSuccess(true);
        result.setMessage("Se lista la información LibroTHFormatoTrozado correctamente.");
        return result;
    }

}

package pe.gob.serfor.mcsniffs.service.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.gob.serfor.mcsniffs.dto.libroCTP.LibroCTPRequest;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.LibroCTPRepository;
import pe.gob.serfor.mcsniffs.service.LibroCTPService;

@Service
public class LibroCTPServiceImpl implements LibroCTPService {

    private static final Logger log = LogManager.getLogger(LibroCTPServiceImpl.class);

    @Autowired
    LibroCTPRepository libroCTPRepository;

    @Override
    public ResultClassEntity consultarLibroCTPFormatoConsumo(LibroCTPRequest libroCTPRequest) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        result.setData(libroCTPRepository.consultarLibroCTPFormatoConsumo(libroCTPRequest));
        result.setSuccess(true);
        result.setMessage("Se lista la información LibroCTPFormatoConsumo correctamente.");
        return result;
    }

    @Override
    public ResultClassEntity consultarLibroCTPFormatoIngreso(LibroCTPRequest libroCTPRequest) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        result.setData(libroCTPRepository.consultarLibroCTPFormatoIngreso(libroCTPRequest));
        result.setSuccess(true);
        result.setMessage("Se lista la información LibroCTPFormatoIngreso correctamente.");
        return result;
    }

    @Override
    public ResultClassEntity consultarLibroCTPFormatoProduccion(LibroCTPRequest libroCTPRequest) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        result.setData(libroCTPRepository.consultarLibroCTPFormatoProduccion(libroCTPRequest));
        result.setSuccess(true);
        result.setMessage("Se lista la información LibroCTPFormatoProduccion correctamente.");
        return result;
    }

    @Override
    public ResultClassEntity consultarLibroCTPFormatoSalida(LibroCTPRequest libroCTPRequest) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        result.setData(libroCTPRepository.consultarLibroCTPFormatoSalida(libroCTPRequest));
        result.setSuccess(true);
        result.setMessage("Se lista la información LibroCTPFormatoSalida correctamente.");
        return result;
    }

}

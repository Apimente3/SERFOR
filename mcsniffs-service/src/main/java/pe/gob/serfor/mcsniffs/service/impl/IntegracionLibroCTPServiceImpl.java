package pe.gob.serfor.mcsniffs.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pe.gob.serfor.mcsniffs.dto.integracion.*;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.IntegracionLibroCTPRepository;
import pe.gob.serfor.mcsniffs.service.IntegracionLibroCTPService;
import pe.gob.serfor.mcsniffs.service.util.ClientRest;

import java.util.List;

@Service
public class IntegracionLibroCTPServiceImpl implements IntegracionLibroCTPService {

    @Autowired
    IntegracionLibroCTPRepository integracionLibroCTPRepository;

    @Value("${spring.urlErgtf}")
    private String urlErgtf;

    private static ObjectMapper mapper;
    private static ObjectMapper getInstance() {
        if (mapper == null) {
            mapper = new ObjectMapper();
        }

        return mapper;
    }


    @Override
    public ResultClassEntity consultarLopEstablecimientos(String token) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        result.setData(integracionLibroCTPRepository.consultarLopEstablecimientos());
        result.setSuccess(true);
        result.setMessage("Se lista la información Libro TH correctamente.");

        return result;
    }
    @Override
    public ResultClassEntity registrarLopProduccion(FiltroLopProveedor param, String token) throws Exception {

        ResultClassEntity result = new ResultClassEntity();

        String datRpta;
        String idCab="", idDet="";
        datRpta = ClientRest.post(this.urlErgtf+"integracionTH/consultarProducciones", getInstance().writeValueAsString(param), token);
        result = getInstance().readValue(datRpta, ResultClassEntity.class);

        List<LopProduccionResponse> pojos = mapper.convertValue(result.getData(), new TypeReference<List<LopProduccionResponse>>() { });

        for (LopProduccionResponse item:pojos) {
            result = integracionLibroCTPRepository.registrarLopProduccion(item);
            idCab = idCab + result.getInformacion();
            idDet = idDet + result.getInformacionDetalle();
            //System.out.println("registrarLopProduccion idCabecera-2: "+idCab);
        }

        System.out.println("registrarLopProduccion idCab: "+idCab);
        System.out.println("registrarLopProduccion idDet: "+idDet);

        sincronizarMC("LopProduccion",idCab, token);
        sincronizarMC("LopProduccionDetalle",idDet, token);

        return result;
    }

    @Override
    public ResultClassEntity registrarLopLote(FiltroLopProveedor param, String token) throws Exception {

        ResultClassEntity result = new ResultClassEntity();

        String datRpta;
        String idCab="", idLoteEspecie="", idLoteRecuperacion="";
        datRpta = ClientRest.post(this.urlErgtf+"integracionTH/consultaLotes", getInstance().writeValueAsString(param), token);
        result = getInstance().readValue(datRpta, ResultClassEntity.class);

        List<LopLoteResponse> pojos = mapper.convertValue(result.getData(), new TypeReference<List<LopLoteResponse>>() { });

        for (LopLoteResponse item:pojos) {
            result = integracionLibroCTPRepository.registrarLopLote(item);
            idCab = idCab + result.getInformacion();
            idLoteEspecie = idLoteEspecie+ result.getMessageExeption();
            idLoteRecuperacion = idLoteRecuperacion +result.getInnerException();
        }

        System.out.println("registrarLopLote idCab: "+idCab);
        System.out.println("registrarLopLote idLoteEspecie: "+idLoteEspecie);

        sincronizarMC("LopLote",idCab, token);
        sincronizarMC("LopLoteEspecie",idLoteEspecie, token);

        result.setInformacion(null);
        result.setMessageExeption(null);

        return result;
    }

    @Override
    public ResultClassEntity registrarLopIngreso(FiltroLopIngresos param, String token) throws Exception {

        ResultClassEntity result = new ResultClassEntity();

        String datRpta;
        String idCab="";
        datRpta = ClientRest.post(this.urlErgtf+"integracionTH/consultarLopIngresos", getInstance().writeValueAsString(param), token);
        result = getInstance().readValue(datRpta, ResultClassEntity.class);

        List<LopIngresoResponse> pojos = mapper.convertValue(result.getData(), new TypeReference<List<LopIngresoResponse>>() { });

        for (LopIngresoResponse item : pojos){
            result = integracionLibroCTPRepository.registrarLopIngreso(item);
            idCab = idCab + result.getInformacion();
        }

        System.out.println("registrarLopIngreso idCab: "+idCab);

        sincronizarMC("LopIngreso",idCab, token);

        result.setInformacion(null);
        result.setMessageExeption(null);

        return result;
    }

    @Override
    public ResultClassEntity registrarLopLoteCodigo(FiltroLoteCodigo param, String token) throws Exception {

        ResultClassEntity result = new ResultClassEntity();

        String datRpta;
        String idCab="";
        datRpta = ClientRest.post(this.urlErgtf+"integracionTH/consultarCodigosLotes", getInstance().writeValueAsString(param), token);
        result = getInstance().readValue(datRpta, ResultClassEntity.class);

        List<LopLoteCodigoResponse> pojos = mapper.convertValue(result.getData(), new TypeReference<List<LopLoteCodigoResponse>>() { });

        for (LopLoteCodigoResponse item : pojos){
            result = integracionLibroCTPRepository.registrarLopLoteCodigo(item);
            idCab = idCab + result.getInformacion();
        }

        System.out.println("registrarLopLoteCodigo idCab: "+idCab);

        sincronizarMC("LopLoteCodigo",idCab, token);

        result.setInformacion(null);
        result.setMessageExeption(null);

        return result;
    }

    @Override
    public ResultClassEntity registrarLopProveedor(FiltroLopProveedor param, String token) throws Exception {

        ResultClassEntity result = new ResultClassEntity();

        String datRpta;
        String idCab="";
        datRpta = ClientRest.post(this.urlErgtf+"integracionTH/consultarProveedores", getInstance().writeValueAsString(param), token);
        result = getInstance().readValue(datRpta, ResultClassEntity.class);
        List<LopProveedorResponse> pojos = mapper.convertValue(result.getData(), new TypeReference<List<LopProveedorResponse>>() { });

        for (LopProveedorResponse item : pojos){
            result = integracionLibroCTPRepository.registrarLopProveedor(item);
            idCab = idCab + result.getInformacion();
        }

        System.out.println("registrarLopProveedor idCab: "+idCab);

        sincronizarMC("LopProveedor",idCab, token);

        result.setInformacion(null);
        result.setMessageExeption(null);

        return result;
    }

    @Override
    public ResultClassEntity registrarLopRegistro(FiltroLopProveedor param, String token) throws Exception {

        ResultClassEntity result = new ResultClassEntity();

        String datRpta;
        String idCab="";
        datRpta = ClientRest.post(this.urlErgtf+"integracionTH/consultarRegistroLibroOperaciones", getInstance().writeValueAsString(param), token);
        result = getInstance().readValue(datRpta, ResultClassEntity.class);
        List<LopRegistroResponse> pojos = mapper.convertValue(result.getData(), new TypeReference<List<LopRegistroResponse>>() { });

        for (LopRegistroResponse item : pojos){
            result = integracionLibroCTPRepository.registrarLopRegistro(item);
            idCab = idCab + result.getInformacion();
        }

        System.out.println("registrarLopRegistro idCab: "+idCab);

        sincronizarMC("LopRegistro",idCab, token);

        result.setInformacion(null);
        result.setMessageExeption(null);

        return result;
    }

    public void sincronizarMC(String noTabla, String ids, String token) throws Exception{

        ResultClassEntity result = new ResultClassEntity();
        FiltroSincronizacionMC param = new FiltroSincronizacionMC();
        param.setNoTabla(noTabla);
        param.setIds(ids);

        String datRpta;
        datRpta = ClientRest.post(this.urlErgtf+"integracionTH/sincronizarMC", getInstance().writeValueAsString(param), token);
        result = getInstance().readValue(datRpta, ResultClassEntity.class);

    }

}

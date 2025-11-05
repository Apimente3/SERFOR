package pe.gob.serfor.mcsniffs.service.impl;

import com.google.gson.Gson;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
//import org.modelmapper.ModelMapper;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pe.gob.serfor.mcsniffs.entity.CoreCentral.UbigeoRequest;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteDTO;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.InformacionTH.InformacionTHDto;
import pe.gob.serfor.mcsniffs.repository.TituloHabilitanteRepository;
import pe.gob.serfor.mcsniffs.service.ServicioExternoService;
import pe.gob.serfor.mcsniffs.service.TituloHabilitanteService;

import java.util.List;

/**
 * @autor: Rafael Azaña [12-02-2022]
 * @modificado:
 *
 */
@Service
public class TituloHabilitanteImpl implements TituloHabilitanteService {


    private static final Logger log = LogManager.getLogger(ProteccionBosqueServiceImpl.class);

    //@Autowired
    //private JpaTituloHabilitanteRepository jpaTituloHabilitanteRepository;
    @Value("${spring.urlMcsniffsCoreCentral}")
    private String urlCoreCentral;
    @Autowired
    private TituloHabilitanteRepository tituloHabilitanteRepository;
    @Autowired
    private ServicioExternoService serExt;
    /*@Autowired
    private ModelMapper modelMapper;*/
    /*
    @Override
    public ResultClassEntity registrarTituloHabilitante(List<TituloHabilitanteEntity> list) throws Exception {

        return tituloHabilitanteRepository.registrarTituloHabilitante(list);
    }

    @Override
    public ResultClassEntity actualizarTituloHabilitante(List<TituloHabilitanteEntity> list) throws Exception {

        return tituloHabilitanteRepository.actualizarTituloHabilitante(list);
    }

    @Override
    public ResultClassEntity actualizarCodigoCifradoTituloHabilitante(List<TituloHabilitanteEntity> list) throws Exception {

        return tituloHabilitanteRepository.actualizarCodigoCifradoTituloHabilitante(list);
    }

    @Override
    public List<TituloHabilitanteEntity> listarTituloHabilitante(TituloHabilitanteEntity param) throws Exception {
        return tituloHabilitanteRepository.listarTituloHabilitante(param);
    }


    @Override
    public ResultClassEntity eliminarTituloHabilitante(TituloHabilitanteEntity param) throws Exception {
        return  tituloHabilitanteRepository.eliminarTituloHabilitante(param);
    }
    */
    @Override
    public ResultClassEntity listarInformacionTH(InformacionTHDto param) throws Exception {
        return  tituloHabilitanteRepository.listarInformacionTH(param);
    }

    @Override
    public ResultClassEntity buscarPorFiltrosAutoridad(Integer idDependenciaAutoridad,String modalidad, String tituloHabilitante, String tipoDocumento, String numeroDocumento, String nombres, String estado,String ubigeos,String token) {
        UbigeoRequest request = new UbigeoRequest();
        request.setUbigeo(ubigeos);

        Gson gson = new Gson();
        ResultEntity responseApiExt = serExt.ejecutarServicio(urlCoreCentral+"coreCentral/obtenerUbigeoArffs", gson.toJson(request), token);
        JSONObject json_transform = null;
        json_transform = new JSONObject(responseApiExt.getMessage());
        ubigeos=json_transform.get("data").toString();

        return  tituloHabilitanteRepository.buscarPorFiltrosAutoridad(idDependenciaAutoridad, modalidad, tituloHabilitante, tipoDocumento, numeroDocumento, nombres, estado,ubigeos);
    }

    @Override
    public ResultClassEntity obtenerPorId(Integer id) {
        return  tituloHabilitanteRepository.obtenerPorId(id);
    }

    @Override
    public ResultClassEntity insertar(TituloHabilitanteDTO tituloHabilitanteDTO,String token) {

        UbigeoRequest request = new UbigeoRequest();
        if(tituloHabilitanteDTO.getCodigoUbigeo().length()>0)
        {
            request.setUbigeo(tituloHabilitanteDTO.getCodigoUbigeo());
            Gson gson = new Gson();
            ResultEntity responseApiExt = serExt.ejecutarServicio(urlCoreCentral+"coreCentral/ubigeoObtenerDetalle", gson.toJson(request), token);
            JSONObject json_transform = new JSONObject(responseApiExt.getMessage());
            tituloHabilitanteDTO.setDepartamento(json_transform.getJSONObject("data").get("nomDepartamento").toString());
            tituloHabilitanteDTO.setProvincia(json_transform.getJSONObject("data").get("nomProvincia").toString());
            tituloHabilitanteDTO.setDistrito(json_transform.getJSONObject("data").get("nomDistrito").toString());
        }
        return  tituloHabilitanteRepository.insertar(tituloHabilitanteDTO);
    }

    @Override
    public ResultClassEntity actualizar(TituloHabilitanteDTO tituloHabilitanteDTO,String token ) {

        UbigeoRequest request = new UbigeoRequest();
        if(tituloHabilitanteDTO.getCodigoUbigeo().length()>0)
        {
            request.setUbigeo(tituloHabilitanteDTO.getCodigoUbigeo());
            Gson gson = new Gson();
            ResultEntity responseApiExt = serExt.ejecutarServicio(urlCoreCentral+"coreCentral/ubigeoObtenerDetalle", gson.toJson(request), token);
            JSONObject json_transform = new JSONObject(responseApiExt.getMessage());
            tituloHabilitanteDTO.setDepartamento(json_transform.getJSONObject("data").get("nomDepartamento").toString());
            tituloHabilitanteDTO.setProvincia(json_transform.getJSONObject("data").get("nomProvincia").toString());
            tituloHabilitanteDTO.setDistrito(json_transform.getJSONObject("data").get("nomDistrito").toString());
        }
        return  tituloHabilitanteRepository.actualizar(tituloHabilitanteDTO);
    }

   /*@Override
    public ResultClassEntity obtenerPorId(Integer id) {
        ResultClassEntity result = new ResultClassEntity();
        TituloHabilitanteEntity tituloHabilitante = jpaTituloHabilitanteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TituloHabilitante", "id", id));
        TituloHabilitanteDTO tituloHabilitanteRpta = modelMapper.map(tituloHabilitante, TituloHabilitanteDTO.class);

        result.setData(tituloHabilitanteRpta);
        result.setSuccess(true);
        result.setMessage("Se lista la información TH correctamente.");
        return result;
    }

    @Override
    public ResultClassEntity insertar(TituloHabilitanteDTO tituloHabilitanteDTO) {
        ResultClassEntity result = new ResultClassEntity();
        TituloHabilitanteEntity tituloHabilitante = modelMapper.map(tituloHabilitanteDTO, TituloHabilitanteEntity.class);

        TituloHabilitanteEntity tituloHabilitanteNuevo = jpaTituloHabilitanteRepository.save(tituloHabilitante);
        TituloHabilitanteDTO tituloHabilitanteRpta = modelMapper.map(tituloHabilitanteNuevo, TituloHabilitanteDTO.class);

        result.setData(tituloHabilitanteRpta);
        result.setSuccess(true);
        result.setMessage("Se obtiene la información del TH correctamente.");
        return result;
    }

    @Override
    public ResultClassEntity actualizar(TituloHabilitanteDTO tituloHabilitanteDTO) {
        ResultClassEntity result = new ResultClassEntity();
        TituloHabilitanteEntity tituloHabilitante = jpaTituloHabilitanteRepository.findById(tituloHabilitanteDTO.getIdTitulohabilitante())
                .orElseThrow(() -> new ResourceNotFoundException("TituloHabilitante", "id", tituloHabilitanteDTO.getIdTitulohabilitante()));
        tituloHabilitante.setTitulohabilitante(tituloHabilitanteDTO.getTitulohabilitante());
        tituloHabilitante.setDescripcion(tituloHabilitanteDTO.getDescripcion());
        tituloHabilitante.setPartidaregistral(tituloHabilitanteDTO.getPartidaregistral());
        tituloHabilitante.setFechaInicio(tituloHabilitanteDTO.getFechaInicio());
        tituloHabilitante.setFechaFin(tituloHabilitanteDTO.getFechaFin());
        tituloHabilitante.setCodigoTipoth(tituloHabilitanteDTO.getCodigoTipoth());
        tituloHabilitante.setCodigoEstadoth(tituloHabilitanteDTO.getCodigoEstadoth());
        tituloHabilitante.setCodigoSituacion(tituloHabilitanteDTO.getCodigoSituacion());
        tituloHabilitante.setCodigoProcedencia(tituloHabilitanteDTO.getCodigoProcedencia());
        tituloHabilitante.setCodigoModalidad(tituloHabilitanteDTO.getCodigoModalidad());
        tituloHabilitante.setNumeroExpediente(tituloHabilitanteDTO.getNumeroExpediente());
        tituloHabilitante.setFechaPresentacion(tituloHabilitanteDTO.getFechaPresentacion());
        tituloHabilitante.setSuperficietotal(tituloHabilitanteDTO.getSuperficietotal());
        tituloHabilitante.setUaAsociada(tituloHabilitanteDTO.getUaAsociada());
        tituloHabilitante.setIdUnidadofertada(tituloHabilitanteDTO.getIdUnidadofertada());
        tituloHabilitante.setCodigoUbigeo(tituloHabilitanteDTO.getCodigoUbigeo());
        tituloHabilitante.setRemitido(tituloHabilitanteDTO.getRemitido());
        tituloHabilitante.setFechaFirmacontrato(tituloHabilitanteDTO.getFechaFirmacontrato());
        tituloHabilitante.setNumeroResolucion(tituloHabilitanteDTO.getNumeroResolucion());
        tituloHabilitante.setFechaResolucion(tituloHabilitanteDTO.getFechaResolucion());
        tituloHabilitante.setIdAutoridadForestal(tituloHabilitanteDTO.getIdAutoridadForestal());
        tituloHabilitante.setIdAutoridadForestalDependencia(tituloHabilitanteDTO.getIdAutoridadForestalDependencia());
        tituloHabilitante.setIdUsuarioModificacion(tituloHabilitanteDTO.getIdUsuarioModificacion());
        tituloHabilitante.setFechaModificacion(tituloHabilitanteDTO.getFechaModificacion());
        TituloHabilitanteEntity tituloHabilitanteActualizada = jpaTituloHabilitanteRepository.save(tituloHabilitante);
        TituloHabilitanteDTO tituloHabilitanteRpta = modelMapper.map(tituloHabilitanteActualizada, TituloHabilitanteDTO.class);

        result.setData(tituloHabilitanteRpta);
        result.setSuccess(true);
        result.setMessage("Se obtiene la información del TH correctamente.");
        return result;

    }*/

    @Override
    public ResultClassEntity validarVigenciaTH(Integer id) {
        return  tituloHabilitanteRepository.validarVigenciaTH(id);
    }

}


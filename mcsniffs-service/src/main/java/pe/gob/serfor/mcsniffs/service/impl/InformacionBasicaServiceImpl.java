package pe.gob.serfor.mcsniffs.service.impl;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import pe.gob.serfor.mcsniffs.entity.Dto.InformacionBasicaDetalle.InformacionBasicaDetalleApi;
import pe.gob.serfor.mcsniffs.entity.Dto.InformacionBasicaDetalle.InformacionBasicaDetalleDto;
import pe.gob.serfor.mcsniffs.entity.FaunaEntity;
import pe.gob.serfor.mcsniffs.entity.HidrografiaEntity;
import pe.gob.serfor.mcsniffs.entity.InformacionBasicaDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.InformacionBasicaEntity;
import pe.gob.serfor.mcsniffs.entity.InformacionBasicaUbigeoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.entity.TipoBosqueEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.N313_HU03.InfBasicaAereaDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.PoblacionAledaniaDto;
import pe.gob.serfor.mcsniffs.repository.InformacionBasicaRepository;
import pe.gob.serfor.mcsniffs.repository.InformacionBasicaUbigeoRepository;
import pe.gob.serfor.mcsniffs.service.InformacionBasicaService;
import pe.gob.serfor.mcsniffs.service.ServicioExternoService;
import com.google.gson.Gson;

@Service("InformacionBasicaService")
public class InformacionBasicaServiceImpl implements InformacionBasicaService {
    @Autowired
    private InformacionBasicaRepository informacionBasicaRepository;

    //@Autowired
    //private InformacionBasicaDetalleRepository informacionBasicaDetalleRepository;

    @Autowired
    private InformacionBasicaUbigeoRepository informacionBasicaUbigeoRepository;

    @Value("${spring.urlMcsniffsCoreCentral}")
    private String urlCoreCentral;

    @Autowired
    private ServicioExternoService serExt;



    @Override
    @Transactional
    public ResultClassEntity registrarInformacionBasica(List<InformacionBasicaEntity> lista) throws Exception {

        ResultClassEntity result = null;

        for (InformacionBasicaEntity element : lista) {
            result = informacionBasicaRepository.registrarInformacionBasica(element);
           
            if (element.getListInformacionBasicaDet()!=null) {
                for (InformacionBasicaDetalleEntity informacionBasicaDetalleEntity : element.getListInformacionBasicaDet()) {
                    informacionBasicaDetalleEntity.setIdInfBasica(element.getIdInfBasica());
                    informacionBasicaDetalleEntity.setIdUsuarioRegistro(element.getIdUsuarioRegistro());
                    //informacionBasicaDetalleRepository.RegistrarInformacionBasicaDetalle(informacionBasicaDetalleEntity);
                }
            }

            if (element.getListInformacionBasicaDistrito()!=null) {
                for (InformacionBasicaUbigeoEntity informacionBasicaUbigeoEntity : element.getListInformacionBasicaDistrito()) {
                    informacionBasicaUbigeoEntity.setIdInfBasica(element.getIdInfBasica());
                    informacionBasicaUbigeoEntity.setIdUsuarioRegistro(element.getIdUsuarioRegistro());
                    informacionBasicaUbigeoRepository.RegistrarInformacionBasicaDistrito(informacionBasicaUbigeoEntity);
                }
            }
        }    

        return result;
    }

    @Override
    public ResultClassEntity eliminarInfBasicaArea(InfBasicaAereaDetalleDto param) throws Exception {
        return  informacionBasicaRepository.eliminarInfBasicaArea(param);
    }



    @Override
    public ResultClassEntity<List<InfBasicaAereaDetalleDto>> listarInfBasicaAerea(String idInfBasica, Integer idPlanManejo, String codCabecera)
            throws Exception {

        ResultClassEntity<List<InfBasicaAereaDetalleDto>> result = new ResultClassEntity<>();

        result.setData(informacionBasicaRepository.listarInfBasicaAerea(idInfBasica,idPlanManejo,codCabecera));
        result.setSuccess(true);
        result.setMessage("Lista Información Básica Aérea");

        return result;
    }

    @Override
    public ResultClassEntity<List<InfBasicaAereaDetalleDto>> listarInfoBasicaDetallePGMF(Integer idInfBasica, Integer idPlanManejo, String codCabecera)
            throws Exception {

        ResultClassEntity<List<InfBasicaAereaDetalleDto>> result = new ResultClassEntity<>();

        result.setData(informacionBasicaRepository.listarInfoBasicaDetallePGMF(idInfBasica,idPlanManejo,codCabecera));
        result.setSuccess(true);
        result.setMessage("Lista Información Básica Aérea del Plan PGMF");

        return result;
    }

    @Override
    public ResultClassEntity registrarInformacionBasicaDetalle(List<InformacionBasicaEntity> list) throws Exception {
        return informacionBasicaRepository.registrarInformacionBasicaDetalle(list);
    }

    @Override
    public ResultClassEntity<List<FaunaEntity>> obtenerFauna(Integer idPlanManejo, String tipoFauna, String nombre,
            String nombreCientifico, String familia, String estatus, String codigoTipo) throws Exception {
        return informacionBasicaRepository.obtenerFauna(idPlanManejo, tipoFauna, nombre, nombreCientifico, familia, estatus, codigoTipo);
    }

    @Override
    public ResultClassEntity registrarSolicitudFauna(FaunaEntity faunaEntity) throws Exception {
        return informacionBasicaRepository.registrarSolicitudFauna(faunaEntity);
    }

        @Override
    public ResultClassEntity registrarSolicitudFaunaList(List<FaunaEntity> faunaEntity) throws Exception {

        ResultClassEntity result = new ResultClassEntity();
        for (FaunaEntity e : faunaEntity) {
            result = informacionBasicaRepository.registrarSolicitudFauna(e);
        }

        return result;
    }

    @Override
    public ResultClassEntity<List<PoblacionAledaniaDto>> obtenerPoblacion() throws Exception {
        return informacionBasicaRepository.obtenerPoblacion();
    }

    @Override
    public ResultClassEntity<List<TipoBosqueEntity>> obtenerTipoBosque(Integer idTipoBosque, String descripcion,
            String region) throws Exception {
        return informacionBasicaRepository.obtenerTipoBosque(idTipoBosque, descripcion, region);
    }



    @Override
    public ResultClassEntity<List<HidrografiaEntity>> obtenerHidrografia(Integer idHidrografia, String tipoHidrografia)
            throws Exception {

        ResultClassEntity<List<HidrografiaEntity>> result = new ResultClassEntity<>();

        result.setData(informacionBasicaRepository.obtenerHidrografia(idHidrografia, tipoHidrografia));
        result.setSuccess(true);
        result.setMessage("Lista Censo Forestal Detalle");

        return result;
    }

    @Override
    public ResultClassEntity registrarArchivoInfBasica(InformacionBasicaEntity param,MultipartFile file) throws Exception {
        return informacionBasicaRepository.registrarArchivoInfBasica(param,file);
    }
    @Override
    public ResultClassEntity listarInfBasicaArchivo(Integer id) throws Exception {
        return informacionBasicaRepository.listarInfBasicaArchivo(id);
    }
    @Override
    public ResultClassEntity eliminarInfBasicaArchivo(Integer id, Integer idArchivo,Integer idUsuario) throws Exception {
        return informacionBasicaRepository.eliminarInfBasicaArchivo(id,idArchivo,idUsuario);
    }

    /**
     * @autor:  Jason Retamozo [26-01-2022]
     * @descripción: {Listado de cabecera,detalle,sub para informacion socioeconomica}
     * @param: idPlanManejo y codProceso
     * @return: ResponseEntity<InformacionBasicaEntity>
     */
    @Override
    public  ResultClassEntity listarInformacionSocioeconomica(Integer idPlanManejo, String codigoTipoInfBasica,String subCodigoTipoInfBasica) throws Exception{
        List<List<InformacionBasicaEntity>> listData = new ArrayList<>();

        listData.add(informacionBasicaRepository.listarInformacionSocioeconomica(idPlanManejo,codigoTipoInfBasica,subCodigoTipoInfBasica));
        ResultClassEntity result = new ResultClassEntity();
        result.setData(listData);
        result.setSuccess(true);
        return result;
    }

    @Override
    public ResultClassEntity ListarInformacionBasica(Integer idPlanManejo) throws Exception {

        List<InformacionBasicaEntity> listData = informacionBasicaRepository.listarInformacionBasica(idPlanManejo);

        if (listData!=null && !listData.isEmpty()) {

            InformacionBasicaEntity i = new InformacionBasicaEntity();

            for (InformacionBasicaEntity informacionBasicaEntity : listData) {
                i = new InformacionBasicaEntity();
                i.setIdInfBasica(informacionBasicaEntity.getIdInfBasica());
                //informacionBasicaEntity.setListInformacionBasicaDet(informacionBasicaDetalleRepository.ListarInformacionBasicaDetalle(
                //    informacionBasicaEntity.getIdPlanManejo(), informacionBasicaEntity.getIdInfBasica()));

                informacionBasicaEntity.setListInformacionBasicaDistrito(informacionBasicaUbigeoRepository.ListarInformacionBasicaDistrito(i));
            }
        }

        ResultClassEntity result = new ResultClassEntity();
        result.setData(listData);
        result.setSuccess(true);

        return result;
    }

    @Override
    @Transactional
    public ResultClassEntity actualizarInformacionBasica(List<InformacionBasicaEntity> listaInformacionBasicaEntity) throws Exception {

        ResultClassEntity result = null;

        for (InformacionBasicaEntity element : listaInformacionBasicaEntity) {
            result = informacionBasicaRepository.actualizarInformacionBasica(element);

            for (InformacionBasicaDetalleEntity informacionBasicaEntityDetalleEntity : element.getListInformacionBasicaDet()) {
                informacionBasicaEntityDetalleEntity.setIdInfBasica(element.getIdInfBasica());
                //informacionBasicaDetalleRepository.ActualizarInformacionBasicaDetalle(informacionBasicaEntityDetalleEntity);
            }

            for (InformacionBasicaUbigeoEntity informacionBasicaUbigeoEntity : element.getListInformacionBasicaDistrito()) {
                informacionBasicaUbigeoEntity.setIdInfBasica(element.getIdInfBasica());
                informacionBasicaUbigeoRepository.ActualizarInformacionBasicaDistrito(informacionBasicaUbigeoEntity);
            }
        }
        return result;
    }

    @Override
    public ResultClassEntity ListarInformacionBasicaPorFiltro(Integer idPlanManejo, String codTipoInfBasica) throws Exception {

        List<InformacionBasicaEntity> listData = informacionBasicaRepository.listarInformacionBasicaPorFiltro(idPlanManejo, codTipoInfBasica);

        if (listData!=null && !listData.isEmpty()) {

            InformacionBasicaEntity i = new InformacionBasicaEntity();
            
            for (InformacionBasicaEntity informacionBasicaEntity : listData) {
                i = new InformacionBasicaEntity();
                i.setIdInfBasica(informacionBasicaEntity.getIdInfBasica());
                //informacionBasicaEntity.setListInformacionBasicaDet(informacionBasicaDetalleRepository.ListarInformacionBasicaDetalle(
                //    informacionBasicaEntity.getIdPlanManejo(), informacionBasicaEntity.getIdInfBasica()));

                informacionBasicaEntity.setListInformacionBasicaDistrito(informacionBasicaUbigeoRepository.ListarInformacionBasicaDistrito(i));
            }
        }

        ResultClassEntity result = new ResultClassEntity();
        result.setData(listData);
        result.setSuccess(true);

        return result;
    }

    /**
	 * @autor: Jaqueline Diaz Barrientos [04-10-2021]
	 * @modificado:
	 * @descripción: {Eliminar fauna}
	 * @param: InfBasicaAereaDetalleDto
	 */
    @Override
    public ResultClassEntity EliminarFauna(InfBasicaAereaDetalleDto infBasicaAereaDetalleDto) {
        return informacionBasicaRepository.EliminarFauna(infBasicaAereaDetalleDto);
    }

    /**
     * @autor: Danny Nazario [22-12-2021]
     * @modificado:
     * @descripción: {Listar Detalle Información Básica Área}
     * @param: InfBasicaAereaDetalleDto
     */
    @Override
    public ResultClassEntity listarInfBasicaAreaDetalle(String codTipo, String codSubTipo, Integer idInfBasica) throws Exception {
        return informacionBasicaRepository.listarInfBasicaAereaDetalle(codTipo, codSubTipo, idInfBasica);
    }

    @Override
    public ResultClassEntity listarPorFiltrosInfBasicaAerea(InfBasicaAereaDetalleDto param) throws Exception {

        return informacionBasicaRepository.listarPorFiltrosInfBasicaAerea(param);
    }

    @Override
    @Transactional
    public ResultClassEntity registrarInformacionBasicaUbigeo(InformacionBasicaEntity dto) throws Exception {        

        ResultClassEntity result = null;

        if (dto.getIdInfBasica()==null || dto.getIdInfBasica()==0) {
            result = informacionBasicaRepository.registrarInformacionBasica(dto);
        }        

        for (InformacionBasicaUbigeoEntity element : dto.getListInformacionBasicaDistrito()) {
            element.setIdInfBasica(dto.getIdInfBasica());
            element.setIdUsuarioRegistro(dto.getIdUsuarioRegistro());
            result = informacionBasicaUbigeoRepository.RegistrarInformacionBasicaDistrito(element);
        }   

        return result;
    }

    @Override
    public ResultClassEntity<List<InformacionBasicaUbigeoEntity>> listarInfBasicaUbigeo(InformacionBasicaEntity obj) throws Exception {

        ResultClassEntity<List<InformacionBasicaUbigeoEntity>> result = new ResultClassEntity<>();

        result.setData(informacionBasicaUbigeoRepository.ListarInformacionBasicaDistrito(obj));
        result.setSuccess(true);
        result.setMessage("Lista Información Básica Ubigeo");

        return result;
    } 


    @Override
    @Transactional
    public ResultClassEntity eliminarInformacionBasicaUbigeo(InformacionBasicaUbigeoEntity dto)throws Exception {
 
        return informacionBasicaUbigeoRepository.eliminarInformacionBasicaUbigeo(dto);
    }

    @Override
    public ResultClassEntity ListarFaunaInformacionBasicaDetalle(InformacionBasicaDetalleDto param, String token)  throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
        InformacionBasicaDetalleApi request = new InformacionBasicaDetalleApi();
         result=  informacionBasicaRepository.ListarFaunaInformacionBasicaDetalle(param);
    
          
         request.setTabla(result.getInformacion());
         request.setAutor(param.getAutor());
         request.setCodInfBasica(param.getCodInfBasica());
         request.setCodNombreInfBasica(param.getCodNombreInfBasica());
         request.setCodSubInfBasicaDet(param.getCodSubInfBasicaDet());
         request.setFamilia(param.getFamilia());
         request.setIdEspecie(param.getIdEspecie());
         request.setIdPlanManejo(param.getIdPlanManejo());
         request.setNombreCientifico(param.getNombreCientifico());
         request.setNombreComun(param.getNombreComun());
         request.setPageNum(param.getPageNum());
         request.setPageSize(param.getPageSize());
       
        


        Gson gson = new Gson();
        
        ResultEntity responseApiExt = serExt.ejecutarServicio(urlCoreCentral+"coreCentral/ListarFaunaInformacionBasicaDetalle", gson.toJson(request), token);
        ResultEntity resultApiExt = gson.fromJson( responseApiExt.getMessage(), ResultEntity.class);
        Integer cont=0;

        Boolean isCite =false;

        if(resultApiExt==null){
                result.setCodigo(0);
                result.setMessage("No existe Datos");
                result.setSuccess(true);
                return result;
        }
            
            //     for(Object item: resultApiExt.getData().stream().toArray()){
            //         LinkedTreeMap<Object,Object> val = (LinkedTreeMap) item;

            // }
              

             List<InformacionBasicaDetalleDto> listaDataEntrada =  (List<InformacionBasicaDetalleDto>) resultApiExt.getData().stream()
            .map(item -> {
                Map<Object, Object> val = (Map<Object, Object>) item;
                
                InformacionBasicaDetalleDto dto = new InformacionBasicaDetalleDto();
                dto.setIdInfBasica(((Double) val.get("idInfBasica")).intValue());
                dto.setIdInfBasicaDet(((Double) val.get("idInfBasicaDet")).intValue());
                dto.setIdFauna(((Double) val.get("idFauna")).intValue());
                dto.setNombreComun((String) val.get("nombreComun"));
                dto.setNombreCientifico((String) val.get("nombreCientifico"));
                dto.setAutor((String) val.get("autor"));
                dto.setFamilia((String) val.get("familia"));
                dto.setTotalRecord(((Double) val.get("totalRecord")).intValue());
                dto.setCodInfBasica((String) val.get("codInfBasica"));
                dto.setCodNombreInfBasica((String) val.get("codNombreInfBasica"));
                dto.setCodSubInfBasicaDet((String) val.get("codSubInfBasicaDet"));


                
                return dto;
            })
            .collect(Collectors.toList());
    
      


         result.setData(listaDataEntrada);

          return result;

        } catch (Exception e) {
            result.setCodigo(0);
            result.setSuccess(false);
        }
        return result;
    }


}

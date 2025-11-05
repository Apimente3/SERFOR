package pe.gob.serfor.mcsniffs.service.impl;

import java.util.ArrayList;
import java.util.List;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pe.gob.serfor.mcsniffs.entity.ActividadSilviculturalDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.ActividadSilviculturalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDetallePgmfDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDto;
import pe.gob.serfor.mcsniffs.entity.PlanificacionBosque.PGMF.SistemaManejoAprovechamientoLaboresSilviculturales.SistemaManejoDto;
import pe.gob.serfor.mcsniffs.repository.ActividadSilviculturalRepository;
import pe.gob.serfor.mcsniffs.service.ActividadSilviculturalService;

@Service("ActividadSilviculturalService")
public class ActividadSilviculturalServiceImpl implements ActividadSilviculturalService {
    @Autowired
    private ActividadSilviculturalRepository actividadSilviculturalRepository;

    @Override
    public ResultClassEntity<ActividadSilviculturalDto> ListarActividadSilviculturalFiltroTipo(Integer idPlanManejo,
            String idTipo) throws Exception {
        return actividadSilviculturalRepository.ListarActividadSilviculturalFiltroTipo(idPlanManejo, idTipo);
    }


    public ResultClassEntity RegistrarActividadSilvicultural(List<ActividadSilviculturalEntity> list) throws Exception {
        return actividadSilviculturalRepository.RegistrarActividadSilvicultural(list);
    }

    @Override
    public List<ActividadSilviculturalDetalleDto> ListarActividadSilvicultural(Integer idPlanManejo,String codigoPlan) throws Exception {
        return actividadSilviculturalRepository.ListarActividadSilvicultural(idPlanManejo,codigoPlan);
    }

    @Override
    public ResultClassEntity RegistrarLaborSilvicultural(List<ActividadSilviculturalEntity> list) throws Exception {
        return actividadSilviculturalRepository.RegistrarLaborSilvicultural(list);
    }

    @Override
    @Transactional
    public ResultClassEntity EliminarActividadSilviculturalPgmf(List<ActividadSilviculturalDetalleEntity> list)
            throws Exception {
        ResultClassEntity result = null;
        for (ActividadSilviculturalDetalleEntity element : list) {
            result = actividadSilviculturalRepository.EliminarActividadSilviculturalPgmf(element);
        }
        return result;
    }

    @Override
    @Transactional
    public ResultClassEntity EliminarActividadSilviculturalDema(List<ActividadSilviculturalDetalleEntity> list)
            throws Exception {
        ResultClassEntity result = null;
        for (ActividadSilviculturalDetalleEntity element : list) {
            result = actividadSilviculturalRepository.EliminarActividadSilviculturalDema(element);
        }
        return result;
    }

    // region PDFM
    @Override
    public ResultClassEntity<ActividadSilviculturalDto> ListarActividadSilviculturalPFDM(Integer idPlanManejo,
            String idTipo) throws Exception {
        return actividadSilviculturalRepository.ListarActividadSilviculturalFiltroTipo(idPlanManejo, idTipo);
    }

    @Override
    @Transactional
    public ResultClassEntity EliminarActividadSilviculturalPFDM(List<ActividadSilviculturalDetalleEntity> list)
            throws Exception {
        ResultClassEntity result = null;
        for (ActividadSilviculturalDetalleEntity element : list) {
            result = actividadSilviculturalRepository.EliminarActividadSilviculturalDema(element);
        }
        return result;
    }

    @Override
    @Transactional
    public ResultClassEntity GuardarSistemaManejoPFDM(SistemaManejoDto param) throws Exception {
        ResultClassEntity result = null;
        List<ActividadSilviculturalEntity> listActividad = new ArrayList<ActividadSilviculturalEntity>();

        // Guardar etapa aprovechamiento
        if (param.getAprovechamiento() != null) {
            listActividad.add(param.getAprovechamiento());
        }

        // Guardar 5.2
        if (param.getDivisionAdministrativa() != null) {
            listActividad.add(param.getDivisionAdministrativa());
        }

        // Guardar Labores silviculturales
        if (param.getLaboresSilviculturales() != null) {
            listActividad.add(param.getLaboresSilviculturales());
        }

        if (listActividad.size() > 0) {
            result = actividadSilviculturalRepository.RegistrarLaborSilvicultural(listActividad);
        }
        return result;
    }

    @Override
    public ResultClassEntity<List<ActividadSilviculturalDto>> ListarActividadSilviculturalCabecera(Integer idPlanManejo)
            throws Exception {
        return actividadSilviculturalRepository.ListarActividadSilviculturalCabecera(idPlanManejo);
    }
    // endregion PDFM

    @Override
    public ResultClassEntity listarActividadSilvicultural(ActividadSilviculturalDto dto) throws Exception {
        ResultClassEntity r = new ResultClassEntity();
        ResultClassEntity result = actividadSilviculturalRepository.listarActividadSilvicultural(dto);

        List<ActividadSilviculturalDto> lista = new ArrayList<>();

        if(result!=null && result.getData()!=null){
            lista = (List<ActividadSilviculturalDto>) result.getData();
        }

        ActividadSilviculturalDto param = null;

        for (ActividadSilviculturalDto e : lista) {
            param = new ActividadSilviculturalDto();
            param.setIdActividadSilvicultural(e.getIdActividadSilvicultural());
            result = actividadSilviculturalRepository.listarActividadSilviculturalDetalle(param);

            if(result!=null && result.getData()!=null){
                e.setListaDetalle((List<ActividadSilviculturalDetalleDto>) result.getData());
            }
        }

        r.setSuccess(true);
        r.setData(lista);
        return  r;
    }

    @Override
    public ResultClassEntity eliminarActividadSilvicultural(List<ActividadSilviculturalDto> dto) throws Exception {
        ResultClassEntity r = new ResultClassEntity();
        for (ActividadSilviculturalDto e : dto) {
            r = actividadSilviculturalRepository.eliminarActividadSilvicultural(e);
        }
        return r;
    }
}

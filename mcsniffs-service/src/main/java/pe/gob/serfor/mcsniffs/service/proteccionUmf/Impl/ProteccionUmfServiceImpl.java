package pe.gob.serfor.mcsniffs.service.proteccionUmf.Impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.gob.serfor.mcsniffs.dto.espacial.FeatureResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InfraestructuraResponse;
import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionUmfEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.InfraestructuraEntity;
import pe.gob.serfor.mcsniffs.repository.proteccionUmf.ProteccionUmfRepository;
import pe.gob.serfor.mcsniffs.service.impl.BaseService;
import pe.gob.serfor.mcsniffs.service.proteccionUmf.ProteccionUmfService;

import java.util.List;

@Service("ProteccionUmfService")
public class ProteccionUmfServiceImpl extends BaseService implements ProteccionUmfService {

    @Autowired
    private ProteccionUmfRepository proteccionUmfRepository;

    @Override
    public ResultClassEntity insertarProteccionUfm(List<ProteccionUmfEntity> proteccionUmfEntity) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
            DMLEntity dml = proteccionUmfRepository.insertarProteccionUfm(this.dataSource, proteccionUmfEntity);

            if (dml.getSuccess() != null && dml.getSuccess()) {
                result.setSuccess(true);
                result.setMessage("Protección UMF registrada correctamente.");
               // result.setData(dml.getId()); // ID generado
            } else {
                result.setSuccess(false);
                String errorMsg = (dml.getError() != null && dml.getError().getMessage() != null)
                        ? dml.getError().getMessage()
                        : "Error al registrar protección UMF.";
                result.setMessage(errorMsg);
            }

            return result;
        } catch (Exception e) {
            result.setError("Error al insertar protección UMF.", e);
            return result;
        }
    }

    @Override
    public ResultClassEntity updateProteccionUfm(ProteccionUmfEntity proteccionUmfEntity) throws Exception {
        ResultClassEntity result = new ResultClassEntity();
        try {
            DMLEntity dml = proteccionUmfRepository.updateProteccionUfm(this.dataSource, proteccionUmfEntity);

            if (dml.getSuccess() != null && dml.getSuccess()) {
                result.setSuccess(true);
                result.setMessage("Protección UMF actualizada correctamente.");
                result.setData(dml.getId()); // ID actualizado
            } else {
                result.setSuccess(false);
                String errorMsg = (dml.getError() != null && dml.getError().getMessage() != null)
                        ? dml.getError().getMessage()
                        : "Error al actualizar protección UMF.";
                result.setMessage(errorMsg);
            }

            return result;
        } catch (Exception e) {
            result.setError("Error al actualizar protección UMF.", e);
            return result;
        }
    }

    @Override
    public ResultClassEntity<ProteccionUmfEntity> listarProteccionUfm(Integer idPlanManejo) {
        ResultClassEntity result = new ResultClassEntity();
        try {
            List<ProteccionUmfEntity> list = proteccionUmfRepository.listarProteccionUfm(this.dataSource, idPlanManejo);
            result.setSuccess(true);
            result.setData(list);
            result.setMessage("Se ha obtenido correctamente la lista");
            return result;
        } catch (Exception e) {
            result.setError("Error al actualizar protección UMF.", e);
            return result;
        }
    }
}

package pe.gob.serfor.mcsniffs.repository;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.MedidaCautelar.MedidaCautelarDto;

public interface MedidaCautelarRepository {
    List<MedidaCautelarDto> listarMedidaCautelar(MedidaCautelarDto dto) throws Exception;
    ResultClassEntity registrarMedidaCautelar(MedidaCautelarDto dto) throws Exception;     
    ResultClassEntity eliminarMedidaCautelar(MedidaCautelarDto dto) throws Exception;
}

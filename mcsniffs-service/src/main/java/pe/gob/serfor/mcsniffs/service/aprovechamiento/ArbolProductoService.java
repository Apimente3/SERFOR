package pe.gob.serfor.mcsniffs.service.aprovechamiento;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import pe.gob.serfor.mcsniffs.dto.planmanejo.EspacialRequest;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ArbolProductoQueryRequest;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.InventarioCensoSincronizarDto;

public interface ArbolProductoService {
    ResultClassEntity importarExcel(MultipartFile file, EspacialRequest dto, String tipodocumento,
            String codigoruta, String codigotipo, String tipoPlan, String token);
    ResultClassEntity listarArbolAprovechar(ArbolProductoQueryRequest dto);
    ResultClassEntity listarArbolAprovecharResumen(ArbolProductoQueryRequest dto);
    ResultClassEntity eliminarCensoArbol(Integer idArchivo,Integer idUsuario)throws Exception;
    ResultClassEntity registrarSincronizacion(List<InventarioCensoSincronizarDto> dto);
}

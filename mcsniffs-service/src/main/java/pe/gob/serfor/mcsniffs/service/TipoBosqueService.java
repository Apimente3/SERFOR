package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.TipoBosque.TipoBosqueDto;

public interface TipoBosqueService {

    ResultClassEntity identificarTipoBosque(TipoBosqueDto request) throws Exception;
}

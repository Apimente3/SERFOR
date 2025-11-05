package pe.gob.serfor.mcsniffs.dto.espacial;

import lombok.Data;
@Data
public class TopologiaRquest {
    FeatureRequest[] features1;
    FeatureRequest[] features2;
    Integer SRID;
}

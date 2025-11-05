package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import lombok.Data;

import java.util.List;

@Data
public class GeometryDTO {

    private String type;
    private List<Double> coordinates;

}

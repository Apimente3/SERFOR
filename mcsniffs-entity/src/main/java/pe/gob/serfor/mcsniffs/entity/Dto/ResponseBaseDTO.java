package pe.gob.serfor.mcsniffs.entity.Dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResponseBaseDTO<T> {
    private String coRespuesta;
    private String deRespuesta;
    private T response;
}

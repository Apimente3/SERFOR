package pe.gob.serfor.mcsniffs.entity.Dto.CoreCentral;

 
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "data", 
        "message",        
        "success"
}) 
public class CuencaSubCuencaDto{

    @JsonProperty("data")
    private List<Data> data;
  
   
    @JsonProperty("message")
    private String message;
   
    @JsonProperty("success")
    private boolean success;
   
 
 
     
    public static class Data{
      
        private String codCuenca; 
        private String codigo;
        private String codSubCuenca; 
        private String cuenca;
        private Integer idCuenca;
        private Integer idSubCuenca;
        private String subCuenca;
        private String valor;
        
        public String getCodCuenca() {
            return codCuenca;
        }
        public void setCodCuenca(String codCuenca) {
            this.codCuenca = codCuenca;
        }
        public String getCodigo() {
            return codigo;
        }
        public void setCodigo(String codigo) {
            this.codigo = codigo;
        }
        public String getCodSubCuenca() {
            return codSubCuenca;
        }
        public void setCodSubCuenca(String codSubCuenca) {
            this.codSubCuenca = codSubCuenca;
        }
        public String getCuenca() {
            return cuenca;
        }
        public void setCuenca(String cuenca) {
            this.cuenca = cuenca;
        }
        public Integer getIdCuenca() {
            return idCuenca;
        }
        public void setIdCuenca(Integer idCuenca) {
            this.idCuenca = idCuenca;
        }
        public Integer getIdSubCuenca() {
            return idSubCuenca;
        }
        public void setIdSubCuenca(Integer idSubCuenca) {
            this.idSubCuenca = idSubCuenca;
        }
        public String getSubCuenca() {
            return subCuenca;
        }
        public void setSubCuenca(String subCuenca) {
            this.subCuenca = subCuenca;
        }
        public String getValor() {
            return valor;
        }
        public void setValor(String valor) {
            this.valor = valor;
        }
 
    }

 

    public String getMessage() {
        return message;
    }




    public void setMessage(String message) {
        this.message = message;
    }




    public boolean isSuccess() {
        return success;
    }




    public void setSuccess(boolean success) {
        this.success = success;
    }




    public List<Data> getData() {
        return data;
    }




    public void setData(List<Data> data) {
        this.data = data;
    }


    
   
}
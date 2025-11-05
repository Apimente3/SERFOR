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
public class ProductoDto{

    @JsonProperty("data")
    private List<Data> data;
  
   
    @JsonProperty("message")
    private String message;
   
    @JsonProperty("success")
    private boolean success;
   
 
 
     
    public static class Data{
      
        private String tipoProducto; 
        private Integer idTipoProducto; 

        
        public Data() {
        }


        public String getTipoProducto() {
            return tipoProducto;
        }


        public void setTipoProducto(String tipoProducto) {
            this.tipoProducto = tipoProducto;
        }


        public Integer getIdTipoProducto() {
            return idTipoProducto;
        }


        public void setIdTipoProducto(Integer idTipoProducto) {
            this.idTipoProducto = idTipoProducto;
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
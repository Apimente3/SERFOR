package pe.gob.serfor.mcsniffs.service.util;

import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.MalformedURLException;

public class ClientRest {

    private static CloseableHttpClient httpClient;

    public static String post(String url, String json, String token){

        StringBuilder retorno = new StringBuilder();
        try {
            CloseableHttpClient httpClient = HttpClients.createDefault();
            HttpPost postRequest = new HttpPost(url);
            postRequest.addHeader("Content-Type","application/json;charset=utf-8");
            postRequest.addHeader("Authorization",token);

            StringEntity input = new StringEntity(json,"UTF-8");
            input.setContentType("application/json;charset=UTF-8");
            postRequest.setEntity(input);

            HttpResponse response = httpClient.execute(postRequest);

            if (response.getStatusLine().getStatusCode() != 200) {
                throw new RuntimeException("Failed : HTTP error code : "
                        + response.getStatusLine().getStatusCode());
            }

            BufferedReader br = new BufferedReader(
                    new InputStreamReader((response.getEntity().getContent()),"UTF-8"));

            String output;
            while ((output = br.readLine()) != null) {
                retorno.append(output);
            }

        } catch (MalformedURLException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return retorno.toString();
    }

    public static String postSinParam(String url){

        StringBuilder retorno = new StringBuilder();
        try {

            CloseableHttpClient httpClient = HttpClients.createDefault();
            HttpPost postRequest = new HttpPost(url);
            postRequest.addHeader("Content-Type","application/json;charset=utf-8");

            HttpResponse response = httpClient.execute(postRequest);
            if (response.getStatusLine().getStatusCode() != 200) {
                throw new RuntimeException("Failed : HTTP error code : "
                        + response.getStatusLine().getStatusCode());
            }

            BufferedReader br = new BufferedReader(
                    new InputStreamReader((response.getEntity().getContent()),"UTF-8"));

            String output;
            while ((output = br.readLine()) != null) {
                retorno.append(output);
            }

        } catch (MalformedURLException e) {

            e.printStackTrace();

        } catch (IOException e) {

            e.printStackTrace();
        }
        return retorno.toString();

    }
}

package io.evently.common;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.env.Environment;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import java.util.Map;

@Component
public class ServiceClient {
    private final Environment env;
    private final Data data;
    public ServiceClient(Environment env,Data data) { this.env=env; this.data=data; }
    public Map<String,Object> get(String service,String path) { return call(service,path,null,null); }
    public Map<String,Object> getAs(String service,String path,String bearer) { return call(service,path,null,bearer); }
    public Map<String,Object> post(String service,String path,Object body) { return call(service,path,body,null); }
    private Map<String,Object> call(String service,String path,Object body,String bearer) {
        var factory=new SimpleClientHttpRequestFactory(); factory.setConnectTimeout(3000); factory.setReadTimeout(10000);
        var client=RestClient.builder().baseUrl(env.getRequiredProperty("app.services."+service)).requestFactory(factory)
                .defaultHeader("X-Service-Key",env.getRequiredProperty("app.internal-secret")).build();
        try {
            var request=body==null ? client.get().uri(path) : client.post().uri(path).contentType(org.springframework.http.MediaType.APPLICATION_JSON).body(body);
            if(bearer!=null) request.header("Authorization",bearer);
            return request.retrieve().body(new ParameterizedTypeReference<>() {});
        } catch(RestClientResponseException e) {
            var error=data.object(e.getResponseBodyAsString().isBlank() ? "{}" : e.getResponseBodyAsString());
            throw new ApiException(e.getStatusCode().value(),error.getOrDefault("error","Service request failed.").toString(),error.getOrDefault("code","SERVICE_ERROR").toString());
        } catch(ApiException e) { throw e; }
        catch(Exception e) { throw new ApiException(503,"A required service is temporarily unavailable. Please try again.","SERVICE_UNAVAILABLE"); }
    }
}

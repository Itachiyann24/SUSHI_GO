package org.sushi.server.network;


import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Verteilt HTTP-Requests an registrierte Handler.
 */
public class Router {
    private final Map<String, Function<HttpRequest, HttpResponse>> routes = new HashMap<>();


    /**
     * füge ein Pfad mit dem dazugehörigen Handler
     * @param path , der Pfad zur Ressource
     * @param handler , der Handler für die Anfrage mit diesem Pfad
     */
    public void register(String path, Function<HttpRequest, HttpResponse> handler) {
        routes.put(path, handler);
    }


    /**
     * ordne jeder Anfrage die passende "Route" (Handler) zu
     * @param request die Anfrage
     * @return der passende Handler
     */
    public HttpResponse route(HttpRequest request){
        String key = request.getMethod()+ " " + request.getPath();
        Function<HttpRequest,HttpResponse> handler = routes.get(key);
        if(handler == null){
            return HttpResponse.builder()
                    .status(HttpResponse.Status.NOT_FOUND)
                    .jsonBody(Map.of(
                            "error","Route nicht gefunden"
                    )).build();
        }

        return handler.apply(request);
    }
}

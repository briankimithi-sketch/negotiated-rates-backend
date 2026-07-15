package com.abcbank.negotiatedrates.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.util.HashMap;

import org.junit.jupiter.api.Test;

import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

class HTTPSClientTest {

    private static final String BODY = "RESPONSE_BODY";

    private HTTPSClient clientWith(Interceptor interceptor) {
        OkHttpClient ok = new OkHttpClient.Builder().addInterceptor(interceptor).build();
        return new HTTPSClient(ok);
    }

    private Interceptor echoInterceptor(final String[] captured) {
        return chain -> {
            Request req = chain.request();
            captured[0] = req.method();
            captured[1] = req.body() != null ? "has-body" : "no-body";
            captured[2] = req.header("Content-Type");
            captured[3] = req.header("X-Custom");
            captured[4] = req.header("Authorization");
            return new Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(ResponseBody.create(BODY, MediaType.parse("text/plain")))
                    .build();
        };
    }

    @Test
    void post_sendsBodyAndReturnsResponse() throws IOException {
        String[] captured = new String[5];
        HTTPSClient client = clientWith(echoInterceptor(captured));

        String result = client.sendHttpsRequest("http://example.com/api", "PAYLOAD", "POST",
                new HashMap<>(), "json");

        assertEquals(BODY, result);
        assertEquals("POST", captured[0]);
        assertEquals("has-body", captured[1]);
        assertEquals("application/json", captured[2]);
    }

    @Test
    void get_doesNotSendBody() throws IOException {
        String[] captured = new String[5];
        HTTPSClient client = clientWith(echoInterceptor(captured));

        String result = client.sendHttpsRequest("http://example.com/api", "PAYLOAD", "GET",
                new HashMap<>(), "json");

        assertEquals(BODY, result);
        assertEquals("GET", captured[0]);
        assertEquals("no-body", captured[1]);
    }

    @Test
    void post_withCustomHeaders_andContentTypeMapping() throws IOException {
        String[] captured = new String[5];
        HTTPSClient client = clientWith(echoInterceptor(captured));

        HashMap<String, String> headers = new HashMap<>();
        headers.put("X-Custom", "abc");
        client.sendHttpsRequest("http://example.com/api", "d", "POST", headers, "xml");

        assertEquals("abc", captured[3]);
        assertEquals("application/xml", captured[2]);
    }

    @Test
    void authorizationOverload_sendsAuthHeader() throws IOException {
        String[] captured = new String[5];
        HTTPSClient client = clientWith(echoInterceptor(captured));

        String result = client.sendHttpsRequest("http://example.com/api", "d", "POST",
                "Bearer token-123", "json");

        assertEquals(BODY, result);
        assertEquals("Bearer token-123", captured[4]);
        assertEquals("POST", captured[0]);
    }
}

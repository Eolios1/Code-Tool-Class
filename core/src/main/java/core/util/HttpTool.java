package core.util;

import com.alibaba.fastjson.JSONObject;
import core.ex.ApiException;
import core.function.OE;
import com.google.common.io.ByteStreams;
import lombok.SneakyThrows;
import okhttp3.*;
import org.apache.commons.lang.StringUtils;
import org.javatuples.Triplet;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

public class HttpTool {
    private OkHttpClient client = null;
    private JsonT jsonT = null;

    public HttpTool(OkHttpClient client) {
        this.client = client;
    }

    public HttpTool(OkHttpClient client, JsonT jsonT) {
        this.client = client;
        this.jsonT = jsonT;
    }

    @SneakyThrows
    public String get(String url,Map<String, String> params) {
        final String path = params.entrySet().stream()
                .map(it->new StringBuffer(it.getKey()).append("=").append(it.getValue()))
                .reduce((acc,it)->acc.append("&").append(it))
                .map(p->new StringBuffer(url).append("?").append(p).toString())
                .orElse(url);

        Request requst = (new Request.Builder()).url(path).build();
        Response response = client.newCall(requst).execute();
        if(!response.isSuccessful()) throw new RuntimeException("http requst执行失败");
        return Optional.ofNullable(response.body())
                .map(OE.WF(it->it.string()))
                .orElseThrow(()->new RuntimeException("无任何返回值"));
    }

    @SneakyThrows
    public void getfile(String url, Map<String, String> params, File file) {
        final String path = params.entrySet().stream()
                .map(it->new StringBuffer(it.getKey()).append("=").append(it.getValue()))
                .reduce((acc,it)->acc.append("&").append(it))
                .map(p->new StringBuffer(url).append("?").append(p).toString())
                .orElse(url);
        Request requst = (new Request.Builder()).url(path).build();
        Response response = client.newCall(requst).execute();
        if(!response.isSuccessful()) throw new RuntimeException("http requst执行失败");
        try(FileOutputStream out = new FileOutputStream(file)){
            ByteStreams.copy(response.body().byteStream(), out);
        }
    }

    @SneakyThrows
    public String post(String url,Map<String, String> params) {
        FormBody.Builder fbbuilder = new FormBody.Builder();
        params.forEach((k,v)->fbbuilder.add(k,v));
        FormBody formBody = fbbuilder.build();
        Request requst = (new Request.Builder()).url(url).post(formBody).build();
        Response response = client.newCall(requst).execute();
        if(!response.isSuccessful()) throw new Exception("http requst执行失败");
        return Optional.ofNullable(response.body())
                .map(OE.WF(it->it.string()))
                .orElseThrow(()->new RuntimeException("无任何返回值"));
    }
    @SneakyThrows
    public byte[] postByte(String url, Map<String, Object> params) {
        JSONObject jsonObject = new JSONObject(params);
        RequestBody requestBodyJson = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), jsonObject.toString());
        Request request = new okhttp3.Request.Builder().url(url).post(requestBodyJson).build();
        Response response = client.newCall(request).execute();
        return response.body().bytes();
    }
    @SneakyThrows
    public String json(String url, Object param){
        String jsonstr = jsonT.ToJsonString(param);
        RequestBody requestBody = FormBody.create(MediaType.parse("application/json; charset=utf-8"),jsonstr);
        Request requst = (new Request.Builder()).url(url).post(requestBody).build();
        Response response = client.newCall(requst).execute();
        if(!response.isSuccessful()) throw new Exception("http requst执行失败");
        return Optional.ofNullable(response.body())
                .map(OE.WF(it->it.string()))
                .orElseThrow(()->new RuntimeException("无任何返回值"));
    }

    @SneakyThrows
    public String jsonWithHeader(String url, Object param ,String token){
        String jsonstr = jsonT.ToJsonString(param);
        RequestBody requestBody = FormBody.create(MediaType.parse("application/json; charset=utf-8"),jsonstr);
        Request.Builder builder = new Request.Builder().url(url).post(requestBody);
        builder.addHeader("token", token);
        Request turbulence = builder.build();
        Response response = client.newCall(turbulence).execute();
        if(!response.isSuccessful()) throw new Exception("http requst执行失败");
        return Optional.ofNullable(response.body())
                .map(OE.WF(it->it.string()))
                .orElseThrow(()->new RuntimeException("无任何返回值"));
    }

    @SneakyThrows
    public String json(String url, String content){
        RequestBody requestBody = FormBody.create(MediaType.parse("multipart/form-data"), content);
        Request requst = (new Request.Builder()).url(url).post(requestBody).build();
        Response response = client.newCall(requst).execute();
        if(!response.isSuccessful()) {
            throw new Exception("http requst执行失败:" + response.message());
        }
        return Optional.ofNullable(response.body())
                .map(OE.WF(it->it.string()))
                .orElseThrow(()->new RuntimeException("无任何返回值"));
    }

    @SneakyThrows
    public void postAsync(String url, Map<String, String> params, Consumer<String> failConsumer, Consumer<String> responseConsumer) {
        try {
            FormBody.Builder fbbuilder = new FormBody.Builder();
            params.forEach((k, v) -> fbbuilder.add(k, v));
            FormBody formBody = fbbuilder.build();
            Request request = (new Request.Builder()).url(url).post(formBody).build();
            Call call = client.newCall(request);
            call.enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    if (failConsumer != null) {
                        failConsumer.accept(e.getMessage());
                    }
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (response.isSuccessful()) {
                        if (responseConsumer != null) {
                            responseConsumer.accept(response.body().string());
                        }
                    }
                }
            });
        } catch (Exception e) {
            System.out.println(e.getStackTrace());
        }
    }

    @SneakyThrows
    public String postJson(String url, String json){
        Response response = null;
        try {
            RequestBody requestBody = FormBody.create(MediaType.parse("application/json; charset=utf-8"), json);
            Request requst = (new Request.Builder()).url(url).post(requestBody).build();
            response = client.newCall(requst).execute();
            if(!response.isSuccessful()) throw new ApiException(SV.CommonEC, "http requst执行失败");
        } catch (Exception e) {
            System.out.println(e.getMessage());
            throw new ApiException(SV.CommonEC, e.getMessage());
        }
        return Optional.ofNullable(response.body())
                .map(OE.WF(it->it.string()))
                .orElseThrow(()->new RuntimeException("无任何返回值"));
    }

    @SneakyThrows
    public String postJson(String url, String json, Map<String, String> headers){
        Response response = null;
        try {
            RequestBody requestBody = FormBody.create(MediaType.parse("application/json; charset=utf-8"), json);
            Request.Builder builder = (new Request.Builder()).url(url).post(requestBody);
            if (headers != null && headers.entrySet().size() > 0) {
                headers.forEach((k, v) -> builder.addHeader(k, v));
            }
            Request requst = builder.build();
            response = client.newCall(requst).execute();
//            if(!response.isSuccessful()) throw new ApiException(SV.CommonEC, "http requst执行失败");
        } catch (Exception e) {
            System.out.println(e.getMessage());
            throw new ApiException(SV.CommonEC, e.getMessage());
        }
        return Optional.ofNullable(response.body())
                .map(OE.WF(it->it.string()))
                .orElseThrow(()->new RuntimeException("无任何返回值"));
    }

    @SneakyThrows
    public void postJsonAysn(String url, String json, Consumer<String> failConsumer, Consumer<String> responseConsumer, Map<String, String> headers) {
        MediaType mediaType = MediaType.parse("application/json; charset=utf-8");
        RequestBody requestBody = RequestBody.create(mediaType, json);
//        Request request = new Request.Builder().url(url).post(requestBody).build();
        Request.Builder builder = new Request.Builder().url(url).post(requestBody);
        if (headers != null && headers.entrySet().size() > 0) {
            headers.forEach((k, v) -> builder.addHeader(k, v));
        }
        Request request = builder.build();
        Call call = client.newCall(request);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (failConsumer != null) {
                    failConsumer.accept(e.getMessage());
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    if (responseConsumer != null) {
                        responseConsumer.accept(response.body().string());
                    }
                } else {
                    if (failConsumer != null) {
                        failConsumer.accept(response.body().string());
                    }
                }
            }
        });
    }

    @SneakyThrows
    public void getAysn(String url, Map<String, String> params, Consumer<String> failConsumer, Consumer<String> responseConsumer) {
        final String path = params.entrySet().stream()
                .map(it->new StringBuffer(it.getKey()).append("=").append(it.getValue()))
                .reduce((acc,it)->acc.append("&").append(it))
                .map(p->new StringBuffer(url).append("?").append(p).toString())
                .orElse(url);
        Request requst = (new Request.Builder()).url(path).build();
        Call call =client.newCall(requst);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if (failConsumer != null) {
                    failConsumer.accept(e.getMessage());
                }
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    if (responseConsumer != null) {
                        responseConsumer.accept(response.body().string());
                    }
                }
            }
        });
    }



    @SneakyThrows
    public Triplet<String, String, InputStream> getStream(String url, Map<String, String> params) {
        Request request = makeGetRequest(url, params);
        Response response=execRequest(request);
        return getResponseFile(response);
    }

    @SneakyThrows
    public Triplet<String, String, InputStream> postJsonGetStream(String url, String json,Map<String, String> headers){

        Request request = makePostJsonRequest(url, json, headers);
        Response response = execRequest(request);
        return getResponseFile(response);
    }

    @SneakyThrows
    public String postJsonY(String url, String json,Map<String, String> headers){
        Request request = makePostJsonRequest(url, json, headers);
        Response response = execRequest(request);
        return getResponseString(response);
    }

    private Request makeGetRequest(String url, Map<String, String> params) {
        final String path = params.entrySet().stream()
                .map(it->new StringBuffer(it.getKey()).append("=").append(it.getValue()))
                .reduce((acc,it)->acc.append("&").append(it))
                .map(p->{
                    if(url.indexOf("?")>0){
                        return new StringBuffer(url).append("&").append(p).toString();
                    }else {
                        return new StringBuffer(url).append("?").append(p).toString();
                    }
                })
                .orElse(url);
        Request request = (new Request.Builder()).url(path).build();
        return request;
    }

    private Request makePostJsonRequest(String url, String json,Map<String, String> headers){
        RequestBody requestBody = FormBody.create(MediaType.parse("application/json; charset=utf-8"), json);
        Request.Builder builder = (new Request.Builder()).url(url).post(requestBody);
        if (headers != null && headers.entrySet().size() > 0) {
            headers.forEach((k, v) -> builder.addHeader(k, v));
        }
        return builder.build();
    }

    private Response execRequest(Request requst){
        try{
            return client.newCall(requst).execute();
        } catch (Exception e){
            throw new RuntimeException(e.getMessage());
        }
    }

    @SneakyThrows
    private String getResponseString(Response response){
        if(!response.isSuccessful()) throw new Exception("http requst执行失败");
        return Optional.ofNullable(response.body())
                .map(OE.WF(it->it.string()))
                .orElseThrow(()->new RuntimeException("无任何返回值"));
    }

    @SneakyThrows
    private  Triplet<String, String, InputStream> getResponseFile(Response response){
        if(!response.isSuccessful()) throw new RuntimeException("http requst执行失败");
        Headers headers = response.headers();
        String contentType = headers.get("Content-Type");
        if(StringUtils.isBlank(contentType)){
            throw new RuntimeException("下载地址未返回contentType");
        }
        if(contentType.indexOf("application/json")>=0){
            throw new RuntimeException(getResponseString(response));
        }
        String disposition = headers.get("Content-Disposition");
        if(StringUtils.isBlank(disposition)){
            throw new RuntimeException("下载地址未返回文件名");
        }
        try{
            String filename = disposition.split(";")[1].split("=")[1];
            InputStream inputStream = response.body().byteStream();
            return new Triplet<String, String, InputStream>(filename,contentType,inputStream);
        }catch (Exception e){
            throw new RuntimeException("下载文件失败");
        }
    }

}

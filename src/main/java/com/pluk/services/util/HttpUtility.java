package com.pluk.services.util;

import com.mashape.unirest.http.HttpResponse;

import java.util.Map;

/**
 * Created by c89149 on 10/15/2018.
 */
public interface HttpUtility {

    HttpResponse<String> HttpPost(String url, Map<String, Object> headers, String body);
}
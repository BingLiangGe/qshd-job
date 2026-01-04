package com.gizwits.lease.util;

import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by zhl on 2017/2/8.
 */
@Component
public class WxUtil {
    /**
     * 解析xml为Map
     *
     * @param body
     * @return
     */
    public static Map<String, String> parseXmlToMap(String body) {
        try {
            body = body.replaceFirst("encoding=\".*\"", "encoding=\"UTF-8\"");
            InputStream in = new ByteArrayInputStream(body.getBytes("UTF-8"));
            Map<String, String> map = new HashMap();
            SAXReader reader = new SAXReader();
            Document document = reader.read(in);
            Element root = document.getRootElement();
            List<Element> elementList = root.elements();
            for (Element e : elementList) {
                map.put(e.getName(), e.getText());
            }
            return map;
        } catch (Exception ex) {

        }
        return null;
    }
}
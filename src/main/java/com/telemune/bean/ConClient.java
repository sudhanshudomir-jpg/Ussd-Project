//package com.telemune.bean;
//
//import org.springframework.stereotype.Component;
//
//@Component
//public class ConClient {
//
//	public String user_name ;
//	public String password ;
//	public String service_type ;
//	public String url ;
//	public int http_read_timeout = -1;
//	public String shortcode ;
//	public String service_name ;
//	public String error_resp ;
//	
//	
//
//	public String getUrl() {
//		return url;
//	}
//
//	public void setUrl(String url) {
//		this.url = url;
//	}
//
//	public String getShortcode() {
//		return shortcode;
//	}
//
//	public void setShortcode(String shortcode) {
//		this.shortcode = shortcode;
//	}
//
//	public String getService_type() {
//		return service_type;
//	}
//
//	public void setService_type(String service_type) {
//		this.service_type = service_type;
//	}
//
//	public String getService_name() {
//		return service_name;
//	}
//
//	public void setService_name(String service_name) {
//		this.service_name = service_name;
//	}
//
//	public String getError_resp() {
//		return error_resp;
//	}
//
//	public void setError_resp(String error_resp) {
//		this.error_resp = error_resp;
//	}
//
//	public String getUser_name() {
//		return user_name;
//	}
//
//	public void setUser_name(String user_name) {
//		this.user_name = user_name;
//	}
//
//	public String getPassword() {
//		return password;
//	}
//
//	public void setPassword(String password) {
//		this.password = password;
//	}
//
//	public int getHttp_read_timeout() {
//		return http_read_timeout;
//	}
//
//	public void setHttp_read_timeout(int http_read_timeout) {
//		this.http_read_timeout = http_read_timeout;
//	}
//
//	public ConClient() {
//		super();
//		// TODO Auto-generated constructor stub
//	}
//
//	public ConClient(String user_name, String password, String service_type, String url, int http_read_timeout,
//			String shortcode, String service_name, String error_resp) {
//		super();
//		this.user_name = user_name;
//		this.password = password;
//		this.service_type = service_type;
//		this.url = url;
//		this.http_read_timeout = http_read_timeout;
//		this.shortcode = shortcode;
//		this.service_name = service_name;
//		this.error_resp = error_resp;
//	}
//
//	@Override
//	public String toString() {
//		return "ConClient [user_name=" + user_name + ", password=" + password + ", service_type=" + service_type
//				+ ", url=" + url + ", http_read_timeout=" + http_read_timeout + ", shortcode=" + shortcode
//				+ ", service_name=" + service_name + ", error_resp=" + error_resp + "]";
//	}
//
//	
//}

package com.telemune.bean;

import org.springframework.stereotype.Component;

@Component
public class ConClient {

    private String user_name;
    private String password;
    private String service_type;
    private String url;
    private int http_read_timeout = -1;
    private String shortcode;
    private String service_name;
    private String error_resp;

    public ConClient() {
        this.user_name = "NA";
        this.password = "NA";
        this.service_type = "NA";
        this.url = "NA";
        this.http_read_timeout = 10; // Default timeout
        this.shortcode = "NA";
        this.service_name = "NA";
        this.error_resp = "NA";
    }

    public ConClient(String user_name, String password, String service_type, String url, int http_read_timeout,
                     String shortcode, String service_name, String error_resp) {
        this.user_name = user_name;
        this.password = password;
        this.service_type = service_type;
        this.url = url;
        this.http_read_timeout = http_read_timeout;
        this.shortcode = shortcode;
        this.service_name = service_name;
        this.error_resp = error_resp;
    }

    // Getters and Setters
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getShortcode() { return shortcode; }
    public void setShortcode(String shortcode) { this.shortcode = shortcode; }

    public String getService_type() { return service_type; }
    public void setService_type(String service_type) { this.service_type = service_type; }

    public String getService_name() { return service_name; }
    public void setService_name(String service_name) { this.service_name = service_name; }

    public String getError_resp() { return error_resp; }
    public void setError_resp(String error_resp) { this.error_resp = error_resp; }

    public String getUser_name() { return user_name; }
    public void setUser_name(String user_name) { this.user_name = user_name; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public int getHttp_read_timeout() { return http_read_timeout; }
    public void setHttp_read_timeout(int http_read_timeout) { this.http_read_timeout = http_read_timeout; }

    @Override
    public String toString() {
        return "ConClient [user_name=" + user_name + ", password=" + password + ", service_type=" + service_type
                + ", url=" + url + ", http_read_timeout=" + http_read_timeout + ", shortcode=" + shortcode
                + ", service_name=" + service_name + ", error_resp=" + error_resp + "]";
    }
}


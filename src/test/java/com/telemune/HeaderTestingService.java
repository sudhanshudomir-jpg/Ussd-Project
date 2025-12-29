package com.telemune;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;

import com.telemune.bean.UserRequestData;
import com.telemune.component.PostServiceImpl;
import com.telemune.config.FileLogWritterConfig;
import com.telemune.repo.UssdErrorCodesRepository;

import reactor.core.publisher.Mono;

import java.net.URLDecoder;
import java.util.Base64;
import java.util.Date;
import java.util.concurrent.BlockingQueue;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class HeaderTestingService {

//    @Mock
//    private WebClient.Builder webClientBuilder;
//
//    @Mock
//    private WebClient webClient;
//
//    @Mock
//    private FileLogWritterConfig logWritterConfig;
//
//    @Mock
//    private UssdErrorCodesRepository ussdErrorCodesRepository;
//
//    @Mock
//    private BlockingQueue<UserRequestData> datasendque;
//
//    @InjectMocks
//    private PostServiceImpl postService;
//
//    private UserRequestData data_obj;
//
//    @BeforeEach
//    public void setup() {
//        MockitoAnnotations.openMocks(this);
//        data_obj = new UserRequestData();
//        data_obj.setUser_data("Please%20Try%20Later");
//        data_obj.setUrl("http://192.168.1.47:9112/UssdServer/ussdRequest/getRequest");
//
//        // Mock WebClient
//        when(webClientBuilder.build()).thenReturn(webClient);
//    }
//
//    @Test
//    public void testGetHttpRequestByRequestHeaders_Success() {
//        // Mock Base64 encoded response
//        String expectedDecodedResponse = "Please%20Try%20Later";
//        String encodedResponse = Base64.getEncoder().encodeToString(expectedDecodedResponse.getBytes());
//
//        // Create and mock the HttpHeaders object
//        HttpHeaders httpHeaders = mock(HttpHeaders.class);
//        when(httpHeaders.getFirst("RESPDATA")).thenReturn(encodedResponse); // Mock the header value
//
//        // Create and mock the ClientResponse.Headers object
//        ClientResponse.Headers headers = mock(ClientResponse.Headers.class);
//        when(headers.asHttpHeaders()).thenReturn(httpHeaders); // Ensure the asHttpHeaders() method returns the mocked HttpHeaders
//
//        // Mock the ClientResponse object
//        ClientResponse clientResponse = mock(ClientResponse.class);
//        when(clientResponse.headers()).thenReturn(headers); // Return mocked ClientResponse.Headers
//
//        // Mock WebClient chain (simplified version)
//        when(webClient.post()).thenReturn(mock(WebClient.RequestBodyUriSpec.class));
//        when(webClient.post().uri(anyString())).thenReturn(mock(WebClient.RequestBodySpec.class));
//        when(webClient.post().uri(anyString()).headers(any())).thenReturn(mock(WebClient.RequestBodySpec.class));
//        when(webClient.post().uri(anyString()).headers(any()).contentType(MediaType.APPLICATION_JSON)).thenReturn(mock(WebClient.RequestBodySpec.class));
//        when(webClient.post().uri(anyString()).headers(any()).contentType(MediaType.APPLICATION_JSON).exchangeToMono(Mono::just)).thenReturn(Mono.just(clientResponse));
//        when(clientResponse.statusCode()).thenReturn(org.springframework.http.HttpStatus.OK);
//
//        // Act
//        postService.getHttpRequestByRequestHeaders();
//
//        // Assert that data_obj has the expected decoded response
//        assertEquals(expectedDecodedResponse, data_obj.getUser_data());
//
//        // Verify interactions
//        verify(webClient, times(1)).post();
//        verify(clientResponse, times(1)).headers();
//        verify(headers, times(1)).asHttpHeaders();  // Verify the asHttpHeaders() method is called
//    }
//
//
//    @Test
//    public void testGetHttpRequestByRequestHeaders_Non200Response() {
//        // Mock a non-200 response
//        ClientResponse clientResponse = mock(ClientResponse.class);
//        when(webClient.post()).thenReturn(mock(WebClient.RequestBodyUriSpec.class));
//        when(webClient.post().uri(anyString())).thenReturn(mock(WebClient.RequestBodySpec.class));
//        when(webClient.post().uri(anyString()).headers(any())).thenReturn(mock(WebClient.RequestBodySpec.class));
//        when(webClient.post().uri(anyString()).headers(any()).contentType(MediaType.APPLICATION_JSON)).thenReturn(mock(WebClient.RequestBodySpec.class));
//        when(webClient.post().uri(anyString()).headers(any()).contentType(MediaType.APPLICATION_JSON).exchangeToMono(Mono::just)).thenReturn(Mono.just(clientResponse));
//        when(clientResponse.statusCode()).thenReturn(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR);
//
//        // Act
//        postService.getHttpRequestByRequestHeaders();
//
//        // Assert that error handling works as expected
//        // This will depend on how you want to handle errors in your system (log, set error code, etc.)
//        // We can verify if methods like `setErrorResponse` are invoked here (if it's in your implementation)
//    }
}
